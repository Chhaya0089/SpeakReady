package com.example.domain

import com.example.database.BossResultEntity
import com.example.database.GrammarLessonEntity
import com.example.database.InterviewQuestionEntity
import com.example.database.LessonEntity
import com.example.database.PracticeLogEntity
import com.example.database.QuizResultEntity
import com.example.database.VocabularyEntity
import com.example.models.LearningObjective
import com.example.models.LearningRecommendation
import com.example.models.PracticeActivityType
import com.example.models.ProficiencyLevel
import com.example.models.SkillMasteryBreakdown
import com.example.models.VocabCategory
import kotlin.math.roundToInt

data class Sm2UpdateResult(
    val learned: Boolean,
    val difficultyScore: Int,
    val nextReviewAt: Long,
    val repetitionCount: Int,
    val intervalDays: Int,
    val easeFactor: Float
)

data class CefrWordBreakdown(
    val tier: String,
    val count: Int,
    val learnedCount: Int
)

object LearningIntelligence {

    private const val ONE_DAY_MS = 86_400_000L

    /**
     * Real SM-2 Spaced Repetition interval updater.
     * - knewIt = false (Practise Again): resets repetitions to 0, interval = 1 day,
     *   raises difficultyScore, slightly reduces easeFactor (min 1.3), schedules review soon (12h).
     * - knewIt = true (I Know This / Good): increments repetitionCount, progresses interval
     *   1d -> 6d -> interval * easeFactor (capped at 90 days), improves easeFactor slightly.
     */
    fun computeNextSm2(
        word: VocabularyEntity,
        knewIt: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): Sm2UpdateResult {
        val currentEase = word.easeFactor.coerceIn(1.3f, 3.0f)
        return if (!knewIt) {
            val nextEase = (currentEase - 0.2f).coerceAtLeast(1.3f)
            Sm2UpdateResult(
                learned = false,
                difficultyScore = (word.difficultyScore + 1).coerceIn(1, 5),
                nextReviewAt = nowMillis + (ONE_DAY_MS / 2L),
                repetitionCount = 0,
                intervalDays = 1,
                easeFactor = nextEase
            )
        } else {
            val nextReps = word.repetitionCount + 1
            val nextInterval = when (nextReps) {
                1 -> 1
                2 -> 6
                else -> (word.intervalDays * currentEase).roundToInt().coerceIn(6, 90)
            }
            val nextEase = (currentEase + 0.08f).coerceAtMost(2.8f)
            val nextDifficulty = (word.difficultyScore - 1).coerceAtLeast(0)
            Sm2UpdateResult(
                learned = true,
                difficultyScore = nextDifficulty,
                nextReviewAt = nowMillis + nextInterval * ONE_DAY_MS,
                repetitionCount = nextReps,
                intervalDays = nextInterval,
                easeFactor = nextEase
            )
        }
    }

    fun countDueForRevision(
        vocab: List<VocabularyEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): Int = vocab.count {
        (it.lastReviewedAt != null && it.nextReviewAt <= nowMillis) || it.difficultyScore > 0
    }

    fun computeSkillMasteryBreakdown(
        lessons: List<LessonEntity>,
        vocab: List<VocabularyEntity>,
        grammarLessons: List<GrammarLessonEntity>,
        quizResults: List<QuizResultEntity>,
        practiceLogs: List<PracticeLogEntity>,
        interviewQuestions: List<InterviewQuestionEntity>
    ): SkillMasteryBreakdown {
        val speakingLogs = practiceLogs.filter {
            it.activityType == PracticeActivityType.SPEAKING.name && it.scorePercent != null
        }
        val speakingAvg = if (speakingLogs.isNotEmpty()) {
            speakingLogs.take(10).mapNotNull { it.scorePercent }.average().roundToInt()
        } else {
            0
        }

        val grammarQuizAvg = if (quizResults.isNotEmpty()) {
            quizResults.take(10).map { it.scorePercent }.average().roundToInt()
        } else if (grammarLessons.isNotEmpty()) {
            (grammarLessons.count { it.isCompleted } * 100) / grammarLessons.size
        } else {
            0
        }

        val vocabPct = if (vocab.isEmpty()) 0 else {
            val learnedScore = vocab.count { it.isLearned }
            ((learnedScore * 100f) / vocab.size.coerceAtLeast(1)).roundToInt().coerceIn(0, 100)
        }

        val practicedInterviews = interviewQuestions.filter { it.practiceCount > 0 }
        val interviewPct = if (practicedInterviews.isNotEmpty()) {
            practicedInterviews.map { it.bestScore }.average().roundToInt().coerceIn(0, 100)
        } else {
            0
        }

        val lessonPct = if (lessons.isEmpty()) 0 else {
            (lessons.count { it.isCompleted } * 100) / lessons.size
        }

        return SkillMasteryBreakdown(
            speakingMatchPercent = speakingAvg.coerceIn(0, 100),
            grammarQuizPercent = grammarQuizAvg.coerceIn(0, 100),
            vocabularyMasteryPercent = vocabPct,
            interviewReadinessPercent = interviewPct,
            lessonCompletionPercent = lessonPct.coerceIn(0, 100)
        )
    }

