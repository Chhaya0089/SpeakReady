package com.example.domain

import com.example.models.InterviewEvaluation
import com.example.models.SpeakingComparisonResult
import java.util.Locale

object EvaluationEngine {

    private val questionStopWords = setOf(
        "what", "when", "where", "which", "would", "could", "should", "have", "your",
        "about", "with", "from", "this", "that", "they", "them", "there", "here",
        "tell", "please", "some", "more", "into", "will", "were", "been", "does"
    )

    private val exampleEvidenceMarkers = setOf(
        "when", "during", "while", "project", "internship", "college", "team", "client",
        "customer", "managed", "created", "helped", "resolved", "improved", "reduced",
        "delivered", "organized", "coordinated", "example", "instance", "result", "outcome",
        "achieved", "completed", "led", "built", "fixed"
    )

    private val structureMarkers = setOf(
        "first", "second", "then", "next", "so", "because", "therefore", "however",
        "although", "finally", "earlier", "currently", "now", "since", "while", "after"
    )

    private val professionalRegisterMarkers = setOf(
        "thank", "please", "team", "experience", "skills", "learn", "goal",
        "customer", "project", "collaborate", "improve", "result", "example",
        "responsible", "deadline", "quality", "feedback", "support", "opportunity"
    )

    private val informalWords = setOf("bro", "yaar", "gonna", "wanna", "dunno", "kinda", "sorta")

    private val confirmedGrammarPatterns: List<Pair<Regex, String>> = listOf(
        Regex("\\bmyself\\s+[a-z]{2,}\\b") to "Avoid 'Myself [Name]'; say 'I am [Name]' or 'My name is [Name]'.",
        Regex("\\brevert\\s+back\\b") to "Use 'reply' or 'get back to you' instead of 'revert back'.",
        Regex("\\b(?:didn't|did\\s+not)\\s+knew\\b") to "After 'didn't', use the base verb 'know' ('didn't know').",
        Regex("\\bmore\\s+better\\b") to "Use 'better' or 'much better' instead of 'more better'.",
        Regex("\\bdiscuss\\s+about\\b") to "Use 'discuss [topic]' without 'about'.",
        Regex("\\breturn\\s+back\\b") to "Use 'return' instead of 'return back'.",
        Regex("\\bi\\s+am\\s+having\\s+a\\s+(?:doubt|question)\\b") to "Say 'I have a question' instead of 'I am having a doubt'."
    )

    private fun isCjkOrKana(ch: Char): Boolean {
        val code = ch.code
        return code in 0x3040..0x30FF || // Hiragana & Katakana
            code in 0x4E00..0x9FFF ||    // CJK Unified Ideographs
            code in 0x3400..0x4DBF ||    // CJK Extension A
            code in 0xFF66..0xFF9F       // Halfwidth Katakana
    }

    /**
     * Sequence- and multiplicity-aware Longest Common Subsequence (LCS) comparison.
     * Measures recognised-word coverage against the prompt only—never pronunciation, accent, or fluency.
     */
    fun compareSpokenSentence(expected: String, spoken: String): SpeakingComparisonResult =
        compareSpokenSentence(expected = expected, spoken = spoken, bcp47Tag = "en-US")

