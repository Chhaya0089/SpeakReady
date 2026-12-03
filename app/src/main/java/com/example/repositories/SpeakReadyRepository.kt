package com.example.repositories

import androidx.room.withTransaction
import com.example.data.GrammarAndChallengeSeedData
import com.example.data.InterviewSeedData
import com.example.data.LessonSeedData
import com.example.data.VocabularySeedPart1
import com.example.data.VocabularySeedPart2
import com.example.database.AchievementEntity
import com.example.database.AiConversationTurnEntity
import com.example.database.BossResultEntity
import com.example.database.ChallengeDayEntity
import com.example.database.GrammarLessonEntity
import com.example.database.GrammarQuizEntity
import com.example.database.InterviewQuestionEntity
import com.example.database.LessonEntity
import com.example.database.PracticeLogEntity
import com.example.database.QuizResultEntity
import com.example.database.SavedSentenceEntity
import com.example.database.SpeakReadyDatabase
import com.example.database.VocabularyEntity
import com.example.database.XpEventEntity
import com.example.domain.GamificationEngine
import com.example.domain.LearningIntelligence
import com.example.models.AiTurnFeedback
import com.example.models.PracticeActivityType
import com.example.models.RoleplayScenario
import com.example.utilities.DateUtils
import kotlinx.coroutines.flow.Flow

interface SpeakReadyRepository {
    suspend fun ensureSeeded()
    fun observeLessons(): Flow<List<LessonEntity>>
    fun observeVocabulary(): Flow<List<VocabularyEntity>>
    fun observeFavoriteVocabulary(): Flow<List<VocabularyEntity>>
    fun observeRevisionQueue(limit: Int = 30): Flow<List<VocabularyEntity>>
    fun observeSavedSentences(): Flow<List<SavedSentenceEntity>>
    fun observeInterviewQuestions(): Flow<List<InterviewQuestionEntity>>
    fun observeGrammarLessons(): Flow<List<GrammarLessonEntity>>
    fun observeGrammarQuizzes(): Flow<List<GrammarQuizEntity>>
    fun observeChallengeDays(): Flow<List<ChallengeDayEntity>>
    fun observePracticeLogs(): Flow<List<PracticeLogEntity>>
    fun observeQuizResults(): Flow<List<QuizResultEntity>>
    fun observeXpEvents(): Flow<List<XpEventEntity>>
    fun observeAchievements(): Flow<List<AchievementEntity>>
    fun observeBossResults(): Flow<List<BossResultEntity>>
    fun observeAiTurns(): Flow<List<AiConversationTurnEntity>>
    fun getRoleplayScenarios(): List<RoleplayScenario>

    suspend fun awardXpIfEligible(
        sourceKey: String,
        activityType: PracticeActivityType,
        xpAmount: Int
    ): Int

    suspend fun unlockAchievements(achievementIds: List<String>): Int
    suspend fun completeLesson(lessonId: String, title: String, minutes: Int): Int
    suspend fun toggleVocabularyFavorite(wordId: String, favorite: Boolean)
    suspend fun recordVocabularyReview(wordId: String, knewIt: Boolean): Int
    suspend fun saveSentence(englishText: String, sourceLabel: String, hindiNote: String = "", gujaratiNote: String = "")
    suspend fun deleteSavedSentence(id: Long)
    suspend fun recordSpeakingPractice(title: String, minutes: Int, matchPercent: Int, feedback: String): Int
    suspend fun recordInterviewPractice(questionId: String, title: String, scorePercent: Int, minutes: Int, feedback: String): Int
    suspend fun recordRoleplayCompletion(title: String, scorePercent: Int, minutes: Int): Int
    suspend fun completeGrammarLesson(id: String, title: String): Int
    suspend fun recordQuizResult(quizTitle: String, totalQuestions: Int, correctCount: Int): Int
    suspend fun completeChallengeDay(dayNumber: Int, title: String): Int
    suspend fun recordBossResult(bossId: String, title: String, scorePercent: Int, passed: Boolean, feedback: String): Int
    suspend fun saveAiTurn(persona: String, scenario: String, feedback: AiTurnFeedback): Int
    suspend fun clearAllUserProgress()
}

