package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiCompanionService
import com.example.data.BossChallengeData
import com.example.database.SpeakReadyDatabase
import com.example.domain.EvaluationEngine
import com.example.models.AiPersona
import com.example.models.AiScenario
import com.example.models.AppLanguage
import com.example.models.PracticeActivityType
import com.example.models.ProficiencyLevel
import com.example.repositories.OfflineSpeakReadyRepository
import com.example.speech.SpeechRecognitionState
import com.example.ui.MainDashboardState
import com.example.ui.screens.AiCompanionScreen
import com.example.ui.screens.BossChallengeScreen
import com.example.ui.screens.InterviewSimulatorScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SpeakingPracticeScreen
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
    fun `room database seeds offline content, deduplicates XP, and resets cleanly`() = runBlocking {
        repo.ensureSeeded()
        val lessons = repo.observeLessons().first()
        val vocab = repo.observeVocabulary().first()
        val questions = repo.observeInterviewQuestions().first()
        val challenge = repo.observeChallengeDays().first()
        val achievements = repo.observeAchievements().first()

        assertTrue(lessons.size >= 60)
        assertTrue(vocab.size >= 300)
        assertTrue(questions.size >= 50)
        assertEquals(30, challenge.size)
        assertEquals(12, achievements.size)

        val firstLesson = lessons.first()
        val firstXp = repo.completeLesson(firstLesson.id, firstLesson.title, 5)
        val duplicateXp = repo.completeLesson(firstLesson.id, firstLesson.title, 5)
        assertEquals(15, firstXp)
        assertEquals(0, duplicateXp)

        val firstWord = vocab.first()
        repo.toggleVocabularyFavorite(firstWord.id, true)
        assertTrue(repo.observeFavoriteVocabulary().first().any { it.id == firstWord.id })

        repo.recordVocabularyReview(firstWord.id, knewIt = true)
        val reviewedWord = repo.observeVocabulary().first().first { it.id == firstWord.id }
        assertEquals(1, reviewedWord.repetitionCount)
        assertEquals(1, reviewedWord.intervalDays)

        repo.recordQuizResult("Daily Quiz", 10, 8)
        assertEquals(80, repo.observeQuizResults().first().first().scorePercent)

        repo.clearAllUserProgress()
        assertFalse(repo.observeLessons().first().any { it.isCompleted })
        assertTrue(repo.observePracticeLogs().first().isEmpty())
        assertTrue(repo.observeXpEvents().first().isEmpty())
    }

    @Test
    fun `migration 1 to 2 preserves v1 vocabulary data and creates v2 tables`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_db"
        context.deleteDatabase(dbName)

        // Build exact Room v1 schema and seed 1 vocabulary row
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS lessons (id TEXT NOT NULL PRIMARY KEY, trackId TEXT NOT NULL, orderInTrack INTEGER NOT NULL, title TEXT NOT NULL, objective TEXT NOT NULL, englishSentence TEXT NOT NULL, hindiTranslation TEXT NOT NULL, gujaratiTranslation TEXT NOT NULL, explanation TEXT NOT NULL, conversationSpeakerA TEXT NOT NULL, conversationSpeakerB TEXT NOT NULL, practicePrompt TEXT NOT NULL, quizQuestion TEXT NOT NULL, quizOptionA TEXT NOT NULL, quizOptionB TEXT NOT NULL, quizOptionC TEXT NOT NULL, quizOptionD TEXT NOT NULL, quizCorrectIndex INTEGER NOT NULL, quizExplanation TEXT NOT NULL, estimatedMinutes INTEGER NOT NULL, isCompleted INTEGER NOT NULL, completedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS vocabulary (id TEXT NOT NULL PRIMARY KEY, word TEXT NOT NULL, phonetic TEXT NOT NULL, partOfSpeech TEXT NOT NULL, meaning TEXT NOT NULL, hindiTranslation TEXT NOT NULL, gujaratiTranslation TEXT NOT NULL, exampleSentence TEXT NOT NULL, synonyms TEXT NOT NULL, relatedWords TEXT NOT NULL, categoryId TEXT NOT NULL, isFavorite INTEGER NOT NULL, isLearned INTEGER NOT NULL, difficultyScore INTEGER NOT NULL, lastReviewedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS saved_sentences (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, englishText TEXT NOT NULL, hindiNote TEXT NOT NULL, gujaratiNote TEXT NOT NULL, sourceLabel TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS interview_questions (id TEXT NOT NULL PRIMARY KEY, categoryId TEXT NOT NULL, question TEXT NOT NULL, hindiExplanation TEXT NOT NULL, gujaratiExplanation TEXT NOT NULL, exampleAnswer TEXT NOT NULL, keyVocabulary TEXT NOT NULL, improvementTips TEXT NOT NULL, practiceCount INTEGER NOT NULL, bestScore INTEGER NOT NULL, lastPracticedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS grammar_lessons (id TEXT NOT NULL PRIMARY KEY, topicTitle TEXT NOT NULL, summaryEnglish TEXT NOT NULL, summaryHindi TEXT NOT NULL, summaryGujarati TEXT NOT NULL, keyRule TEXT NOT NULL, correctExample TEXT NOT NULL, commonMistake TEXT NOT NULL, isCompleted INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS grammar_quizzes (id TEXT NOT NULL PRIMARY KEY, grammarLessonId TEXT NOT NULL, format TEXT NOT NULL, prompt TEXT NOT NULL, optionA TEXT NOT NULL, optionB TEXT NOT NULL, optionC TEXT NOT NULL, optionD TEXT NOT NULL, correctAnswer TEXT NOT NULL, explanation TEXT NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS challenge_days (dayNumber INTEGER NOT NULL PRIMARY KEY, title TEXT NOT NULL, lessonTopic TEXT NOT NULL, lessonSentence TEXT NOT NULL, vocabWord TEXT NOT NULL, vocabMeaning TEXT NOT NULL, speakingPrompt TEXT NOT NULL, grammarTip TEXT NOT NULL, quizQuestion TEXT NOT NULL, quizOptionA TEXT NOT NULL, quizOptionB TEXT NOT NULL, quizOptionC TEXT NOT NULL, quizCorrectIndex INTEGER NOT NULL, quizExplanation TEXT NOT NULL, rewardBadge TEXT NOT NULL, isCompleted INTEGER NOT NULL, completedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS practice_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityType TEXT NOT NULL, title TEXT NOT NULL, dateKey TEXT NOT NULL, durationMinutes INTEGER NOT NULL, scorePercent INTEGER, feedbackSummary TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS quiz_results (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, quizTitle TEXT NOT NULL, totalQuestions INTEGER NOT NULL, correctCount INTEGER NOT NULL, scorePercent INTEGER NOT NULL, dateKey TEXT NOT NULL, createdAt INTEGER NOT NULL)")

                    db.execSQL(
                        "INSERT INTO vocabulary VALUES ('v_legacy', 'Confident', '/ˈkɒnfɪdənt/', 'Adjective', 'Feeling sure', 'आत्मविश्वासी', 'આત્મવિશ્વાસુ', 'She feels confident.', 'assured', 'poised', 'everyday', 1, 1, 0, 1700000000000)"
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        val v1Helper = FrameworkSQLiteOpenHelperFactory().create(config)
        v1Helper.writableDatabase.close()
        v1Helper.close()

        val migratedDb = Room.databaseBuilder(context, SpeakReadyDatabase::class.java, dbName)
            .addMigrations(
                SpeakReadyDatabase.MIGRATION_1_2,
                SpeakReadyDatabase.MIGRATION_2_3,
                SpeakReadyDatabase.MIGRATION_3_4,
                SpeakReadyDatabase.MIGRATION_4_5
            )
            .allowMainThreadQueries()
            .build()

        val words = migratedDb.vocabularyDao().observeAllVocabulary().first()
        assertEquals(1, words.size)
        assertEquals("Confident", words.first().word)
        assertTrue(words.first().isFavorite)
        assertEquals(1, words.first().intervalDays)

        val inserted = migratedDb.gamificationDao().insertXpEventIfNew(
            com.example.database.XpEventEntity(
                sourceKey = "migration_test",
                activityType = PracticeActivityType.LESSON.name,
                xpAmount = 15,
                dateKey = "2026-12-03"
            )
        )
        assertTrue(inserted > 0L)
        migratedDb.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `ai companion enforces explicit consent and daily quota gates`() = runBlocking {
        val noConsent = AiCompanionService.evaluateConversationTurn(
            userMessage = "Good morning, I am ready for my interview.",
            persona = AiPersona.INTERVIEW,
            scenario = AiScenario.INTERVIEW,
            proficiency = ProficiencyLevel.INTERMEDIATE,
            nativeLanguage = AppLanguage.ENGLISH,
            consentGranted = false,
            quotaUsedToday = 0
        )
        assertTrue(noConsent.isFailure)
        assertTrue(noConsent.exceptionOrNull()?.message.orEmpty().contains("Consent required"))

        val overQuota = AiCompanionService.evaluateConversationTurn(
            userMessage = "Good morning, I am ready.",
            persona = AiPersona.FRIENDLY,
            scenario = AiScenario.EVERYDAY,
            proficiency = ProficiencyLevel.BEGINNER,
            nativeLanguage = AppLanguage.HINDI,
            consentGranted = true,
            quotaUsedToday = AiCompanionService.MAX_DAILY_TURNS
        )
        assertTrue(overQuota.isFailure)
        assertTrue(overQuota.exceptionOrNull()?.message.orEmpty().contains("Daily limit reached"))
    }

    @Test
    fun `onboarding flow navigates across 4 steps and triggers completion`() {
        var finished = false
        composeRule.setContent {
            SpeakReadyTheme {
                OnboardingScreen(
                    onFinishOnboarding = { _, _, _, _, _, _, _ ->
                        finished = true
                    }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Welcome to SpeakReady").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_language_coverage_card").assertIsDisplayed()

        repeat(3) {
            composeRule.onNodeWithTag("onboarding_next_button").performClick()
            composeRule.waitForIdle()
        }
        assertTrue(finished)
    }

    @Test
    fun `onboarding quick start lets beginners skip setup immediately`() {
        var finished = false
        composeRule.setContent {
            SpeakReadyTheme {
                OnboardingScreen(
                    onFinishOnboarding = { _, _, _, _, _, _, _ ->
                        finished = true
                    }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_skip_button").performClick()
        composeRule.waitForIdle()
        assertTrue(finished)
    }

    @Test
    fun `home screen and dark mode render beginner-first core skills and expandable tools cleanly`() {
        val sampleState = MainDashboardState(
            settings = com.example.models.UserSettingsState(
                onboardingCompleted = true,
                userName = "Priya",
                nativeLanguage = AppLanguage.HINDI,
                learnerExperienceMode = com.example.models.LearnerExperienceMode.BEGINNER,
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
        composeRule.onNodeWithText("आज का अभ्यास शुरू करें").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_tool_reading"))
        composeRule.onNodeWithTag("home_tool_reading").assertIsDisplayed()
        composeRule.onNodeWithTag("home_tool_writing").assertIsDisplayed()
        composeRule.onNodeWithTag("home_tool_listening").assertIsDisplayed()
        composeRule.onNodeWithTag("home_tool_speak").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_more_tools_toggle"))
        composeRule.onNodeWithTag("home_more_tools_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_tool_arcade"))
        composeRule.onNodeWithTag("home_tool_arcade").assertIsDisplayed()
        composeRule.onNodeWithTag("home_tool_translator").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_tool_interview"))
        composeRule.onNodeWithTag("home_tool_interview").assertIsDisplayed()
        composeRule.onNodeWithTag("home_tool_roleplay").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_tool_vocab"))
        composeRule.onNodeWithTag("home_tool_vocab").assertIsDisplayed()
        composeRule.onNodeWithTag("home_tool_grammar").assertIsDisplayed()
    }

    @Test
    fun `speaking screen renders word comparison chips cleanly`() {
        val lessons = com.example.data.LessonSeedData.getAllLessons()
        val sampleState = MainDashboardState(
            lessons = lessons,
            isSettingsLoaded = true
        )
        val comparison = EvaluationEngine.compareSpokenSentence(
            expected = lessons.first().englishSentence,
            spoken = lessons.first().englishSentence
        )

        composeRule.setContent {
            SpeakReadyTheme {
                SpeakingPracticeScreen(
                    state = sampleState,
                    isTtsSpeaking = false,
                    speechState = SpeechRecognitionState.Idle,
                    speechAvailable = false,
                    lastComparison = comparison,
                    onSpeakText = { _, _ -> },
                    onStopAudio = {},
                    onStartListening = {},
                    onStopListening = {},
                    onResetSpeech = {},
                    onEvaluateSpeaking = { _, _, _ -> },
                    onClearEvaluation = {},
                    onSaveSentence = { _, _, _, _ -> },
                    onOpenInterview = {},
                    onOpenRoleplay = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Speaking Studio").assertIsDisplayed()
        composeRule.onNodeWithTag("speaking_lazy_column").performScrollToNode(hasTestTag("speaking_comparison_card"))
        composeRule.onNodeWithText("Ordered Word Coverage: ${comparison.orderedCoveragePercent}%").assertIsDisplayed()
    }

    @Test
    fun `interview screen renders STAR guide and mock timer cleanly`() {
        val questions = com.example.data.InterviewSeedData.getAllQuestions()
        val sampleState = MainDashboardState(
            interviewQuestions = questions,
            bonusMockUnlocked = true,
            isSettingsLoaded = true
        )

        composeRule.setContent {
            SpeakReadyTheme {
                InterviewSimulatorScreen(
                    state = sampleState,
                    isTtsSpeaking = false,
                    speechState = SpeechRecognitionState.Idle,
                    speechAvailable = false,
                    lastEvaluation = null,
                    onBack = {},
                    onSpeakText = { _, _ -> },
                    onStopAudio = {},
                    onStartListening = {},
                    onStopListening = {},
                    onResetSpeech = {},
                    onEvaluateAnswer = { _, _ -> },
                    onClearEvaluation = {},
                    onUnlockBonusRound = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("STAR Answer Framework Guide").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Timed Mock (Bonus Unlocked): 60s").assertIsDisplayed()
    }

    @Test
    fun `progress, boss challenge, and ai companion screens render cleanly`() {
        val sampleState = MainDashboardState(
            bossChallenges = BossChallengeData.getAllBossChallenges(),
            achievements = com.example.domain.GamificationEngine.seedAchievements(),
            isSettingsLoaded = true
        )

        composeRule.setContent {
            SpeakReadyTheme {
                ProgressScreen(state = sampleState)
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("skill_mastery_card").assertIsDisplayed()
    }

    @Test
    fun `boss challenge and ai companion screens display key elements`() {
        val sampleState = MainDashboardState(
            bossChallenges = BossChallengeData.getAllBossChallenges(),
            isSettingsLoaded = true
        )
        composeRule.setContent {
            SpeakReadyTheme {
                BossChallengeScreen(
                    state = sampleState,
                    speechState = SpeechRecognitionState.Idle,
                    speechAvailable = false,
                    rmsLevel = 0f,
                    onBack = {},
                    onSpeakText = {},
                    onStartListening = {},
                    onStopListening = {},
                    onResetSpeech = {},
                    onCompleteBoss = { _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Everyday English Boss").assertIsDisplayed()
    }

    @Test
    fun `ai companion screen renders consent gate cleanly`() {
        val sampleState = MainDashboardState(isSettingsLoaded = true)
        composeRule.setContent {
            SpeakReadyTheme {
                AiCompanionScreen(
                    state = sampleState,
                    aiUiState = com.example.ui.AiChatUiState.Idle,
                    speechState = SpeechRecognitionState.Idle,
                    speechAvailable = false,
                    rmsLevel = 0f,
                    onBack = {},
                    onSpeakText = {},
                    onStartListening = {},
                    onStopListening = {},
                    onSetAiConsent = { _, _ -> },
                    onSendTurn = { _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("AI Conversation Companion").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_consent_switch").assertIsDisplayed()
    }

    @Test
    fun `notification monochrome icon and localized reminder strings resolve cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val drawable = androidx.core.content.ContextCompat.getDrawable(
            context,
            R.drawable.ic_notification_speakready
        )
        assertTrue(drawable != null)
        AppLanguage.entries.forEach { lang ->
            val strings = com.example.localization.AppLocalizations.forLanguage(lang)
            assertTrue(strings.reminderChannelName.isNotBlank())
            assertTrue(strings.reminderBodyText.isNotBlank())
        }
    }

    @Test
    fun `speech input panel gates submit while partial or processing and enables on final transcript`() {
        composeRule.setContent {
            SpeakReadyTheme {
                com.example.ui.components.SpeechInputPanel(
                    speechState = SpeechRecognitionState.PartialTranscript("hello"),
                    speechAvailable = true,
                    typedInput = "hello",
                    onTypedInputChange = {},
                    onStartListening = {},
                    onStopListening = {},
                    onSubmitAnswer = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("speech_partial_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("submit_speaking_button").assertIsNotEnabled()
    }
}