    fun compareSpokenSentence(
        expected: String,
        spoken: String,
        bcp47Tag: String
    ): SpeakingComparisonResult {
        val isEnglish = bcp47Tag.lowercase(Locale.US).startsWith("en")
        val cleanExpected = normalizeWords(expected, bcp47Tag)
        val cleanSpoken = normalizeWords(spoken, bcp47Tag)

        if (cleanExpected.isEmpty()) {
            val grammarTip = if (isEnglish) grammarTipForFreeSpeech(spoken) else ""
            val naturalAlt = if (isEnglish) naturalAlternativeFor(spoken) else ""
            return SpeakingComparisonResult(
                expected = expected,
                spoken = spoken,
                matchedWordsCount = 0,
                totalExpectedWords = 0,
                orderedCoveragePercent = if (cleanSpoken.isNotEmpty()) 100 else 0,
                orderPreserved = true,
                missingWords = emptyList(),
                extraWords = emptyList(),
                grammarTip = grammarTip,
                naturalAlternative = naturalAlt,
                suggestions = if (cleanSpoken.isEmpty()) {
                    listOf("Speak or type a sentence to check recognised words.")
                } else {
                    listOf("Captured ${cleanSpoken.size} tokens in free speaking practice.")
                }
            )
        }

        if (cleanSpoken.isEmpty()) {
            return SpeakingComparisonResult(
                expected = expected,
                spoken = spoken,
                matchedWordsCount = 0,
                totalExpectedWords = cleanExpected.size,
                orderedCoveragePercent = 0,
                orderPreserved = true,
                missingWords = cleanExpected,
                extraWords = emptyList(),
                grammarTip = "",
                naturalAlternative = "",
                suggestions = listOf("No recognised words detected yet. Tap the mic or type your sentence.")
            )
        }

        val n = cleanExpected.size
        val m = cleanSpoken.size
        val dp = Array(n + 1) { IntArray(m + 1) }

        for (i in 1..n) {
            for (j in 1..m) {
                dp[i][j] = if (cleanExpected[i - 1] == cleanSpoken[j - 1]) {
                    dp[i - 1][j - 1] + 1
                } else {
                    maxOf(dp[i - 1][j], dp[i][j - 1])
                }
            }
        }

        val matchedCount = dp[n][m]
        val missingReversed = mutableListOf<String>()
        val extraReversed = mutableListOf<String>()
        var i = n
        var j = m
        while (i > 0 || j > 0) {
            when {
                i > 0 && j > 0 && cleanExpected[i - 1] == cleanSpoken[j - 1] -> {
                    i--
                    j--
                }
                i > 0 && (j == 0 || dp[i - 1][j] >= dp[i][j - 1]) -> {
                    missingReversed.add(cleanExpected[i - 1])
                    i--
                }
                else -> {
                    extraReversed.add(cleanSpoken[j - 1])
                    j--
                }
            }
        }

        val missing = missingReversed.asReversed()
        val extra = extraReversed.asReversed()

        val remainingSpoken = cleanSpoken.groupingBy { it }.eachCount().toMutableMap()
        var unorderedHits = 0
        for (token in cleanExpected) {
            val count = remainingSpoken[token] ?: 0
            if (count > 0) {
                unorderedHits++
                remainingSpoken[token] = count - 1
            }
        }
        val orderPreserved = unorderedHits <= matchedCount

        val percent = ((matchedCount.toFloat() / n.toFloat()) * 100f).toInt().coerceIn(0, 100)
        val grammarTip = if (isEnglish) grammarTipForFreeSpeech(spoken) else ""
        val naturalAlt = if (isEnglish) naturalAlternativeFor(spoken) else ""

        val suggestions = buildList {
            when {
                percent >= 90 && orderPreserved ->
                    add("Strong ordered word coverage! Recognised words match the prompt sequence closely.")
                !orderPreserved && unorderedHits > matchedCount ->
                    add("Most words were recognised, but word order shifted—check phrase sequence.")
                percent >= 65 ->
                    add("Good coverage of key words. Try one calmer pass for smaller connecting words.")
                else ->
                    add("Listen to the prompt at 0.75x speed, then speak in 2 short phrases.")
            }
            if (missing.isNotEmpty()) {
                add("Words missed or heard differently: ${missing.take(5).joinToString(", ")}.")
            }
            if (extra.isNotEmpty()) {
                add("Extra or differently heard words: ${extra.take(4).joinToString(", ")}.")
            }
            if (cleanSpoken.size < cleanExpected.size / 2) {
                add("Your response was shorter than the prompt—aim to complete the full sentence.")
            }
        }

        return SpeakingComparisonResult(
            expected = expected,
            spoken = spoken,
            matchedWordsCount = matchedCount,
            totalExpectedWords = n,
            orderedCoveragePercent = percent,
            orderPreserved = orderPreserved,
            missingWords = missing,
            extraWords = extra,
            grammarTip = grammarTip,
            naturalAlternative = naturalAlt,
            suggestions = suggestions
        )
    }

    private fun grammarTipForFreeSpeech(spoken: String): String {
        val lower = spoken.lowercase(Locale.US).trim()
        if (lower.isBlank()) return ""
        for ((pattern, tip) in confirmedGrammarPatterns) {
            if (pattern.containsMatchIn(lower)) return tip
        }
        if (lower.contains("do one thing")) {
            return "In workplace English, try 'Here is what we can do' or 'Let's try this'."
        }
        return ""
    }

