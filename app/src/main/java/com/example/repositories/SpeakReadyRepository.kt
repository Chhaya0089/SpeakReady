package com.example.repositories

import com.example.data.GrammarAndChallengeSeedData
import com.example.data.InterviewSeedData
import com.example.data.LessonSeedData
import com.example.data.VocabularySeedPart1
import com.example.data.VocabularySeedPart2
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
import com.example.models.PracticeActivityType
import com.example.models.RoleplayScenario
import com.example.utilities.DateUtils
import kotlinx.coroutines.flow.Flow

interface SpeakReadyRepository {
    suspend fun ensureSeeded()
    fun observeLessons(): Flow<List<LessonEntity>>
    fun observeVocabulary(): Flow<List<VocabularyEntity>>
    fun observeFavoriteVocabulary(): Flow<List<VocabularyEntity>>
    fun observeRevisionQueue(limit: Int = 20): Flow<List<VocabularyEntity>>
    fun observeSavedSentences(): Flow<List<SavedSentenceEntity>>
    fun observeInterviewQuestions(): Flow<List<InterviewQuestionEntity>>
    fun observeGrammarLessons(): Flow<List<GrammarLessonEntity>>
    fun observeGrammarQuizzes(): Flow<List<GrammarQuizEntity>>
    fun observeChallengeDays(): Flow<List<ChallengeDayEntity>>
    fun observePracticeLogs(): Flow<List<PracticeLogEntity>>
    fun observeQuizResults(): Flow<List<QuizResultEntity>>
    fun getRoleplayScenarios(): List<RoleplayScenario>

    suspend fun completeLesson(lessonId: String, title: String, minutes: Int)
    suspend fun toggleVocabularyFavorite(wordId: String, favorite: Boolean)
    suspend fun recordVocabularyReview(wordId: String, knewIt: Boolean)
    suspend fun saveSentence(englishText: String, sourceLabel: String, hindiNote: String = "", gujaratiNote: String = "")
    suspend fun deleteSavedSentence(id: Long)
    suspend fun recordSpeakingPractice(title: String, minutes: Int, matchPercent: Int, feedback: String)
    suspend fun recordInterviewPractice(questionId: String, title: String, scorePercent: Int, minutes: Int, feedback: String)
    suspend fun recordRoleplayCompletion(title: String, scorePercent: Int, minutes: Int)
    suspend fun completeGrammarLesson(id: String, title: String)
    suspend fun recordQuizResult(quizTitle: String, totalQuestions: Int, correctCount: Int)
    suspend fun completeChallengeDay(dayNumber: Int, title: String)
    suspend fun clearAllUserProgress()
}

