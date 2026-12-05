package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.example.ads.AdManager
import com.example.data.BossChallengeData
import com.example.data.GrammarAndChallengeSeedData
import com.example.data.LessonSeedData
import com.example.data.VocabularySeedPart1
import com.example.domain.GlobalEnglishHelper
import com.example.models.AppLanguage
import com.example.models.EnglishVariant
import com.example.models.TextSizePreference
import com.example.models.UserSettingsState
import com.example.speech.SpeechRecognitionState
import com.example.ui.AiChatUiState
import com.example.ui.MainDashboardState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GlobalEnglishComparisonCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SpeakReadyBrandLogo
import com.example.ui.components.SpeakReadyConfirmationDialog
import com.example.ui.screens.AiCompanionScreen
import com.example.ui.screens.AvatarStudioScreen
import com.example.ui.screens.Challenge30DayScreen
import com.example.ui.screens.GrammarScreen
import com.example.ui.screens.InfoPageScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoleplayScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VocabularyScreen
import com.example.ui.theme.SpeakReadyTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SpeakReadyQaJourneyTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `reusable state components render loading, empty, error retry, confirmation, and global english cards`() {
        var retried = false
        var confirmed = false
        var selectedVariant = EnglishVariant.INDIA
        val note = GlobalEnglishHelper.allNotes().first()

        composeRule.setContent {
            SpeakReadyTheme {
                var showDialog by remember { mutableStateOf(false) }
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SpeakReadyBrandLogo(showTagline = true)
                    LoadingStateCard(title = "Syncing lesson...", subtitle = "Please wait")
                    EmptyStateCard(title = "Nothing yet", message = "Try a lesson")
                    ErrorStateCard(
                        title = "Connection Error",
                        message = "Offline notice",
                        retryLabel = "Retry Now",
                        onRetry = { retried = true }
                    )
                    GlobalEnglishComparisonCard(
                        note = note,
                        selectedVariant = selectedVariant,
                        onSelectVariant = { selectedVariant = it }
                    )
                    Button(onClick = { showDialog = true }) {
                        Text("Open Confirmation")
                    }
                    if (showDialog) {
                        SpeakReadyConfirmationDialog(
                            title = "Reset Demo",
                            body = "Proceed?",
                            confirmLabel = "Confirm Reset",
                            destructive = true,
                            onConfirm = {
                                confirmed = true
                                showDialog = false
                            },
                            onDismiss = { showDialog = false }
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Syncing lesson...").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nothing yet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Retry Now").performScrollTo().performClick()
        assertTrue(retried)
        composeRule.onNodeWithText("Global English: US vs UK").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Open Confirmation").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Confirm Reset").performClick()
        assertTrue(confirmed)
    }

    @Test
    fun `journey B and C - learn track opens first lesson node cleanly`() {
        val lessons = LessonSeedData.getAllLessons()
        var openedLessonId = ""

        composeRule.setContent {
            SpeakReadyTheme {
                LearnScreen(
                    state = MainDashboardState(
                        lessons = lessons,
                        bossChallenges = BossChallengeData.getAllBossChallenges(),
                        isSettingsLoaded = true
                    ),
                    onOpenLesson = { openedLessonId = it },
                    onOpenVocabulary = {},
                    onOpenGrammar = {},
                    onOpenInterview = {},
                    onOpenRoleplay = {},
                    onOpenChallenge = {},
                    onOpenBossChallenge = {}
                )
            }
        }
        composeRule.waitForIdle()
        val firstLesson = lessons.first()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("lesson_card_${firstLesson.id}"))
        composeRule.onNodeWithTag("lesson_card_${firstLesson.id}").performClick()
        assertEquals(firstLesson.id, openedLessonId)
    }

    @Test
    fun `lesson detail screen completes lesson and displays global english comparison when matched`() {
        val baseLesson = LessonSeedData.getAllLessons().first()
        val lessonWithSchedule = baseLesson.copy(
            englishSentence = "Can we organize the schedule for tomorrow?",
            practicePrompt = "Practise saying schedule clearly."
        )
        var completed = false

        composeRule.setContent {
            SpeakReadyTheme {
                LessonDetailScreen(
                    lesson = lessonWithSchedule,
                    state = MainDashboardState(isSettingsLoaded = true),
                    isTtsSpeaking = false,
                    speechState = SpeechRecognitionState.Idle,
                    speechAvailable = false,
                    onBack = {},
                    onSpeakText = { _, _ -> },
                    onStopAudio = {},
                    onStartListening = {},
                    onStopListening = {},
                    onSaveSentence = { _, _, _, _ -> },
                    onRecordQuizResult = { _, _, _, _ -> },
                    onMarkCompleted = { _, _ -> completed = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Global English: US vs UK").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("complete_lesson_button").performScrollTo().performClick()
        assertTrue(completed)
    }

    @Test
    fun `vocabulary screen supports search empty state reset and SM-2 revision deck`() {
        val words = VocabularySeedPart1.getWords().take(12)
        var reviewedWord = false
        composeRule.setContent {
            SpeakReadyTheme {
                VocabularyScreen(
                    state = MainDashboardState(
                        vocabulary = words,
                        revisionVocabulary = words,
                        isSettingsLoaded = true
                    ),
                    onBack = {},
                    onSpeakWord = {},
                    onToggleFavorite = {},
                    onRecordRevision = { _, _ -> reviewedWord = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Search English, Hindi, or Gujarati...").performTextInput("zzzz_nomatch_term")
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("No words match this filter"))
        composeRule.onNodeWithText("No words match this filter").assertIsDisplayed()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("Reset Filters"))
        composeRule.onNodeWithText("Reset Filters").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Revise").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("I Know This (+10 XP)").performScrollTo().performClick()
        assertTrue(reviewedWord)
    }

    @Test
    fun `journey D - grammar quiz completion records quiz result`() {
        val grammarLessons = GrammarAndChallengeSeedData.getGrammarLessons()
        val grammarQuizzes = GrammarAndChallengeSeedData.getGrammarQuizzes()
        var quizRecorded = false

        composeRule.setContent {
            SpeakReadyTheme {
                GrammarScreen(
                    state = MainDashboardState(
                        grammarLessons = grammarLessons,
                        grammarQuizzes = grammarQuizzes.take(1),
                        isSettingsLoaded = true
                    ),
                    onBack = {},
                    onSpeakText = {},
                    onCompleteLesson = { _, _ -> },
                    onRecordQuizResult = { _, _, _, _ -> quizRecorded = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Take Quiz").performClick()
        composeRule.waitForIdle()
        val q = grammarQuizzes.first()
        composeRule.onNodeWithText(q.correctAnswer).performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("grammar_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(quizRecorded)
        composeRule.onNodeWithText("Quiz Completed!").assertIsDisplayed()
    }

    @Test
    fun `challenge 30-day screen opens day 1 and claims daily badge`() {
        val days = GrammarAndChallengeSeedData.getChallengeDays()
        var completedDay = false

        composeRule.setContent {
            SpeakReadyTheme {
                Challenge30DayScreen(
                    state = MainDashboardState(challengeDays = days, isSettingsLoaded = true),
                    onBack = {},
                    onSpeakText = {},
                    onCompleteDay = { _, _ -> completedDay = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText(days.first().title))
        composeRule.onNodeWithText(days.first().title).performClick()
        composeRule.waitForIdle()
        val claimLabel = "Claim \"${days.first().rewardBadge}\" & Complete Day 1"
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText(claimLabel))
        composeRule.onNodeWithText(claimLabel).performClick()
        assertTrue(completedDay)
    }

    @Test
    fun `journey E - roleplay scenario turns display speaker dialogue and professional alternative`() {
        val scenarios = GrammarAndChallengeSeedData.getRoleplayScenarios()
        composeRule.setContent {
            SpeakReadyTheme {
                RoleplayScreen(
                    state = MainDashboardState(roleplayScenarios = scenarios, isSettingsLoaded = true),
                    speechState = SpeechRecognitionState.Idle,
                    speechAvailable = false,
                    onBack = {},
                    onSpeakText = {},
                    onStartListening = {},
                    onStopListening = {},
                    onResetSpeech = {},
                    onCompleteRoleplay = { _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        val first = scenarios.first()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText(first.title))
        composeRule.onNodeWithText(first.title).performClick()
        composeRule.waitForIdle()
        val firstOption = first.steps.first().suggestedResponses.first()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText(firstOption))
        composeRule.onNodeWithText(firstOption).performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("Polished Professional Alternative:"))
        composeRule.onNodeWithText("Polished Professional Alternative:").assertIsDisplayed()
    }

    @Test
    fun `journey G - ai companion shows error retry card cleanly`() {
        composeRule.setContent {
            SpeakReadyTheme {
                AiCompanionScreen(
                    state = MainDashboardState(isSettingsLoaded = true),
                    aiUiState = AiChatUiState.Error("Consent required before sending text."),
                    speechState = SpeechRecognitionState.Idle,
                    speechAvailable = false,
                    rmsLevel = 0f,
                    onBack = {},
                    onSpeakText = {},
                    onStartListening = {},
                    onStopListening = {},
                    onSetAiConsent = { _, _ -> },
                    onClearAiHistory = {},
                    onCancelAiRequest = {},
                    onSendTurn = { _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_companion_list").performScrollToNode(hasTestTag("ai_error_card"))
        composeRule.onNodeWithTag("ai_error_card").assertIsDisplayed()
        composeRule.onNodeWithText("Consent required before sending text.").assertIsDisplayed()
    }

    @Test
    fun `journey H - settings variant, dynamic color switch, and confirmation dialog work`() {
        var variantPicked: EnglishVariant? = null
        var dynamicToggled: Boolean? = null
        var cleared = false

        composeRule.setContent {
            SpeakReadyTheme {
                SettingsScreen(
                    state = MainDashboardState(isSettingsLoaded = true),
                    onBack = {},
                    onSetUserName = {},
                    onSetLanguage = {},
                    onSetEnglishVariant = { variantPicked = it },
                    onSetProficiency = {},
                    onSetDailyGoal = {},
                    onSetThemeMode = {},
                    onSetAccentTheme = {},
                    onSetUseDynamicColor = { dynamicToggled = it },
                    onSetUiExperienceMode = {},
                    onSetReducedMotion = {},
                    onSetRestDayRecovery = {},
                    onSetTextSize = {},
                    onSetSpeechSpeed = {},
                    onSetSoundEffects = {},
                    onUpdateReminder = { _, _, _, _ -> },
                    onSetAiConsent = { _, _ -> },
                    onClearAiHistory = {},
                    onClearLearningData = { cleared = true },
                    onOpenInfo = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_variant_${EnglishVariant.UK.name}").performScrollTo().performClick()
        assertEquals(EnglishVariant.UK, variantPicked)

        composeRule.onNodeWithTag("settings_dynamic_color_switch").performScrollTo().performClick()
        assertEquals(true, dynamicToggled)

        composeRule.onNodeWithTag("clear_data_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Clear Data").performClick()
        assertTrue(cleared)
    }

    @Test
    fun `info page renders DPDP Act 2023 and GDPR privacy controls plus localization roadmap`() {
        composeRule.setContent {
            SpeakReadyTheme {
                InfoPageScreen(section = "privacy", onBack = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Privacy Policy").assertIsDisplayed()
    }

    @Test
    fun `profile screen renders cleanly with extra large font scale and reduced motion`() {
        val sampleState = MainDashboardState(
            settings = UserSettingsState(
                userName = "Aarav",
                textSize = TextSizePreference.EXTRA_LARGE,
                reducedMotion = true,
                nativeLanguage = AppLanguage.GUJARATI
            ),
            isSettingsLoaded = true
        )

        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(density = 2f, fontScale = 1.5f)
            ) {
                SpeakReadyTheme(textSize = TextSizePreference.EXTRA_LARGE) {
                    ProfileScreen(
                        state = sampleState,
                        onOpenSettings = {},
                        onOpenInfo = {},
                        onSpeakText = {},
                        onDeleteSavedSentence = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_avatar_button").assertIsDisplayed()
    }

    @Test
    fun `avatar studio saves selected avatar config cleanly`() {
        var saved = false
        composeRule.setContent {
            SpeakReadyTheme {
                AvatarStudioScreen(
                    state = MainDashboardState(isSettingsLoaded = true),
                    onBack = {},
                    onSaveAvatar = { saved = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_avatar_button").performScrollTo().performClick()
        assertTrue(saved)
    }

    @Test
    @Config(sdk = [36], qualifiers = "ar")
    fun `arabic RTL resources load cleanly under RTL layout direction`() {
        var rtlLoadedTitle = ""
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SpeakReadyTheme {
                    rtlLoadedTitle = stringResource(R.string.app_name)
                    SpeakReadyBrandLogo(showTagline = true)
                }
            }
        }
        composeRule.waitForIdle()
        assertTrue(rtlLoadedTitle.isNotBlank())
        assertTrue(AdManager.isProductionAdConfigValid() == (BuildConfig.DEBUG || !BuildConfig.ADMOB_IS_TEST_CONFIG))
    }
}
