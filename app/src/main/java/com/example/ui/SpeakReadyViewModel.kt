package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SpeakReadyApplication
import com.example.ads.AdManager
import com.example.ai.AiCompanionService
import com.example.data.BossChallengeData
import com.example.data.MultilingualSeedData
import com.example.data.MultilingualSpeakingPrompt
import com.example.database.AchievementEntity
import com.example.database.AiConversationTurnEntity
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
import com.example.database.VocabularyEntity
import com.example.database.XpEventEntity
import com.example.domain.EvaluationEngine
import com.example.domain.GamificationEngine
import com.example.domain.LearningIntelligence
import com.example.localization.LocalizationUtils
import com.example.mlkit.InkPointSample
import com.example.mlkit.LanguageIdOutput
import com.example.mlkit.MlKitDigitalInkHelper
import com.example.mlkit.MlKitLanguageIdHelper
import com.example.mlkit.MlKitLanguagePackManager
import com.example.mlkit.MlKitTranslationHelper
import com.example.models.AccentTheme
import com.example.models.AiPersona
import com.example.models.AiScenario
import com.example.models.AiTurnFeedback
import com.example.models.AppLanguage
import com.example.models.AvatarConfig
import com.example.models.BossChallengeSpec
import com.example.models.DailyQuest
import com.example.models.EnglishVariant
import com.example.models.HandwritingCandidate
import com.example.models.InterviewEvaluation
import com.example.models.LanguageCatalog
import com.example.models.LanguageDescriptor
import com.example.models.LearnerExperienceMode
import com.example.models.LearningObjective
import com.example.models.LearningRecommendation
import com.example.models.ListeningExercise
import com.example.models.ModelDownloadState
import com.example.models.PracticeActivityType
import com.example.models.ProficiencyLevel
import com.example.models.ProgressSummary
import com.example.models.ReadingPassage
import com.example.models.RecentAiTurnContext
import com.example.models.ReminderFrequency
import com.example.models.RoleplayScenario
import com.example.models.SkillProgressBreakdown
import com.example.models.SpeakingComparisonResult
import com.example.models.SpeechInputMode
import com.example.models.SpeechProviderStatus
import com.example.models.TeacherMode
import com.example.models.TextSizePreference
import com.example.models.ThemeMode
import com.example.models.TtsProviderState
import com.example.models.UiExperienceMode
import com.example.models.UserSettingsState
import com.example.models.WeeklyChallenge
import com.example.models.WritingExercise
import com.example.models.XpLevelInfo
import com.example.notifications.ReminderScheduler
import com.example.repositories.SpeakReadyRepository
import com.example.settings.SettingsStore
import com.example.speech.SpeechRecognitionController
import com.example.speech.SpeechRecognitionState
import com.example.speech.TtsController
import com.example.utilities.DateUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface AiChatUiState {
    data object Idle : AiChatUiState
    data object Loading : AiChatUiState
    data class Success(val feedback: AiTurnFeedback, val xpAwarded: Int) : AiChatUiState
    data class Error(val message: String) : AiChatUiState
}

