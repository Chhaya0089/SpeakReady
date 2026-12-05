package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons ORDER BY trackId, orderInTrack")
    fun observeAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE trackId = :trackId ORDER BY orderInTrack")
    fun observeLessonsByTrack(trackId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId")
    suspend fun getLessonById(lessonId: String): LessonEntity?

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun getLessonCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Query("UPDATE lessons SET cefrLevel = :cefrLevel, skillFocus = :skillFocus WHERE id = :lessonId")
    suspend fun updateCurriculumMetadata(lessonId: String, cefrLevel: String, skillFocus: String)

    @Query("UPDATE lessons SET isCompleted = 1, completedAt = :timestamp WHERE id = :lessonId")
    suspend fun markLessonCompleted(lessonId: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE lessons SET isCompleted = 1, completedAt = :timestamp WHERE id = :lessonId AND isCompleted = 0")
    suspend fun markLessonCompletedIfPending(lessonId: String, timestamp: Long = System.currentTimeMillis()): Int

    @Query("UPDATE lessons SET isCompleted = 0, completedAt = NULL")
    suspend fun resetAllProgress()
}

@Dao
interface VocabularyDao {
    @Query("SELECT * FROM vocabulary ORDER BY word ASC")
    fun observeAllVocabulary(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE isFavorite = 1 ORDER BY word ASC")
    fun observeFavorites(): Flow<List<VocabularyEntity>>

    @Query(
        """
        SELECT * FROM vocabulary
        ORDER BY
          CASE
            WHEN lastReviewedAt IS NOT NULL AND nextReviewAt <= :nowMillis THEN 0
            WHEN lastReviewedAt IS NULL THEN 1
            ELSE 2
          END ASC,
          difficultyScore DESC,
          isLearned ASC,
          nextReviewAt ASC,
          word ASC
        LIMIT :limit
        """
    )
    fun observeRevisionQueue(limit: Int = 30, nowMillis: Long = System.currentTimeMillis()): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE id = :wordId")
    suspend fun getWordById(wordId: String): VocabularyEntity?

    @Query("SELECT COUNT(*) FROM vocabulary")
    suspend fun getVocabularyCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVocabulary(words: List<VocabularyEntity>)

    @Query("UPDATE vocabulary SET cefrLevel = :cefrLevel, skillFocus = :skillFocus WHERE id = :wordId")
    suspend fun updateCurriculumMetadata(wordId: String, cefrLevel: String, skillFocus: String)

    @Query("UPDATE vocabulary SET isFavorite = :favorite WHERE id = :wordId")
    suspend fun setFavorite(wordId: String, favorite: Boolean)

    @Query("UPDATE vocabulary SET isLearned = :learned, difficultyScore = :difficulty, lastReviewedAt = :timestamp, nextReviewAt = :nextReviewAt, repetitionCount = :repetitionCount, intervalDays = :intervalDays, easeFactor = :easeFactor WHERE id = :wordId")
    suspend fun updateSpacedRepetitionStatus(
        wordId: String,
        learned: Boolean,
        difficulty: Int,
        timestamp: Long,
        nextReviewAt: Long,
        repetitionCount: Int,
        intervalDays: Int,
        easeFactor: Float
    )

    @Query("UPDATE vocabulary SET isFavorite = 0, isLearned = 0, difficultyScore = 0, lastReviewedAt = NULL, nextReviewAt = 0, repetitionCount = 0, intervalDays = 1, easeFactor = 2.5")
    suspend fun resetAllProgress()
}

@Dao
interface SavedSentenceDao {
    @Query("SELECT * FROM saved_sentences ORDER BY createdAt DESC")
    fun observeSavedSentences(): Flow<List<SavedSentenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentence(sentence: SavedSentenceEntity)

    @Query("DELETE FROM saved_sentences WHERE id = :id")
    suspend fun deleteSentence(id: Long)

    @Query("DELETE FROM saved_sentences")
    suspend fun clearAll()
}

@Dao
interface InterviewDao {
    @Query("SELECT * FROM interview_questions ORDER BY categoryId, id")
    fun observeAllQuestions(): Flow<List<InterviewQuestionEntity>>

    @Query("SELECT COUNT(*) FROM interview_questions")
    suspend fun getQuestionCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuestions(questions: List<InterviewQuestionEntity>)

    @Query("UPDATE interview_questions SET practiceCount = practiceCount + 1, bestScore = MAX(bestScore, :score), lastPracticedAt = :timestamp WHERE id = :id")
    suspend fun recordPractice(id: String, score: Int, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE interview_questions SET practiceCount = 0, bestScore = 0, lastPracticedAt = NULL")
    suspend fun resetAllProgress()
}

@Dao
interface GrammarDao {
    @Query("SELECT * FROM grammar_lessons ORDER BY id")
    fun observeGrammarLessons(): Flow<List<GrammarLessonEntity>>

    @Query("SELECT * FROM grammar_quizzes ORDER BY id")
    fun observeAllQuizzes(): Flow<List<GrammarQuizEntity>>

    @Query("SELECT COUNT(*) FROM grammar_lessons")
    suspend fun getGrammarCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGrammarLessons(lessons: List<GrammarLessonEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGrammarQuizzes(quizzes: List<GrammarQuizEntity>)

    @Query("UPDATE grammar_lessons SET isCompleted = 1 WHERE id = :id")
    suspend fun markGrammarCompleted(id: String)

    @Query("UPDATE grammar_lessons SET isCompleted = 1 WHERE id = :id AND isCompleted = 0")
    suspend fun markGrammarCompletedIfPending(id: String): Int

    @Query("UPDATE grammar_lessons SET isCompleted = 0")
    suspend fun resetAllProgress()
}

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenge_days ORDER BY dayNumber ASC")
    fun observeChallengeDays(): Flow<List<ChallengeDayEntity>>

    @Query("SELECT COUNT(*) FROM challenge_days")
    suspend fun getChallengeCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChallengeDays(days: List<ChallengeDayEntity>)

    @Query("UPDATE challenge_days SET isCompleted = 1, completedAt = :timestamp WHERE dayNumber = :dayNumber")
    suspend fun completeDay(dayNumber: Int, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE challenge_days SET isCompleted = 1, completedAt = :timestamp WHERE dayNumber = :dayNumber AND isCompleted = 0")
    suspend fun completeDayIfPending(dayNumber: Int, timestamp: Long = System.currentTimeMillis()): Int

    @Query("UPDATE challenge_days SET isCompleted = 0, completedAt = NULL")
    suspend fun resetAllProgress()
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM practice_logs ORDER BY createdAt DESC")
    fun observePracticeLogs(): Flow<List<PracticeLogEntity>>

    @Query("SELECT * FROM quiz_results ORDER BY createdAt DESC")
    fun observeQuizResults(): Flow<List<QuizResultEntity>>

    @Insert
    suspend fun insertPracticeLog(log: PracticeLogEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPracticeLogIfNew(log: PracticeLogEntity): Long

    @Insert
    suspend fun insertQuizResult(result: QuizResultEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuizResultIfNew(result: QuizResultEntity): Long

    @Query("DELETE FROM practice_logs")
    suspend fun clearPracticeLogs()

    @Query("DELETE FROM quiz_results")
    suspend fun clearQuizResults()
}

@Dao
interface GamificationDao {
    @Query("SELECT * FROM xp_events ORDER BY createdAt DESC")
    fun observeXpEvents(): Flow<List<XpEventEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertXpEventIfNew(event: XpEventEntity): Long

    @Query("SELECT COUNT(*) FROM xp_events WHERE dateKey = :dateKey AND activityType = :activityType")
    suspend fun countDailyXpEventsByType(dateKey: String, activityType: String): Int

    @Query("DELETE FROM xp_events")
    suspend fun clearXpEvents()

    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, xpReward ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun getAchievementCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Query("UPDATE achievements SET isUnlocked = 1, unlockedAt = :timestamp WHERE id = :id AND isUnlocked = 0")
    suspend fun unlockAchievementIfLocked(id: String, timestamp: Long = System.currentTimeMillis()): Int

    @Query("UPDATE achievements SET isUnlocked = 0, unlockedAt = NULL")
    suspend fun resetAchievements()

    @Query("SELECT * FROM boss_results ORDER BY createdAt DESC")
    fun observeBossResults(): Flow<List<BossResultEntity>>

    @Insert
    suspend fun insertBossResult(result: BossResultEntity)

    @Query("DELETE FROM boss_results")
    suspend fun clearBossResults()
}

@Dao
interface AiConversationDao {
    @Query("SELECT * FROM ai_conversation_turns ORDER BY createdAt DESC LIMIT 50")
    fun observeRecentTurns(): Flow<List<AiConversationTurnEntity>>

    @Query("SELECT * FROM ai_conversation_turns ORDER BY createdAt ASC")
    suspend fun getAllTurnsOnce(): List<AiConversationTurnEntity>

    @Insert
    suspend fun insertTurn(turn: AiConversationTurnEntity)

    @Insert
    suspend fun insertTurns(turns: List<AiConversationTurnEntity>)

    @Query("DELETE FROM ai_conversation_turns")
    suspend fun clearTurns()
}

@Dao
interface LanguageProfileDao {
    @Query("SELECT * FROM language_profiles ORDER BY updatedAt DESC")
    fun observeAllProfiles(): Flow<List<LanguageProfileEntity>>

    @Query("SELECT * FROM language_profiles WHERE targetLanguageId = :targetLanguageId")
    suspend fun getProfile(targetLanguageId: String): LanguageProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LanguageProfileEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfilesIfMissing(profiles: List<LanguageProfileEntity>)

    @Query("DELETE FROM language_profiles")
    suspend fun clearAll()
}

@Dao
interface DownloadedModelDao {
    @Query("SELECT * FROM downloaded_models ORDER BY displayName ASC")
    fun observeModels(): Flow<List<DownloadedModelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModel(model: DownloadedModelEntity)

    @Query("DELETE FROM downloaded_models WHERE modelKey = :modelKey")
    suspend fun deleteModel(modelKey: String)
}

@Dao
interface SkillAttemptDao {
    @Query("SELECT * FROM skill_attempts ORDER BY createdAt DESC")
    fun observeAllAttempts(): Flow<List<SkillAttemptEntity>>

    @Query("SELECT * FROM skill_attempts WHERE targetLanguageId = :targetLanguageId ORDER BY createdAt DESC")
    fun observeAttemptsForLanguage(targetLanguageId: String): Flow<List<SkillAttemptEntity>>

    @Insert
    suspend fun insertAttempt(attempt: SkillAttemptEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttemptIfNew(attempt: SkillAttemptEntity): Long

    @Query("DELETE FROM skill_attempts")
    suspend fun clearAll()
}

