# SpeakReady – Application Documentation

> **Verification Status Note (2026-12-05):** Implementation details below are **source-verified** and **JVM/Robolectric test-verified** (`54/54` tests) as recorded in `/docs/QA_TEST_RESULTS.md`. Live hardware microphone/TTS playback, ML Kit model downloads over network, live Firebase App Check calls, and signed release packaging remain **not verified / blocked** in the headless container.

## 1. Overview
**SpeakReady** is a free-first, offline-capable native Android language learning platform built with **Kotlin** and **Jetpack Compose (Material 3)**. It preserves the full English curriculum (`65` lessons `Pre-A1`–`C2`, `312` vocabulary words, `52` interview Q&As, `9` grammar topics, `7` roleplays, `30`-day plan, `5` Boss Checkpoints) while supporting **10 target languages** (`en-IN`, `en-US`, `en-GB`, `es-ES`, `ja-JP`, `fr-FR`, `de-DE`, `hi-IN`, `gu-IN`, `ar-SA`) across dedicated **Speaking, Reading, Writing (Handwriting Ink), Listening, Vocabulary, Interview, Roleplay, Language Packs, and 10-Mode AI Teacher** experiences.

- **Application ID**: `com.aistudio.speakready.kvnxmq` (`namespace = "com.example"`)
- **Min / Target / Compile SDK**: `24` / `36` / `36.1`
- **Account Requirement**: None (starts immediately after onboarding)

---

## 2. Package Architecture (`com.example.*`)

| Package | Responsibility |
| :--- | :--- |
| `models` | Core domain models (`Models.kt`) + multilingual descriptors (`LanguageCatalog`, `SupportStatus`, `WritingDirection`, `TeacherMode`, `ReadingPassage`, `WritingExercise`, `ListeningExercise`, `ModelDownloadState`, `TtsProviderState`, `SpeechProviderStatus`, `PronunciationAssessmentCapability` in `MultilingualModels.kt`). |
| `database` | `SpeakReadyDatabase` (**Room v5** with `15` tables including `language_profiles` & `skill_attempts`, `MIGRATION_1_2..MIGRATION_4_5`) + backup-excluded `AiHistoryDatabase` (`speakready_ai_history_db`). |
| `data` | Offline curriculum (`LessonSeedData`, `VocabularySeedPart1/2`, `InterviewSeedData`, `GrammarAndChallengeSeedData`, `BossChallengeData`) + `MultilingualSeedData` across all 10 languages. |
| `mlkit` | `MlKitLanguagePackManager`, `MlKitTranslatorService` (`translate:17.0.3`), `MlKitLanguageDetector` (`language-id:17.0.6`), `MlKitHandwritingService` (`digital-ink-recognition:19.0.0`). |
| `repositories` | `SpeakReadyRepository` & `OfflineSpeakReadyRepository` coordinating additive seeding, transactional progress updates, per-language profile isolation, `recordSkillAttempt()`, and separate `clearAiHistory()`. |
| `domain` | `EvaluationEngine` (Unicode & CJK character-chunk LCS scoring + 5-indicator `InterviewEvaluation`), `LearningIntelligence`, `GamificationEngine` (`VOICE_FINAL` speaking quest + Reading/Writing/Listening XP caps). |
| `settings` | `SettingsStore` (DataStore) persisting separate `interfaceLanguage`, `nativeLanguage`, `targetLanguageId`, `preferredTtsEngine`, `preferredTtsVoiceName`, `wifiOnlyDownloads`, and atomic `consumeAiQuotaTurnIfAvailable` concurrency lock. |
| `localization` | `AppLocalizations` & `LocalizationUtils` for `en`/`hi`/`gu` UI & notifications, plus RTL layout direction helpers and `values-ar` CLDR plurals. |
| `speech` | `TtsController` (engine/voice enumeration, strict BCP-47 targeting without silent English fallback), `SpeechRecognitionController` (`PartialTranscript`/`FinalTranscript`, API 31+/33+ on-device checks), and `PronunciationCapabilityRegistry`. |
| `ai` | `AiCompanionService` (`Firebase.ai` + App Check, 10 `TeacherMode` personas, bilingual/multilingual prompts, structured JSON parsing) + `AppCheckHelper`. |
| `ads` & `notifications` | Google Mobile Ads Next-Gen (`1.7.0`) + UMP (`4.0.0`) with release test-ID blocking + WorkManager `DailyReminderWorker`. |
| `navigation` & `ui` | Type-safe `@Serializable` routes (`SpeakReadyRoutes.kt`), `SpeakReadyViewModel`, Material 3 theme, shared components, and all `16` Compose screens (`ReadingScreen`, `WritingScreen`, `ListeningScreen`, `LanguagePacksScreen`, plus core screens). |

---

## 3. Core Studios & Multilingual Features
- **Reading Studio (`ReadingScreen`)**: Script-authentic passages (including RTL Arabic), optional romanization, tap-to-reveal native translation, glossary breakdown, TTS audio, and comprehension quizzes.
- **Writing Studio (`WritingScreen`)**: Custom stroke canvas with **ML Kit Digital Ink Recognition (`19.0.0`)** + keyboard IME accuracy check + model download trigger.
- **Listening Studio (`ListeningScreen`)**: Synthetic device TTS exercises (Listen & Choose, Missing Word, Word Order, Dictation) with speed toggles, missing-voice install prompt, and honest synthetic-audio disclosure.
- **Speaking Studio (`SpeakingPracticeScreen`)**: Multilingual prompts, TTS/STT provider status card, `PronunciationCapabilityRegistry` honesty notice (`Ordered Word Coverage` vs unsupported phonetic scoring), mic recognition, and typed fallback.
- **Language Packs Manager (`LanguagePacksScreen`)**: Manage ML Kit Translation & Digital Ink downloads/deletions, Wi-Fi-only preference, active target language, and system TTS engines/voices.
- **10-Mode AI Teacher (`AiCompanionScreen`)**: Consent-gated tutoring across 10 `TeacherMode`s with target-language teaching and native-language explanations.
