package com.example

import com.example.data.GrammarAndChallengeSeedData
import com.example.data.InterviewSeedData
import com.example.data.LessonSeedData
import com.example.data.VocabularySeedPart1
import com.example.data.VocabularySeedPart2
import com.example.domain.EvaluationEngine
import com.example.models.InterviewCategory
import com.example.models.LearningTrack
import com.example.models.VocabCategory
import com.example.utilities.DateUtils
import org.junit.Assert.assertEquals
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
    }

    @Test
    fun `speaking comparison calculates accurate word overlap`() {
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
    fun `streak calculation computes current and longest streaks accurately`() {
        val now = 1_764_700_000_000L // fixed anchor
        val keys = setOf(
            DateUtils.dayKeyDaysAgo(0, now),
            DateUtils.dayKeyDaysAgo(1, now),
            DateUtils.dayKeyDaysAgo(2, now),
            DateUtils.dayKeyDaysAgo(5, now),
            DateUtils.dayKeyDaysAgo(6, now),
            DateUtils.dayKeyDaysAgo(7, now),
            DateUtils.dayKeyDaysAgo(8, now)
        )
        val (current, longest) = DateUtils.computeStreaks(keys, now)
        assertEquals(3, current)
        assertEquals(4, longest)
    }
}