class OfflineSpeakReadyRepository(
    private val db: SpeakReadyDatabase
) : SpeakReadyRepository {

    override suspend fun ensureSeeded() {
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
    }

    override fun observeLessons(): Flow<List<LessonEntity>> = db.lessonDao().observeAllLessons()
    override fun observeVocabulary(): Flow<List<VocabularyEntity>> = db.vocabularyDao().observeAllVocabulary()
    override fun observeFavoriteVocabulary(): Flow<List<VocabularyEntity>> = db.vocabularyDao().observeFavorites()
    override fun observeRevisionQueue(limit: Int): Flow<List<VocabularyEntity>> = db.vocabularyDao().observeRevisionQueue(limit)
    override fun observeSavedSentences(): Flow<List<SavedSentenceEntity>> = db.savedSentenceDao().observeSavedSentences()
    override fun observeInterviewQuestions(): Flow<List<InterviewQuestionEntity>> = db.interviewDao().observeAllQuestions()
    override fun observeGrammarLessons(): Flow<List<GrammarLessonEntity>> = db.grammarDao().observeGrammarLessons()
    override fun observeGrammarQuizzes(): Flow<List<GrammarQuizEntity>> = db.grammarDao().observeAllQuizzes()
    override fun observeChallengeDays(): Flow<List<ChallengeDayEntity>> = db.challengeDao().observeChallengeDays()
    override fun observePracticeLogs(): Flow<List<PracticeLogEntity>> = db.activityDao().observePracticeLogs()
    override fun observeQuizResults(): Flow<List<QuizResultEntity>> = db.activityDao().observeQuizResults()
    override fun getRoleplayScenarios(): List<RoleplayScenario> = GrammarAndChallengeSeedData.getRoleplayScenarios()

    override suspend fun completeLesson(lessonId: String, title: String, minutes: Int) {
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
    }

    override suspend fun toggleVocabularyFavorite(wordId: String, favorite: Boolean) {
        db.vocabularyDao().setFavorite(wordId, favorite)
    }

    override suspend fun recordVocabularyReview(wordId: String, knewIt: Boolean) {
        val nextDifficulty = if (knewIt) 0 else 3
        db.vocabularyDao().updateReviewStatus(wordId, learned = knewIt, difficulty = nextDifficulty)
        db.activityDao().insertPracticeLog(
            PracticeLogEntity(
                activityType = PracticeActivityType.VOCAB_REVISION.name,
                title = if (knewIt) "Vocabulary mastered" else "Word queued for revision",
                dateKey = DateUtils.todayKey(),
                durationMinutes = 1,
                scorePercent = if (knewIt) 100 else 50
            )
        )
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

    override suspend fun recordSpeakingPractice(title: String, minutes: Int, matchPercent: Int, feedback: String) {
        db.activityDao().insertPracticeLog(
            PracticeLogEntity(
                activityType = PracticeActivityType.SPEAKING.name,
                title = title,
                dateKey = DateUtils.todayKey(),
                durationMinutes = minutes.coerceAtLeast(1),
                scorePercent = matchPercent,
                feedbackSummary = feedback
            )
        )
    }

    override suspend fun recordInterviewPractice(
        questionId: String,
        title: String,
        scorePercent: Int,
        minutes: Int,
        feedback: String
    ) {
        db.interviewDao().recordPractice(questionId, scorePercent)
        db.activityDao().insertPracticeLog(
            PracticeLogEntity(
                activityType = PracticeActivityType.INTERVIEW.name,
                title = title,
                dateKey = DateUtils.todayKey(),
                durationMinutes = minutes.coerceAtLeast(2),
                scorePercent = scorePercent,
                feedbackSummary = feedback
            )
        )
    }

    override suspend fun recordRoleplayCompletion(title: String, scorePercent: Int, minutes: Int) {
        db.activityDao().insertPracticeLog(
            PracticeLogEntity(
                activityType = PracticeActivityType.ROLEPLAY.name,
                title = title,
                dateKey = DateUtils.todayKey(),
                durationMinutes = minutes.coerceAtLeast(2),
                scorePercent = scorePercent,
                feedbackSummary = "Completed workplace roleplay"
            )
        )
    }

    override suspend fun completeGrammarLesson(id: String, title: String) {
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
    }

    override suspend fun recordQuizResult(quizTitle: String, totalQuestions: Int, correctCount: Int) {
        val percent = if (totalQuestions > 0) (correctCount * 100) / totalQuestions else 0
        val today = DateUtils.todayKey()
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
    }

    override suspend fun completeChallengeDay(dayNumber: Int, title: String) {
        db.challengeDao().completeDay(dayNumber)
        db.activityDao().insertPracticeLog(
            PracticeLogEntity(
                activityType = PracticeActivityType.CHALLENGE.name,
                title = "30-Day Challenge Day $dayNumber: $title",
                dateKey = DateUtils.todayKey(),
                durationMinutes = 5,
                scorePercent = 100,
                feedbackSummary = "Daily challenge badge earned"
            )
        )
    }

    override suspend fun clearAllUserProgress() {
        db.lessonDao().resetAllProgress()
        db.vocabularyDao().resetAllProgress()
        db.savedSentenceDao().clearAll()
        db.interviewDao().resetAllProgress()
        db.grammarDao().resetAllProgress()
        db.challengeDao().resetAllProgress()
        db.activityDao().clearPracticeLogs()
        db.activityDao().clearQuizResults()
    }
}
