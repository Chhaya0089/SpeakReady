package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ads.AdManager
import com.example.ai.configureAppCheck
import com.example.localization.AppLocalizations
import com.example.navigation.SpeakReadyRoute
import com.example.ui.SpeakReadyViewModel
import com.example.ui.components.SpeakReadyBrandLogo
import com.example.ui.screens.AiCompanionScreen
import com.example.ui.screens.AvatarStudioScreen
import com.example.ui.screens.BossChallengeScreen
import com.example.ui.screens.Challenge30DayScreen
import com.example.ui.screens.GrammarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoPageScreen
import com.example.ui.screens.InterviewSimulatorScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RoleplayScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpeakingPracticeScreen
import com.example.ui.screens.VocabularyScreen
import com.example.ui.theme.SpeakReadyMotion
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SpeakReadyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val viewModel: SpeakReadyViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            SpeakReadyTheme(
                themeMode = state.settings.themeMode,
                accentTheme = state.settings.accentTheme,
                textSize = state.settings.textSize,
                dynamicColor = state.settings.useDynamicColor
            ) {
                SpeakReadyAppRoot(viewModel = viewModel)
            }
        }
    }
}

private data class BottomTabItem(
    val route: SpeakReadyRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun SpeakReadyAppRoot(viewModel: SpeakReadyViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isTtsSpeaking by viewModel.ttsController.isSpeaking.collectAsStateWithLifecycle()
    val speechState by viewModel.speechController.state.collectAsStateWithLifecycle()
    val rmsLevel by viewModel.speechController.rmsLevel.collectAsStateWithLifecycle()
    val lastSpeakingResult by viewModel.lastSpeakingResult.collectAsStateWithLifecycle()
    val lastInterviewEval by viewModel.lastInterviewEvaluation.collectAsStateWithLifecycle()
    val aiUiState by viewModel.aiUiState.collectAsStateWithLifecycle()
    val celebrationBanner by viewModel.celebrationBanner.collectAsStateWithLifecycle()

    val context = LocalContext.current
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDayBoundary()
    }
    LaunchedEffect(state.isSettingsLoaded, state.settings.onboardingCompleted) {
        if (state.isSettingsLoaded && state.settings.onboardingCompleted) {
            (context as? Activity)?.let { AdManager.requestConsentAndInitialize(it) }
        }
    }

    if (!state.isSettingsLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(SpeakReadySpacing.xl),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.lg)
            ) {
                SpeakReadyBrandLogo(
                    compact = false,
                    showTagline = true,
                    markSize = 64.dp
                )
                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
            }
        }
        return
    }

    if (!state.settings.onboardingCompleted) {
        OnboardingScreen(
            onSubmitPlacementCheck = { correctCount -> viewModel.submitPlacementCheck(correctCount) },
            onFinishOnboarding = { name, lang, level, obj, mins, reminder, uiMode ->
                viewModel.completeOnboarding(name, lang, level, obj, mins, reminder, uiMode)
            }
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val strings = AppLocalizations.forLanguage(state.settings.nativeLanguage)

    val tabs = listOf(
        BottomTabItem(SpeakReadyRoute.Home, strings.tabHome, Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
        BottomTabItem(SpeakReadyRoute.Learn, strings.tabLearn, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "tab_learn"),
        BottomTabItem(SpeakReadyRoute.Speak, strings.tabSpeak, Icons.Filled.Mic, Icons.Outlined.Mic, "tab_speak"),
        BottomTabItem(SpeakReadyRoute.Progress, strings.tabProgress, Icons.Filled.Insights, Icons.Outlined.Insights, "tab_progress"),
        BottomTabItem(SpeakReadyRoute.Profile, strings.tabProfile, Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
    )

    val showTopLevelNav = tabs.any { tab -> destination?.hasRoute(tab.route::class) == true }

    val navigateToTab: (SpeakReadyRoute) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navDuration = if (state.settings.reducedMotion) 0 else SpeakReadyMotion.durationStandardMs

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            val selected = destination?.hasRoute(tab.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        tabs.forEach { tab ->
                            val selected = destination?.hasRoute(tab.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = SpeakReadyRoute.Home,
                        modifier = Modifier
                            .widthIn(max = SpeakReadySpacing.maxContentWidth)
                            .fillMaxSize(),
                        enterTransition = {
                            if (navDuration == 0) fadeIn(tween(0))
                            else fadeIn(tween(navDuration)) + slideInHorizontally(tween(navDuration)) { it / 16 }
                        },
                        exitTransition = {
                            if (navDuration == 0) fadeOut(tween(0))
                            else fadeOut(tween(navDuration))
                        },
                        popEnterTransition = {
                            if (navDuration == 0) fadeIn(tween(0))
                            else fadeIn(tween(navDuration)) + slideInHorizontally(tween(navDuration)) { -it / 16 }
                        },
                        popExitTransition = {
                            if (navDuration == 0) fadeOut(tween(0))
                            else fadeOut(tween(navDuration)) + slideOutHorizontally(tween(navDuration)) { it / 16 }
                        }
                    ) {
                        composable<SpeakReadyRoute.Home> {
                            HomeScreen(
                                state = state,
                                celebrationBanner = celebrationBanner,
                                onDismissCelebration = { viewModel.dismissCelebrationBanner() },
                                onContinueLesson = { id -> navController.navigate(SpeakReadyRoute.LessonDetail(id)) },
                                onOpenSpeakTab = { navigateToTab(SpeakReadyRoute.Speak) },
                                onOpenLearnTab = { navigateToTab(SpeakReadyRoute.Learn) },
                                onOpenInterview = { navController.navigate(SpeakReadyRoute.Interview) },
                                onOpenRoleplay = { navController.navigate(SpeakReadyRoute.Roleplay) },
                                onOpenChallenge = { navController.navigate(SpeakReadyRoute.Challenge30Day) },
                                onOpenVocabulary = { navController.navigate(SpeakReadyRoute.Vocabulary) },
                                onOpenGrammar = { navController.navigate(SpeakReadyRoute.Grammar) },
                                onOpenAiCompanion = { navController.navigate(SpeakReadyRoute.AiCompanion) },
                                onOpenBossChallenge = { navController.navigate(SpeakReadyRoute.BossChallenge()) },
                                onOpenAvatarStudio = { navController.navigate(SpeakReadyRoute.AvatarStudio) },
                                onSpeakText = { text -> viewModel.speakText(text) },
                                onToggleFavoriteWord = { word -> viewModel.toggleWordFavorite(word) }
                            )
                        }

                        composable<SpeakReadyRoute.Learn> {
                            LearnScreen(
                                state = state,
                                onOpenLesson = { id -> navController.navigate(SpeakReadyRoute.LessonDetail(id)) },
                                onOpenVocabulary = { navController.navigate(SpeakReadyRoute.Vocabulary) },
                                onOpenGrammar = { navController.navigate(SpeakReadyRoute.Grammar) },
                                onOpenInterview = { navController.navigate(SpeakReadyRoute.Interview) },
                                onOpenRoleplay = { navController.navigate(SpeakReadyRoute.Roleplay) },
                                onOpenChallenge = { navController.navigate(SpeakReadyRoute.Challenge30Day) },
                                onOpenBossChallenge = { bossId -> navController.navigate(SpeakReadyRoute.BossChallenge(bossId)) }
                            )
                        }

                        composable<SpeakReadyRoute.Speak> {
                            SpeakingPracticeScreen(
                                state = state,
                                isTtsSpeaking = isTtsSpeaking,
                                speechState = speechState,
                                speechAvailable = viewModel.speechController.isAvailable,
                                lastComparison = lastSpeakingResult,
                                rmsLevel = rmsLevel,
                                onSpeakText = { text, rate -> viewModel.speakText(text, rate) },
                                onStopAudio = { viewModel.stopSpeakingAudio() },
                                onStartListening = { viewModel.startSpeechRecognition() },
                                onStopListening = { viewModel.stopSpeechRecognition() },
                                onResetSpeech = { viewModel.resetSpeechRecognition() },
                                onEvaluateSpeaking = { expected, spoken, mode ->
                                    viewModel.evaluateSpeaking(expected, spoken, inputMode = mode)
                                },
                                onClearEvaluation = { viewModel.clearSpeakingEvaluation() },
                                onSaveSentence = { en, src, hi, gu -> viewModel.saveCustomSentence(en, src, hi, gu) },
                                onOpenInterview = { navController.navigate(SpeakReadyRoute.Interview) },
                                onOpenRoleplay = { navController.navigate(SpeakReadyRoute.Roleplay) },
                                onOpenAiCompanion = { navController.navigate(SpeakReadyRoute.AiCompanion) },
                                onOpenBossChallenge = { navController.navigate(SpeakReadyRoute.BossChallenge()) },
                                onSetEnglishVariant = { variant -> viewModel.setEnglishVariant(variant) }
                            )
                        }

                        composable<SpeakReadyRoute.Progress> {
                            ProgressScreen(state = state)
                        }

                        composable<SpeakReadyRoute.Profile> {
                            ProfileScreen(
                                state = state,
                                onOpenSettings = { navController.navigate(SpeakReadyRoute.Settings) },
                                onOpenAvatarStudio = { navController.navigate(SpeakReadyRoute.AvatarStudio) },
                                onSetUiExperienceMode = { mode -> viewModel.setUiExperienceMode(mode) },
                                onOpenInfo = { section -> navController.navigate(SpeakReadyRoute.InfoPage(section)) },
                                onSpeakText = { text -> viewModel.speakText(text) },
                                onDeleteSavedSentence = { id -> viewModel.deleteSavedSentence(id) }
                            )
                        }

                        composable<SpeakReadyRoute.LessonDetail> { entry ->
                            val args = entry.toRoute<SpeakReadyRoute.LessonDetail>()
                            val lesson = state.lessons.firstOrNull { it.id == args.lessonId }
                            LessonDetailScreen(
                                lesson = lesson,
                                state = state,
                                isTtsSpeaking = isTtsSpeaking,
                                speechState = speechState,
                                speechAvailable = viewModel.speechController.isAvailable,
                                rmsLevel = rmsLevel,
                                onBack = { navController.popBackStack() },
                                onSpeakText = { text, rate -> viewModel.speakText(text, rate) },
                                onStopAudio = { viewModel.stopSpeakingAudio() },
                                onStartListening = { viewModel.startSpeechRecognition() },
                                onStopListening = { viewModel.stopSpeechRecognition() },
                                onSaveSentence = { en, src, hi, gu -> viewModel.saveCustomSentence(en, src, hi, gu) },
                                onRecordQuizResult = { title, total, correct, attemptKey ->
                                    viewModel.recordQuizResult(title, total, correct, attemptKey)
                                },
                                onMarkCompleted = { completed, replayKey ->
                                    viewModel.completeLesson(completed, replayKey)
                                },
                                onSetEnglishVariant = { variant -> viewModel.setEnglishVariant(variant) }
                            )
                        }

                        composable<SpeakReadyRoute.Vocabulary> {
                            VocabularyScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSpeakWord = { text -> viewModel.speakText(text) },
                                onToggleFavorite = { word -> viewModel.toggleWordFavorite(word) },
                                onRecordRevision = { word, knewIt -> viewModel.recordVocabReview(word, knewIt) },
                                onSetEnglishVariant = { variant -> viewModel.setEnglishVariant(variant) }
                            )
                        }

                        composable<SpeakReadyRoute.Grammar> {
                            GrammarScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSpeakText = { text -> viewModel.speakText(text) },
                                onCompleteLesson = { lesson, replayKey -> viewModel.completeGrammarLesson(lesson, replayKey) },
                                onRecordQuizResult = { title, total, correct, attemptKey ->
                                    viewModel.recordQuizResult(title, total, correct, attemptKey)
                                }
                            )
                        }

                        composable<SpeakReadyRoute.Interview> {
                            InterviewSimulatorScreen(
                                state = state,
                                isTtsSpeaking = isTtsSpeaking,
                                speechState = speechState,
                                speechAvailable = viewModel.speechController.isAvailable,
                                lastEvaluation = lastInterviewEval,
                                rmsLevel = rmsLevel,
                                onBack = { navController.popBackStack() },
                                onSpeakText = { text, rate -> viewModel.speakText(text, rate) },
                                onStopAudio = { viewModel.stopSpeakingAudio() },
                                onStartListening = { viewModel.startSpeechRecognition() },
                                onStopListening = { viewModel.stopSpeechRecognition() },
                                onResetSpeech = { viewModel.resetSpeechRecognition() },
                                onEvaluateAnswer = { q, ans -> viewModel.evaluateInterviewResponse(q, ans) },
                                onClearEvaluation = { viewModel.clearInterviewEvaluation() },
                                onUnlockBonusRound = { viewModel.unlockBonusPractice() },
                                onOpenAiCompanion = { navController.navigate(SpeakReadyRoute.AiCompanion) }
                            )
                        }

                        composable<SpeakReadyRoute.Roleplay> {
                            RoleplayScreen(
                                state = state,
                                speechState = speechState,
                                speechAvailable = viewModel.speechController.isAvailable,
                                onBack = { navController.popBackStack() },
                                onSpeakText = { text -> viewModel.speakText(text) },
                                onStartListening = { viewModel.startSpeechRecognition() },
                                onStopListening = { viewModel.stopSpeechRecognition() },
                                onResetSpeech = { viewModel.resetSpeechRecognition() },
                                onCompleteRoleplay = { title, score -> viewModel.completeRoleplay(title, score) }
                            )
                        }

                        composable<SpeakReadyRoute.Challenge30Day> {
                            Challenge30DayScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSpeakText = { text -> viewModel.speakText(text) },
                                onCompleteDay = { day, replayKey -> viewModel.completeChallengeDay(day, replayKey) }
                            )
                        }

                        composable<SpeakReadyRoute.AiCompanion> {
                            AiCompanionScreen(
                                state = state,
                                aiUiState = aiUiState,
                                speechState = speechState,
                                speechAvailable = viewModel.speechController.isAvailable,
                                rmsLevel = rmsLevel,
                                onBack = { navController.popBackStack() },
                                onSpeakText = { text -> viewModel.speakText(text) },
                                onStartListening = { viewModel.startSpeechRecognition() },
                                onStopListening = { viewModel.stopSpeechRecognition() },
                                onSetAiConsent = { granted, deleteHistory -> viewModel.setAiConsent(granted, deleteHistory) },
                                onClearAiHistory = { viewModel.clearAiHistory() },
                                onCancelAiRequest = { viewModel.cancelAiRequest() },
                                onSendTurn = { msg, persona, scenario ->
                                    viewModel.askAiCompanion(msg, persona, scenario)
                                }
                            )
                        }

                        composable<SpeakReadyRoute.BossChallenge> { entry ->
                            val args = entry.toRoute<SpeakReadyRoute.BossChallenge>()
                            BossChallengeScreen(
                                state = state,
                                initialBossId = args.bossId,
                                speechState = speechState,
                                speechAvailable = viewModel.speechController.isAvailable,
                                rmsLevel = rmsLevel,
                                onBack = { navController.popBackStack() },
                                onSpeakText = { text -> viewModel.speakText(text) },
                                onStartListening = { viewModel.startSpeechRecognition() },
                                onStopListening = { viewModel.stopSpeechRecognition() },
                                onResetSpeech = { viewModel.resetSpeechRecognition() },
                                onCompleteBoss = { boss, score, passed ->
                                    viewModel.recordBossChallengeResult(boss, score, passed)
                                }
                            )
                        }

                        composable<SpeakReadyRoute.AvatarStudio> {
                            AvatarStudioScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSaveAvatar = { cfg -> viewModel.setAvatarConfig(cfg) }
                            )
                        }

                        composable<SpeakReadyRoute.Settings> {
                            SettingsScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSetUserName = { viewModel.setUserName(it) },
                                onSetLanguage = { viewModel.setLanguage(it) },
                                onSetEnglishVariant = { viewModel.setEnglishVariant(it) },
                                onSetProficiency = { viewModel.setProficiency(it) },
                                onSetDailyGoal = { viewModel.setDailyGoal(it) },
                                onSetThemeMode = { viewModel.setThemeMode(it) },
                                onSetAccentTheme = { viewModel.setAccentTheme(it) },
                                onSetUseDynamicColor = { viewModel.setUseDynamicColor(it) },
                                onSetUiExperienceMode = { viewModel.setUiExperienceMode(it) },
                                onSetReducedMotion = { viewModel.setReducedMotion(it) },
                                onSetRestDayRecovery = { viewModel.setRestDayRecovery(it) },
                                onSetTextSize = { viewModel.setTextSize(it) },
                                onSetSpeechSpeed = { viewModel.setSpeechSpeed(it) },
                                onSetSoundEffects = { viewModel.setSoundEffects(it) },
                                onUpdateReminder = { en, hr, min, freq -> viewModel.updateReminder(en, hr, min, freq) },
                                onSetAiConsent = { granted, deleteHistory -> viewModel.setAiConsent(granted, deleteHistory) },
                                onClearAiHistory = { viewModel.clearAiHistory() },
                                onClearLearningData = { viewModel.clearAllLearningData() },
                                onOpenInfo = { section -> navController.navigate(SpeakReadyRoute.InfoPage(section)) }
                            )
                        }

                        composable<SpeakReadyRoute.InfoPage> { entry ->
                            val args = entry.toRoute<SpeakReadyRoute.InfoPage>()
                            InfoPageScreen(
                                section = args.section,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
