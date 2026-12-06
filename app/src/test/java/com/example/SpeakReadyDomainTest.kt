package com.example

import com.example.ai.AiCompanionService
import com.example.data.BossChallengeData
import com.example.data.GrammarAndChallengeSeedData
import com.example.data.InterviewSeedData
import com.example.data.LessonSeedData
import com.example.data.VocabularySeedPart1
import com.example.data.VocabularySeedPart2
import com.example.database.PracticeLogEntity
import com.example.database.VocabularyEntity
import com.example.domain.EvaluationEngine
import com.example.domain.GamificationEngine
import com.example.domain.LearningIntelligence
import com.example.models.AppLanguage
import com.example.models.CefrLevel
import com.example.models.InterviewCategory
import com.example.models.LearningObjective
import com.example.models.LearningTrack
import com.example.models.PracticeActivityType
import com.example.models.ProficiencyLevel
import com.example.models.ProgressSummary
import com.example.models.RecentAiTurnContext
import com.example.models.SpeechInputMode
import com.example.models.VocabCategory
import com.example.utilities.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeakReadyDomainTest {

    @Test
    fun `seed curriculum meets all minimum content counts`() {
        val lessons = LessonSeedData.getAllLessons()
        assertTrue("Expected at least 60 lessons, found ${lessons.size}", lessons.size >= 60)
        LearningTrack.entries.forEach { track ->
            assertTrue(
                "Track ${track.id} missing lessons",
                lessons.any { it.trackId == track.id }
            )
        }

        val vocab = VocabularySeedPart1.getWords() + VocabularySeedPart2.getWords()
        assertTrue("Expected at least 300 vocab words, found ${vocab.size}", vocab.size >= 300)
        VocabCategory.entries.forEach { cat ->
            assertTrue(
                "Category ${cat.id} missing words",
                vocab.any { it.categoryId == cat.id }
            )
        }

        val questions = InterviewSeedData.getAllQuestions()
        assertTrue("Expected at least 50 interview questions, found ${questions.size}", questions.size >= 50)
        InterviewCategory.entries.forEach { cat ->
            assertTrue(
                "Interview category ${cat.id} missing questions",
                questions.any { it.categoryId == cat.id }
            )
        }

        val grammar = GrammarAndChallengeSeedData.getGrammarLessons()
        assertEquals(9, grammar.size)

        val challengeDays = GrammarAndChallengeSeedData.getChallengeDays()
        assertEquals(30, challengeDays.size)
        assertTrue(GrammarAndChallengeSeedData.getRoleplayScenarios().size >= 7)

        val bosses = BossChallengeData.getAllBossChallenges()
        assertEquals(5, bosses.size)
        bosses.forEach { boss ->
            assertTrue(boss.questions.any { it.type == "quiz" })
            assertTrue(boss.questions.any { it.type == "speak" })
        }
    }

    @Test
    fun `speaking comparison calculates ordered LCS coverage, handles multiplicity, contractions, and grammar tips`() {
        val perfect = EvaluationEngine.compareSpokenSentence(
            expected = "Good morning, how is your day going?",
            spoken = "good morning how is your day going"
        )
        assertEquals(100, perfect.orderedCoveragePercent)
        assertTrue(perfect.orderPreserved)
        assertTrue(perfect.missingWords.isEmpty())

        val partial = EvaluationEngine.compareSpokenSentence(
            expected = "Could you please repeat that point",
            spoken = "Could you repeat"
        )
        assertEquals(3, partial.matchedWordsCount)
        assertEquals(6, partial.totalExpectedWords)
        assertEquals(50, partial.orderedCoveragePercent)
        assertTrue(partial.missingWords.contains("please"))

        val reordered = EvaluationEngine.compareSpokenSentence(
            expected = "I will send the report tomorrow",
            spoken = "tomorrow report the send will I"
        )
        assertFalse(reordered.orderPreserved)
        assertTrue(reordered.orderedCoveragePercent < 50)

        val duplicateExpected = EvaluationEngine.compareSpokenSentence(
            expected = "step by step",
            spoken = "step"
        )
        assertEquals(1, duplicateExpected.matchedWordsCount)
        assertEquals(33, duplicateExpected.orderedCoveragePercent)

        val curlyApostrophe = EvaluationEngine.compareSpokenSentence(
            expected = "I’m ready to learn today.",
            spoken = "I'm ready to learn today"
        )
        assertEquals(100, curlyApostrophe.orderedCoveragePercent)

        val tipCheck = EvaluationEngine.compareSpokenSentence(
            expected = "I am Priya from Surat",
            spoken = "Myself Priya from Surat"
        )
        assertTrue(tipCheck.grammarTip.contains("I am"))
        assertTrue(tipCheck.naturalAlternative.contains("I am Priya"))
    }

    @Test
    fun `interview evaluator resists word salad padding and rewards real STAR structure`() {
        val weak = EvaluationEngine.evaluateInterviewAnswer(
            question = "Tell me about yourself.",
            answer = "Myself Ramesh bro",
            keyVocabulary = "graduate, experience, skills"
        )
        val fillerPadding = EvaluationEngine.evaluateInterviewAnswer(
            question = "Tell me about a time you helped a customer.",
            answer = "good nice great very happy ok yes thank you good nice great very happy ok yes ok fine nice very",
            keyVocabulary = "customer, calm, resolved"
        )
        val strong = EvaluationEngine.evaluateInterviewAnswer(
            question = "Tell me about yourself.",
            answer = "I am a commerce graduate with strong communication skills and hands-on internship experience in customer operations. First, I helped resolve 20 daily inquiries accurately.",
            keyVocabulary = "graduate, experience, skills"
        )
        assertTrue("Strong answer (${strong.overallIndicatorPercent}) should outscore weak (${weak.overallIndicatorPercent})", strong.overallIndicatorPercent > weak.overallIndicatorPercent)
        assertTrue("Strong answer should outscore padded filler (${fillerPadding.overallIndicatorPercent})", strong.overallIndicatorPercent > fillerPadding.overallIndicatorPercent + 15)
        assertTrue(strong.overallIndicatorPercent >= 78)
        assertTrue(strong.matchedKeyVocabulary.containsAll(listOf("graduate", "experience", "skills")))
        assertTrue(strong.evidenceNotes.isNotEmpty())
    }

    @Test
    fun `streak calculation and Rest-Day Shield work accurately`() {
        val now = 1_764_700_000_000L
        val strictKeys = setOf(
            DateUtils.dayKeyDaysAgo(0, now),
            DateUtils.dayKeyDaysAgo(1, now),
            DateUtils.dayKeyDaysAgo(2, now),
            DateUtils.dayKeyDaysAgo(5, now),
            DateUtils.dayKeyDaysAgo(6, now),
            DateUtils.dayKeyDaysAgo(7, now),
            DateUtils.dayKeyDaysAgo(8, now)
        )
        val (current, longest) = DateUtils.computeStreaks(strictKeys, now)
        assertEquals(3, current)
        assertEquals(4, longest)

        // Single 1-day gap protected by Rest-Day Shield
        val singleGapKeys = setOf(
            DateUtils.dayKeyDaysAgo(0, now),
            DateUtils.dayKeyDaysAgo(2, now),
            DateUtils.dayKeyDaysAgo(3, now)
        )
        val shielded = DateUtils.computeFlexibleStreak(singleGapKeys, restDayRecoveryEnabled = true, nowMillis = now)
        assertEquals(3, shielded.currentStreakDays)
        assertTrue(shielded.restDayShieldUsed)
        assertFalse(shielded.restDayShieldAvailable)

        // Strict mode breaks at the 1-day gap
        val unshielded = DateUtils.computeFlexibleStreak(singleGapKeys, restDayRecoveryEnabled = false, nowMillis = now)
        assertEquals(1, unshielded.currentStreakDays)
        assertFalse(unshielded.restDayShieldUsed)
    }

    @Test
    fun `SM-2 spaced repetition expands intervals on recall and resets on miss`() {
        val now = 1_764_700_000_000L
        val word = VocabularyEntity(
            id = "v1",
            word = "collaborate",
            phonetic = "/kəˈlæbəreɪt/",
            partOfSpeech = "Verb",
            meaning = "Work together",
            hindiTranslation = "सहयोग करना",
            gujaratiTranslation = "સહયોગ કરવો",
            exampleSentence = "We collaborate daily.",
            synonyms = "cooperate",
            relatedWords = "teamwork",
            categoryId = VocabCategory.OFFICE.id
        )

        val step1 = LearningIntelligence.computeNextSpacedReview(word, knewIt = true, nowMillis = now)
        assertEquals(1, step1.repetitionCount)
        assertEquals(1, step1.intervalDays)
        assertTrue(step1.learned)

        val afterStep1 = word.copy(
            isLearned = step1.learned,
            repetitionCount = step1.repetitionCount,
            intervalDays = step1.intervalDays,
            easeFactor = step1.easeFactor,
            nextReviewAt = step1.nextReviewAt,
            lastReviewedAt = now
        )
        val step2 = LearningIntelligence.computeNextSpacedReview(afterStep1, knewIt = true, nowMillis = now)
        assertEquals(2, step2.repetitionCount)
        assertEquals(6, step2.intervalDays)

        val reset = LearningIntelligence.computeNextSpacedReview(afterStep1, knewIt = false, nowMillis = now)
        assertEquals(0, reset.repetitionCount)
        assertEquals(1, reset.intervalDays)
        assertFalse(reset.learned)
        assertTrue("Missed card should be scheduled 12h in future", reset.nextReviewAt > now)
    }

    @Test
    fun `gamification engine computes levels, caps, and adaptive recommendations`() {
        val lvl1 = GamificationEngine.computeLevelInfo(0)
        assertEquals(1, lvl1.levelIndex)
        assertEquals(100, lvl1.nextLevelXp)

        val lvl3 = GamificationEngine.computeLevelInfo(300)
        assertEquals(3, lvl3.levelIndex)
        assertTrue(lvl3.progressFraction in 0f..1f)

        assertTrue(GamificationEngine.dailyCapFor(PracticeActivityType.AI_COMPANION) == 15)
        assertEquals(8, GamificationEngine.dailyCapFor(PracticeActivityType.ARCADE_GAME))
        assertEquals(20, GamificationEngine.XP_ARCADE_GAME)

        val rec = LearningIntelligence.recommendNextActivity(
            objective = LearningObjective.INTERVIEWS,
            proficiency = ProficiencyLevel.INTERMEDIATE,
            lessons = LessonSeedData.getAllLessons().take(5),
            vocab = VocabularySeedPart1.getWords().take(10),
            grammarLessons = GrammarAndChallengeSeedData.getGrammarLessons(),
            quizResults = emptyList(),
            practiceLogs = emptyList(),
            interviewQuestions = InterviewSeedData.getAllQuestions().take(5),
            bossResults = emptyList(),
            todayKey = "2026-12-03"
        )
        assertEquals("speak", rec.targetType)

        val unlockable = GamificationEngine.evaluateUnlockableAchievementIds(
            existingAchievements = GamificationEngine.seedAchievements(),
            progress = ProgressSummary(totalLessonsCompleted = 1, totalVocabularyRecalled = 16),
            grammarLessons = emptyList(),
            challengeDays = emptyList(),
            bossResults = emptyList(),
            aiTurnCount = 1,
            totalXp = 520
        )
        assertTrue("first_lesson" in unlockable)
        assertTrue("vocab_15" in unlockable)
        assertTrue("ai_starter" in unlockable)
        assertTrue("xp_500" in unlockable)
    }

    @Test
    fun `global english helper resolves US and UK spellings and tips accurately`() {
        val notes = com.example.domain.GlobalEnglishHelper.allNotes()
        assertTrue(notes.size >= 10)

        val schedule = com.example.domain.GlobalEnglishHelper.findForText("Let us check tomorrow's schedule.")
        assertEquals("schedule", schedule?.keyword)
        assertTrue(schedule?.ukPronunciation?.contains("ʃ") == true)

        val colour = com.example.domain.GlobalEnglishHelper.findForText("Her favourite colour is blue.")
        assertEquals("color", colour?.keyword)

        val none = com.example.domain.GlobalEnglishHelper.findForText("Hello world from Pune.")
        assertEquals(null, none)
    }

    @Test
    fun `localization utils formats numbers percents dates and global roadmap including RTL`() {
        val hiNumber = com.example.localization.LocalizationUtils.formatNumber(1250, com.example.models.AppLanguage.HINDI)
        val enNumber = com.example.localization.LocalizationUtils.formatNumber(1250, com.example.models.AppLanguage.ENGLISH)
        assertTrue(hiNumber.isNotBlank())
        assertEquals("1,250", enNumber)

        val pct = com.example.localization.LocalizationUtils.formatPercent(85, com.example.models.AppLanguage.ENGLISH)
        assertTrue(pct.contains("85"))

        val dateStr = com.example.localization.LocalizationUtils.formatShortDate(1_764_700_000_000L, com.example.models.AppLanguage.GUJARATI)
        assertTrue(dateStr.isNotBlank())

        val roadmap = com.example.localization.LocalizationUtils.globalRoadmap()
        assertTrue(roadmap.any { it.bcp47 == "ar" && it.isRtl })
        assertTrue(roadmap.any { it.bcp47 == "hi" && !it.isRtl })
        assertTrue(roadmap.any { it.bcp47 == "gu" && !it.isRtl })
    }

    @Test
    fun `evaluation engine handles empty input and punctuation safely`() {
        val emptySpeak = EvaluationEngine.compareSpokenSentence("Hello team", "")
        assertEquals(0, emptySpeak.orderedCoveragePercent)
        assertEquals(2, emptySpeak.missingWords.size)

        val punctuated = EvaluationEngine.compareSpokenSentence(
            expected = "Excuse me, could you help me?",
            spoken = "EXCUSE ME COULD YOU HELP ME!"
        )
        assertEquals(100, punctuated.orderedCoveragePercent)

        val emptyInterview = EvaluationEngine.evaluateInterviewAnswer(
            question = "Why should we hire you?",
            answer = "   ",
            keyVocabulary = "skills, teamwork"
        )
        assertEquals(0, emptyInterview.overallIndicatorPercent)
    }

    @Test
    fun `date utils handles empty logs and week key formatting`() {
        val now = 1_764_700_000_000L
        val emptyStreak = DateUtils.computeFlexibleStreak(emptySet(), restDayRecoveryEnabled = true, nowMillis = now)
        assertEquals(0, emptyStreak.currentStreakDays)
        assertEquals(0, emptyStreak.longestStreakDays)
        assertEquals(7, emptyStreak.weekDayCompletion.size)

        val weekKey = DateUtils.currentWeekKey(now)
        assertTrue(weekKey.matches(Regex("""\d{4}-W\d{2}""")))
    }

    @Test
    fun `curriculum spans Pre-A1 to C2 and placement maps starter levels accurately`() {
        val lessons = LessonSeedData.getAllLessons()
        val vocab = VocabularySeedPart1.getWords() + VocabularySeedPart2.getWords()
        assertTrue(lessons.any { it.cefrLevel == CefrLevel.PRE_A1.code })
        assertTrue(lessons.any { it.cefrLevel == CefrLevel.C1.code })
        CefrLevel.entries.forEach { cefr ->
            assertTrue("Missing CEFR vocab ${cefr.code}", vocab.any { it.cefrLevel == cefr.code })
        }

        assertEquals(ProficiencyLevel.ZERO_START, LearningIntelligence.evaluatePlacementLevel(0))
        assertEquals(ProficiencyLevel.BEGINNER, LearningIntelligence.evaluatePlacementLevel(2))
        assertEquals(ProficiencyLevel.INTERMEDIATE, LearningIntelligence.evaluatePlacementLevel(3))
        assertEquals(ProficiencyLevel.ADVANCED, LearningIntelligence.evaluatePlacementLevel(4))

        val zeroRec = LearningIntelligence.recommendNextActivity(
            objective = LearningObjective.EVERYDAY,
            proficiency = ProficiencyLevel.ZERO_START,
            lessons = lessons,
            vocab = vocab,
            grammarLessons = GrammarAndChallengeSeedData.getGrammarLessons(),
            quizResults = emptyList(),
            practiceLogs = emptyList(),
            interviewQuestions = InterviewSeedData.getAllQuestions(),
            bossResults = emptyList(),
            todayKey = "2026-12-04"
        )
        assertEquals("lesson", zeroRec.targetType)
    }

    @Test
    fun `daily speaking quest counts only VOICE_FINAL logs not TYPED logs`() {
        val today = "2026-12-04"
        val typedOnly = listOf(
            PracticeLogEntity(
                activityType = PracticeActivityType.SPEAKING.name,
                title = "Typed Check",
                dateKey = today,
                durationMinutes = 1,
                inputMode = SpeechInputMode.TYPED.name
            )
        )
        val questsTyped = GamificationEngine.buildDailyQuests(typedOnly, today)
        assertEquals(0, questsTyped.first { it.id == "quest_speak_2" }.currentCount)

        val voiceLogs = typedOnly + PracticeLogEntity(
            activityType = PracticeActivityType.SPEAKING.name,
            title = "Voice Check",
            dateKey = today,
            durationMinutes = 1,
            inputMode = SpeechInputMode.VOICE_FINAL.name
        )
        val questsVoice = GamificationEngine.buildDailyQuests(voiceLogs, today)
        assertEquals(1, questsVoice.first { it.id == "quest_speak_2" }.currentCount)
    }

    @Test
    fun `ai companion rejects malformed JSON or blank required fields and includes bounded history`() {
        val missingCorrected = """{"correctedSentence":"   ","whyBetter":"x","followUpQuestion":"y"}"""
        assertTrue(AiCompanionService.parseStructuredFeedback(missingCorrected, "hello").isFailure)

        val missingFollowUp = """{"correctedSentence":"Hello.","whyBetter":"Clear.","followUpQuestion":""}"""
        assertTrue(AiCompanionService.parseStructuredFeedback(missingFollowUp, "hello").isFailure)

        val malformed = "{not valid json"
        assertTrue(AiCompanionService.parseStructuredFeedback(malformed, "hello").isFailure)

        val valid = """
            {
              "correctedSentence": "Hello, how are you?",
              "whyBetter": "Natural greeting.",
              "hindiExplanation": "नमस्ते, आप कैसे हैं?",
              "gujaratiExplanation": "નમસ્તે, તમે કેમ છો?",
              "alternatives": ["Hi there, how is your day?"],
              "followUpQuestion": "What did you work on today?"
            }
        """.trimIndent()
        val parsed = AiCompanionService.parseStructuredFeedback(valid, "hello how are you")
        assertTrue(parsed.isSuccess)
        assertEquals("Hello, how are you?", parsed.getOrThrow().correctedSentence)

        val history = (1..5).map { idx ->
            RecentAiTurnContext("turn $idx", "fixed $idx", "why $idx", "q $idx")
        }
        val prompt = AiCompanionService.buildPromptText(
            cleanedInput = "latest turn",
            persona = com.example.models.AiPersona.FRIENDLY,
            scenario = com.example.models.AiScenario.EVERYDAY,
            proficiency = ProficiencyLevel.BEGINNER,
            nativeLanguage = AppLanguage.ENGLISH,
            recentHistory = history
        )
        assertFalse(prompt.contains("turn 1"))
        assertTrue(prompt.contains("turn 3"))
        assertTrue(prompt.contains("turn 5"))
    }
}
