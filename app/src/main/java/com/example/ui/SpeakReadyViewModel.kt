package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SpeakReadyApplication
import com.example.ads.AdManager
import com.example.database.ChallengeDayEntity
import com.example.database.GrammarLessonEntity
import com.example.database.GrammarQuizEntity
import com.example.database.InterviewQuestionEntity
import com.example.database.LessonEntity
import com.example.database.PracticeLogEntity
import com.example.database.QuizResultEntity
import com.example.database.SavedSentenceEntity
import com.example.database.VocabularyEntity
import com.example.domain.EvaluationEngine
import com.example.models.AppLanguage
import com.example.models.InterviewEvaluation
import com.example.models.LearningObjective
import com.example.models.PracticeActivityType
import com.example.models.ProficiencyLevel
import com.example.models.ProgressSummary
import com.example.models.ReminderFrequency
import com.example.models.RoleplayScenario
import com.example.models.SpeakingComparisonResult
import com.example.models.TextSizePreference
import com.example.models.ThemeMode
import com.example.models.UserSettingsState
import com.example.notifications.ReminderScheduler
import com.example.repositories.SpeakReadyRepository
import com.example.settings.SettingsStore
import com.example.speech.SpeechRecognitionController
import com.example.speech.SpeechRecognitionState
import com.example.speech.TtsController
import com.example.utilities.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainDashboardState(
    val settings: UserSettingsState = UserSettingsState(),
    val lessons: List<LessonEntity> = emptyList(),
    val vocabulary: List<VocabularyEntity> = emptyList(),
    val favoriteVocabulary: List<VocabularyEntity> = emptyList(),
    val revisionVocabulary: List<VocabularyEntity> = emptyList(),
    val savedSentences: List<SavedSentenceEntity> = emptyList(),
    val interviewQuestions: List<InterviewQuestionEntity> = emptyList(),
    val grammarLessons: List<GrammarLessonEntity> = emptyList(),
    val grammarQuizzes: List<GrammarQuizEntity> = emptyList(),
    val challengeDays: List<ChallengeDayEntity> = emptyList(),
    val practiceLogs: List<PracticeLogEntity> = emptyList(),
    val quizResults: List<QuizResultEntity> = emptyList(),
    val roleplayScenarios: List<RoleplayScenario> = emptyList(),
    val progress: ProgressSummary = ProgressSummary(),
    val bonusMockUnlocked: Boolean = false,
    val isSettingsLoaded: Boolean = false
)

class SpeakReadyViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as SpeakReadyApplication
    private val repository: SpeakReadyRepository = app.repository
    private val settingsStore: SettingsStore = app.settingsStore

    val ttsController = TtsController(application)
    val speechController = SpeechRecognitionController(application)

    private val _bonusUnlocked = MutableStateFlow(false)
    private val _lastSpeakingResult = MutableStateFlow<SpeakingComparisonResult?>(null)
    val lastSpeakingResult: StateFlow<SpeakingComparisonResult?> = _lastSpeakingResult.asStateFlow()

    private val _lastInterviewEvaluation = MutableStateFlow<InterviewEvaluation?>(null)
    val lastInterviewEvaluation: StateFlow<InterviewEvaluation?> = _lastInterviewEvaluation.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            combine(ttsController.isSpeaking, speechController.state) { ttsActive, srState ->
                ttsActive || srState is SpeechRecognitionState.Listening
            }.collect { active ->
                AdManager.setSpeechOrAudioActive(active)
            }
        }
    }

    private val contentFlow = combine(
        repository.observeLessons(),
        repository.observeVocabulary(),
        repository.observeFavoriteVocabulary(),
        repository.observeRevisionQueue(),
        repository.observeSavedSentences()
    ) { lessons, vocab, favVocab, revVocab, savedSentences ->
        listOf(lessons, vocab, favVocab, revVocab, savedSentences)
    }

    private val practiceFlow = combine(
        repository.observeInterviewQuestions(),
        repository.observeGrammarLessons(),
        repository.observeGrammarQuizzes(),
        repository.observeChallengeDays(),
        repository.observePracticeLogs()
    ) { interviews, grammarLessons, grammarQuizzes, challengeDays, logs ->
        listOf(interviews, grammarLessons, grammarQuizzes, challengeDays, logs)
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<MainDashboardState> = combine(
        settingsStore.settingsFlow,
        contentFlow,
        practiceFlow,
        repository.observeQuizResults(),
        _bonusUnlocked
    ) { settings, content, practice, quizResults, bonus ->
        val lessons = content[0] as List<LessonEntity>
        val vocab = content[1] as List<VocabularyEntity>
        val favVocab = content[2] as List<VocabularyEntity>
        val revVocab = content[3] as List<VocabularyEntity>
        val savedSentences = content[4] as List<SavedSentenceEntity>

        val interviews = practice[0] as List<InterviewQuestionEntity>
        val grammarLessons = practice[1] as List<GrammarLessonEntity>
        val grammarQuizzes = practice[2] as List<GrammarQuizEntity>
        val challengeDays = practice[3] as List<ChallengeDayEntity>
        val logs = practice[4] as List<PracticeLogEntity>

        val todayKey = DateUtils.todayKey()
        val activeDates = logs.map { it.dateKey }.toSet()
        val (currentStreak, longestStreak) = DateUtils.computeStreaks(activeDates)
        val todayMinutes = logs.filter { it.dateKey == todayKey }.sumOf { it.durationMinutes }

        val weekly = (6 downTo 0).map { daysAgo ->
            val key = DateUtils.dayKeyDaysAgo(daysAgo)
            val label = DateUtils.shortDayLabel(daysAgo)
            val mins = logs.filter { it.dateKey == key }.sumOf { it.durationMinutes }
            label to mins
        }

        val last30Keys = (0 until 30).map { DateUtils.dayKeyDaysAgo(it) }.toSet()
        val monthlyActive = activeDates.count { it in last30Keys }
        val avgQuiz = if (quizResults.isEmpty()) 0 else quizResults.map { it.scorePercent }.average().toInt()
        val interviewCount = logs.count { it.activityType == PracticeActivityType.INTERVIEW.name }

        val progress = ProgressSummary(
            totalLessonsCompleted = lessons.count { it.isCompleted },
            totalPracticeSessions = logs.size,
            totalVocabularyLearned = vocab.count { it.isLearned },
            favoriteVocabularyCount = favVocab.size,
            currentStreakDays = currentStreak,
            longestStreakDays = longestStreak,
            todayMinutes = todayMinutes,
            dailyGoalMinutes = settings.dailyGoalMinutes,
            weeklyMinutes = weekly,
            monthlyActiveDays = monthlyActive,
            averageQuizScore = avgQuiz,
            interviewSessionsCount = interviewCount
        )

        MainDashboardState(
            settings = settings,
            lessons = lessons,
            vocabulary = vocab,
            favoriteVocabulary = favVocab,
            revisionVocabulary = revVocab,
            savedSentences = savedSentences,
            interviewQuestions = interviews,
            grammarLessons = grammarLessons,
            grammarQuizzes = grammarQuizzes,
            challengeDays = challengeDays,
            practiceLogs = logs,
            quizResults = quizResults,
            roleplayScenarios = repository.getRoleplayScenarios(),
            progress = progress,
            bonusMockUnlocked = bonus,
            isSettingsLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainDashboardState(isSettingsLoaded = false)
    )

    fun speakText(text: String, customRate: Float? = null) {
        val rate = customRate ?: uiState.value.settings.speechSpeed
        ttsController.speak(text, rate)
    }

    fun stopSpeakingAudio() = ttsController.stop()

    fun startSpeechRecognition() {
        ttsController.stop()
        speechController.startListening()
    }

    fun stopSpeechRecognition() = speechController.stopListening()
    fun resetSpeechRecognition() = speechController.resetState()

    fun evaluateSpeaking(expected: String, spoken: String, saveToLog: Boolean = true): SpeakingComparisonResult {
        val result = EvaluationEngine.compareSpokenSentence(expected, spoken)
        _lastSpeakingResult.value = result
        if (saveToLog && spoken.isNotBlank()) {
            viewModelScope.launch {
                repository.recordSpeakingPractice(
                    title = expected.take(48),
                    minutes = 2,
                    matchPercent = result.wordOverlapPercent,
                    feedback = result.suggestions.firstOrNull().orEmpty()
                )
            }
        }
        return result
    }

    fun clearSpeakingEvaluation() {
        _lastSpeakingResult.value = null
    }

    fun evaluateInterviewResponse(question: InterviewQuestionEntity, answer: String): InterviewEvaluation {
        val eval = EvaluationEngine.evaluateInterviewAnswer(
            question = question.question,
            answer = answer,
            keyVocabulary = question.keyVocabulary
        )
        _lastInterviewEvaluation.value = eval
        if (answer.isNotBlank()) {
            viewModelScope.launch {
                repository.recordInterviewPractice(
                    questionId = question.id,
                    title = question.question.take(50),
                    scorePercent = eval.overallScore,
                    minutes = 3,
                    feedback = eval.improvements.firstOrNull() ?: "Clear structured answer"
                )
            }
        }
        return eval
    }

    fun clearInterviewEvaluation() {
        _lastInterviewEvaluation.value = null
    }

    fun completeOnboarding(
        name: String,
        language: AppLanguage,
        proficiency: ProficiencyLevel,
        objective: LearningObjective,
        dailyGoalMinutes: Int,
        reminderEnabled: Boolean
    ) {
        viewModelScope.launch {
            settingsStore.completeOnboarding(
                userName = name,
                language = language,
                proficiency = proficiency,
                objective = objective,
                dailyGoalMinutes = dailyGoalMinutes,
                reminderEnabled = reminderEnabled
            )
            ReminderScheduler.scheduleReminder(
                context = app,
                enabled = reminderEnabled,
                hour = 20,
                minute = 0,
                frequency = ReminderFrequency.DAILY
            )
        }
    }

    fun completeLesson(lesson: LessonEntity) {
        viewModelScope.launch {
            repository.completeLesson(lesson.id, lesson.title, lesson.estimatedMinutes)
        }
    }

    fun toggleWordFavorite(word: VocabularyEntity) {
        viewModelScope.launch {
            repository.toggleVocabularyFavorite(word.id, !word.isFavorite)
        }
    }

    fun recordVocabReview(word: VocabularyEntity, knewIt: Boolean) {
        viewModelScope.launch {
            repository.recordVocabularyReview(word.id, knewIt)
        }
    }

    fun saveCustomSentence(english: String, sourceLabel: String, hindi: String = "", gujarati: String = "") {
        viewModelScope.launch {
            repository.saveSentence(english, sourceLabel, hindi, gujarati)
        }
    }

    fun deleteSavedSentence(id: Long) {
        viewModelScope.launch {
            repository.deleteSavedSentence(id)
        }
    }

    fun completeGrammarLesson(lesson: GrammarLessonEntity) {
        viewModelScope.launch {
            repository.completeGrammarLesson(lesson.id, lesson.topicTitle)
        }
    }

    fun recordQuizResult(title: String, total: Int, correct: Int) {
        viewModelScope.launch {
            repository.recordQuizResult(title, total, correct)
        }
    }

    fun completeRoleplay(scenarioTitle: String, score: Int) {
        viewModelScope.launch {
            repository.recordRoleplayCompletion(scenarioTitle, score, 3)
        }
    }

    fun completeChallengeDay(day: ChallengeDayEntity) {
        viewModelScope.launch {
            repository.completeChallengeDay(day.dayNumber, day.title)
        }
    }

    fun unlockBonusPractice() {
        _bonusUnlocked.value = true
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsStore.setLanguage(language) }
    }

    fun setProficiency(level: ProficiencyLevel) {
        viewModelScope.launch { settingsStore.setProficiency(level) }
    }

    fun setDailyGoal(minutes: Int) {
        viewModelScope.launch { settingsStore.setDailyGoal(minutes) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    fun setTextSize(size: TextSizePreference) {
        viewModelScope.launch { settingsStore.setTextSize(size) }
    }

    fun setSpeechSpeed(speed: Float) {
        viewModelScope.launch { settingsStore.setSpeechSpeed(speed) }
    }

    fun setSoundEffects(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setSoundEffects(enabled) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { settingsStore.setUserName(name) }
    }

    fun updateReminder(enabled: Boolean, hour: Int, minute: Int, frequency: ReminderFrequency) {
        viewModelScope.launch {
            settingsStore.setReminderConfig(enabled, hour, minute, frequency)
            ReminderScheduler.scheduleReminder(app, enabled, hour, minute, frequency)
        }
    }

    fun setAiConsent(granted: Boolean) {
        viewModelScope.launch { settingsStore.setAiConsent(granted) }
    }

    fun clearAllLearningData() {
        viewModelScope.launch {
            repository.clearAllUserProgress()
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsController.release()
        speechController.release()
    }
}
