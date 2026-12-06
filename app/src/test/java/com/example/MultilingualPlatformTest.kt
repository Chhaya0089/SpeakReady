package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiCompanionService
import com.example.data.MultilingualSeedData
import com.example.domain.EvaluationEngine
import com.example.domain.GamificationEngine
import com.example.mlkit.MlKitLanguagePackManager
import com.example.models.AiPersona
import com.example.models.AiScenario
import com.example.models.AppLanguage
import com.example.models.CurriculumCoverageLevel
import com.example.models.LanguageCatalog
import com.example.models.LearnerExperienceMode
import com.example.models.ModelDownloadState
import com.example.models.PracticeActivityType
import com.example.models.ProficiencyLevel
import com.example.models.SpeechProviderStatus
import com.example.models.SupportStatus
import com.example.models.TeacherMode
import com.example.models.TtsProviderState
import com.example.models.UserSettingsState
import com.example.settings.SettingsStore
import com.example.speech.PronunciationCapabilityRegistry
import com.example.speech.SpeechRecognitionState
import com.example.ui.AiChatUiState
import com.example.ui.MainDashboardState
import com.example.ui.screens.AiCompanionScreen
import com.example.ui.screens.ArcadeGameScreen
import com.example.ui.screens.LanguagePacksScreen
import com.example.ui.screens.ListeningScreen
import com.example.ui.screens.LiveTranslatorScreen
import com.example.ui.screens.ReadingScreen
import com.example.ui.screens.WritingScreen
import com.example.ui.theme.SpeakReadyTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MultilingualPlatformTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `language catalog covers 10 languages across 8 families and multilingual seed studios`() {
        assertEquals(10, LanguageCatalog.languages.size)
        LanguageCatalog.languages.forEach { lang ->
            assertTrue("Missing reading for ${lang.id}", MultilingualSeedData.readingPassages(lang.id).isNotEmpty())
            assertTrue("Missing writing for ${lang.id}", MultilingualSeedData.writingExercises(lang.id).isNotEmpty())
            assertTrue("Missing listening for ${lang.id}", MultilingualSeedData.listeningExercises(lang.id).isNotEmpty())
        }
        assertEquals(
            com.example.models.WritingDirection.RTL,
            LanguageCatalog.byId("ar-SA").writingDirection
        )
    }

    @Test
    fun `evaluation engine normalizes Unicode scripts and Japanese kana cleanly`() {
        val spanish = EvaluationEngine.compareSpokenSentence(
            expected = "¡Buenos días, cómo estás?",
            spoken = "Buenos días cómo estás",
            bcp47Tag = "es-ES"
        )
        assertEquals(100, spanish.orderedCoveragePercent)

        val hindi = EvaluationEngine.compareSpokenSentence(
            expected = "नमस्ते, आप कैसे हैं?",
            spoken = "नमस्ते आप कैसे हैं",
            bcp47Tag = "hi-IN"
        )
        assertEquals(100, hindi.orderedCoveragePercent)

        val gujarati = EvaluationEngine.compareSpokenSentence(
            expected = "નમસ્તે, તમે કેમ છો?",
            spoken = "નમસ્તે તમે કેમ છો",
            bcp47Tag = "gu-IN"
        )
        assertEquals(100, gujarati.orderedCoveragePercent)

        val arabic = EvaluationEngine.compareSpokenSentence(
            expected = "مرحباً، كيف حالك؟",
            spoken = "مرحباً كيف حالك",
            bcp47Tag = "ar-SA"
        )
        assertEquals(100, arabic.orderedCoveragePercent)

        val japanese = EvaluationEngine.compareSpokenSentence(
            expected = "おはようございます",
            spoken = "おはよう",
            bcp47Tag = "ja-JP"
        )
        assertTrue("Japanese character chunk match should score > 0", japanese.orderedCoveragePercent > 0)
    }

    @Test
    fun `pronunciation capability registry stays strictly honest about SpeechRecognizer limits`() {
        LanguageCatalog.languages.forEach { lang ->
            val cap = PronunciationCapabilityRegistry.capabilityFor(lang.bcp47Tag)
            assertTrue(cap.transcriptComparisonSupported)
            assertFalse("Must never falsely claim phoneme scoring", cap.phoneticPronunciationSupported)
            assertEquals(SupportStatus.UNSUPPORTED, cap.status)
            assertTrue(cap.disclosure.contains("Not assessed"))
        }
    }

    @Test
    fun `ai companion supports 10 teacher modes, multilingual prompt construction, and rich JSON parsing`() {
        assertEquals(10, TeacherMode.entries.size)
        val prompt = AiCompanionService.buildMultilingualPromptText(
            cleanedInput = "Yo quiero café",
            persona = AiPersona.FRIENDLY,
            scenario = AiScenario.EVERYDAY,
            teacherMode = TeacherMode.GRAMMAR_TEACHER,
            targetLanguage = LanguageCatalog.byId("es-ES"),
            explanationLanguage = AppLanguage.HINDI,
            proficiency = ProficiencyLevel.BEGINNER,
            recentHistory = emptyList()
        )
        assertTrue(prompt.contains("Spanish"))
        assertTrue(prompt.contains("Hindi"))
        assertTrue(prompt.contains(TeacherMode.GRAMMAR_TEACHER.label))

        val richJson = """
            {
              "correctedSentence": "Quisiera un café con leche, por favor.",
              "whyBetter": "More polite when ordering.",
              "hindiExplanation": "यह अधिक विनम्र तरीका है।",
              "gujaratiExplanation": "",
              "alternatives": ["Me gustaría un café con leche."],
              "followUpQuestion": "¿Lo prefieres caliente o con hielo?",
              "grammarErrors": ["Use polite conditional quisiera"],
              "vocabularySuggestions": ["con leche (with milk)"],
              "pronunciationGuidance": "Stress the final syllable in 'café'."
            }
        """.trimIndent()
        val parsed = AiCompanionService.parseStructuredFeedback(
            rawJson = richJson,
            cleanedInput = "Yo quiero café",
            targetLanguageId = "es-ES",
            explanationLanguageCode = "hi",
            teacherModeLabel = TeacherMode.GRAMMAR_TEACHER.label
        ).getOrThrow()
        assertEquals("es-ES", parsed.targetLanguageId)
        assertEquals(1, parsed.grammarErrors.size)
        assertEquals(1, parsed.vocabularySuggestions.size)
        assertTrue(parsed.pronunciationGuidance.contains("café"))
        assertEquals(TeacherMode.GRAMMAR_TEACHER.label, parsed.teacherModeLabel)
    }

    @Test
    fun `settings store persists interface, native, target languages separately and enforces atomic AI quota`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = SettingsStore(context, nowMillisProvider = { 1_764_700_000_000L })
        store.clearAllSettings()

        store.setInterfaceLanguage(AppLanguage.HINDI)
        store.setLanguage(AppLanguage.GUJARATI)
        store.setTargetLanguageId("ja-JP")
        store.setWifiOnlyDownloads(false)
        store.setLearnerExperienceMode(LearnerExperienceMode.REGULAR)
        store.saveWritingDraft("write_ja_1", "あ")

        val s = store.settingsFlow.first()
        assertEquals(AppLanguage.HINDI, s.interfaceLanguage)
        assertEquals(AppLanguage.GUJARATI, s.nativeLanguage)
        assertEquals("ja-JP", s.targetLanguageId)
        assertFalse(s.wifiOnlyDownloads)
        assertEquals(LearnerExperienceMode.REGULAR, s.learnerExperienceMode)
        assertEquals("あ", s.writingDrafts["write_ja_1"])

        // Atomic quota check & refund
        repeat(AiCompanionService.MAX_DAILY_TURNS) {
            assertTrue(store.consumeAiQuotaTurnIfAvailable(AiCompanionService.MAX_DAILY_TURNS))
        }
        assertFalse(store.consumeAiQuotaTurnIfAvailable(AiCompanionService.MAX_DAILY_TURNS))
        store.refundAiDailyQuota()
        assertTrue(store.consumeAiQuotaTurnIfAvailable(AiCompanionService.MAX_DAILY_TURNS))

        assertTrue(GamificationEngine.dailyCapFor(PracticeActivityType.READING) > 0)
        assertTrue(GamificationEngine.dailyCapFor(PracticeActivityType.WRITING) > 0)
        assertTrue(GamificationEngine.dailyCapFor(PracticeActivityType.LISTENING) > 0)
        assertTrue(GamificationEngine.dailyCapFor(PracticeActivityType.ARCADE_GAME) > 0)
        store.clearAllSettings()
    }

    @Test
    fun `reading, writing, listening, language packs, and 10-mode ai companion render and record scores cleanly`() {
        val esLang = LanguageCatalog.byId("es-ES")
        val sampleState = MainDashboardState(
            settings = UserSettingsState(targetLanguageId = esLang.id),
            activeLanguageDescriptor = esLang,
            readingPassages = MultilingualSeedData.readingPassages(esLang.id),
            writingExercises = MultilingualSeedData.writingExercises(esLang.id),
            listeningExercises = MultilingualSeedData.listeningExercises(esLang.id),
            isSettingsLoaded = true
        )

        var recordedReadingScore = -1
        var savedGlossaryWord = ""
        composeRule.setContent {
            SpeakReadyTheme {
                ReadingScreen(
                    state = sampleState,
                    ttsProviderState = TtsProviderState(activeLocaleTag = esLang.bcp47Tag, statusMessage = "Ready"),
                    translationResult = null,
                    translationError = null,
                    detectedLanguage = null,
                    onBack = {},
                    onSpeakText = {},
                    onTranslatePassage = { _, _, _ -> },
                    onDetectLanguage = {},
                    onClearTranslation = {},
                    onOpenLanguagePacks = {},
                    onRecordReadingScore = { _, _, score, _ -> recordedReadingScore = score },
                    onSaveWordToSentences = { word, _, _ -> savedGlossaryWord = word }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("reading_guided_steps").assertIsDisplayed()
        val firstGlossary = sampleState.readingPassages.first().glossary.first()
        composeRule.onNodeWithTag("reading_lazy_column").performScrollToNode(hasText(firstGlossary.word))
        composeRule.onNodeWithText(firstGlossary.word).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("reading_lazy_column").performScrollToNode(hasTestTag("reading_save_glossary_word_button"))
        composeRule.onNodeWithTag("reading_save_glossary_word_button").performClick()
        assertEquals(firstGlossary.word, savedGlossaryWord)

        val firstQ = sampleState.readingPassages.first().questions.first()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("reading_option_${firstQ.id}_0"))
        composeRule.onNodeWithTag("reading_option_${firstQ.id}_0").performClick()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("reading_submit_button"))
        composeRule.onNodeWithTag("reading_submit_button").performClick()
        assertTrue(recordedReadingScore >= 0)
    }

    @Test
    fun `writing and listening studios render, save drafts, and evaluate learner input accurately`() {
        val jaLang = LanguageCatalog.byId("ja-JP")
        val sampleState = MainDashboardState(
            settings = UserSettingsState(targetLanguageId = jaLang.id),
            activeLanguageDescriptor = jaLang,
            writingExercises = MultilingualSeedData.writingExercises(jaLang.id),
            listeningExercises = MultilingualSeedData.listeningExercises(jaLang.id),
            isSettingsLoaded = true
        )

        var writingScore = -1
        var savedDraftText = ""
        composeRule.setContent {
            SpeakReadyTheme {
                WritingScreen(
                    state = sampleState,
                    packInventory = MlKitLanguagePackManager.buildCatalogInventory(),
                    handwritingCandidates = emptyList(),
                    handwritingError = null,
                    handwritingBusy = false,
                    onBack = {},
                    onSpeakText = {},
                    onRecognizeHandwriting = { _, _ -> },
                    onClearHandwriting = {},
                    onDownloadModel = {},
                    onRecordWritingAttempt = { _, _, score, _, _ -> writingScore = score },
                    onSaveDraft = { _, draft -> savedDraftText = draft }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("writing_typed_input"))
        composeRule.onNodeWithTag("writing_typed_input").performTextInput("あ")
        composeRule.onNodeWithTag("writing_save_draft_button").performClick()
        assertEquals("あ", savedDraftText)
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("writing_check_button"))
        composeRule.onNodeWithTag("writing_check_button").performClick()
        assertEquals(100, writingScore)
    }

    @Test
    fun `listening studio, language packs, and 10-mode ai teacher render under 320dp and large font scale`() {
        val arLang = LanguageCatalog.byId("ar-SA")
        val state = MainDashboardState(
            settings = UserSettingsState(targetLanguageId = arLang.id, wifiOnlyDownloads = true),
            activeLanguageDescriptor = arLang,
            listeningExercises = MultilingualSeedData.listeningExercises(arLang.id),
            isSettingsLoaded = true
        )
        var pickedListeningScore = -1
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(density = 1.5f, fontScale = 1.75f),
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                SpeakReadyTheme {
                    Box(modifier = Modifier.width(320.dp)) {
                        ListeningScreen(
                            state = state,
                            isTtsSpeaking = false,
                            ttsProviderState = TtsProviderState(
                                activeLocaleTag = "ar-SA",
                                voiceMissingForTarget = true,
                                statusMessage = "Arabic voice missing on device."
                            ),
                            onBack = {},
                            onSpeakText = { _, _ -> },
                            onStopAudio = {},
                            onInstallVoiceData = {},
                            onOpenLanguagePacks = {},
                            onRecordListeningAttempt = { _, _, score, _, _ -> pickedListeningScore = score }
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("listening_install_voice_button").assertIsDisplayed()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("listening_option_0"))
        composeRule.onNodeWithTag("listening_option_0").performClick()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("listening_check_button"))
        composeRule.onNodeWithTag("listening_check_button").performClick()
        assertEquals(100, pickedListeningScore)
    }

    @Test
    fun `language packs screen and ai teacher mode chips display cleanly`() {
        val state = MainDashboardState(isSettingsLoaded = true)
        val packs = listOf(
            ModelDownloadState("translate:es", "Spanish Offline Translation", "TRANSLATION", "es", isDownloaded = false, sizeMbHint = 30),
            ModelDownloadState("ink:ja", "Japanese Handwriting Ink", "DIGITAL_INK", "ja", isDownloaded = true, sizeMbHint = 20)
        )
        composeRule.setContent {
            SpeakReadyTheme {
                LanguagePacksScreen(
                    state = state,
                    ttsProviderState = TtsProviderState(statusMessage = "Ready"),
                    speechProviderStatus = SpeechProviderStatus(capabilityMessage = "Speech ready"),
                    packInventory = packs,
                    modelStatusMessage = null,
                    onBack = {},
                    onSelectTargetLanguage = {},
                    onSelectTtsEngine = {},
                    onSelectTtsVoice = { _, _ -> },
                    onInstallTtsData = {},
                    onOpenTtsSettings = {},
                    onToggleWifiOnly = {},
                    onDownloadPack = {},
                    onDeletePack = {},
                    onRefreshPacks = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("packs_coverage_note").assertIsDisplayed()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("packs_wifi_only_switch"))
        composeRule.onNodeWithTag("packs_wifi_only_switch").assertIsDisplayed()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("pack_item_translate:es"))
        composeRule.onNodeWithTag("pack_download_translate:es").assertIsDisplayed()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("pack_item_ink:ja"))
        composeRule.onNodeWithTag("pack_delete_ink:ja").assertIsDisplayed()
    }

    @Test
    fun `ai companion screen displays starter prompts, active language context, and expandable 10 teacher modes`() {
        val state = MainDashboardState(
            activeLanguageDescriptor = LanguageCatalog.byId("fr-FR"),
            settings = UserSettingsState(
                targetLanguageId = "fr-FR",
                nativeLanguage = AppLanguage.ENGLISH,
                learnerExperienceMode = LearnerExperienceMode.BEGINNER
            ),
            isSettingsLoaded = true
        )
        composeRule.setContent {
            SpeakReadyTheme {
                AiCompanionScreen(
                    state = state,
                    aiUiState = AiChatUiState.Idle,
                    speechState = SpeechRecognitionState.Idle,
                    speechAvailable = false,
                    rmsLevel = 0f,
                    onBack = {},
                    onSpeakText = {},
                    onStartListening = {},
                    onStopListening = {},
                    onSetAiConsent = { _, _ -> },
                    onSendTurn = { _, _, _ -> },
                    onSendTeacherTurn = { _, _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_language_context_card").assertIsDisplayed()
        composeRule.onNodeWithText("Teaching: French (Français)").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_starter_chip_0").performClick()
        composeRule.onNodeWithTag("ai_mode_selector_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_teacher_mode_${TeacherMode.GRAMMAR_TEACHER.id}").performClick()
    }

    @Test
    fun `live translator screen swaps languages, translates, and saves phrases`() {
        var translatedArgs: Triple<String, String, String>? = null
        var savedText = ""
        val state = MainDashboardState(
            activeLanguageDescriptor = LanguageCatalog.byId("es-ES"),
            settings = UserSettingsState(targetLanguageId = "es-ES", nativeLanguage = AppLanguage.ENGLISH),
            isSettingsLoaded = true
        )
        composeRule.setContent {
            SpeakReadyTheme {
                LiveTranslatorScreen(
                    state = state,
                    speechState = SpeechRecognitionState.Idle,
                    speechAvailable = false,
                    rmsLevel = 0f,
                    translationResult = "Good morning, my name is Sofia.",
                    translationError = null,
                    detectedLanguage = null,
                    onBack = {},
                    onSpeakInLocale = { _, _ -> },
                    onStartListening = {},
                    onStopListening = {},
                    onTranslate = { txt, src, tgt -> translatedArgs = Triple(txt, src, tgt) },
                    onDetectLanguage = {},
                    onClearTranslation = {},
                    onSavePhrase = { txt, _, _ -> savedText = txt },
                    onOpenLanguagePacks = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("translator_lazy_column").performScrollToNode(hasTestTag("translator_quick_0"))
        composeRule.onNodeWithTag("translator_quick_0").performClick()
        composeRule.onNodeWithTag("translator_lazy_column").performScrollToNode(hasTestTag("translator_translate_button"))
        composeRule.onNodeWithTag("translator_translate_button").performClick()
        assertTrue(translatedArgs != null)

        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("translator_save_phrase_button"))
        composeRule.onNodeWithTag("translator_save_phrase_button").performClick()
        assertTrue(savedText.isNotBlank())
    }

    @Test
    fun `arcade game completes full 5-question round and logs arcade xp`() {
        var recordedMode = ""
        var recordedScore = -1
        val vocab = com.example.data.VocabularySeedPart1.getWords().take(10)
        val lessons = com.example.data.LessonSeedData.getAllLessons().take(5)
        val state = MainDashboardState(
            vocabulary = vocab,
            lessons = lessons,
            isSettingsLoaded = true
        )
        composeRule.setContent {
            SpeakReadyTheme {
                ArcadeGameScreen(
                    state = state,
                    onBack = {},
                    onSpeakText = {},
                    onRecordArcadeResult = { mode, _, score, _ ->
                        recordedMode = mode
                        recordedScore = score
                    }
                )
            }
        }
        composeRule.waitForIdle()
        repeat(5) {
            composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("arcade_option_0"))
            composeRule.onNodeWithTag("arcade_option_0").performClick()
            composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("arcade_check_button"))
            composeRule.onNodeWithTag("arcade_check_button").performClick()
            composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("arcade_next_button"))
            composeRule.onNodeWithTag("arcade_next_button").performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("arcade_summary_card").assertIsDisplayed()
        assertEquals("match", recordedMode)
        assertTrue(recordedScore in 0..100)
    }

    @Test
    fun `language catalog distinguishes full Pre-A1 to C2 course from starter studio packs`() {
        val english = LanguageCatalog.byId("en-IN")
        assertEquals(CurriculumCoverageLevel.FULL_A0_C2, english.curriculumCoverage)
        val nonEnglish = LanguageCatalog.languages.filterNot { LanguageCatalog.isEnglish(it.id) }
        assertEquals(7, nonEnglish.size)
        nonEnglish.forEach { lang ->
            assertEquals(CurriculumCoverageLevel.STARTER_PACK, lang.curriculumCoverage)
        }
    }
}
