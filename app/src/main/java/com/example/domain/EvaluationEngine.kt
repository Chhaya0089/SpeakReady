package com.example.domain

import com.example.BuildConfig
import com.example.models.InterviewEvaluation
import com.example.models.SpeakingComparisonResult
import java.util.Locale

object EvaluationEngine {

    fun compareSpokenSentence(expected: String, spoken: String): SpeakingComparisonResult {
        val cleanExpected = normalizeWords(expected)
        val cleanSpoken = normalizeWords(spoken)

        if (cleanExpected.isEmpty()) {
            return SpeakingComparisonResult(
                expected = expected,
                spoken = spoken,
                matchedWordsCount = 0,
                totalExpectedWords = 0,
                wordOverlapPercent = if (cleanSpoken.isNotEmpty()) 100 else 0,
                missingWords = emptyList(),
                suggestions = if (cleanSpoken.isEmpty()) {
                    listOf("Speak or type a sentence to receive word-level comparison.")
                } else {
                    listOf("Good effort! Your sentence has ${cleanSpoken.size} clear words.")
                }
            )
        }

        val spokenSet = cleanSpoken.toSet()
        val matched = cleanExpected.count { it in spokenSet }
        val missing = cleanExpected.filter { it !in spokenSet }.distinct()
        val percent = ((matched.toFloat() / cleanExpected.size.toFloat()) * 100f).toInt().coerceIn(0, 100)

        val suggestions = buildList {
            when {
                cleanSpoken.isEmpty() -> add("No spoken words detected yet. Tap the mic or type your sentence.")
                percent >= 90 -> add("Strong word match! Notice how your phrasing closely aligns with the target sentence.")
                percent >= 65 -> add("Good clarity on core words. Try repeating slowly to include every connecting word.")
                else -> add("Listen to the audio sample once at 0.8x speed and repeat in smaller phrases.")
            }
            if (missing.isNotEmpty()) {
                add("Words missed or heard differently: ${missing.take(5).joinToString(", ")}.")
            }
            if (cleanSpoken.size < cleanExpected.size / 2 && cleanSpoken.isNotEmpty()) {
                add("Your answer was shorter than the prompt—aim to complete the full thought.")
            }
        }

        return SpeakingComparisonResult(
            expected = expected,
            spoken = spoken,
            matchedWordsCount = matched,
            totalExpectedWords = cleanExpected.size,
            wordOverlapPercent = percent,
            missingWords = missing,
            suggestions = suggestions
        )
    }

    fun evaluateInterviewAnswer(
        question: String,
        answer: String,
        keyVocabulary: String
    ): InterviewEvaluation {
        val trimmed = answer.trim()
        val words = normalizeWords(trimmed)
        val wordCount = words.size

        if (wordCount == 0) {
            return InterviewEvaluation(0, 0, 0, 0, 0, 0, 0,
                emptyList(),
                listOf("Speak or type at least 2-3 clear sentences to evaluate your response.")
            )
        }

        val questionKeywords = normalizeWords(question).filter { it.length > 3 }.toSet()
        val vocabKeywords = normalizeWords(keyVocabulary).toSet()
        val politeIndicators = setOf(
            "thank", "please", "team", "experience", "skills", "learn", "goal",
            "customer", "project", "collaborate", "improve", "result", "example", "responsible"
        )
        val informalWords = setOf("bro", "yaar", "gonna", "wanna", "dunno", "stuff", "things")

        val relevanceHits = words.count { it in questionKeywords || it in politeIndicators }
        val relevance = (45 + relevanceHits * 12).coerceIn(30, 96)

        val completeness = when {
            wordCount >= 35 -> 92
            wordCount >= 22 -> 80
            wordCount >= 12 -> 64
            else -> 42
        }

        val hasSentenceEnding = trimmed.endsWith(".") || trimmed.endsWith("!") || trimmed.endsWith("?")
        val startsCapital = trimmed.firstOrNull()?.isUpperCase() == true
        val hasCommonMistakes = trimmed.lowercase(Locale.US).let {
            it.contains("myself ") || it.contains("revert back") || it.contains("didn't knew")
        }
        var grammar = 72 + (if (hasSentenceEnding) 8 else 0) + (if (startsCapital) 8 else 0)
        if (hasCommonMistakes) grammar -= 18
        grammar = grammar.coerceIn(35, 95)

        val vocabHits = words.count { it in vocabKeywords }
        val uniqueRatio = if (wordCount > 0) words.distinct().size.toFloat() / wordCount else 0f
        val vocabulary = (52 + vocabHits * 14 + (uniqueRatio * 22).toInt()).coerceIn(35, 96)

        val avgWordLen = words.map { it.length }.average()
        val clarity = if (wordCount in 15..90 && avgWordLen >= 3.8) 86 else if (wordCount >= 8) 72 else 50

        val informalCount = words.count { it in informalWords }
        val professionalTone = (82 - informalCount * 15 + (if (words.any { it in politeIndicators }) 10 else 0))
            .coerceIn(35, 96)

        val overall = (relevance + completeness + grammar + vocabulary + clarity + professionalTone) / 6

        val strengths = buildList {
            if (completeness >= 80) add("Good answer length with well-developed detail.")
            if (professionalTone >= 80) add("Respectful, interview-appropriate tone.")
            if (vocabHits > 0) add("Used relevant professional vocabulary naturally.")
            if (isEmpty()) add("Clear start—keep building confidence with fuller examples.")
        }

        val improvements = buildList {
            if (wordCount < 20) add("Expand your answer to 25-45 words by adding one brief real example.")
            if (hasCommonMistakes) add("Avoid phrases like 'Myself [Name]' or 'didn't knew'; use 'I am [Name]' and 'didn't know'.")
            if (vocabHits == 0) add("Try including 1-2 key vocabulary terms from the guide above.")
            if (informalCount > 0) add("Replace casual slang with formal workplace wording.")
            if (isEmpty()) add("Great structure! Practise delivering it smoothly at a calm pace.")
        }

        return InterviewEvaluation(
            relevanceScore = relevance,
            completenessScore = completeness,
            grammarScore = grammar,
            vocabularyScore = vocabulary,
            clarityScore = clarity,
            professionalToneScore = professionalTone,
            overallScore = overall,
            strengths = strengths,
            improvements = improvements
        )
    }

    private fun normalizeWords(text: String): List<String> =
        text.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9'\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
}

/**
 * Optional future AI Coach interface kept behind BuildConfig.ENABLE_AI_COACH.
 * Never makes the core app dependent on paid APIs or internet access.
 */
interface AiCoachGateway {
    val isEnabled: Boolean
    suspend fun getOptionalCoachingTip(transcript: String, contextLabel: String): Result<String>
}

class FutureFirebaseAiCoachGateway : AiCoachGateway {
    override val isEnabled: Boolean = BuildConfig.ENABLE_AI_COACH

    override suspend fun getOptionalCoachingTip(transcript: String, contextLabel: String): Result<String> {
        if (!isEnabled) {
            return Result.failure(IllegalStateException("AI Coach is disabled until Firebase backend & quotas are configured."))
        }
        // Safe placeholder guarded behind BuildConfig.ENABLE_AI_COACH flag.
        // When developer provisions Firebase AI Logic + App Check, wire Firebase.ai.generativeModel here
        // with strict maxOutputTokens & daily per-user quota checks.
        return Result.failure(IllegalStateException("AI Coach requires explicit Firebase configuration."))
    }
}
