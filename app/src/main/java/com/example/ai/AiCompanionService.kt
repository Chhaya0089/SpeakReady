package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.example.models.AiPersona
import com.example.models.AiScenario
import com.example.models.AiTurnFeedback
import com.example.models.AppLanguage
import com.example.models.LanguageCatalog
import com.example.models.LanguageDescriptor
import com.example.models.ProficiencyLevel
import com.example.models.RecentAiTurnContext
import com.example.models.TeacherMode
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
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject

/**
 * Optional Firebase AI Logic Multilingual Teacher & Conversation Companion.
 * - Uses Firebase AI Logic (`Firebase.ai`) authenticated via App Check (no client API key).
 * - Parameterized by (targetLanguage, explanationLanguage, teacherMode, proficiencyLevel, recentHistory).
 * - Requires explicit user consent (`aiCoachConsentGranted`) and respects atomic daily UX quota (`15` turns/day).
 * - Never fabricates mock AI replies or placeholder "Clear sentence" fallbacks on failure.
 */
object AiCompanionService {
    private const val TAG = "AiCompanionService"
    const val MAX_DAILY_TURNS = 15
    const val MAX_INPUT_CHARS = 600
    const val MAX_HISTORY_TURNS = 3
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
            "correctedSentence" to Schema.string(description = "Natural, grammatically clean version of the learner's message in the target language"),
            "whyBetter" to Schema.string(description = "Short, supportive explanation in the requested explanation language (1-2 sentences)"),
            "hindiExplanation" to Schema.string(description = "Brief natural explanation in Hindi Devanagari script if helpful"),
            "gujaratiExplanation" to Schema.string(description = "Brief natural explanation in Gujarati script if helpful"),
            "alternatives" to Schema.array(
                items = Schema.string(),
                description = "Two natural alternative ways to express the same idea in the target language"
            ),
            "followUpQuestion" to Schema.string(description = "One friendly follow-up question in the target language to continue practice"),
            "grammarErrors" to Schema.array(
                items = Schema.string(),
                description = "0-3 concise specific grammar or script notes"
            ),
            "vocabularySuggestions" to Schema.array(
                items = Schema.string(),
                description = "0-3 helpful vocabulary or collocation suggestions in target language"
            ),
            "pronunciationGuidance" to Schema.string(description = "Brief articulatory/stress tip in text (never claim audio grading)")
        )
    )

    private val systemPrompt = content {
        text(
            "You are SpeakReady Multilingual Teacher, a supportive, respectful language mentor for adults. " +
                "Always teach in the requested Target Language and write explanations in the requested Explanation Language. " +
                "Be encouraging, practical, and concise. Never shame regional accents. Never fabricate acoustic audio pronunciation scores. " +
                "Return valid JSON matching the schema with non-empty correctedSentence, whyBetter, two natural alternatives, and followUpQuestion."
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

    fun sanitizeAndLimitInput(rawMessage: String): String =
        rawMessage.trim().replace(Regex("\\s+"), " ").take(MAX_INPUT_CHARS)

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun extractJsonString(obj: Map<String, kotlinx.serialization.json.JsonElement>, key: String): String {
        val primitive = obj[key] as? JsonPrimitive ?: return ""
        if (primitive is JsonNull) return ""
        return primitive.contentOrNull?.trim().orEmpty()
    }

    private fun extractJsonStringList(
        obj: Map<String, kotlinx.serialization.json.JsonElement>,
        key: String,
        maxItems: Int = 3
    ): List<String> {
        val array = obj[key] as? JsonArray ?: return emptyList()
        return buildList {
            array.forEach { element ->
                val primitive = element as? JsonPrimitive
                if (primitive != null && primitive !is JsonNull) {
                    val item = primitive.contentOrNull?.trim().orEmpty()
                    if (item.isNotBlank() && item.length <= 240) add(item)
                }
            }
        }.take(maxItems)
    }

    fun parseStructuredFeedback(rawJson: String, cleanedInput: String): Result<AiTurnFeedback> =
        parseStructuredFeedback(
            rawJson = rawJson,
            cleanedInput = cleanedInput,
            targetLanguageId = "en-IN",
            explanationLanguageCode = "en",
            teacherModeLabel = TeacherMode.CONVERSATION_PARTNER.label
        )

    /**
     * Strictly validates the structured JSON payload returned by the model.
     * Malformed JSON or blank mandatory fields fail cleanly instead of returning fake placeholders.
     */
    fun parseStructuredFeedback(
        rawJson: String,
        cleanedInput: String,
        targetLanguageId: String,
        explanationLanguageCode: String,
        teacherModeLabel: String
    ): Result<AiTurnFeedback> {
        if (rawJson.isBlank()) {
            return Result.failure(IllegalStateException("AI Coach returned an empty response. Please try again."))
        }
        return try {
            val json = jsonParser.parseToJsonElement(rawJson).jsonObject
            val corrected = extractJsonString(json, "correctedSentence")
            val whyBetter = extractJsonString(json, "whyBetter")
            val followUp = extractJsonString(json, "followUpQuestion")
            val hindi = extractJsonString(json, "hindiExplanation")
            val gujarati = extractJsonString(json, "gujaratiExplanation")
            val pronunciation = extractJsonString(json, "pronunciationGuidance")

            if (corrected.isBlank()) {
                return Result.failure(
                    IllegalStateException("AI Coach response was incomplete (missing corrected sentence). Please retry.")
                )
            }
            if (whyBetter.isBlank() || followUp.isBlank()) {
                return Result.failure(
                    IllegalStateException("AI Coach response was incomplete (missing explanation or follow-up). Please retry.")
                )
            }

            val alts = extractJsonStringList(json, "alternatives", 3)
            val grammarErrors = extractJsonStringList(json, "grammarErrors", 3)
            val vocabSuggestions = extractJsonStringList(json, "vocabularySuggestions", 3)

            Result.success(
                AiTurnFeedback(
                    userSaid = cleanedInput,
                    correctedSentence = corrected.take(500),
                    whyBetter = whyBetter.take(500),
                    hindiExplanation = hindi.take(500),
                    gujaratiExplanation = gujarati.take(500),
                    alternatives = alts,
                    followUpQuestion = followUp.take(300),
                    targetLanguageId = targetLanguageId,
                    explanationLanguageCode = explanationLanguageCode,
                    grammarErrors = grammarErrors,
                    vocabularySuggestions = vocabSuggestions,
                    pronunciationGuidance = pronunciation.take(300),
                    teacherModeLabel = teacherModeLabel
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("AI Coach returned an unreadable response format. Please retry.", e)
            )
        }
    }

    fun buildPromptText(
        cleanedInput: String,
        persona: AiPersona,
        scenario: AiScenario,
        proficiency: ProficiencyLevel,
        nativeLanguage: AppLanguage,
        recentHistory: List<RecentAiTurnContext>
    ): String = buildMultilingualPromptText(
        cleanedInput = cleanedInput,
        persona = persona,
        scenario = scenario,
        teacherMode = TeacherMode.CONVERSATION_PARTNER,
        targetLanguage = LanguageCatalog.byId("en-IN"),
        explanationLanguage = nativeLanguage,
        proficiency = proficiency,
        recentHistory = recentHistory
    )

    fun buildMultilingualPromptText(
        cleanedInput: String,
        persona: AiPersona,
        scenario: AiScenario,
        teacherMode: TeacherMode,
        targetLanguage: LanguageDescriptor,
        explanationLanguage: AppLanguage,
        proficiency: ProficiencyLevel,
        recentHistory: List<RecentAiTurnContext>
    ): String = buildString {
        appendLine("Target Language to Teach: ${targetLanguage.displayName} (${targetLanguage.bcp47Tag}, script ${targetLanguage.scriptCode})")
        appendLine("Explanation Language: ${explanationLanguage.displayName} (${explanationLanguage.code})")
        appendLine("Teacher Mode: ${teacherMode.label} — ${teacherMode.hint}")
        appendLine("Persona: ${persona.label} (${persona.instructionHint})")
        appendLine("Scenario: ${scenario.label}")
        appendLine("Learner Level: ${proficiency.label}")
        appendLine(
            "Output rule: Put correctedSentence, alternatives, and followUpQuestion in ${targetLanguage.displayName}. " +
                "Write whyBetter in ${explanationLanguage.displayName}. " +
                "Include brief Hindi/Gujarati glosses if helpful for the learner."
        )
        if (recentHistory.isNotEmpty()) {
            appendLine("Recent conversation turns (role/content):")
            recentHistory.takeLast(MAX_HISTORY_TURNS).forEach { turn ->
                appendLine("role=learner content=\"${turn.userText.take(200)}\"")
                appendLine(
                    "role=coach content=\"Suggestion: ${turn.correctedSentence.take(200)} | " +
                        "Why: ${turn.whyBetter.take(200)} | Follow-up: ${turn.followUpQuestion.take(200)}\""
                )
            }
        }
        appendLine("role=learner current_message=\"$cleanedInput\"")
    }

    suspend fun evaluateConversationTurn(
        userMessage: String,
        persona: AiPersona,
        scenario: AiScenario,
        proficiency: ProficiencyLevel,
        nativeLanguage: AppLanguage,
        consentGranted: Boolean,
        quotaUsedToday: Int,
        recentHistory: List<RecentAiTurnContext> = emptyList()
    ): Result<AiTurnFeedback> = evaluateMultilingualTurn(
        userMessage = userMessage,
        persona = persona,
        scenario = scenario,
        teacherMode = TeacherMode.CONVERSATION_PARTNER,
        targetLanguage = LanguageCatalog.byId("en-IN"),
        explanationLanguage = nativeLanguage,
        proficiency = proficiency,
        consentGranted = consentGranted,
        quotaUsedToday = quotaUsedToday,
        recentHistory = recentHistory
    )

    suspend fun evaluateMultilingualTurn(
        userMessage: String,
        persona: AiPersona,
        scenario: AiScenario,
        teacherMode: TeacherMode,
        targetLanguage: LanguageDescriptor,
        explanationLanguage: AppLanguage,
        proficiency: ProficiencyLevel,
        consentGranted: Boolean,
        quotaUsedToday: Int,
        recentHistory: List<RecentAiTurnContext> = emptyList()
    ): Result<AiTurnFeedback> {
        if (!BuildConfig.ENABLE_AI_COACH) {
            return Result.failure(IllegalStateException("AI Coach is disabled in this build."))
        }
        if (!consentGranted) {
            return Result.failure(
                IllegalStateException("Consent required: Enable Optional AI Coaching below or in Settings before sending text.")
            )
        }
        if (quotaUsedToday >= MAX_DAILY_TURNS) {
            return Result.failure(
                IllegalStateException("Daily limit reached ($MAX_DAILY_TURNS/$MAX_DAILY_TURNS turns today). All offline lessons & practice remain unlimited.")
            )
        }
        val cleanedInput = sanitizeAndLimitInput(userMessage)
        if (cleanedInput.isBlank()) {
            return Result.failure(IllegalArgumentException("Please speak or type a message first."))
        }

        val promptText = buildMultilingualPromptText(
            cleanedInput = cleanedInput,
            persona = persona,
            scenario = scenario,
            teacherMode = teacherMode,
            targetLanguage = targetLanguage,
            explanationLanguage = explanationLanguage,
            proficiency = proficiency,
            recentHistory = recentHistory
        )

        return try {
            val rawJson = runWithFallback { model ->
                val response = model.generateContent(promptText)
                response.text.orEmpty()
            }
            parseStructuredFeedback(
                rawJson = rawJson,
                cleanedInput = cleanedInput,
                targetLanguageId = targetLanguage.id,
                explanationLanguageCode = explanationLanguage.code,
                teacherModeLabel = teacherMode.label
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI turn timed out after fallback", e)
            Result.failure(Exception("AI Teacher timed out. Check your internet connection or continue with offline practice."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI turn failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI Teacher request failed. Please try again."))
        }
    }
}
