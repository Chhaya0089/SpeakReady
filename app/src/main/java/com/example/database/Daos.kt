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

    @Query("UPDATE lessons SET isCompleted = 1, completedAt = :timestamp WHERE id = :lessonId")
    suspend fun markLessonCompleted(lessonId: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE lessons SET isCompleted = 0, completedAt = NULL")
    suspend fun resetAllProgress()
}

@Dao
interface VocabularyDao {
    @Query("SELECT * FROM vocabulary ORDER BY word ASC")
    fun observeAllVocabulary(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE isFavorite = 1 ORDER BY word ASC")
    fun observeFavorites(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary ORDER BY difficultyScore DESC, isLearned ASC LIMIT :limit")
    fun observeRevisionQueue(limit: Int = 20): Flow<List<VocabularyEntity>>

    @Query("SELECT COUNT(*) FROM vocabulary")
    suspend fun getVocabularyCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVocabulary(words: List<VocabularyEntity>)

    @Query("UPDATE vocabulary SET isFavorite = :favorite WHERE id = :wordId")
    suspend fun setFavorite(wordId: String, favorite: Boolean)

    @Query("UPDATE vocabulary SET isLearned = :learned, difficultyScore = :difficulty, lastReviewedAt = :timestamp WHERE id = :wordId")
    suspend fun updateReviewStatus(
        wordId: String,
        learned: Boolean,
        difficulty: Int,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("UPDATE vocabulary SET isFavorite = 0, isLearned = 0, difficultyScore = 0, lastReviewedAt = NULL")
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

    @Insert
    suspend fun insertQuizResult(result: QuizResultEntity)

    @Query("DELETE FROM practice_logs")
    suspend fun clearPracticeLogs()

    @Query("DELETE FROM quiz_results")
    suspend fun clearQuizResults()
}