    fun recommendNextActivity(
        objective: LearningObjective,
        proficiency: ProficiencyLevel,
        lessons: List<LessonEntity>,
        vocab: List<VocabularyEntity>,
        grammarLessons: List<GrammarLessonEntity>,
        quizResults: List<QuizResultEntity>,
        practiceLogs: List<PracticeLogEntity>,
        interviewQuestions: List<InterviewQuestionEntity>,
        bossResults: List<BossResultEntity>,
        todayKey: String,
        nowMillis: Long = System.currentTimeMillis()
    ): LearningRecommendation {
        val dueVocab = countDueForRevision(vocab, nowMillis)
        val mastery = computeSkillMasteryBreakdown(
            lessons, vocab, grammarLessons, quizResults, practiceLogs, interviewQuestions
        )
        val didSpeakToday = practiceLogs.any {
            it.dateKey == todayKey && (
                it.activityType == PracticeActivityType.SPEAKING.name ||
                    it.activityType == PracticeActivityType.AI_COMPANION.name ||
                    it.activityType == PracticeActivityType.ROLEPLAY.name
                )
        }

        val preferredTrack = when (objective) {
            LearningObjective.INTERVIEWS -> "interview"
            LearningObjective.WORKPLACE -> "workplace"
            LearningObjective.EVERYDAY -> "daily"
            LearningObjective.CONFIDENCE -> "daily"
            LearningObjective.VOCAB_GRAMMAR -> "basics"
        }

        val nextLesson = lessons.firstOrNull { !it.isCompleted && it.trackId == preferredTrack }
            ?: lessons.firstOrNull { !it.isCompleted }

        val difficultyBadge = when (proficiency) {
            ProficiencyLevel.BEGINNER -> "Beginner Friendly"
            ProficiencyLevel.INTERMEDIATE -> "Intermediate Pace"
            ProficiencyLevel.ADVANCED -> "Advanced Polish"
        }

        return when {
            dueVocab >= 3 -> LearningRecommendation(
                title = "Revise $dueVocab Due Vocabulary Cards",
                subtitle = "Your spaced-repetition deck has $dueVocab words ready to lock into memory.",
                ctaLabel = "Start Smart Revision",
                difficultyLabel = difficultyBadge,
                targetType = "vocabulary"
            )
            !didSpeakToday -> LearningRecommendation(
                title = "2-Minute Speaking Confidence Check",
                subtitle = if (mastery.speakingMatchPercent > 0 && mastery.speakingMatchPercent < 75) {
                    "Recent word match averaged ${mastery.speakingMatchPercent}%. Try slow Listen & Speak mode."
                } else {
                    "Practise one spoken prompt in the Speaking Arena to keep your voice active today."
                },
                ctaLabel = "Open Speaking Arena",
                difficultyLabel = difficultyBadge,
                targetType = "speak"
            )
            mastery.grammarQuizPercent in 1..69 -> LearningRecommendation(
                title = "Boost Your Grammar Accuracy",
                subtitle = "Your quiz average is ${mastery.grammarQuizPercent}%. Quick 5-question grammar drills help.",
                ctaLabel = "Practise Grammar",
                difficultyLabel = difficultyBadge,
                targetType = "grammar"
            )
            objective == LearningObjective.INTERVIEWS && mastery.interviewReadinessPercent < 70 -> LearningRecommendation(
                title = "Sharpen Your Next Interview Round",
                subtitle = "Practise structured STAR answers and build readiness for HR & Situational rounds.",
                ctaLabel = "Enter Career Round",
                difficultyLabel = difficultyBadge,
                targetType = "interview"
            )
            lessons.count { it.isCompleted } >= 4 && bossResults.none { it.passed } -> LearningRecommendation(
                title = "Ready for a Track Boss Challenge",
                subtitle = "You've completed ${lessons.count { it.isCompleted }} lessons—test your mastery in a checkpoint!",
                ctaLabel = "Challenge Boss",
                difficultyLabel = difficultyBadge,
                targetType = "boss"
            )
            nextLesson != null -> LearningRecommendation(
                title = "Continue: ${nextLesson.title}",
                subtitle = "${nextLesson.objective} (${nextLesson.estimatedMinutes} min offline micro-lesson).",
                ctaLabel = "Open Lesson",
                difficultyLabel = difficultyBadge,
                targetType = "lesson",
                targetId = nextLesson.id
            )
            else -> LearningRecommendation(
                title = "Free Conversation with AI Coach",
                subtitle = "Practise real-time dialogue or workplace roleplay to refine tone.",
                ctaLabel = "Open Roleplay",
                difficultyLabel = difficultyBadge,
                targetType = "roleplay"
            )
        }
    }

    fun partOfSpeechCounts(vocab: List<VocabularyEntity>): List<Pair<String, Int>> {
        val normalized = vocab.groupBy { word ->
            val raw = word.partOfSpeech.trim().lowercase()
            when {
                raw.contains("noun") -> "Nouns"
                raw.contains("verb") && !raw.contains("adverb") -> "Verbs"
                raw.contains("adj") -> "Adjectives"
                raw.contains("adv") -> "Adverbs"
                raw.contains("phrase") || raw.contains("idiom") -> "Phrases"
                else -> "Other"
            }
        }
        val order = listOf("Nouns", "Verbs", "Adjectives", "Adverbs", "Phrases", "Other")
        return order.map { label -> label to (normalized[label]?.size ?: 0) }.filter { it.second > 0 }
    }

    fun cefrTierBreakdown(vocab: List<VocabularyEntity>): List<CefrWordBreakdown> {
        fun tierFor(word: VocabularyEntity): String = when (word.categoryId) {
            VocabCategory.EVERYDAY.id -> if (word.word.length <= 6) "A1" else "A2"
            VocabCategory.OFFICE.id -> "B1"
            VocabCategory.BUSINESS.id, VocabCategory.INTERVIEW.id -> "B2"
            VocabCategory.PROFESSIONAL.id -> "C1"
            else -> "B1"
        }
        val tiers = listOf("A1", "A2", "B1", "B2", "C1")
        val grouped = vocab.groupBy { tierFor(it) }
        return tiers.map { t ->
            val list = grouped[t].orEmpty()
            CefrWordBreakdown(tier = t, count = list.size, learnedCount = list.count { it.isLearned })
        }
    }
}
