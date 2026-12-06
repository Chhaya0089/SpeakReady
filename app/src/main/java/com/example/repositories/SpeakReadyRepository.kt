package com.example.repositories

import androidx.room.withTransaction
import com.example.data.GrammarAndChallengeSeedData
import com.example.data.InterviewSeedData
import com.example.data.LessonSeedData
import com.example.data.VocabularySeedPart1
import com.example.data.VocabularySeedPart2
import com.example.database.AchievementEntity
import com.example.database.AiConversationTurnEntity
import com.example.database.AiHistoryDatabase
import com.example.database.BossResultEntity
import com.example.database.ChallengeDayEntity
import com.example.database.DownloadedModelEntity
import com.example.database.GrammarLessonEntity
import com.example.database.GrammarQuizEntity
import com.example.database.InterviewQuestionEntity
import com.example.database.LanguageProfileEntity
import com.example.database.LessonEntity
import com.example.database.PracticeLogEntity
import com.example.database.QuizResultEntity
import com.example.database.SavedSentenceEntity
import com.example.database.SkillAttemptEntity
import com.example.database.SpeakReadyDatabase
import com.example.database.VocabularyEntity
import com.example.database.XpEventEntity
import com.example.domain.GamificationEngine
import com.example.domain.LearningIntelligence
import com.example.domain.SpacedReviewUpdateResult
import com.example.models.AiTurnFeedback
import com.example.models.LanguageCatalog
import com.example.models.PracticeActivityType
import com.example.models.RoleplayScenario
import com.example.models.SpeechInputMode
import com.example.utilities.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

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
    fun observeLanguageProfiles(): Flow<List<LanguageProfileEntity>>
    fun observeDownloadedModels(): Flow<List<DownloadedModelEntity>>
    fun observeSkillAttempts(): Flow<List<SkillAttemptEntity>>
    fun getRoleplayScenarios(): List<RoleplayScenario>

    suspend fun awardXpIfEligible(
        sourceKey: String,
        activityType: PracticeActivityType,
        xpAmount: Int
    ): Int

    suspend fun unlockAchievements(achievementIds: List<String>): Int

    suspend fun completeLesson(
        lessonId: String,
        title: String,
        minutes: Int,
        replayAttemptKey: String? = null
    ): Int

    suspend fun toggleVocabularyFavorite(wordId: String, favorite: Boolean)
    suspend fun recordVocabularyReview(wordId: String, knewIt: Boolean): Int
    suspend fun saveSentence(englishText: String, sourceLabel: String, hindiNote: String = "", gujaratiNote: String = "")
    suspend fun deleteSavedSentence(id: Long)

    suspend fun recordSpeakingPractice(
        title: String,
        minutes: Int,
        matchPercent: Int,
        feedback: String,
        inputMode: SpeechInputMode = SpeechInputMode.SESSION,
        attemptKey: String? = null,
        targetLanguageId: String = "en-IN"
    ): Int

    suspend fun recordSkillAttempt(
        targetLanguageId: String,
        skillType: PracticeActivityType,
        itemId: String,
        title: String,
        scorePercent: Int,
        userResponse: String = "",
        feedbackSummary: String = "",
        attemptKey: String? = null
    ): Int

    suspend fun recordInterviewPractice(questionId: String, title: String, scorePercent: Int, minutes: Int, feedback: String): Int
    suspend fun recordRoleplayCompletion(title: String, scorePercent: Int, minutes: Int): Int

    suspend fun completeGrammarLesson(
        id: String,
        title: String,
        replayAttemptKey: String? = null
    ): Int

    suspend fun recordQuizResult(
        quizTitle: String,
        totalQuestions: Int,
        correctCount: Int,
        attemptKey: String? = null
    ): Int

    suspend fun completeChallengeDay(
        dayNumber: Int,
        title: String,
        replayAttemptKey: String? = null
    ): Int

    suspend fun recordBossResult(bossId: String, title: String, scorePercent: Int, passed: Boolean, feedback: String): Int
    suspend fun saveAiTurn(persona: String, scenario: String, feedback: AiTurnFeedback): Int
    suspend fun updateLanguageProfileVoice(targetLanguageId: String, voiceName: String, voiceLocale: String)
    suspend fun updateLanguageProfilePreferences(targetLanguageId: String, proficiency: String, goal: String)
    suspend fun upsertDownloadedModel(model: DownloadedModelEntity)
    suspend fun deleteDownloadedModel(modelKey: String)
    suspend fun clearAiHistory()
    suspend fun clearAllUserProgress()
}