data class CelebrationBanner(
    val title: String,
    val subtitle: String,
    val xpAmount: Int
)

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
    val bossChallenges: List<BossChallengeSpec> = emptyList(),
    val bossResults: List<BossResultEntity> = emptyList(),
    val achievements: List<AchievementEntity> = emptyList(),
    val xpEvents: List<XpEventEntity> = emptyList(),
    val aiTurns: List<AiConversationTurnEntity> = emptyList(),
    val languageProfiles: List<LanguageProfileEntity> = emptyList(),
    val downloadedModels: List<DownloadedModelEntity> = emptyList(),
    val skillAttempts: List<SkillAttemptEntity> = emptyList(),
    val activeLanguageDescriptor: LanguageDescriptor = LanguageCatalog.byId("en-IN"),
    val readingPassages: List<ReadingPassage> = emptyList(),
    val writingExercises: List<WritingExercise> = emptyList(),
    val listeningExercises: List<ListeningExercise> = emptyList(),
    val multilingualSpeakingPrompts: List<MultilingualSpeakingPrompt> = emptyList(),
    val xpLevel: XpLevelInfo = GamificationEngine.computeLevelInfo(0),
    val dailyQuests: List<DailyQuest> = emptyList(),
    val weeklyChallenges: List<WeeklyChallenge> = emptyList(),
    val skillProgress: SkillProgressBreakdown = SkillProgressBreakdown(0, 0, 0, 0, 0, 0),
    val recommendation: LearningRecommendation? = null,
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

    val ttsProviderState: StateFlow<TtsProviderState> = ttsController.providerState
    val speechProviderStatus: StateFlow<SpeechProviderStatus> = speechController.providerStatus

    private val _bonusUnlocked = MutableStateFlow(false)
    private val _dayTick = MutableStateFlow(DateUtils.todayKey())
    private var lastAppliedLocaleKey = ""

    private val _lastSpeakingResult = MutableStateFlow<SpeakingComparisonResult?>(null)
    val lastSpeakingResult: StateFlow<SpeakingComparisonResult?> = _lastSpeakingResult.asStateFlow()

    private val _lastInterviewEvaluation = MutableStateFlow<InterviewEvaluation?>(null)
    val lastInterviewEvaluation: StateFlow<InterviewEvaluation?> = _lastInterviewEvaluation.asStateFlow()

    private val _aiUiState = MutableStateFlow<AiChatUiState>(AiChatUiState.Idle)
    val aiUiState: StateFlow<AiChatUiState> = _aiUiState.asStateFlow()

    private val _celebrationBanner = MutableStateFlow<CelebrationBanner?>(null)
    val celebrationBanner: StateFlow<CelebrationBanner?> = _celebrationBanner.asStateFlow()

    private val _languagePackInventory = MutableStateFlow(MlKitLanguagePackManager.buildCatalogInventory())
    val languagePackInventory: StateFlow<List<ModelDownloadState>> = _languagePackInventory.asStateFlow()

    private val _modelStatusMessage = MutableStateFlow<String?>(null)
    val modelStatusMessage: StateFlow<String?> = _modelStatusMessage.asStateFlow()

    private val _translationResult = MutableStateFlow<String?>(null)
    val translationResult: StateFlow<String?> = _translationResult.asStateFlow()

    private val _translationError = MutableStateFlow<String?>(null)
    val translationError: StateFlow<String?> = _translationError.asStateFlow()

    private val _detectedLanguage = MutableStateFlow<LanguageIdOutput?>(null)
    val detectedLanguage: StateFlow<LanguageIdOutput?> = _detectedLanguage.asStateFlow()

    private val _handwritingCandidates = MutableStateFlow<List<HandwritingCandidate>>(emptyList())
    val handwritingCandidates: StateFlow<List<HandwritingCandidate>> = _handwritingCandidates.asStateFlow()

    private val _handwritingError = MutableStateFlow<String?>(null)
    val handwritingError: StateFlow<String?> = _handwritingError.asStateFlow()

    private val _handwritingBusy = MutableStateFlow(false)
    val handwritingBusy: StateFlow<Boolean> = _handwritingBusy.asStateFlow()

    private val aiRequestMutex = Mutex()
    private var activeAiJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshLanguagePackStatuses()
        }
        viewModelScope.launch {
            combine(ttsController.isSpeaking, speechController.state) { ttsActive, srState ->
                ttsActive ||
                    srState is SpeechRecognitionState.Listening ||
                    srState is SpeechRecognitionState.PartialTranscript ||
                    srState is SpeechRecognitionState.Processing
            }.collect { active ->
                AdManager.setSpeechOrAudioActive(active)
            }
        }
    }

    fun refreshDayBoundary() {
        val currentKey = DateUtils.todayKey()
        if (_dayTick.value != currentKey) {
            _dayTick.value = currentKey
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

    private val gamificationFlow = combine(
        repository.observeQuizResults(),
        repository.observeXpEvents(),
        repository.observeAchievements(),
        repository.observeBossResults(),
        repository.observeAiTurns()
    ) { quizResults, xpEvents, achievements, bossResults, aiTurns ->
        listOf(quizResults, xpEvents, achievements, bossResults, aiTurns)
    }

    private val multilingualFlow = combine(
        repository.observeLanguageProfiles(),
        repository.observeDownloadedModels(),
        repository.observeSkillAttempts()
    ) { profiles, models, attempts ->
        Triple(profiles, models, attempts)
    }

    private val settingsAndFlagsFlow = combine(
        settingsStore.settingsFlow,
        _bonusUnlocked,
        _dayTick,
        multilingualFlow
    ) { settings, bonus, _, multilingual ->
        listOf(settings, bonus, multilingual)
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<MainDashboardState> = combine(
        settingsAndFlagsFlow,
        contentFlow,
        practiceFlow,
        gamificationFlow
    ) { flagsAndMultilingual, content, practice, gamification ->
        val settings = flagsAndMultilingual[0] as UserSettingsState
        val bonus = flagsAndMultilingual[1] as Boolean
        val multilingual = flagsAndMultilingual[2] as Triple<List<LanguageProfileEntity>, List<DownloadedModelEntity>, List<SkillAttemptEntity>>
        val languageProfiles = multilingual.first
        val downloadedModels = multilingual.second
        val skillAttempts = multilingual.third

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

        val quizResults = gamification[0] as List<QuizResultEntity>
        val xpEvents = gamification[1] as List<XpEventEntity>
        val achievements = gamification[2] as List<AchievementEntity>
        val bossResults = gamification[3] as List<BossResultEntity>
        val aiTurns = gamification[4] as List<AiConversationTurnEntity>

        val now = System.currentTimeMillis()
        val todayKey = DateUtils.todayKey(now)
        val userLocale = LocalizationUtils.localeFor(settings.interfaceLanguage)
        val effectiveQuotaUsed = if (settings.aiCoachQuotaDate == todayKey) settings.aiCoachDailyQuotaUsed else 0
        val effectiveSettings = settings.copy(
            aiCoachDailyQuotaUsed = effectiveQuotaUsed,
            aiCoachQuotaDate = todayKey
        )

        val activeLangDesc = LanguageCatalog.byId(effectiveSettings.targetLanguageId)
        val desiredVoiceKey = "${activeLangDesc.bcp47Tag}|${effectiveSettings.preferredTtsEngine}|${effectiveSettings.preferredTtsVoiceName}"
        if (desiredVoiceKey != lastAppliedLocaleKey) {
            lastAppliedLocaleKey = desiredVoiceKey
            ttsController.setTargetLanguage(
                bcp47Tag = activeLangDesc.bcp47Tag,
                preferredEngine = effectiveSettings.preferredTtsEngine,
                preferredVoice = effectiveSettings.preferredTtsVoiceName
            )
            speechController.refreshProviderStatus(activeLangDesc.bcp47Tag)
        }

        val activeDates = logs.map { it.dateKey }.toSet()
        val streakStatus = DateUtils.computeFlexibleStreak(
            activeDateKeys = activeDates,
            restDayRecoveryEnabled = effectiveSettings.restDayRecoveryEnabled,
            nowMillis = now,
            locale = userLocale
        )
        val todayMinutes = logs.filter { it.dateKey == todayKey }.sumOf { it.durationMinutes }

        val weekly = (6 downTo 0).map { daysAgo ->
            val key = DateUtils.dayKeyDaysAgo(daysAgo, now)
            val label = DateUtils.shortDayLabel(daysAgo, now, userLocale)
            val mins = logs.filter { it.dateKey == key }.sumOf { it.durationMinutes }
            label to mins
        }

        val weekDaysWithKeys = DateUtils.currentWeekDayKeys(now, userLocale)
        val weekCompletion = streakStatus.weekDayCompletion
        val weeklyStreakDays = streakStatus.weeklyStreakCount

        val last30Keys = (0 until 30).map { DateUtils.dayKeyDaysAgo(it, now) }.toSet()
        val monthlyActive = activeDates.count { it in last30Keys }
        val avgQuiz = if (quizResults.isEmpty()) 0 else quizResults.map { it.scorePercent }.average().toInt()
        val interviewCount = logs.count { it.activityType == PracticeActivityType.INTERVIEW.name }
        val speakingCount = logs.count {
            it.activityType == PracticeActivityType.SPEAKING.name ||
                it.activityType == PracticeActivityType.ROLEPLAY.name ||
                it.activityType == PracticeActivityType.AI_COMPANION.name
        }
        val dueVocabCount = LearningIntelligence.countDueForRevision(vocab, now)
        val overdueVocabCount = LearningIntelligence.countOverdueForRevision(vocab, now)
        val difficultVocabCount = LearningIntelligence.countDifficultWords(vocab)
        val familiarOnlyVocab = vocab.count { it.isLearned && it.repetitionCount < 2 }
        val recalledVocab = vocab.count { it.isLearned && it.repetitionCount >= 2 }

        val progress = ProgressSummary(
            totalLessonsCompleted = lessons.count { it.isCompleted },
            totalPracticeSessions = logs.size,
            totalVocabularyFamiliar = familiarOnlyVocab,
            totalVocabularyRecalled = recalledVocab,
            dueSpacedRepetitionCount = dueVocabCount,
            overdueSpacedRepetitionCount = overdueVocabCount,
            difficultVocabularyCount = difficultVocabCount,
            favoriteVocabularyCount = favVocab.size,
            currentStreakDays = streakStatus.currentStreakDays,
            longestStreakDays = streakStatus.longestStreakDays,
            weeklyStreakDays = weeklyStreakDays,
            restDayShieldUsed = streakStatus.restDayShieldUsed,
            restDayShieldAvailable = streakStatus.restDayShieldAvailable,
            weekDayCompletion = weekCompletion,
            todayMinutes = todayMinutes,
            dailyGoalMinutes = settings.dailyGoalMinutes,
            weeklyMinutes = weekly,
            monthlyActiveDays = monthlyActive,
            averageQuizScore = avgQuiz,
            interviewSessionsCount = interviewCount,
            speakingSessionsCount = speakingCount
        )

        val totalXp = GamificationEngine.sumXp(xpEvents)
        val xpLevel = GamificationEngine.computeLevelInfo(totalXp)
        val dailyQuests = GamificationEngine.buildDailyQuests(logs, todayKey)
        val weeklyChallenges = GamificationEngine.buildWeeklyChallenges(
            allLogs = logs,
            weekDayKeys = weekDaysWithKeys.map { it.second },
            lessons = lessons,
            vocab = vocab,
            bossResults = bossResults
        )
        val targetAttempts = skillAttempts.filter { it.targetLanguageId == activeLangDesc.id }
        val skillProgress = LearningIntelligence.computeSkillProgressBreakdown(
            lessons = lessons,
            vocab = vocab,
            grammarLessons = grammarLessons,
            quizResults = quizResults,
            practiceLogs = logs,
            interviewQuestions = interviews,
            skillAttempts = if (targetAttempts.isNotEmpty()) targetAttempts else skillAttempts
        )
        val recommendation = LearningIntelligence.recommendNextActivity(
            objective = settings.learningObjective,
            proficiency = settings.proficiencyLevel,
            lessons = lessons,
            vocab = vocab,
            grammarLessons = grammarLessons,
            quizResults = quizResults,
            practiceLogs = logs,
            interviewQuestions = interviews,
            bossResults = bossResults,
            todayKey = todayKey,
            nowMillis = now
        )

        MainDashboardState(
            settings = effectiveSettings,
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
            bossChallenges = BossChallengeData.getAllBossChallenges(),
            bossResults = bossResults,
            achievements = achievements,
            xpEvents = xpEvents,
            aiTurns = aiTurns,
            languageProfiles = languageProfiles,
            downloadedModels = downloadedModels,
            skillAttempts = skillAttempts,
            activeLanguageDescriptor = activeLangDesc,
            readingPassages = MultilingualSeedData.readingPassages(activeLangDesc.id),
            writingExercises = MultilingualSeedData.writingExercises(activeLangDesc.id),
            listeningExercises = MultilingualSeedData.listeningExercises(activeLangDesc.id),
            multilingualSpeakingPrompts = MultilingualSeedData.speakingPrompts(activeLangDesc.id),
            xpLevel = xpLevel,
            dailyQuests = dailyQuests,
            weeklyChallenges = weeklyChallenges,
            skillProgress = skillProgress,
            recommendation = recommendation,
            progress = progress,
            bonusMockUnlocked = bonus,
            isSettingsLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainDashboardState(isSettingsLoaded = false)
    )

    private suspend fun checkAndUnlockMilestones(earnedXp: Int, label: String) {
        val snapshot = uiState.value
        val todayKey = DateUtils.todayKey()
        var questBonus = 0

        snapshot.dailyQuests.filter { it.isCompleted }.forEach { q ->
            questBonus += repository.awardXpIfEligible(
                sourceKey = "quest:${q.id}:$todayKey",
                activityType = PracticeActivityType.CHALLENGE,
                xpAmount = q.xpReward
            )
        }

        val unlockIds = GamificationEngine.evaluateUnlockableAchievementIds(
            existingAchievements = snapshot.achievements,
            progress = snapshot.progress,
            grammarLessons = snapshot.grammarLessons,
            challengeDays = snapshot.challengeDays,
            bossResults = snapshot.bossResults,
            aiTurnCount = snapshot.aiTurns.size,
            totalXp = snapshot.xpLevel.totalXp + earnedXp + questBonus
        )
        val achievementBonus = repository.unlockAchievements(unlockIds)
        val totalAwarded = earnedXp + questBonus + achievementBonus
        if (totalAwarded > 0) {
            _celebrationBanner.value = CelebrationBanner(
                title = label,
                subtitle = if (unlockIds.isNotEmpty()) "Achievement unlocked!" else "XP added to your journey",
                xpAmount = totalAwarded
            )
        }
    }

    fun dismissCelebrationBanner() {
        _celebrationBanner.value = null
    }

    fun speakText(text: String, customRate: Float? = null, variantOverride: EnglishVariant? = null) {
        val s = uiState.value.settings
        val rate = customRate ?: s.speechSpeed
        val targetTag = variantOverride?.bcp47Tag ?: LanguageCatalog.byId(s.targetLanguageId).bcp47Tag
        ttsController.speak(text = text, rate = rate, bcp47Tag = targetTag)
    }

    fun speakTextInLocale(text: String, bcp47Tag: String, customRate: Float? = null) {
        val rate = customRate ?: uiState.value.settings.speechSpeed
        ttsController.speak(text = text, rate = rate, bcp47Tag = bcp47Tag)
    }

    fun stopSpeakingAudio() = ttsController.stop()

    fun startSpeechRecognition() {
        ttsController.stop()
        val bcp47 = LanguageCatalog.byId(uiState.value.settings.targetLanguageId).bcp47Tag
        speechController.startListening(bcp47)
    }

    fun stopSpeechRecognition() = speechController.stopListening()
    fun resetSpeechRecognition() = speechController.resetState()

    fun evaluateSpeaking(
        expected: String,
        spoken: String,
        saveToLog: Boolean = true,
        inputMode: SpeechInputMode = SpeechInputMode.TYPED,
        attemptKey: String? = null
    ): SpeakingComparisonResult {
        refreshDayBoundary()
        val activeTarget = LanguageCatalog.byId(uiState.value.settings.targetLanguageId)
        val result = EvaluationEngine.compareSpokenSentence(
            expected = expected,
            spoken = spoken,
            bcp47Tag = activeTarget.bcp47Tag
        )
        _lastSpeakingResult.value = result
        if (saveToLog && spoken.isNotBlank()) {
            viewModelScope.launch {
                val xp = repository.recordSpeakingPractice(
                    title = expected.ifBlank { spoken }.take(48),
                    minutes = 2,
                    matchPercent = result.orderedCoveragePercent,
                    feedback = result.suggestions.firstOrNull().orEmpty(),
                    inputMode = inputMode,
                    attemptKey = attemptKey,
                    targetLanguageId = activeTarget.id
                )
                checkAndUnlockMilestones(xp, "Speaking Practice Complete")
            }
        }
        return result
    }

    fun clearSpeakingEvaluation() {
        _lastSpeakingResult.value = null
    }

    fun evaluateInterviewResponse(question: InterviewQuestionEntity, answer: String): InterviewEvaluation {
        refreshDayBoundary()
        val eval = EvaluationEngine.evaluateInterviewAnswer(
            question = question.question,
            answer = answer,
            keyVocabulary = question.keyVocabulary
        )
        _lastInterviewEvaluation.value = eval
        if (answer.isNotBlank()) {
            viewModelScope.launch {
                val xp = repository.recordInterviewPractice(
                    questionId = question.id,
                    title = question.question.take(50),
                    scorePercent = eval.overallIndicatorPercent,
                    minutes = 3,
                    feedback = eval.improvements.firstOrNull() ?: "Clear structured answer"
                )
                checkAndUnlockMilestones(xp, "Interview Practice Recorded")
            }
        }
        return eval
    }

    fun clearInterviewEvaluation() {
        _lastInterviewEvaluation.value = null
    }

    fun askAiCompanion(
        userMessage: String,
        persona: AiPersona,
        scenario: AiScenario
    ) = askAiTeacher(userMessage, persona, scenario, TeacherMode.CONVERSATION_PARTNER)

    fun askAiTeacher(
        userMessage: String,
        persona: AiPersona,
        scenario: AiScenario,
        teacherMode: TeacherMode
    ) {
        refreshDayBoundary()
        if (activeAiJob?.isActive == true) return
        activeAiJob = viewModelScope.launch {
            aiRequestMutex.withLock {
                try {
                    _aiUiState.value = AiChatUiState.Loading
                    val latestSettings = settingsStore.settingsFlow.first()
                    if (!latestSettings.aiCoachConsentGranted) {
                        _aiUiState.value = AiChatUiState.Error(
                            "Consent required: Enable Optional AI Coaching below or in Settings before sending text."
                        )
                        return@withLock
                    }
                    val cleanedCheck = AiCompanionService.sanitizeAndLimitInput(userMessage)
                    if (cleanedCheck.isBlank()) {
                        _aiUiState.value = AiChatUiState.Error("Please speak or type a message first.")
                        return@withLock
                    }
                    val todayKey = DateUtils.todayKey()
                    val freshQuotaBefore = if (latestSettings.aiCoachQuotaDate == todayKey) {
                        latestSettings.aiCoachDailyQuotaUsed
                    } else {
                        0
                    }
                    val slotReserved = settingsStore.consumeAiQuotaTurnIfAvailable(AiCompanionService.MAX_DAILY_TURNS)
                    if (!slotReserved) {
                        _aiUiState.value = AiChatUiState.Error(
                            "Daily limit reached (${AiCompanionService.MAX_DAILY_TURNS}/${AiCompanionService.MAX_DAILY_TURNS} turns today). All offline lessons & practice remain unlimited."
                        )
                        return@withLock
                    }

                    val recentHistory = uiState.value.aiTurns
                        .take(AiCompanionService.MAX_HISTORY_TURNS)
                        .reversed()
                        .map { turn ->
                            RecentAiTurnContext(
                                userText = turn.userText,
                                correctedSentence = turn.correctedSentence,
                                whyBetter = turn.whyBetter,
                                followUpQuestion = turn.followUpQuestion
                            )
                        }

                    val targetDescriptor = LanguageCatalog.byId(latestSettings.targetLanguageId)
                    val result = AiCompanionService.evaluateMultilingualTurn(
                        userMessage = userMessage,
                        persona = persona,
                        scenario = scenario,
                        teacherMode = teacherMode,
                        targetLanguage = targetDescriptor,
                        explanationLanguage = latestSettings.nativeLanguage,
                        proficiency = latestSettings.proficiencyLevel,
                        consentGranted = latestSettings.aiCoachConsentGranted,
                        quotaUsedToday = freshQuotaBefore,
                        recentHistory = recentHistory
                    )
                    result.fold(
                        onSuccess = { feedback ->
                            val xp = repository.saveAiTurn(persona.label, scenario.label, feedback)
                            checkAndUnlockMilestones(xp, "AI Teacher Turn")
                            _aiUiState.value = AiChatUiState.Success(feedback, xp)
                        },
                        onFailure = { error ->
                            settingsStore.refundAiDailyQuota()
                            _aiUiState.value = AiChatUiState.Error(
                                error.localizedMessage ?: "AI Teacher is unavailable right now."
                            )
                        }
                    )
                } catch (_: CancellationException) {
                    _aiUiState.value = AiChatUiState.Idle
                }
            }
        }
    }

    fun cancelAiRequest() {
        activeAiJob?.cancel()
        activeAiJob = null
        _aiUiState.value = AiChatUiState.Idle
    }

    fun resetAiState() {
        _aiUiState.value = AiChatUiState.Idle
    }

    fun clearAiHistory() {
        viewModelScope.launch {
            repository.clearAiHistory()
            _aiUiState.value = AiChatUiState.Idle
        }
    }

    fun recordReadingAttempt(itemId: String, title: String, scorePercent: Int, feedback: String) {
        refreshDayBoundary()
        val langId = uiState.value.settings.targetLanguageId
        viewModelScope.launch {
            val xp = repository.recordSkillAttempt(
                targetLanguageId = langId,
                skillType = PracticeActivityType.READING,
                itemId = itemId,
                title = title,
                scorePercent = scorePercent,
                feedbackSummary = feedback,
                attemptKey = "read:$langId:$itemId:${System.currentTimeMillis()}"
            )
            checkAndUnlockMilestones(xp, "Reading Completed")
        }
    }

    fun recordWritingAttempt(itemId: String, title: String, scorePercent: Int, userResponse: String, feedback: String) {
        refreshDayBoundary()
        val langId = uiState.value.settings.targetLanguageId
        viewModelScope.launch {
            val xp = repository.recordSkillAttempt(
                targetLanguageId = langId,
                skillType = PracticeActivityType.WRITING,
                itemId = itemId,
                title = title,
                scorePercent = scorePercent,
                userResponse = userResponse,
                feedbackSummary = feedback,
                attemptKey = "write:$langId:$itemId:${System.currentTimeMillis()}"
            )
            checkAndUnlockMilestones(xp, "Writing Practice Saved")
        }
    }

    fun recordListeningAttempt(itemId: String, title: String, scorePercent: Int, userResponse: String, feedback: String) {
        refreshDayBoundary()
        val langId = uiState.value.settings.targetLanguageId
        viewModelScope.launch {
            val xp = repository.recordSkillAttempt(
                targetLanguageId = langId,
                skillType = PracticeActivityType.LISTENING,
                itemId = itemId,
                title = title,
                scorePercent = scorePercent,
                userResponse = userResponse,
                feedbackSummary = feedback,
                attemptKey = "listen:$langId:$itemId:${System.currentTimeMillis()}"
            )
            checkAndUnlockMilestones(xp, "Listening Exercise Complete")
        }
    }

    fun recordArcadeAttempt(gameModeId: String, title: String, scorePercent: Int, summary: String) {
        refreshDayBoundary()
        val langId = uiState.value.settings.targetLanguageId
        val todayKey = DateUtils.todayKey()
        viewModelScope.launch {
            val xp = repository.recordSkillAttempt(
                targetLanguageId = langId,
                skillType = PracticeActivityType.ARCADE_GAME,
                itemId = gameModeId,
                title = title,
                scorePercent = scorePercent,
                userResponse = summary,
                feedbackSummary = "SpeakReady Arcade ($scorePercent%)",
                attemptKey = "arcade:$langId:$gameModeId:$todayKey:${System.currentTimeMillis()}"
            )
            checkAndUnlockMilestones(xp, "Arcade Round Complete")
        }
    }

    fun saveWritingDraft(exerciseId: String, draftText: String) {
        viewModelScope.launch { settingsStore.saveWritingDraft(exerciseId, draftText) }
    }

    fun translatePhrase(text: String, sourceCode: String, targetCode: String) {
        _translationError.value = null
        _translationResult.value = null
        viewModelScope.launch {
            MlKitTranslationHelper.translateIfDownloaded(text, sourceCode, targetCode).fold(
                onSuccess = { _translationResult.value = it.translatedText },
                onFailure = { _translationError.value = it.localizedMessage ?: "Translation unavailable." }
            )
        }
    }

    fun clearTranslationPreview() {
        _translationResult.value = null
        _translationError.value = null
    }

    fun detectLanguage(text: String) {
        viewModelScope.launch {
            MlKitLanguageIdHelper.identifyLanguage(text).fold(
                onSuccess = { _detectedLanguage.value = it },
                onFailure = {
                    _detectedLanguage.value = LanguageIdOutput("und", it.localizedMessage ?: "Detection failed", true)
                }
            )
        }
    }

    fun recognizeHandwriting(strokes: List<List<InkPointSample>>, inkTag: String) {
        _handwritingError.value = null
        _handwritingBusy.value = true
        viewModelScope.launch {
            try {
                MlKitDigitalInkHelper.recognizeInk(strokes, inkTag).fold(
                    onSuccess = { candidates ->
                        _handwritingCandidates.value = candidates
                        if (candidates.isEmpty()) {
                            _handwritingError.value = "No handwriting match recognised. Write slightly larger and try again."
                        }
                    },
                    onFailure = { err ->
                        _handwritingError.value = err.localizedMessage ?: "Handwriting recognition failed."
                    }
                )
            } finally {
                _handwritingBusy.value = false
            }
        }
    }

    fun clearHandwritingState() {
        _handwritingCandidates.value = emptyList()
        _handwritingError.value = null
    }

    fun refreshLanguagePackStatuses() {
        viewModelScope.launch {
            val currentInventory = MlKitLanguagePackManager.buildCatalogInventory()
            val updated = currentInventory.map { item ->
                val isDownloaded = when (item.modelType) {
                    "TRANSLATION" -> MlKitLanguagePackManager.checkTranslationDownloaded(item.bcp47Tag)
                    "DIGITAL_INK" -> MlKitLanguagePackManager.checkInkDownloaded(item.bcp47Tag)
                    else -> false
                }
                if (isDownloaded) {
                    repository.upsertDownloadedModel(
                        DownloadedModelEntity(
                            modelKey = item.modelKey,
                            modelType = item.modelType,
                            bcp47Tag = item.bcp47Tag,
                            displayName = item.displayName,
                            status = "DOWNLOADED",
                            sizeMbHint = item.sizeMbHint
                        )
                    )
                }
                item.copy(isDownloaded = isDownloaded)
            }
            _languagePackInventory.value = updated
        }
    }

    fun downloadLanguagePack(item: ModelDownloadState) {
        val requireWifi = uiState.value.settings.wifiOnlyDownloads
        _modelStatusMessage.value = null
        _languagePackInventory.value = _languagePackInventory.value.map {
            if (it.modelKey == item.modelKey) it.copy(isDownloading = true, errorMessage = null) else it
        }
        viewModelScope.launch {
            val result = when (item.modelType) {
                "TRANSLATION" -> MlKitLanguagePackManager.downloadTranslationModel(item.bcp47Tag, requireWifi)
                "DIGITAL_INK" -> MlKitLanguagePackManager.downloadInkModel(item.bcp47Tag, requireWifi)
                else -> Result.failure(IllegalArgumentException("Unknown model type"))
            }
            result.fold(
                onSuccess = {
                    repository.upsertDownloadedModel(
                        DownloadedModelEntity(
                            modelKey = item.modelKey,
                            modelType = item.modelType,
                            bcp47Tag = item.bcp47Tag,
                            displayName = item.displayName,
                            status = "DOWNLOADED",
                            sizeMbHint = item.sizeMbHint
                        )
                    )
                    _languagePackInventory.value = _languagePackInventory.value.map {
                        if (it.modelKey == item.modelKey) it.copy(isDownloaded = true, isDownloading = false, errorMessage = null) else it
                    }
                    _modelStatusMessage.value = "${item.displayName} is ready offline."
                },
                onFailure = { err ->
                    val msg = err.localizedMessage ?: "Download failed."
                    _languagePackInventory.value = _languagePackInventory.value.map {
                        if (it.modelKey == item.modelKey) it.copy(isDownloading = false, errorMessage = msg) else it
                    }
                    _modelStatusMessage.value = msg
                }
            )
        }
    }

    fun deleteLanguagePack(item: ModelDownloadState) {
        viewModelScope.launch {
            val result = when (item.modelType) {
                "TRANSLATION" -> MlKitLanguagePackManager.deleteTranslationModel(item.bcp47Tag)
                "DIGITAL_INK" -> MlKitLanguagePackManager.deleteInkModel(item.bcp47Tag)
                else -> Result.failure(IllegalArgumentException("Unknown model type"))
            }
            result.fold(
                onSuccess = {
                    repository.deleteDownloadedModel(item.modelKey)
                    _languagePackInventory.value = _languagePackInventory.value.map {
                        if (it.modelKey == item.modelKey) it.copy(isDownloaded = false, errorMessage = null) else it
                    }
                    _modelStatusMessage.value = "Removed ${item.displayName} to free storage."
                },
                onFailure = { err ->
                    _modelStatusMessage.value = err.localizedMessage ?: "Could not delete model."
                }
            )
        }
    }

    fun completeOnboarding(
        name: String,
        language: AppLanguage,
        proficiency: ProficiencyLevel,
        objective: LearningObjective,
        dailyGoalMinutes: Int,
        reminderEnabled: Boolean,
        uiExperienceMode: UiExperienceMode = UiExperienceMode.PLAY,
        targetLanguageId: String = "en-IN",
        learnerExperienceMode: LearnerExperienceMode = when (proficiency) {
            ProficiencyLevel.ZERO_START, ProficiencyLevel.BEGINNER -> LearnerExperienceMode.BEGINNER
            ProficiencyLevel.INTERMEDIATE -> LearnerExperienceMode.REGULAR
            ProficiencyLevel.ADVANCED -> LearnerExperienceMode.ADVANCED
        }
    ) {
        viewModelScope.launch {
            settingsStore.completeOnboarding(
                userName = name,
                language = language,
                proficiency = proficiency,
                objective = objective,
                dailyGoalMinutes = dailyGoalMinutes,
                reminderEnabled = reminderEnabled,
                uiExperienceMode = uiExperienceMode,
                learnerExperienceMode = learnerModeOrDefault(learnerExperienceMode)
            )
            settingsStore.setTargetLanguageId(targetLanguageId)
            ReminderScheduler.scheduleReminder(
                context = app,
                enabled = reminderEnabled,
                hour = 20,
                minute = 0,
                frequency = ReminderFrequency.DAILY
            )
        }
    }

    private fun learnerModeOrDefault(mode: LearnerExperienceMode): LearnerExperienceMode = mode

    fun submitPlacementCheck(correctCount: Int): ProficiencyLevel {
        val suggested = LearningIntelligence.evaluatePlacementLevel(correctCount)
        viewModelScope.launch {
            settingsStore.setPlacementCompleted(suggested)
        }
        return suggested
    }

    fun completeLesson(lesson: LessonEntity, replayAttemptKey: String? = null) {
        refreshDayBoundary()
        viewModelScope.launch {
            val xp = repository.completeLesson(lesson.id, lesson.title, lesson.estimatedMinutes, replayAttemptKey)
            val label = if (replayAttemptKey != null) "Lesson Replayed: ${lesson.title}" else "Lesson Complete: ${lesson.title}"
            checkAndUnlockMilestones(xp, label)
        }
    }

    fun toggleWordFavorite(word: VocabularyEntity) {
        viewModelScope.launch {
            repository.toggleVocabularyFavorite(word.id, !word.isFavorite)
        }
    }

    fun recordVocabReview(word: VocabularyEntity, knewIt: Boolean) {
        refreshDayBoundary()
        viewModelScope.launch {
            val xp = repository.recordVocabularyReview(word.id, knewIt)
            checkAndUnlockMilestones(xp, "Vocabulary Review")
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

    fun completeGrammarLesson(lesson: GrammarLessonEntity, replayAttemptKey: String? = null) {
        refreshDayBoundary()
        viewModelScope.launch {
            val xp = repository.completeGrammarLesson(lesson.id, lesson.topicTitle, replayAttemptKey)
            val label = if (replayAttemptKey != null) "Grammar Reviewed: ${lesson.topicTitle}" else "Grammar Mastery: ${lesson.topicTitle}"
            checkAndUnlockMilestones(xp, label)
        }
    }

    fun recordQuizResult(title: String, total: Int, correct: Int, attemptKey: String? = null) {
        refreshDayBoundary()
        viewModelScope.launch {
            val xp = repository.recordQuizResult(title, total, correct, attemptKey)
            checkAndUnlockMilestones(xp, "Quiz Finished")
        }
    }

    fun completeRoleplay(scenarioTitle: String, score: Int) {
        refreshDayBoundary()
        viewModelScope.launch {
            val xp = repository.recordRoleplayCompletion(scenarioTitle, score, 3)
            checkAndUnlockMilestones(xp, "Roleplay Complete")
        }
    }

    fun completeChallengeDay(day: ChallengeDayEntity, replayAttemptKey: String? = null) {
        refreshDayBoundary()
        viewModelScope.launch {
            val xp = repository.completeChallengeDay(day.dayNumber, day.title, replayAttemptKey)
            val label = if (replayAttemptKey != null) "Day ${day.dayNumber} Replayed" else "Day ${day.dayNumber} Badge Earned"
            checkAndUnlockMilestones(xp, label)
        }
    }

    fun recordBossChallengeResult(boss: BossChallengeSpec, scorePercent: Int, passed: Boolean) {
        refreshDayBoundary()
        viewModelScope.launch {
            val feedback = if (passed) {
                "Passed ${boss.title} with $scorePercent%!"
            } else {
                "Scored $scorePercent% — review weak items and retry anytime."
            }
            val xp = repository.recordBossResult(
                bossId = boss.id,
                title = boss.title,
                scorePercent = scorePercent,
                passed = passed,
                feedback = feedback
            )
            checkAndUnlockMilestones(xp, if (passed) "Boss Defeated!" else "Boss Attempt Saved")
        }
    }

    fun unlockBonusPractice() {
        _bonusUnlocked.value = true
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsStore.setLanguage(language) }
    }

    fun setInterfaceLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsStore.setInterfaceLanguage(language) }
    }

    fun setTargetLanguage(targetLanguageId: String) {
        val desc = LanguageCatalog.byId(targetLanguageId)
        _lastSpeakingResult.value = null
        clearTranslationPreview()
        clearHandwritingState()
        viewModelScope.launch {
            settingsStore.setTargetLanguageId(desc.id)
            if (LanguageCatalog.isEnglish(desc.id)) {
                val matchedVariant = EnglishVariant.entries.firstOrNull { it.bcp47Tag.equals(desc.bcp47Tag, true) }
                if (matchedVariant != null) settingsStore.setEnglishVariant(matchedVariant)
            }
        }
    }

    fun setEnglishVariant(variant: EnglishVariant) {
        viewModelScope.launch {
            settingsStore.setEnglishVariant(variant)
            settingsStore.setTargetLanguageId(variant.bcp47Tag)
        }
    }

    fun setTtsEngine(enginePackage: String) {
        viewModelScope.launch {
            settingsStore.setPreferredTtsEngine(enginePackage)
        }
    }

    fun setTtsVoice(voiceName: String, localeTag: String) {
        val activeTarget = uiState.value.settings.targetLanguageId
        viewModelScope.launch {
            settingsStore.setPreferredTtsVoice(voiceName)
            repository.updateLanguageProfileVoice(activeTarget, voiceName, localeTag)
        }
    }

    fun setWifiOnlyDownloads(wifiOnly: Boolean) {
        viewModelScope.launch { settingsStore.setWifiOnlyDownloads(wifiOnly) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setUseDynamicColor(enabled) }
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

    fun setAccentTheme(accent: AccentTheme) {
        viewModelScope.launch { settingsStore.setAccentTheme(accent) }
    }

    fun setUiExperienceMode(mode: UiExperienceMode) {
        viewModelScope.launch { settingsStore.setUiExperienceMode(mode) }
    }

    fun setLearnerExperienceMode(mode: LearnerExperienceMode) {
        viewModelScope.launch { settingsStore.setLearnerExperienceMode(mode) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setReducedMotion(enabled) }
    }

    fun setRestDayRecovery(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setRestDayRecovery(enabled) }
    }

    fun setAvatarConfig(config: AvatarConfig) {
        viewModelScope.launch { settingsStore.setAvatarConfig(config) }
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

    fun setAiConsent(granted: Boolean, deleteHistory: Boolean = false) {
        viewModelScope.launch {
            settingsStore.setAiConsent(granted)
            if (!granted && deleteHistory) {
                repository.clearAiHistory()
                _aiUiState.value = AiChatUiState.Idle
            }
        }
    }

    fun clearAllLearningData() {
        viewModelScope.launch {
            repository.clearAllUserProgress()
            _celebrationBanner.value = null
            _aiUiState.value = AiChatUiState.Idle
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsController.release()
        speechController.release()
    }
}
