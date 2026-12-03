package com.example

import com.example.data.BossChallengeData
import com.example.data.GrammarAndChallengeSeedData
import com.example.data.InterviewSeedData
import com.example.data.LessonSeedData
import com.example.data.VocabularySeedPart1
import com.example.data.VocabularySeedPart2
import com.example.database.VocabularyEntity
import com.example.domain.EvaluationEngine
import com.example.domain.GamificationEngine
import com.example.domain.LearningIntelligence
import com.example.models.InterviewCategory
import com.example.models.LearningObjective
import com.example.models.LearningTrack
import com.example.models.PracticeActivityType
import com.example.models.ProficiencyLevel
import com.example.models.ProgressSummary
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
    fun `speaking comparison calculates accurate word overlap and grammar tips`() {
        val perfect = EvaluationEngine.compareSpokenSentence(
            expected = "Good morning, how is your day going?",
            spoken = "good morning how is your day going"
        )
        assertEquals(100, perfect.wordOverlapPercent)
        assertTrue(perfect.missingWords.isEmpty())

        val partial = EvaluationEngine.compareSpokenSentence(
            expected = "Could you please repeat that point",
            spoken = "Could you repeat"
        )
        assertEquals(3, partial.matchedWordsCount)
        assertEquals(6, partial.totalExpectedWords)
        assertEquals(50, partial.wordOverlapPercent)
        assertTrue(partial.missingWords.contains("please"))

        val tipCheck = EvaluationEngine.compareSpokenSentence(
            expected = "I am Priya from Surat",
            spoken = "Myself Priya from Surat"
        )
        assertTrue(tipCheck.grammarTip.contains("I am"))
        assertTrue(tipCheck.naturalAlternative.contains("I am Priya"))
    }

    @Test
    fun `interview evaluator scores structured answers higher than brief ones`() {
        val weak = EvaluationEngine.evaluateInterviewAnswer(
            question = "Tell me about yourself.",
            answer = "Myself Ramesh bro",
            keyVocabulary = "graduate, experience, skills"
        )
        val strong = EvaluationEngine.evaluateInterviewAnswer(
            question = "Tell me about yourself.",
            answer = "I am a commerce graduate with strong communication skills and hands-on internship experience in customer operations. I enjoy helping teams stay organized.",
            keyVocabulary = "graduate, experience, skills"
        )
        assertTrue("Strong answer (${strong.overallScore}) should outscore weak (${weak.overallScore})", strong.overallScore > weak.overallScore)
        assertTrue(strong.overallScore >= 75)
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

        val step1 = LearningIntelligence.computeNextSm2(word, knewIt = true, nowMillis = now)
        assertEquals(1, step1.repetitionCount)
        assertEquals(1, step1.intervalDays)
        assertTrue(step1.learned)

        val afterStep1 = word.copy(
            isLearned = step1.learned,
            repetitionCount = step1.repetitionCount,
            intervalDays = step1.intervalDays,
            easeFactor = step1.easeFactor,
            nextReviewAt = step1.nextReviewAt
        )
        val step2 = LearningIntelligence.computeNextSm2(afterStep1, knewIt = true, nowMillis = now)
        assertEquals(2, step2.repetitionCount)
        assertEquals(6, step2.intervalDays)

        val reset = LearningIntelligence.computeNextSm2(afterStep1, knewIt = false, nowMillis = now)
        assertEquals(0, reset.repetitionCount)
        assertEquals(1, reset.intervalDays)
        assertFalse(reset.learned)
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
            progress = ProgressSummary(totalLessonsCompleted = 1, totalVocabularyLearned = 16),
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
        assertEquals(0, emptySpeak.wordOverlapPercent)
        assertEquals(2, emptySpeak.missingWords.size)

        val punctuated = EvaluationEngine.compareSpokenSentence(
            expected = "Excuse me, could you help me?",
            spoken = "EXCUSE ME COULD YOU HELP ME!"
        )
        assertEquals(100, punctuated.wordOverlapPercent)

        val emptyInterview = EvaluationEngine.evaluateInterviewAnswer(
            question = "Why should we hire you?",
            answer = "   ",
            keyVocabulary = "skills, teamwork"
        )
        assertTrue(emptyInterview.overallScore in 0..40)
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
}