class OfflineSpeakReadyRepository(
    private val db: SpeakReadyDatabase,
    private val aiHistoryDb: AiHistoryDatabase? = null,
    private val nowMillisProvider: () -> Long = { System.currentTimeMillis() }
) : SpeakReadyRepository {

    private val aiDao get() = (aiHistoryDb?.aiConversationDao() ?: db.aiConversationDao())

    /**
     * Unconditionally applies additive seed content (`OnConflictStrategy.IGNORE`) so existing
     * upgraded installations receive new lessons and multilingual language profiles without
     * ever overwriting user progress, favourites, spaced-review state, or best scores.
     */
    override suspend fun ensureSeeded() {
        val allLessons = LessonSeedData.getAllLessons()
        val allWords = VocabularySeedPart1.getWords() + VocabularySeedPart2.getWords()
        val now = nowMillisProvider()
        val defaultProfiles = LanguageCatalog.languages.map { lang ->
            LanguageProfileEntity(
                targetLanguageId = lang.id,
                targetProficiency = if (LanguageCatalog.isEnglish(lang.id)) "BEGINNER" else "ZERO_START",
                targetGoal = "EVERYDAY",
                preferredVoiceLocale = lang.bcp47Tag,
                updatedAt = now
            )
        }
        db.withTransaction {
            db.lessonDao().insertLessons(allLessons)
            db.vocabularyDao().insertVocabulary(allWords)
            db.interviewDao().insertQuestions(InterviewSeedData.getAllQuestions())
            db.grammarDao().insertGrammarLessons(GrammarAndChallengeSeedData.getGrammarLessons())
            db.grammarDao().insertGrammarQuizzes(GrammarAndChallengeSeedData.getGrammarQuizzes())
            db.challengeDao().insertChallengeDays(GrammarAndChallengeSeedData.getChallengeDays())
            db.gamificationDao().insertAchievements(GamificationEngine.seedAchievements())
            db.languageProfileDao().insertProfilesIfMissing(defaultProfiles)

            val existingLessons = db.lessonDao().observeAllLessons().first()
            val lessonMeta = LessonSeedData.curriculumMetadata()
            existingLessons.forEach { row ->
                val meta = lessonMeta[row.id]
                if (meta != null && (row.cefrLevel != meta.first || row.skillFocus != meta.second)) {
                    db.lessonDao().updateCurriculumMetadata(row.id, meta.first, meta.second)
                }
            }

            val existingWords = db.vocabularyDao().observeAllVocabulary().first()
            val vocabMeta = VocabularySeedPart1.curriculumMetadata()
            existingWords.forEach { row ->
                val meta = vocabMeta[row.id]
                if (meta != null && (row.cefrLevel != meta.first || row.skillFocus != meta.second)) {
                    db.vocabularyDao().updateCurriculumMetadata(row.id, meta.first, meta.second)
                }
            }
        }

        // Move any pre-v4 AI turns out of backed-up speakready_database into unbacked speakready_ai_history_db
        if (aiHistoryDb != null) {
            val legacyTurns = db.aiConversationDao().getAllTurnsOnce()
            if (legacyTurns.isNotEmpty()) {
                aiHistoryDb.aiConversationDao().insertTurns(legacyTurns)
                db.aiConversationDao().clearTurns()
            }
        }
    }

    override fun observeLessons(): Flow<List<LessonEntity>> = db.lessonDao().observeAllLessons()
    override fun observeVocabulary(): Flow<List<VocabularyEntity>> = db.vocabularyDao().observeAllVocabulary()
    override fun observeFavoriteVocabulary(): Flow<List<VocabularyEntity>> = db.vocabularyDao().observeFavorites()
    override fun observeRevisionQueue(limit: Int): Flow<List<VocabularyEntity>> =
        db.vocabularyDao().observeRevisionQueue(limit, nowMillisProvider())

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
    override fun observeAiTurns(): Flow<List<AiConversationTurnEntity>> = aiDao.observeRecentTurns()
    override fun observeLanguageProfiles(): Flow<List<LanguageProfileEntity>> = db.languageProfileDao().observeAllProfiles()
    override fun observeDownloadedModels(): Flow<List<DownloadedModelEntity>> = db.downloadedModelDao().observeModels()
    override fun observeSkillAttempts(): Flow<List<SkillAttemptEntity>> = db.skillAttemptDao().observeAllAttempts()
    override fun getRoleplayScenarios(): List<RoleplayScenario> = GrammarAndChallengeSeedData.getRoleplayScenarios()

    private suspend fun bumpLanguageProfileProgress(
        targetLanguageId: String,
        earnedXp: Int,
        todayKey: String,
        nowMillis: Long,
        incrementLessons: Boolean = false
    ) {
        val current = db.languageProfileDao().getProfile(targetLanguageId) ?: LanguageProfileEntity(
            targetLanguageId = targetLanguageId,
            preferredVoiceLocale = LanguageCatalog.byId(targetLanguageId).bcp47Tag
        )
        db.languageProfileDao().upsertProfile(
            current.copy(
                totalXp = current.totalXp + earnedXp.coerceAtLeast(0),
                lessonsCompleted = current.lessonsCompleted + if (incrementLessons) 1 else 0,
                practiceCount = current.practiceCount + 1,
                lastActiveDateKey = todayKey,
                updatedAt = nowMillis
            )
        )
    }

    override suspend fun awardXpIfEligible(
        sourceKey: String,
        activityType: PracticeActivityType,
        xpAmount: Int
    ): Int {
        if (xpAmount <= 0) return 0
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        val dailyCount = db.gamificationDao().countDailyXpEventsByType(today, activityType.name)
        if (dailyCount >= GamificationEngine.dailyCapFor(activityType)) {
            return 0
        }
        val insertedId = db.gamificationDao().insertXpEventIfNew(
            XpEventEntity(
                sourceKey = sourceKey,
                activityType = activityType.name,
                xpAmount = xpAmount,
                dateKey = today,
                createdAt = now
            )
        )
        return if (insertedId != -1L) xpAmount else 0
    }

    override suspend fun unlockAchievements(achievementIds: List<String>): Int {
        if (achievementIds.isEmpty()) return 0
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        return db.withTransaction {
            var totalBonus = 0
            val seedsById = GamificationEngine.seedAchievements().associateBy { it.id }
            achievementIds.forEach { id ->
                val updated = db.gamificationDao().unlockAchievementIfLocked(id, now)
                if (updated > 0) {
                    val reward = seedsById[id]?.xpReward ?: 25
                    val inserted = db.gamificationDao().insertXpEventIfNew(
                        XpEventEntity(
                            sourceKey = "achievement:$id",
                            activityType = PracticeActivityType.CHALLENGE.name,
                            xpAmount = reward,
                            dateKey = today,
                            createdAt = now
                        )
                    )
                    if (inserted != -1L) totalBonus += reward
                }
            }
            totalBonus
        }
    }

    override suspend fun completeLesson(
        lessonId: String,
        title: String,
        minutes: Int,
        replayAttemptKey: String?
    ): Int {
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        return db.withTransaction {
            val newlyCompleted = db.lessonDao().markLessonCompletedIfPending(lessonId, now)
            if (newlyCompleted > 0) {
                db.activityDao().insertPracticeLogIfNew(
                    PracticeLogEntity(
                        activityType = PracticeActivityType.LESSON.name,
                        title = title,
                        dateKey = today,
                        durationMinutes = minutes.coerceAtLeast(1),
                        scorePercent = 100,
                        feedbackSummary = "Completed micro-lesson & check",
                        createdAt = now,
                        inputMode = SpeechInputMode.SESSION.name,
                        attemptKey = "first:lesson:$lessonId"
                    )
                )
                val xp = awardXpIfEligible("lesson:$lessonId", PracticeActivityType.LESSON, GamificationEngine.XP_LESSON)
                bumpLanguageProfileProgress("en-IN", xp, today, now, incrementLessons = true)
                xp
            } else if (!replayAttemptKey.isNullOrBlank()) {
                db.activityDao().insertPracticeLogIfNew(
                    PracticeLogEntity(
                        activityType = PracticeActivityType.LESSON.name,
                        title = "Replay: $title",
                        dateKey = today,
                        durationMinutes = minutes.coerceAtLeast(1),
                        scorePercent = 100,
                        feedbackSummary = "Lesson replay review",
                        createdAt = now,
                        inputMode = SpeechInputMode.REPLAY.name,
                        attemptKey = "replay:lesson:$lessonId:$replayAttemptKey"
                    )
                )
                0
            } else {
                0
            }
        }
    }

    override suspend fun toggleVocabularyFavorite(wordId: String, favorite: Boolean) {
        db.vocabularyDao().setFavorite(wordId, favorite)
    }

    override suspend fun recordVocabularyReview(wordId: String, knewIt: Boolean): Int {
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        return db.withTransaction {
            val word = db.vocabularyDao().getWordById(wordId)
            val review = if (word != null) {
                LearningIntelligence.computeNextSpacedReview(word, knewIt, now)
            } else {
                SpacedReviewUpdateResult(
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
                learned = review.learned,
                difficulty = review.difficultyScore,
                timestamp = now,
                nextReviewAt = review.nextReviewAt,
                repetitionCount = review.repetitionCount,
                intervalDays = review.intervalDays,
                easeFactor = review.easeFactor
            )
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.VOCAB_REVISION.name,
                    title = if (knewIt) "Vocabulary reviewed (next in ${review.intervalDays}d)" else "Word scheduled for 12h retry",
                    dateKey = today,
                    durationMinutes = 1,
                    scorePercent = if (knewIt) 100 else 50,
                    createdAt = now,
                    inputMode = SpeechInputMode.SESSION.name
                )
            )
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
                sourceLabel = sourceLabel,
                createdAt = nowMillisProvider()
            )
        )
    }

    override suspend fun deleteSavedSentence(id: Long) {
        db.savedSentenceDao().deleteSentence(id)
    }

    override suspend fun recordSpeakingPractice(
        title: String,
        minutes: Int,
        matchPercent: Int,
        feedback: String,
        inputMode: SpeechInputMode,
        attemptKey: String?,
        targetLanguageId: String
    ): Int {
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        val clampedPercent = matchPercent.coerceIn(0, 100)
        return db.withTransaction {
            val inserted = if (!attemptKey.isNullOrBlank()) {
                db.activityDao().insertPracticeLogIfNew(
                    PracticeLogEntity(
                        activityType = PracticeActivityType.SPEAKING.name,
                        title = title,
                        dateKey = today,
                        durationMinutes = minutes.coerceAtLeast(1),
                        scorePercent = clampedPercent,
                        feedbackSummary = feedback,
                        createdAt = now,
                        inputMode = inputMode.name,
                        attemptKey = "speak:$attemptKey"
                    )
                )
            } else {
                db.activityDao().insertPracticeLog(
                    PracticeLogEntity(
                        activityType = PracticeActivityType.SPEAKING.name,
                        title = title,
                        dateKey = today,
                        durationMinutes = minutes.coerceAtLeast(1),
                        scorePercent = clampedPercent,
                        feedbackSummary = feedback,
                        createdAt = now,
                        inputMode = inputMode.name
                    )
                )
                1L
            }
            if (inserted == -1L) return@withTransaction 0
            val xp = awardXpIfEligible(
                sourceKey = "speak:${targetLanguageId}:${title.hashCode()}:$today",
                activityType = PracticeActivityType.SPEAKING,
                xpAmount = GamificationEngine.XP_SPEAKING
            )
            bumpLanguageProfileProgress(targetLanguageId, xp, today, now)
            xp
        }
    }

    override suspend fun recordSkillAttempt(
        targetLanguageId: String,
        skillType: PracticeActivityType,
        itemId: String,
        title: String,
        scorePercent: Int,
        userResponse: String,
        feedbackSummary: String,
        attemptKey: String?
    ): Int {
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        val clamped = scorePercent.coerceIn(0, 100)
        val xpBase = when (skillType) {
            PracticeActivityType.READING -> GamificationEngine.XP_READING
            PracticeActivityType.WRITING -> GamificationEngine.XP_WRITING
            PracticeActivityType.LISTENING -> GamificationEngine.XP_LISTENING
            PracticeActivityType.ARCADE_GAME -> GamificationEngine.XP_ARCADE_GAME
            else -> GamificationEngine.XP_SPEAKING
        }
        return db.withTransaction {
            val inserted = if (!attemptKey.isNullOrBlank()) {
                db.skillAttemptDao().insertAttemptIfNew(
                    SkillAttemptEntity(
                        targetLanguageId = targetLanguageId,
                        skillType = skillType.name,
                        itemId = itemId,
                        title = title,
                        scorePercent = clamped,
                        userResponse = userResponse.take(500),
                        feedbackSummary = feedbackSummary.take(240),
                        dateKey = today,
                        createdAt = now,
                        attemptKey = attemptKey
                    )
                )
            } else {
                db.skillAttemptDao().insertAttempt(
                    SkillAttemptEntity(
                        targetLanguageId = targetLanguageId,
                        skillType = skillType.name,
                        itemId = itemId,
                        title = title,
                        scorePercent = clamped,
                        userResponse = userResponse.take(500),
                        feedbackSummary = feedbackSummary.take(240),
                        dateKey = today,
                        createdAt = now
                    )
                )
            }
            if (inserted == -1L) return@withTransaction 0

            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = skillType.name,
                    title = "$targetLanguageId · $title",
                    dateKey = today,
                    durationMinutes = 3,
                    scorePercent = clamped,
                    feedbackSummary = feedbackSummary.take(120),
                    createdAt = now,
                    inputMode = SpeechInputMode.SESSION.name
                )
            )
            val xp = awardXpIfEligible(
                sourceKey = "skill:${skillType.name}:$targetLanguageId:$itemId:$today",
                activityType = skillType,
                xpAmount = xpBase
            )
            bumpLanguageProfileProgress(targetLanguageId, xp, today, now)
            xp
        }
    }

    override suspend fun recordInterviewPractice(
        questionId: String,
        title: String,
        scorePercent: Int,
        minutes: Int,
        feedback: String
    ): Int {
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        val clamped = scorePercent.coerceIn(0, 100)
        return db.withTransaction {
            db.interviewDao().recordPractice(questionId, clamped, now)
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.INTERVIEW.name,
                    title = title,
                    dateKey = today,
                    durationMinutes = minutes.coerceAtLeast(2),
                    scorePercent = clamped,
                    feedbackSummary = feedback,
                    createdAt = now,
                    inputMode = SpeechInputMode.SESSION.name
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
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        return db.withTransaction {
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.ROLEPLAY.name,
                    title = title,
                    dateKey = today,
                    durationMinutes = minutes.coerceAtLeast(2),
                    scorePercent = scorePercent.coerceIn(0, 100),
                    feedbackSummary = "Completed workplace roleplay",
                    createdAt = now,
                    inputMode = SpeechInputMode.SESSION.name
                )
            )
            awardXpIfEligible(
                sourceKey = "roleplay:${title.hashCode()}:$today",
                activityType = PracticeActivityType.ROLEPLAY,
                xpAmount = GamificationEngine.XP_SPEAKING
            )
        }
    }

    override suspend fun completeGrammarLesson(
        id: String,
        title: String,
        replayAttemptKey: String?
    ): Int {
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        return db.withTransaction {
            val newlyCompleted = db.grammarDao().markGrammarCompletedIfPending(id)
            if (newlyCompleted > 0) {
                db.activityDao().insertPracticeLogIfNew(
                    PracticeLogEntity(
                        activityType = PracticeActivityType.GRAMMAR_QUIZ.name,
                        title = title,
                        dateKey = today,
                        durationMinutes = 3,
                        scorePercent = 100,
                        createdAt = now,
                        inputMode = SpeechInputMode.SESSION.name,
                        attemptKey = "first:grammar:$id"
                    )
                )
                awardXpIfEligible(
                    sourceKey = "grammar:$id",
                    activityType = PracticeActivityType.GRAMMAR_QUIZ,
                    xpAmount = GamificationEngine.XP_GRAMMAR
                )
            } else if (!replayAttemptKey.isNullOrBlank()) {
                db.activityDao().insertPracticeLogIfNew(
                    PracticeLogEntity(
                        activityType = PracticeActivityType.GRAMMAR_QUIZ.name,
                        title = "Replay: $title",
                        dateKey = today,
                        durationMinutes = 3,
                        scorePercent = 100,
                        feedbackSummary = "Grammar topic review",
                        createdAt = now,
                        inputMode = SpeechInputMode.REPLAY.name,
                        attemptKey = "replay:grammar:$id:$replayAttemptKey"
                    )
                )
                0
            } else {
                0
            }
        }
    }

    override suspend fun recordQuizResult(
        quizTitle: String,
        totalQuestions: Int,
        correctCount: Int,
        attemptKey: String?
    ): Int {
        require(totalQuestions > 0) { "totalQuestions must be positive (was $totalQuestions)" }
        require(correctCount in 0..totalQuestions) {
            "correctCount ($correctCount) must be between 0 and totalQuestions ($totalQuestions)"
        }
        val percent = ((correctCount.toLong() * 100L) / totalQuestions.toLong()).toInt().coerceIn(0, 100)
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        val normalizedAttemptKey = attemptKey?.takeIf { it.isNotBlank() }?.let { "quiz:$it" }

        return db.withTransaction {
            val resultId = if (normalizedAttemptKey != null) {
                db.activityDao().insertQuizResultIfNew(
                    QuizResultEntity(
                        quizTitle = quizTitle,
                        totalQuestions = totalQuestions,
                        correctCount = correctCount,
                        scorePercent = percent,
                        dateKey = today,
                        createdAt = now,
                        attemptKey = normalizedAttemptKey
                    )
                )
            } else {
                db.activityDao().insertQuizResult(
                    QuizResultEntity(
                        quizTitle = quizTitle,
                        totalQuestions = totalQuestions,
                        correctCount = correctCount,
                        scorePercent = percent,
                        dateKey = today,
                        createdAt = now
                    )
                )
                1L
            }
            if (resultId == -1L) return@withTransaction 0

            db.activityDao().insertPracticeLogIfNew(
                PracticeLogEntity(
                    activityType = PracticeActivityType.GRAMMAR_QUIZ.name,
                    title = quizTitle,
                    dateKey = today,
                    durationMinutes = 3,
                    scorePercent = percent,
                    feedbackSummary = "$correctCount/$totalQuestions correct",
                    createdAt = now,
                    inputMode = SpeechInputMode.SESSION.name,
                    attemptKey = normalizedAttemptKey
                )
            )
            awardXpIfEligible(
                sourceKey = "quiz:${quizTitle.hashCode()}:$today",
                activityType = PracticeActivityType.GRAMMAR_QUIZ,
                xpAmount = GamificationEngine.XP_GRAMMAR
            )
        }
    }

    override suspend fun completeChallengeDay(
        dayNumber: Int,
        title: String,
        replayAttemptKey: String?
    ): Int {
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        return db.withTransaction {
            val newlyCompleted = db.challengeDao().completeDayIfPending(dayNumber, now)
            if (newlyCompleted > 0) {
                db.activityDao().insertPracticeLogIfNew(
                    PracticeLogEntity(
                        activityType = PracticeActivityType.CHALLENGE.name,
                        title = "30-Day Challenge Day $dayNumber: $title",
                        dateKey = today,
                        durationMinutes = 5,
                        scorePercent = 100,
                        feedbackSummary = "Daily challenge badge earned",
                        createdAt = now,
                        inputMode = SpeechInputMode.SESSION.name,
                        attemptKey = "first:challenge:$dayNumber"
                    )
                )
                awardXpIfEligible(
                    sourceKey = "challenge_day:$dayNumber",
                    activityType = PracticeActivityType.CHALLENGE,
                    xpAmount = GamificationEngine.XP_SPEAKING
                )
            } else if (!replayAttemptKey.isNullOrBlank()) {
                db.activityDao().insertPracticeLogIfNew(
                    PracticeLogEntity(
                        activityType = PracticeActivityType.CHALLENGE.name,
                        title = "Replay Day $dayNumber: $title",
                        dateKey = today,
                        durationMinutes = 5,
                        scorePercent = 100,
                        feedbackSummary = "Daily challenge practice replay",
                        createdAt = now,
                        inputMode = SpeechInputMode.REPLAY.name,
                        attemptKey = "replay:challenge:$dayNumber:$replayAttemptKey"
                    )
                )
                0
            } else {
                0
            }
        }
    }

    override suspend fun recordBossResult(
        bossId: String,
        title: String,
        scorePercent: Int,
        passed: Boolean,
        feedback: String
    ): Int {
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        val clamped = scorePercent.coerceIn(0, 100)
        return db.withTransaction {
            db.gamificationDao().insertBossResult(
                BossResultEntity(
                    bossId = bossId,
                    title = title,
                    scorePercent = clamped,
                    passed = passed,
                    feedback = feedback,
                    createdAt = now
                )
            )
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.BOSS_CHALLENGE.name,
                    title = title,
                    dateKey = today,
                    durationMinutes = 5,
                    scorePercent = clamped,
                    feedbackSummary = feedback,
                    createdAt = now,
                    inputMode = SpeechInputMode.SESSION.name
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
        val now = nowMillisProvider()
        val today = DateUtils.todayKey(now)
        aiDao.insertTurn(
            AiConversationTurnEntity(
                persona = persona,
                scenario = scenario,
                userText = feedback.userSaid,
                correctedSentence = feedback.correctedSentence,
                whyBetter = feedback.whyBetter,
                hindiExplanation = feedback.hindiExplanation,
                gujaratiExplanation = feedback.gujaratiExplanation,
                alternatives = feedback.alternatives.joinToString(" | "),
                followUpQuestion = feedback.followUpQuestion,
                createdAt = now
            )
        )
        return db.withTransaction {
            db.activityDao().insertPracticeLog(
                PracticeLogEntity(
                    activityType = PracticeActivityType.AI_COMPANION.name,
                    title = "AI Teacher (${feedback.targetLanguageId}): $scenario",
                    dateKey = today,
                    durationMinutes = 2,
                    scorePercent = null,
                    feedbackSummary = feedback.whyBetter.take(80),
                    createdAt = now,
                    inputMode = SpeechInputMode.TYPED.name
                )
            )
            val xp = awardXpIfEligible(
                sourceKey = "ai_turn:${feedback.targetLanguageId}:${feedback.userSaid.hashCode()}:$today",
                activityType = PracticeActivityType.AI_COMPANION,
                xpAmount = GamificationEngine.XP_AI_TURN
            )
            bumpLanguageProfileProgress(feedback.targetLanguageId, xp, today, now)
            xp
        }
    }

    override suspend fun updateLanguageProfileVoice(targetLanguageId: String, voiceName: String, voiceLocale: String) {
        val now = nowMillisProvider()
        val existing = db.languageProfileDao().getProfile(targetLanguageId) ?: LanguageProfileEntity(
            targetLanguageId = targetLanguageId
        )
        db.languageProfileDao().upsertProfile(
            existing.copy(
                preferredVoiceName = voiceName,
                preferredVoiceLocale = voiceLocale,
                updatedAt = now
            )
        )
    }

    override suspend fun updateLanguageProfilePreferences(targetLanguageId: String, proficiency: String, goal: String) {
        val now = nowMillisProvider()
        val existing = db.languageProfileDao().getProfile(targetLanguageId) ?: LanguageProfileEntity(
            targetLanguageId = targetLanguageId,
            preferredVoiceLocale = LanguageCatalog.byId(targetLanguageId).bcp47Tag
        )
        db.languageProfileDao().upsertProfile(
            existing.copy(
                targetProficiency = proficiency,
                targetGoal = goal,
                updatedAt = now
            )
        )
    }

    override suspend fun upsertDownloadedModel(model: DownloadedModelEntity) {
        db.downloadedModelDao().upsertModel(model)
    }

    override suspend fun deleteDownloadedModel(modelKey: String) {
        db.downloadedModelDao().deleteModel(modelKey)
    }

    override suspend fun clearAiHistory() {
        aiHistoryDb?.aiConversationDao()?.clearTurns()
        db.aiConversationDao().clearTurns()
    }

    override suspend fun clearAllUserProgress() {
        clearAiHistory()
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
            db.skillAttemptDao().clearAll()
            db.languageProfileDao().clearAll()
            val now = nowMillisProvider()
            db.languageProfileDao().insertProfilesIfMissing(
                LanguageCatalog.languages.map { lang ->
                    LanguageProfileEntity(
                        targetLanguageId = lang.id,
                        targetProficiency = if (LanguageCatalog.isEnglish(lang.id)) "BEGINNER" else "ZERO_START",
                        targetGoal = "EVERYDAY",
                        preferredVoiceLocale = lang.bcp47Tag,
                        updatedAt = now
                    )
                }
            )
        }
    }
}
