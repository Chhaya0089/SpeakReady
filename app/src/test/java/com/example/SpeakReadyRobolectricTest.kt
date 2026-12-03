package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.database.SpeakReadyDatabase
import com.example.repositories.OfflineSpeakReadyRepository
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.SpeakReadyTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SpeakReadyRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: SpeakReadyDatabase
    private lateinit var repo: OfflineSpeakReadyRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SpeakReadyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = OfflineSpeakReadyRepository(db)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `room database seeds offline content and persists user progress`() = runBlocking {
        repo.ensureSeeded()
        val lessons = repo.observeLessons().first()
        val vocab = repo.observeVocabulary().first()
        val questions = repo.observeInterviewQuestions().first()
        val challenge = repo.observeChallengeDays().first()

        assertTrue(lessons.size >= 60)
        assertTrue(vocab.size >= 300)
        assertTrue(questions.size >= 50)
        assertEquals(30, challenge.size)

        val firstLesson = lessons.first()
        repo.completeLesson(firstLesson.id, firstLesson.title, 5)
        val updatedLessons = repo.observeLessons().first()
        assertTrue(updatedLessons.first { it.id == firstLesson.id }.isCompleted)

        val firstWord = vocab.first()
        repo.toggleVocabularyFavorite(firstWord.id, true)
        assertTrue(repo.observeFavoriteVocabulary().first().any { it.id == firstWord.id })

        repo.recordQuizResult("Daily Quiz", 10, 8)
        assertEquals(80, repo.observeQuizResults().first().first().scorePercent)

        repo.clearAllUserProgress()
        assertFalse(repo.observeLessons().first().any { it.isCompleted })
        assertTrue(repo.observePracticeLogs().first().isEmpty())
    }

    @Test
    fun `onboarding flow navigates across steps and triggers completion`() {
        var finished = false
        composeRule.setContent {
            SpeakReadyTheme {
                OnboardingScreen(
                    onFinishOnboarding = { _, _, _, _, _, _ ->
                        finished = true
                    }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Welcome to SpeakReady").assertIsDisplayed()

        // Advance through all 6 onboarding steps
        repeat(6) {
            composeRule.onNodeWithTag("onboarding_next_button").performClick()
            composeRule.waitForIdle()
        }
        assertTrue(finished)
    }

    @Test
    fun `home screen and dark mode render cleanly with localized labels`() {
        val sampleState = com.example.ui.MainDashboardState(
            settings = com.example.models.UserSettingsState(
                onboardingCompleted = true,
                userName = "Priya",
                nativeLanguage = com.example.models.AppLanguage.HINDI,
                themeMode = com.example.models.ThemeMode.DARK
            ),
            lessons = com.example.data.LessonSeedData.getAllLessons(),
            vocabulary = com.example.data.VocabularySeedPart1.getWords(),
            interviewQuestions = com.example.data.InterviewSeedData.getAllQuestions(),
            challengeDays = com.example.data.GrammarAndChallengeSeedData.getChallengeDays()
        )

        composeRule.setContent {
            SpeakReadyTheme(themeMode = com.example.models.ThemeMode.DARK) {
                com.example.ui.screens.HomeScreen(
                    state = sampleState,
                    onContinueLesson = {},
                    onOpenSpeakTab = {},
                    onOpenInterview = {},
                    onOpenRoleplay = {},
                    onOpenChallenge = {},
                    onOpenVocabulary = {},
                    onSpeakText = {},
                    onToggleFavoriteWord = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_continue_learning_button").assertIsDisplayed()
        // Hindi localized CTA label
        composeRule.onNodeWithText("सीखना जारी रखें").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_tool_speak"))
        composeRule.onNodeWithTag("home_tool_speak").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_tool_interview"))
        composeRule.onNodeWithTag("home_tool_interview").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_tool_roleplay"))
        composeRule.onNodeWithTag("home_tool_roleplay").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_tool_challenge"))
        composeRule.onNodeWithTag("home_tool_challenge").assertIsDisplayed()
    }
}