    private fun naturalAlternativeFor(spoken: String): String {
        val lower = spoken.lowercase(Locale.US).trim()
        return when {
            Regex("\\bmyself\\s+[a-z]{2,}\\b").containsMatchIn(lower) ->
                spoken.replace(Regex("(?i)\\bmyself\\s+"), "I am ")
            Regex("\\brevert\\s+back\\b").containsMatchIn(lower) ->
                spoken.replace(Regex("(?i)\\brevert\\s+back\\b"), "reply")
            Regex("\\b(?:didn't|did\\s+not)\\s+knew\\b").containsMatchIn(lower) ->
                spoken.replace(Regex("(?i)\\b(didn't|did\\s+not)\\s+knew\\b"), "$1 know")
            Regex("\\bi\\s+am\\s+having\\s+a\\s+doubt\\b").containsMatchIn(lower) ->
                spoken.replace(Regex("(?i)\\bi\\s+am\\s+having\\s+a\\s+doubt\\b"), "I have a question")
            Regex("\\bdiscuss\\s+about\\b").containsMatchIn(lower) ->
                spoken.replace(Regex("(?i)\\bdiscuss\\s+about\\b"), "discuss")
            else -> ""
        }
    }

    /**
     * Transparent 5-indicator interview practice feedback rubric.
     */
    fun evaluateInterviewAnswer(
        question: String,
        answer: String,
        keyVocabulary: String
    ): InterviewEvaluation {
        val trimmed = answer.trim()
        val words = normalizeWords(trimmed, "en-US")
        val wordCount = words.size

        if (wordCount == 0) {
            return InterviewEvaluation(
                addressesQuestionScore = 0,
                exampleEvidenceScore = 0,
                structureClarityScore = 0,
                situationalLanguageScore = 0,
                grammarSlipCheckScore = 0,
                overallIndicatorPercent = 0,
                matchedQuestionTerms = emptyList(),
                matchedKeyVocabulary = emptyList(),
                evidenceNotes = listOf("No response entered yet."),
                strengths = emptyList(),
                improvements = listOf("Speak or type a clear 1–3 sentence answer to receive rubric feedback.")
            )
        }

        val lower = trimmed.lowercase(Locale.US)
        val wordSet = words.toSet()

        val questionTerms = normalizeWords(question, "en-US")
            .filter { it.length > 3 && it !in questionStopWords }
            .distinct()
        val matchedQuestionTerms = questionTerms.filter { it in wordSet }
        val questionMatchRatio = if (questionTerms.isNotEmpty()) {
            matchedQuestionTerms.size.toFloat() / questionTerms.size.toFloat()
        } else {
            0.5f
        }
        val relevanceHits = words.count { it in professionalRegisterMarkers }
        val addressesScore = (
            42 +
                (questionMatchRatio * 42f).toInt() +
                (relevanceHits.coerceAtMost(3) * 6)
            ).coerceIn(30, 96)

        val matchedExamples = words.filter { it in exampleEvidenceMarkers }.distinct()
        val hasMetricOrDigit = words.any { token -> token.any { it.isDigit() } }
        val exampleScore = when {
            matchedExamples.size >= 3 || (matchedExamples.size >= 2 && hasMetricOrDigit) -> 92
            matchedExamples.size == 2 || (matchedExamples.size == 1 && hasMetricOrDigit) -> 80
            matchedExamples.size == 1 -> 68
            else -> 46
        }

        val matchedConnectors = words.filter { it in structureMarkers }.distinct()
        val clauseSeparators = trimmed.count { it == '.' || it == ';' || it == ',' }
        val structureScore = when {
            matchedConnectors.size >= 2 || (matchedConnectors.isNotEmpty() && wordCount >= 10) -> 88
            wordCount in 10..45 && clauseSeparators >= 1 -> 78
            wordCount >= 8 -> 68
            else -> 50
        }

        val vocabTerms = normalizeWords(keyVocabulary, "en-US").distinct()
        val matchedVocab = vocabTerms.filter { it in wordSet }
        val informalHits = words.filter { it in informalWords }.distinct()
        val situationalScore = (
            62 +
                matchedVocab.size.coerceAtMost(3) * 10 +
                (if (words.any { it in professionalRegisterMarkers }) 8 else 0) -
                informalHits.size * 18
            ).coerceIn(30, 96)

        val grammarSlipFindings = confirmedGrammarPatterns.mapNotNull { (regex, tip) ->
            if (regex.containsMatchIn(lower)) tip else null
        }
        val grammarScore = (92 - grammarSlipFindings.size * 20 - if (wordCount < 4) 22 else 0).coerceIn(35, 95)

        val overall = (
            addressesScore + exampleScore + structureScore + situationalScore + grammarScore
            ) / 5

        val evidenceNotes = buildList {
            if (matchedQuestionTerms.isNotEmpty()) {
                add("Addressed question terms: ${matchedQuestionTerms.take(4).joinToString(", ")}.")
            } else {
                add("Did not reuse core words from the question; connect explicitly to what was asked.")
            }
            if (matchedExamples.isNotEmpty()) {
                add("Action/example cues found: ${matchedExamples.take(4).joinToString(", ")}.")
            } else {
                add("No concrete action or example cue detected (e.g., during, project, resolved, helped).")
            }
            if (matchedVocab.isNotEmpty()) {
                add("Key role vocabulary included: ${matchedVocab.take(4).joinToString(", ")}.")
            }
            if (grammarSlipFindings.isNotEmpty()) {
                add("Common phrasing check flagged ${grammarSlipFindings.size} item(s).")
            }
        }

        val strengths = buildList {
            if (addressesScore >= 75) add("Your reply directly connects to the question's focus.")
            if (exampleScore >= 75) add("You included concrete action or experience details.")
            if (structureScore >= 78) add("Clear sequence and easy-to-follow flow.")
            if (matchedVocab.isNotEmpty()) add("Used relevant vocabulary (${matchedVocab.take(2).joinToString(", ")}).")
            if (grammarSlipFindings.isEmpty() && wordCount >= 6) add("No common workplace phrasing slips detected.")
            if (isEmpty()) add("Good start—keep responses direct and grounded in a short real moment.")
        }

        val improvements = buildList {
            if (exampleScore < 70) {
                add("Add one brief concrete example (what situation happened, what action you took, and the outcome).")
            }
            grammarSlipFindings.forEach { add(it) }
            if (matchedVocab.isEmpty() && vocabTerms.isNotEmpty()) {
                add("Consider weaving in 1–2 topic words such as: ${vocabTerms.take(3).joinToString(", ")}.")
            }
            if (informalHits.isNotEmpty()) {
                add("Replace casual phrasing (${informalHits.joinToString(", ")}) with formal workplace wording.")
            }
            if (wordCount < 8) {
                add("A concise 10–35 word answer with one specific detail is usually clearer for interviews.")
            }
            if (isEmpty()) {
                add("Clear rubric signals! Practise speaking this aloud at a calm, steady pace.")
            }
        }

        return InterviewEvaluation(
            addressesQuestionScore = addressesScore,
            exampleEvidenceScore = exampleScore,
            structureClarityScore = structureScore,
            situationalLanguageScore = situationalScore,
            grammarSlipCheckScore = grammarScore,
            overallIndicatorPercent = overall,
            matchedQuestionTerms = matchedQuestionTerms,
            matchedKeyVocabulary = matchedVocab,
            evidenceNotes = evidenceNotes,
            strengths = strengths,
            improvements = improvements
        )
    }