class OfflineSpeakReadyRepository(
    private val db: SpeakReadyDatabase
) : SpeakReadyRepository {

    override suspend fun ensureSeeded() {
        db.withTransaction {
            if (db.lessonDao().getLessonCount() == 0) {
                db.lessonDao().insertLessons(LessonSeedData.getAllLessons())
            }
            if (db.vocabularyDao().getVocabularyCount() == 0) {
                db.vocabularyDao().insertVocabulary(VocabularySeedPart1.getWords() + VocabularySeedPart2.getWords())
            }
            if (db.interviewDao().getQuestionCount() == 0) {
                db.interviewDao().insertQuestions(InterviewSeedData.getAllQuestions())
            }
            if (db.grammarDao().getGrammarCount() == 0) {
                db.grammarDao().insertGrammarLessons(GrammarAndChallengeSeedData.getGrammarLessons())
                db.grammarDao().insertGrammarQuizzes(GrammarAndChallengeSeedData.getGrammarQuizzes())
            }
            if (db.challengeDao().getChallengeCount() == 0) {
                db.challengeDao().insertChallengeDays(GrammarAndChallengeSeedData.getChallengeDays())
            }
            if (db.gamificationDao().getAchievementCount() == 0) {
                db.gamificationDao().insertAchievements(GamificationEngine.seedAchievements())
            }
        }
    }

    override fun observeLessons(): Flow<List<LessonEntity>> = db.lessonDao().observeAllLessons()
    override fun observeVocabulary(): Flow<List<VocabularyEntity>> = db.vocabularyDao().observeAllVocabulary()
    override fun observeFavoriteVocabulary(): Flow<List<VocabularyEntity>> = db.vocabularyDao().observeFavorites()
    override fun observeRevisionQueue(limit: Int): Flow<List<VocabularyEntity>> =
        db.vocabularyDao().observeRevisionQueue(limit, System.currentTimeMillis())

    override fun observeSavedSentences(): Flow<List<SavedSentenceEntity>> = db.savedSentenceDao().observeSavedSentences()
    override fun observeInterviewQuestions(): Flow<List<InterviewQuestionEntity>> = db.interviewDao().observeAllQuestions()
    override fun observeGrammarLessons(): Flow<List<GrammarLessonEntity>> = db.grammarDao().observeGrammarLessons()
    override fun observeGrammarQuizzes(): Flow<List<GrammarQuizEntity>> = db.grammarDao().observeAllQuizzes()
    override fun observeChallengeDays(): Flow<List<ChallengeDayEntity>> = db.challengeDao().observeChallengeDays()
    override fun observePracticeLogs(): Flow<List<PracticeLogEntity>> = db.activityDao().observePracticeLogs()
    override fun observeQuizResults(): Flow<List<QuizResultEntity>> = db.activityDao().observeQuizResults()
    override fun observeXpEvents(): Flow<List<XpEventEntity>> = db.gamificationDao().observeXpEvents()
    override fun observeAchievements(): Flow<List<AchievementEntity>> = db.gamificationDao().observeAchievements()
    override fun observeBossResults(): Flow<List<BossResultEntity>> = db.gamificationDao().observeBossResults()
    override fun observeAiTurns(): Flow<List<AiConversationTurnEntity>> = db.aiConversationDao().observeRecentTurns()
    override fun getRoleplayScenarios(): List<RoleplayScenario> = GrammarAndChallengeSeedData.getRoleplayScenarios()

    override suspend fun awardXpIfEligible(
        sourceKey: String,
        activityType: PracticeActivityType,
        xpAmount: Int
    ): Int {
        if (xpAmount <= 0) return 0
        val today = DateUtils.todayKey()
        val dailyCount = db.gamificationDao().countDailyXpEventsByType(today, activityType.name)
        if (dailyCount >= GamificationEngine.dailyCapFor(activityType)) {
            return 0
        }
        val insertedId = db.gamificationDao().insertXpEventIfNew(
            XpEventEntity(
                sourceKey = sourceKey,
                activityType = activityType.name,
                xpAmount = xpAmount,
                dateKey = today
            )
        )
        return if (insertedId != -1L) xpAmount else 0
    }

    override suspend fun unlockAchievements(achievementIds: List<String>): Int {
        if (achievementIds.isEmpty()) return 0
        return db.withTransaction {
            var totalBonus = 0
            val seedsById = GamificationEngine.seedAchievements().associateBy { it.id }
            val today = DateUtils.todayKey()
            achievementIds.forEach { id ->
                val updated = db.gamificationDao().unlockAchievementIfLocked(id)
                if (updated > 0) {
                    val reward = seedsById[id]?.xpReward ?: 25
                    val inserted = db.gamificationDao().insertXpEventIfNew(
                        XpEventEntity(
                            sourceKey = "achievement:$id",
                            activityType = PracticeActivityType.CHALLENGE.name,
                            xpAmount = reward,
                            dateKey = today
                        )
                    )
                    if (inserted != -1L) totalBonus += reward
                }
            }
            totalBonus
        }
    }

    override suspend fun completeLesson(lessonId: String, title: String, minutes: Int): Int {
        return db.withTransaction {
            db.lessonDao().markLessonCompleted(lessonId)
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.LESSON.name,
                    title = title,
                    dateKey = DateUtils.todayKey(),
                    durationMinutes = minutes.coerceAtLeast(1),
                    scorePercent = 100,
                    feedbackSummary = "Completed micro-lesson & check"
                )
            )
            awardXpIfEligible("lesson:$lessonId", PracticeActivityType.LESSON, GamificationEngine.XP_LESSON)
        }
    }

    override suspend fun toggleVocabularyFavorite(wordId: String, favorite: Boolean) {
        db.vocabularyDao().setFavorite(wordId, favorite)
    }

    override suspend fun recordVocabularyReview(wordId: String, knewIt: Boolean): Int {
        val now = System.currentTimeMillis()
        return db.withTransaction {
            val word = db.vocabularyDao().getWordById(wordId)
            val sm2 = if (word != null) {
                LearningIntelligence.computeNextSm2(word, knewIt, now)
            } else {
                com.example.domain.Sm2UpdateResult(
                    learned = knewIt,
                    difficultyScore = if (knewIt) 0 else 2,
                    nextReviewAt = now + 86_400_000L,
                    repetitionCount = if (knewIt) 1 else 0,
                    intervalDays = 1,
                    easeFactor = 2.5f
                )
            }

            db.vocabularyDao().updateSpacedRepetitionStatus(
                wordId = wordId,
                learned = sm2.learned,
                difficulty = sm2.difficultyScore,
                timestamp = now,
                nextReviewAt = sm2.nextReviewAt,
                repetitionCount = sm2.repetitionCount,
                intervalDays = sm2.intervalDays,
                easeFactor = sm2.easeFactor
            )
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.VOCAB_REVISION.name,
                    title = if (knewIt) "Vocabulary mastered (next in ${sm2.intervalDays}d)" else "Word queued for revision",
                    dateKey = DateUtils.todayKey(),
                    durationMinutes = 1,
                    scorePercent = if (knewIt) 100 else 50
                )
            )
            val today = DateUtils.todayKey()
            awardXpIfEligible(
                sourceKey = "vocab:$wordId:$today",
                activityType = PracticeActivityType.VOCAB_REVISION,
                xpAmount = GamificationEngine.XP_VOCAB_REVIEW
            )
        }
    }

    override suspend fun saveSentence(
        englishText: String,
        sourceLabel: String,
        hindiNote: String,
        gujaratiNote: String
    ) {
        if (englishText.isBlank()) return
        db.savedSentenceDao().insertSentence(
            SavedSentenceEntity(
                englishText = englishText.trim(),
                hindiNote = hindiNote,
                gujaratiNote = gujaratiNote,
                sourceLabel = sourceLabel
            )
        )
    }

    override suspend fun deleteSavedSentence(id: Long) {
        db.savedSentenceDao().deleteSentence(id)
    }

    override suspend fun recordSpeakingPractice(title: String, minutes: Int, matchPercent: Int, feedback: String): Int {
        val today = DateUtils.todayKey()
        return db.withTransaction {
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.SPEAKING.name,
                    title = title,
                    dateKey = today,
                    durationMinutes = minutes.coerceAtLeast(1),
                    scorePercent = matchPercent,
                    feedbackSummary = feedback
                )
            )
            awardXpIfEligible(
                sourceKey = "speak:${title.hashCode()}:$today",
                activityType = PracticeActivityType.SPEAKING,
                xpAmount = GamificationEngine.XP_SPEAKING
            )
        }
    }

    override suspend fun recordInterviewPractice(
        questionId: String,
        title: String,
        scorePercent: Int,
        minutes: Int,
        feedback: String
    ): Int {
        val today = DateUtils.todayKey()
        return db.withTransaction {
            db.interviewDao().recordPractice(questionId, scorePercent)
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.INTERVIEW.name,
                    title = title,
                    dateKey = today,
                    durationMinutes = minutes.coerceAtLeast(2),
                    scorePercent = scorePercent,
                    feedbackSummary = feedback
                )
            )
            awardXpIfEligible(
                sourceKey = "interview:$questionId:$today",
                activityType = PracticeActivityType.INTERVIEW,
                xpAmount = GamificationEngine.XP_INTERVIEW
            )
        }
    }

    override suspend fun recordRoleplayCompletion(title: String, scorePercent: Int, minutes: Int): Int {
        val today = DateUtils.todayKey()
        return db.withTransaction {
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.ROLEPLAY.name,
                    title = title,
                    dateKey = today,
                    durationMinutes = minutes.coerceAtLeast(2),
                    scorePercent = scorePercent,
                    feedbackSummary = "Completed workplace roleplay"
                )
            )
            awardXpIfEligible(
                sourceKey = "roleplay:${title.hashCode()}:$today",
                activityType = PracticeActivityType.ROLEPLAY,
                xpAmount = GamificationEngine.XP_SPEAKING
            )
        }
    }

    override suspend fun completeGrammarLesson(id: String, title: String): Int {
        return db.withTransaction {
            db.grammarDao().markGrammarCompleted(id)
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.GRAMMAR_QUIZ.name,
                    title = title,
                    dateKey = DateUtils.todayKey(),
                    durationMinutes = 3,
                    scorePercent = 100
                )
            )
            awardXpIfEligible(
                sourceKey = "grammar:$id",
                activityType = PracticeActivityType.GRAMMAR_QUIZ,
                xpAmount = GamificationEngine.XP_GRAMMAR
            )
        }
    }

    override suspend fun recordQuizResult(quizTitle: String, totalQuestions: Int, correctCount: Int): Int {
        val percent = if (totalQuestions > 0) (correctCount * 100) / totalQuestions else 0
        val today = DateUtils.todayKey()
        return db.withTransaction {
            db.activityDao().insertQuizResult(
                QuizResultEntity(
                    quizTitle = quizTitle,
                    totalQuestions = totalQuestions,
                    correctCount = correctCount,
                    scorePercent = percent,
                    dateKey = today
                )
            )
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.GRAMMAR_QUIZ.name,
                    title = quizTitle,
                    dateKey = today,
                    durationMinutes = 3,
                    scorePercent = percent,
                    feedbackSummary = "$correctCount/$totalQuestions correct"
                )
            )
            awardXpIfEligible(
                sourceKey = "quiz:${quizTitle.hashCode()}:$today",
                activityType = PracticeActivityType.GRAMMAR_QUIZ,
                xpAmount = GamificationEngine.XP_GRAMMAR
            )
        }
    }

    override suspend fun completeChallengeDay(dayNumber: Int, title: String): Int {
        val today = DateUtils.todayKey()
        return db.withTransaction {
            db.challengeDao().completeDay(dayNumber)
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.CHALLENGE.name,
                    title = "30-Day Challenge Day $dayNumber: $title",
                    dateKey = today,
                    durationMinutes = 5,
                    scorePercent = 100,
                    feedbackSummary = "Daily challenge badge earned"
                )
            )
            awardXpIfEligible(
                sourceKey = "challenge_day:$dayNumber",
                activityType = PracticeActivityType.CHALLENGE,
                xpAmount = GamificationEngine.XP_SPEAKING
            )
        }
    }

    override suspend fun recordBossResult(
        bossId: String,
        title: String,
        scorePercent: Int,
        passed: Boolean,
        feedback: String
    ): Int {
        val today = DateUtils.todayKey()
        return db.withTransaction {
            db.gamificationDao().insertBossResult(
                BossResultEntity(
                    bossId = bossId,
                    title = title,
                    scorePercent = scorePercent,
                    passed = passed,
                    feedback = feedback
                )
            )
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.BOSS_CHALLENGE.name,
                    title = title,
                    dateKey = today,
                    durationMinutes = 5,
                    scorePercent = scorePercent,
                    feedbackSummary = feedback
                )
            )
            if (passed) {
                awardXpIfEligible(
                    sourceKey = "boss:$bossId:$today",
                    activityType = PracticeActivityType.BOSS_CHALLENGE,
                    xpAmount = GamificationEngine.XP_BOSS
                )
            } else {
                awardXpIfEligible(
                    sourceKey = "boss_try:$bossId:$today",
                    activityType = PracticeActivityType.BOSS_CHALLENGE,
                    xpAmount = 15
                )
            }
        }
    }

    override suspend fun saveAiTurn(persona: String, scenario: String, feedback: AiTurnFeedback): Int {
        val today = DateUtils.todayKey()
        return db.withTransaction {
            db.aiConversationDao().insertTurn(
                AiConversationTurnEntity(
                    persona = persona,
                    scenario = scenario,
                    userText = feedback.userSaid,
                    correctedSentence = feedback.correctedSentence,
                    whyBetter = feedback.whyBetter,
                    hindiExplanation = feedback.hindiExplanation,
                    gujaratiExplanation = feedback.gujaratiExplanation,
                    alternatives = feedback.alternatives.joinToString(" | "),
                    followUpQuestion = feedback.followUpQuestion
                )
            )
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.AI_COMPANION.name,
                    title = "AI Coach: $scenario",
                    dateKey = today,
                    durationMinutes = 2,
                    scorePercent = 100,
                    feedbackSummary = feedback.whyBetter.take(80)
                )
            )
            awardXpIfEligible(
                sourceKey = "ai_turn:${feedback.userSaid.hashCode()}:$today",
                activityType = PracticeActivityType.AI_COMPANION,
                xpAmount = GamificationEngine.XP_AI_TURN
            )
        }
    }

    override suspend fun clearAllUserProgress() {
        db.withTransaction {
            db.lessonDao().resetAllProgress()
            db.vocabularyDao().resetAllProgress()
            db.savedSentenceDao().clearAll()
            db.interviewDao().resetAllProgress()
            db.grammarDao().resetAllProgress()
            db.challengeDao().resetAllProgress()
            db.activityDao().clearPracticeLogs()
            db.activityDao().clearQuizResults()
            db.gamificationDao().clearXpEvents()
            db.gamificationDao().resetAchievements()
            db.gamificationDao().clearBossResults()
            db.aiConversationDao().clearTurns()
        }
    }
}
