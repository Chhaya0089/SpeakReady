# SpeakReady – Application Documentation

> **Verification Status Note (2026-12-05):** Implementation details below are **source-verified** and **JVM/Robolectric test-verified** (`58/58` tests) as recorded in `/docs/QA_TEST_RESULTS.md`. Live hardware microphone/TTS playback, ML Kit model downloads over network, live Firebase App Check calls, TalkBack hardware traversal, and signed release packaging remain **NOT RUN / BLOCKED** in the headless container.

## 1. Overview
**SpeakReady** is a free-first, offline-capable native Android language learning platform built with **Kotlin** and **Jetpack Compose (Material 3)**. Designed around beginner-first progressive disclosure (`LearnerExperienceMode`), it preserves the full English curriculum (`65` lessons `Pre-A1`–`C2`, `312` vocabulary words, `52` interview Q&As, `9` grammar topics, `7` roleplays, `30`-day plan, `5` Boss Checkpoints) while supporting **10 target languages** (`en-IN`, `en-US`, `en-GB`, `es-ES`, `ja-JP`, `fr-FR`, `de-DE`, `hi-IN`, `gu-IN`, `ar-SA`) across dedicated **Speaking, Reading, Writing (Handwriting Ink), Listening, Live Translator, Practice Arcade, Vocabulary, Interview, Roleplay, Language Packs, and 10-Mode AI Teacher** experiences.

- **Application ID**: `com.aistudio.speakready.kvnxmq` (`namespace = "com.example"`)
- **Min / Target / Compile SDK**: `24` / `36` / `36.1`
- **Account Requirement**: None (4-step onboarding + one-tap Quick Start; zero onboarding notification dialogs)

---

## 2. Package Architecture (`com.example.*`)

| Package | Responsibility |
| :--- | :--- |
| `models` | Core domain models (`LearnerExperienceMode`, `PracticeActivityType.ARCADE_GAME`, `writingDrafts` in `Models.kt`) + multilingual descriptors (`LanguageCatalog`, `CurriculumCoverageLevel` [`FULL_A0_C2` vs `STARTER_PACK`], `SupportStatus`, `WritingDirection`, `TeacherMode`, `ReadingPassage`, `WritingExercise`, `ListeningExercise`, `ModelDownloadState`, `TtsProviderState`, `SpeechProviderStatus`, `PronunciationAssessmentCapability` in `MultilingualModels.kt`). |
| `database` | `SpeakReadyDatabase` (**Room v5** with `15` tables including `language_profiles` & `skill_attempts`, `MIGRATION_1_2..MIGRATION_4_5`) + backup-excluded `AiHistoryDatabase` (`speakready_ai_history_db`). |
| `data` | Offline curriculum (`LessonSeedData`, `VocabularySeedPart1/2`, `InterviewSeedData`, `GrammarAndChallengeSeedData`, `BossChallengeData`) + `MultilingualSeedData` across all 10 languages. |
| `mlkit` | `MlKitLanguagePackManager`, `MlKitTranslatorService` (`translate:17.0.3`), `MlKitLanguageDetector` (`language-id:17.0.6`), `MlKitHandwritingService` (`digital-ink-recognition:19.0.0`). |
| `repositories` | `SpeakReadyRepository` & `OfflineSpeakReadyRepository` coordinating additive seeding, transactional progress updates, per-language profile isolation, `recordSkillAttempt()` (incl. `ARCADE_GAME`), and separate `clearAiHistory()`. |
| `domain` | `EvaluationEngine` (Unicode & CJK character-chunk LCS scoring + 5-indicator `InterviewEvaluation`), `LearningIntelligence` (SM-2-inspired spaced review + skill evidence separation), `GamificationEngine` (`VOICE_FINAL` speaking quest + Reading/Writing/Listening/Arcade XP caps). |
| `settings` | `SettingsStore` (DataStore) persisting separate `interfaceLanguage`, `nativeLanguage`, `targetLanguageId`, `learnerExperienceMode`, bounded `writingDrafts` (max 40), `preferredTtsEngine`, `preferredTtsVoiceName`, `wifiOnlyDownloads`, and atomic `consumeAiQuotaTurnIfAvailable` concurrency lock. |
| `localization` | `AppLocalizations` & `LocalizationUtils` for `en`/`hi`/`gu` UI & notifications, plus RTL layout direction helpers and `values-ar` CLDR plurals. |
| `speech` | `TtsController` (engine/voice enumeration, strict BCP-47 targeting without silent English fallback), `SpeechRecognitionController` (`PartialTranscript`/`FinalTranscript`, API 31+/33+ on-device checks), and `PronunciationCapabilityRegistry`. |
| `ai` | `AiCompanionService` (`Firebase.ai` + App Check, 10 `TeacherMode` personas, bilingual/multilingual prompts, structured JSON parsing) + `AppCheckHelper`. |
| `ads` & `notifications` | Google Mobile Ads Next-Gen (`1.7.0`) + UMP (`4.0.0`) with release test-ID blocking + WorkManager `DailyReminderWorker`. |
| `navigation` & `ui` | Type-safe `@Serializable` routes (`SpeakReadyRoutes.kt` incl. `LiveTranslator` & `ArcadeGame`), `SpeakReadyViewModel`, Material 3 theme, shared components, and all `18` Compose screen files. |