    /**
     * Unicode-aware word/token normalization supporting Latin scripts with accents (es/fr/de),
     * Devanagari/Gujarati/Arabic combining marks (\p{M}), and Japanese CJK/Kana tokenization.
     */
    fun normalizeWords(text: String, bcp47Tag: String = "en-US"): List<String> {
        val locale = Locale.forLanguageTag(bcp47Tag)
        val rawTokens = text.replace('’', '\'')
            .lowercase(locale)
            .replace(Regex("[^\\p{L}\\p{M}\\p{N}'\\s]"), " ")
            .split(Regex("\\s+"))
            .map { it.trim('\'') }
            .filter { it.isNotBlank() }

        val isJapanese = bcp47Tag.lowercase(Locale.US).startsWith("ja") ||
            rawTokens.any { token -> token.any(::isCjkOrKana) }
        if (!isJapanese) return rawTokens

        return buildList {
            for (token in rawTokens) {
                if (token.any(::isCjkOrKana)) {
                    val latinBuffer = StringBuilder()
                    for (ch in token) {
                        if (isCjkOrKana(ch)) {
                            if (latinBuffer.isNotEmpty()) {
                                add(latinBuffer.toString())
                                latinBuffer.clear()
                            }
                            add(ch.toString())
                        } else {
                            latinBuffer.append(ch)
                        }
                    }
                    if (latinBuffer.isNotEmpty()) {
                        add(latinBuffer.toString())
                    }
                } else {
                    add(token)
                }
            }
        }
    }
}
