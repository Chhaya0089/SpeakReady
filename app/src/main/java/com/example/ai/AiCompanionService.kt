package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.example.models.AiPersona
import com.example.models.AiScenario
import com.example.models.AiTurnFeedback
import com.example.models.AppLanguage
import com.example.models.ProficiencyLevel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

/**
 * Optional Firebase AI Logic Conversation Companion.
 * - Uses Firebase AI Logic (`Firebase.ai`) authenticated via App Check (no client API key).
 * - Requires explicit user consent (`aiCoachConsentGranted`) and respects daily quota (`15` turns/day).
 * - Uses `gemini-4-hydrogen` (`ThinkingLevel.LOW`) with split-timeout failover to
 *   `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`) on transient 429/503/504/timeouts.
 * - Never fabricates mock AI replies on failure; surfaces authentic errors transparently.
 */
object AiCompanionService {
    private const val TAG = "AiCompanionService"
    const val MAX_DAILY_TURNS = 15
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded"
    )

    private val feedbackSchema = Schema.obj(
        properties = mapOf(
            "correctedSentence" to Schema.string(description = "Natural, grammatically clean version of the learner's English sentence"),
            "whyBetter" to Schema.string(description = "Short, supportive English explanation (1-2 sentences) of what improved"),
            "hindiExplanation" to Schema.string(description = "Brief natural explanation in Hindi Devanagari script"),
            "gujaratiExplanation" to Schema.string(description = "Brief natural explanation in Gujarati script"),
            "alternatives" to Schema.array(
                items = Schema.string(),
                description = "Two natural alternative ways to say the same idea in English"
            ),
            "followUpQuestion" to Schema.string(description = "One friendly follow-up question to continue the English conversation")
        )
    )

    private val systemPrompt = content {
        text(
            "You are SpeakReady Coach, a supportive bilingual English speaking mentor for Indian adults. " +
                "Always be encouraging, practical, and concise. Never shame regional accents. " +
                "Provide clean everyday or workplace English corrections, accurate Hindi and Gujarati explanations, " +
                "two natural alternatives, and a realistic follow-up question matching the chosen scenario."
        )
    }

    private fun structuredConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = feedbackSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = structuredConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = structuredConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun evaluateConversationTurn(
        userMessage: String,
        persona: AiPersona,
        scenario: AiScenario,
        proficiency: ProficiencyLevel,
        nativeLanguage: AppLanguage,
        consentGranted: Boolean,
        quotaUsedToday: Int,
        recentHistoryPairs: List<Pair<String, String>> = emptyList()
    ): Result<AiTurnFeedback> {
        if (!BuildConfig.ENABLE_AI_COACH) {
            return Result.failure(IllegalStateException("AI Coach is disabled in this build."))
        }
        if (!consentGranted) {
            return Result.failure(IllegalStateException("Consent required: Enable Optional AI Coaching below or in Settings before sending text."))
        }
        if (quotaUsedToday >= MAX_DAILY_TURNS) {
            return Result.failure(IllegalStateException("Daily limit reached ($MAX_DAILY_TURNS/$MAX_DAILY_TURNS turns today). All offline lessons & Speaking Arena remain unlimited."))
        }
        val cleanedInput = userMessage.trim()
        if (cleanedInput.isBlank()) {
            return Result.failure(IllegalArgumentException("Please speak or type a message first."))
        }

        val promptText = buildString {
            appendLine("Persona: ${persona.label} (${persona.instructionHint})")
            appendLine("Scenario: ${scenario.label}")
            appendLine("Learner Level: ${proficiency.label}")
            appendLine("Learner Native Language Preference: ${nativeLanguage.displayName}")
            if (recentHistoryPairs.isNotEmpty()) {
                appendLine("Recent turns:")
                recentHistoryPairs.takeLast(3).forEach { (u, m) ->
                    appendLine("- Learner: $u")
                    appendLine("- Coach follow-up: $m")
                }
            }
            appendLine("Learner's current message: \"$cleanedInput\"")
        }

        return try {
            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(promptText).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("AI Coach returned an empty response. Please try again."))
            }

            val json = JSONObject(rawJson)
            val altArray = json.optJSONArray("alternatives")
            val alts = buildList {
                if (altArray != null) {
                    for (i in 0 until altArray.length()) {
                        val item = altArray.optString(i).trim()
                        if (item.isNotBlank()) add(item)
                    }
                }
            }

            Result.success(
                AiTurnFeedback(
                    userSaid = cleanedInput,
                    correctedSentence = json.optString("correctedSentence").ifBlank { cleanedInput },
                    whyBetter = json.optString("whyBetter").ifBlank { "Clear sentence." },
                    hindiExplanation = json.optString("hindiExplanation"),
                    gujaratiExplanation = json.optString("gujaratiExplanation"),
                    alternatives = alts,
                    followUpQuestion = json.optString("followUpQuestion").ifBlank {
                        "Would you like to try saying that one more time with a short detail?"
                    }
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI turn timed out after fallback", e)
            Result.failure(Exception("AI Coach timed out. Check your internet connection or continue with offline practice."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI turn failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI Coach request failed. Please try again."))
        }
    }
}
