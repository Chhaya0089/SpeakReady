package com.example.domain

import com.example.database.BossResultEntity
import com.example.database.GrammarLessonEntity
import com.example.database.InterviewQuestionEntity
import com.example.database.LessonEntity
import com.example.database.PracticeLogEntity
import com.example.database.QuizResultEntity
import com.example.database.SkillAttemptEntity
import com.example.database.VocabularyEntity
import com.example.models.CefrLevel
import com.example.models.LearningObjective
import com.example.models.LearningRecommendation
import com.example.models.PracticeActivityType
import com.example.models.ProficiencyLevel
import com.example.models.SkillFocus
import com.example.models.SkillProgressBreakdown
import kotlin.math.roundToInt

data class SpacedReviewUpdateResult(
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
    val familiarCount: Int,
    val recalledCount: Int
)

data class PlacementQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val targetCefr: CefrLevel
)

object LearningIntelligence {

    private const val ONE_DAY_MS = 86_400_000L

    /**
     * SM-2-inspired binary spaced-review scheduler ("I Know This" vs "Practise Again").
     * Preserves deterministic schedule compatibility for existing learners:
     * - knewIt = false: resets repetitionCount to 0, intervalDays = 1, difficultyScore + 1 (max 5),
     *   reduces easeFactor by 0.2 (min 1.3), schedules retry in 12 hours (future—NOT immediately due).
     * - knewIt = true: increments repetitionCount, progresses 1d -> 6d -> interval * easeFactor (max 90d),
     *   nudges easeFactor + 0.08 (max 2.8), reduces difficultyScore by 1 (min 0).
     */
    fun computeNextSpacedReview(
        word: VocabularyEntity,
        knewIt: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): SpacedReviewUpdateResult {
        val currentEase = word.easeFactor.coerceIn(1.3f, 3.0f)
        return if (!knewIt) {
            val nextEase = (currentEase - 0.2f).coerceAtLeast(1.3f)
            SpacedReviewUpdateResult(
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
            SpacedReviewUpdateResult(
                learned = true,
                difficultyScore = nextDifficulty,
                nextReviewAt = nowMillis + nextInterval * ONE_DAY_MS,
                repetitionCount = nextReps,
                intervalDays = nextInterval,
                easeFactor = nextEase
            )
        }
    }

    /** Explicit vocabulary state helpers — kept as single source of truth across Home, Vocab & Recommendations. */
    fun isDueNow(word: VocabularyEntity, nowMillis: Long): Boolean =
        word.lastReviewedAt != null && word.nextReviewAt <= nowMillis

    fun isOverdue(word: VocabularyEntity, nowMillis: Long): Boolean =
        word.lastReviewedAt != null && word.nextReviewAt < nowMillis

    fun isNewUnreviewed(word: VocabularyEntity): Boolean =
        word.lastReviewedAt == null

    fun isDifficultPending(word: VocabularyEntity): Boolean =
        word.difficultyScore > 0

    fun countDueForRevision(
        vocab: List<VocabularyEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): Int = vocab.count { isDueNow(it, nowMillis) }

    fun countOverdueForRevision(
        vocab: List<VocabularyEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): Int = vocab.count { isOverdue(it, nowMillis) }

    fun countDifficultWords(vocab: List<VocabularyEntity>): Int =
        vocab.count { isDifficultPending(it) }

    fun computeSkillProgressBreakdown(
        lessons: List<LessonEntity>,
        vocab: List<VocabularyEntity>,
        grammarLessons: List<GrammarLessonEntity>,
        quizResults: List<QuizResultEntity>,
        practiceLogs: List<PracticeLogEntity>,
        interviewQuestions: List<InterviewQuestionEntity>,
        skillAttempts: List<SkillAttemptEntity> = emptyList()
    ): SkillProgressBreakdown {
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

        val familiarOnlyCount = vocab.count { it.isLearned && it.repetitionCount < 2 }
        val recalledCount = vocab.count { it.isLearned && it.repetitionCount >= 2 }
        val totalKnownCount = familiarOnlyCount + recalledCount
        val totalVocab = vocab.size
        val familiarPct = if (totalVocab == 0) 0 else ((totalKnownCount * 100f) / totalVocab).roundToInt().coerceIn(0, 100)
        val recalledPct = if (totalVocab == 0) 0 else ((recalledCount * 100f) / totalVocab).roundToInt().coerceIn(0, 100)

        val practicedInterviews = interviewQuestions.filter { it.practiceCount > 0 }
        val interviewPct = if (practicedInterviews.isNotEmpty()) {
            practicedInterviews.map { it.bestScore }.average().roundToInt().coerceIn(0, 100)
        } else {
            0
        }

        val lessonPct = if (lessons.isEmpty()) 0 else {
            (lessons.count { it.isCompleted } * 100) / lessons.size
        }

        val readingAttempts = skillAttempts.filter { it.skillType == PracticeActivityType.READING.name }
        val writingAttempts = skillAttempts.filter { it.skillType == PracticeActivityType.WRITING.name }
        val listeningAttempts = skillAttempts.filter { it.skillType == PracticeActivityType.LISTENING.name }

        val readingPct = if (readingAttempts.isNotEmpty()) {
            readingAttempts.take(10).map { it.scorePercent }.average().roundToInt().coerceIn(0, 100)
        } else 0
        val writingPct = if (writingAttempts.isNotEmpty()) {
            writingAttempts.take(10).map { it.scorePercent }.average().roundToInt().coerceIn(0, 100)
        } else 0
        val listeningPct = if (listeningAttempts.isNotEmpty()) {
            listeningAttempts.take(10).map { it.scorePercent }.average().roundToInt().coerceIn(0, 100)
        } else 0

        return SkillProgressBreakdown(
            speakingCoveragePercent = speakingAvg.coerceIn(0, 100),
            grammarQuizPercent = grammarQuizAvg.coerceIn(0, 100),
            familiarVocabPercent = familiarPct,
            recalledVocabPercent = recalledPct,
            interviewIndicatorPercent = interviewPct,
            lessonCompletionPercent = lessonPct.coerceIn(0, 100),
            readingPercent = readingPct,
            writingPercent = writingPct,
            listeningPercent = listeningPct,
            familiarVocabCount = familiarOnlyCount,
            recalledVocabCount = recalledCount,
            totalVocabCount = totalVocab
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
        val difficultPending = countDifficultWords(vocab)
        val progress = computeSkillProgressBreakdown(
            lessons, vocab, grammarLessons, quizResults, practiceLogs, interviewQuestions
        )
        val didSpeakToday = practiceLogs.any {
            it.dateKey == todayKey && (
                it.activityType == PracticeActivityType.SPEAKING.name ||
                    it.activityType == PracticeActivityType.AI_COMPANION.name ||
                    it.activityType == PracticeActivityType.ROLEPLAY.name
                )
        }

        val preferredTrack = when (proficiency) {
            ProficiencyLevel.ZERO_START -> "basics"
            ProficiencyLevel.BEGINNER -> when (objective) {
                LearningObjective.WORKPLACE -> "workplace"
                LearningObjective.INTERVIEWS -> "interview"
                LearningObjective.VOCAB_GRAMMAR -> "basics"
                else -> "daily"
            }
            ProficiencyLevel.INTERMEDIATE, ProficiencyLevel.ADVANCED -> when (objective) {
                LearningObjective.INTERVIEWS -> "interview"
                LearningObjective.WORKPLACE -> "workplace"
                LearningObjective.EVERYDAY -> "daily"
                LearningObjective.CONFIDENCE -> "daily"
                LearningObjective.VOCAB_GRAMMAR -> "basics"
            }
        }

        val nextPreA1Lesson = lessons.firstOrNull {
            !it.isCompleted && it.cefrLevel.equals(CefrLevel.PRE_A1.code, ignoreCase = true)
        }
        val nextPreferredLesson = if (proficiency == ProficiencyLevel.ZERO_START && nextPreA1Lesson != null) {
            nextPreA1Lesson
        } else {
            lessons.firstOrNull { !it.isCompleted && it.trackId == preferredTrack }
                ?: lessons.firstOrNull { !it.isCompleted }
        }

        val difficultyBadge = when (proficiency) {
            ProficiencyLevel.ZERO_START -> "Pre-A1 Start from Zero"
            ProficiencyLevel.BEGINNER -> "Beginner Friendly (A1–A2)"
            ProficiencyLevel.INTERMEDIATE -> "Intermediate Pace (B1)"
            ProficiencyLevel.ADVANCED -> "Advanced Polish (B2–C2)"
        }

        return when {
            dueVocab >= 1 -> LearningRecommendation(
                title = "Revise $dueVocab Due Vocabulary Card${if (dueVocab == 1) "" else "s"}",
                subtitle = "Your spaced-review schedule has $dueVocab word${if (dueVocab == 1) "" else "s"} ready now.",
                whyRecommended = "Recommended because $dueVocab previously studied word${if (dueVocab == 1) " reached" else "s reached"} review time.",
                ctaLabel = "Start Smart Revision",
                difficultyLabel = difficultyBadge,
                targetType = "vocabulary",
                targetSkill = SkillFocus.VOCABULARY
            )
            proficiency == ProficiencyLevel.ZERO_START && nextPreA1Lesson != null -> LearningRecommendation(
                title = "Start Step 1: ${nextPreA1Lesson.title}",
                subtitle = "${nextPreA1Lesson.objective} (${nextPreA1Lesson.estimatedMinutes} min offline starter).",
                whyRecommended = "Recommended because you selected Start from Zero (Pre-A1).",
                ctaLabel = "Begin Starter Lesson",
                difficultyLabel = difficultyBadge,
                targetType = "lesson",
                targetId = nextPreA1Lesson.id,
                targetSkill = SkillFocus.fromId(nextPreA1Lesson.skillFocus)
            )
            !didSpeakToday -> LearningRecommendation(
                title = "2-Minute Speaking Check",
                subtitle = if (progress.speakingCoveragePercent in 1..74) {
                    "Recent ordered word coverage averaged ${progress.speakingCoveragePercent}%. Try 0.75x Listen & Speak."
                } else {
                    "Say or type one short prompt in the Speaking Arena to keep active today."
                },
                whyRecommended = if (progress.speakingCoveragePercent in 1..74) {
                    "Recommended because recent word coverage was ${progress.speakingCoveragePercent}%."
                } else {
                    "Recommended because you haven't logged a speaking session yet today."
                },
                ctaLabel = "Open Speaking Arena",
                difficultyLabel = difficultyBadge,
                targetType = "speak",
                targetSkill = SkillFocus.SPEAKING
            )
            progress.grammarQuizPercent in 1..69 -> LearningRecommendation(
                title = "Practise Core Grammar Patterns",
                subtitle = "Your recent quiz score is ${progress.grammarQuizPercent}%. Try a short 5-question check.",
                whyRecommended = "Recommended because your recent grammar quiz average is ${progress.grammarQuizPercent}%.",
                ctaLabel = "Practise Grammar",
                difficultyLabel = difficultyBadge,
                targetType = "grammar",
                targetSkill = SkillFocus.GRAMMAR
            )
            objective == LearningObjective.INTERVIEWS && progress.interviewIndicatorPercent < 70 -> LearningRecommendation(
                title = "Sharpen Your Next Interview Round",
                subtitle = "Practise a concise answer with one concrete example and review rubric indicators.",
                whyRecommended = "Recommended for your Career Interview goal.",
                ctaLabel = "Enter Career Round",
                difficultyLabel = difficultyBadge,
                targetType = "interview",
                targetSkill = SkillFocus.PRAGMATICS
            )
            difficultPending >= 3 -> LearningRecommendation(
                title = "Revisit $difficultPending Tricky Words",
                subtitle = "Practice cards you marked as tricky to strengthen recall.",
                whyRecommended = "Recommended because you flagged $difficultPending word${if (difficultPending == 1) "" else "s"} for extra practice.",
                ctaLabel = "Practise Tricky Words",
                difficultyLabel = difficultyBadge,
                targetType = "vocabulary",
                targetSkill = SkillFocus.VOCABULARY
            )
            lessons.count { it.isCompleted } >= 4 && bossResults.none { it.passed } -> LearningRecommendation(
                title = "Try a Track Boss Checkpoint",
                subtitle = "You completed ${lessons.count { it.isCompleted }} lessons—check your skills in a mixed checkpoint.",
                whyRecommended = "Recommended after finishing ${lessons.count { it.isCompleted }} lessons.",
                ctaLabel = "Challenge Boss",
                difficultyLabel = difficultyBadge,
                targetType = "boss",
                targetSkill = SkillFocus.SPEAKING
            )
            nextPreferredLesson != null -> LearningRecommendation(
                title = "Continue: ${nextPreferredLesson.title}",
                subtitle = "${nextPreferredLesson.objective} (${nextPreferredLesson.estimatedMinutes} min offline micro-lesson).",
                whyRecommended = "Next uncompleted ${nextPreferredLesson.cefrLevel} lesson in your chosen goal.",
                ctaLabel = "Open Lesson",
                difficultyLabel = difficultyBadge,
                targetType = "lesson",
                targetId = nextPreferredLesson.id,
                targetSkill = SkillFocus.fromId(nextPreferredLesson.skillFocus)
            )
            else -> LearningRecommendation(
                title = "Workplace Roleplay Practice",
                subtitle = "Practise a realistic conversation step by step at your own pace.",
                whyRecommended = "Recommended to apply phrases in interactive dialogue.",
                ctaLabel = "Open Roleplay",
                difficultyLabel = difficultyBadge,
                targetType = "roleplay",
                targetSkill = SkillFocus.PRAGMATICS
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
                raw.contains("phrase") || raw.contains("idiom") || raw.contains("interj") -> "Phrases"
                else -> "Other"
            }
        }
        val order = listOf("Nouns", "Verbs", "Adjectives", "Adverbs", "Phrases", "Other")
        return order.map { label -> label to (normalized[label]?.size ?: 0) }.filter { it.second > 0 }
    }

    /**
     * Reads reviewed CEFR metadata stored on each vocabulary entity (Pre-A1 through C2)
     * rather than inferring CEFR from character length or category heuristics.
     */
    fun cefrTierBreakdown(vocab: List<VocabularyEntity>): List<CefrWordBreakdown> {
        val tiers = CefrLevel.entries.map { it.code }
        val grouped = vocab.groupBy { CefrLevel.fromCode(it.cefrLevel).code }
        return tiers.map { tierCode ->
            val list = grouped[tierCode].orEmpty()
            CefrWordBreakdown(
                tier = tierCode,
                count = list.size,
                familiarCount = list.count { it.isLearned && it.repetitionCount < 2 },
                recalledCount = list.count { it.isLearned && it.repetitionCount >= 2 }
            )
        }
    }

    fun placementQuestions(): List<PlacementQuestion> = listOf(
        PlacementQuestion(
            id = "pl_1",
            prompt = "Choose the natural beginner greeting:",
            options = listOf("Hello, I am Asha.", "Me Asha name.", "Asha am hello.", "I is Asha."),
            correctIndex = 0,
            targetCefr = CefrLevel.A1
        ),
        PlacementQuestion(
            id = "pl_2",
            prompt = "Complete the polite request: '___ you please repeat that?'",
            options = listOf("Could", "Is", "Does", "Been"),
            correctIndex = 0,
            targetCefr = CefrLevel.A2
        ),
        PlacementQuestion(
            id = "pl_3",
            prompt = "Choose the clearest workplace update:",
            options = listOf(
                "Yesterday I updated the sheet, and today I am checking pending bills.",
                "Sheet yesterday done today bills.",
                "I updating yesterday sheet bills.",
                "Discuss about bills yesterday."
            ),
            correctIndex = 0,
            targetCefr = CefrLevel.B1
        ),
        PlacementQuestion(
            id = "pl_4",
            prompt = "Choose the most diplomatic disagreement in a meeting:",
            options = listOf(
                "I see your point; however, testing a small pilot first could lower risk.",
                "That plan makes no sense at all.",
                "You are wrong about this schedule.",
                "Never mind, do whatever."
            ),
            correctIndex = 0,
            targetCefr = CefrLevel.B2
        )
    )

    fun evaluatePlacementLevel(correctCount: Int): ProficiencyLevel = when {
        correctCount <= 0 -> ProficiencyLevel.ZERO_START
        correctCount <= 2 -> ProficiencyLevel.BEGINNER
        correctCount == 3 -> ProficiencyLevel.INTERMEDIATE
        else -> ProficiencyLevel.ADVANCED
    }
}