---

## 3. Core Studios & Beginner-First Features
- **Beginner-First Onboarding & Home (`OnboardingScreen`, `HomeScreen`)**: 4-step Onboarding + Quick Start (with honest `CurriculumCoverageLevel` badge & zero notification prompt); Home leads with **Continue Learning**, **Today's Plan**, **4 Core Skills 2×2 Grid**, compact progress summary, and collapsible **More Tools & Advanced Practice** (`home_more_tools_toggle`).
- **Reading Studio (`ReadingScreen`)**: 5-step guided reading flow (`1. See -> 2. Listen -> 3. Tap Word -> 4. Translate -> 5. Check`), RTL Arabic support, glossary `Listen` + `Save Word` (`SavedSentenceEntity`), and comprehension quizzes.
- **Writing Studio (`WritingScreen`)**: Custom stroke canvas with **ML Kit Digital Ink Recognition (`19.0.0`)** + keyboard IME accuracy check + persistent local **`Save Draft`** (`writingDrafts`) + recent `WRITING` attempts list.
- **Listening Studio (`ListeningScreen`)**: Synthetic device TTS exercises with speed toggles (`0.75x`, `1.0x`, `1.2x`), transcript control, missing-voice install prompt, and honest synthetic-audio disclosure.
- **Speaking Studio (`SpeakingPracticeScreen`)**: Multilingual prompts, TTS/STT provider status card, `PronunciationCapabilityRegistry` honesty notice (`Ordered Word Coverage`), mic recognition, typed fallback, and quick Practice Studios & Labs launchers.
- **Live Translator (`LiveTranslatorScreen`)**: 100% native Compose on-device **ML Kit Translation + Language ID** + `SpeechRecognizer` mic + locale-matched TTS + `Save Phrase` + `LanguagePacks` recovery link.
- **Practice Arcade (`ArcadeGameScreen`)**: 3 curriculum-linked game modes (`Word Match`, `Sentence Builder`, `Listen & Pick`) in 5-question rounds awarding `XP_ARCADE_GAME = 20 XP` (`8/day` cap).
- **Language Packs Manager (`LanguagePacksScreen`)**: Displays honest `CurriculumCoverageLevel` note, ML Kit Translation & Digital Ink downloads/deletions, Wi-Fi-only preference, and system TTS engines/voices.
- **AI Teacher (`AiCompanionScreen`)**: One-tap beginner starter prompt chips (`ai_starter_chip_0..2`), collapsible 10-mode `TeacherMode` / `AiPersona` / `AiScenario` selector (`ai_mode_selector_toggle`), explicit consent, and 15 turns/day atomic quota.
