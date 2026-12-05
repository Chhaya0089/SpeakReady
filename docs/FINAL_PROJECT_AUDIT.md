# SpeakReady — Canonical Project Audit & Source-of-Truth Status

**Last Verified:** 2026-12-05  
**Application ID:** `com.aistudio.speakready.kvnxmq` (`namespace = "com.example"`)  
**Version:** `1.0.0` (`versionCode = 1`)  
**SDK Targets:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1`  
**Build & Architecture:** Kotlin `2.4.21` • AGP `9.1.1` • Jetpack Compose (BOM `2024.09.00`) • Material 3 • Room `2.7.0` (`version = 5`) • DataStore `1.1.7` • Navigation Compose `2.8.9` (`@Serializable`) • WorkManager `2.12.0` • Firebase BOM `35.1.0` (`firebase-ai`, `App Check`) • Google ML Kit (`translate:17.0.3`, `language-id:17.0.6`, `digital-ink-recognition:19.0.0`) • GMA Next-Gen `1.7.0` + UMP `4.0.0`  
**Overall Readiness Assessment:** **DEVELOPMENT / QA CANDIDATE** (NOT `RELEASE READY` — release signing keystore, production AdMob IDs, live App Check production verification, live ML Kit model downloads, and physical-device mic/TTS QA remain pending).

---

## 1. Architecture Summary (Source-Verified)

| Module / Layer | Files | Responsibility & Key Capabilities | Verification Status |
| --- | --- | --- | --- |
| **Entry & Navigation** | `MainActivity.kt`, `SpeakReadyApplication.kt`, `navigation/SpeakReadyRoutes.kt` | Edge-to-edge UI, adaptive `NavigationBar`/`NavigationRail`, routes for Reading/Writing/Listening/LanguagePacks studios, `configureAppCheck(this, intent)`, WorkManager setup, AI job cancellation. | **Source-verified**; builds cleanly |
| **Main Database (`v5`)** | `database/SpeakReadyDatabase.kt`, `Entities.kt`, `Daos.kt` | Room `version = 5` (`MIGRATION_1_2` -> `MIGRATION_2_3` -> `MIGRATION_3_4` -> `MIGRATION_4_5`), `language_profiles` for per-language XP/streaks/proficiency isolation, `skill_attempts` for Reading/Writing/Listening telemetry, plus v4 CEFR/SkillFocus/attemptKey integrity. | **Test-verified** (`SpeakReadyDatabaseMigrationTest` 4/4 + `SpeakReadyRobolectricTest` 1->5) |
| **Isolated AI History DB** | `database/AiHistoryDatabase.kt` | Dedicated SQLite DB (`speakready_ai_history_db`) excluded from Android Auto Backup & Device Transfer (`backup_rules.xml`, `data_extraction_rules.xml`). | **Test-verified** |
| **Curriculum & Multilingual Seeds** | `data/LessonSeedData.kt`, `VocabularySeedPart1/2.kt`, `InterviewSeedData.kt`, `GrammarAndChallengeSeedData.kt`, `BossChallengeData.kt`, `MultilingualSeedData.kt` | Preserved English curriculum (`65` lessons `Pre-A1..C2`, `312` vocab, `52` interview Qs, `9` grammar topics, `7` roleplays, `30`-day plan, `5` Boss Checkpoints) + 10-language studio datasets (`ReadingPassage`, `WritingExercise`, `ListeningExercise`, `MultilingualSpeakingPrompt`). | **Test-verified** (`MultilingualPlatformTest`, `SpeakReadyRobolectricTest`) |
| **ML Kit On-Device Layer** | `mlkit/MlKitServices.kt` | `MlKitLanguagePackManager` (Wi-Fi-only respect, model inventory, download/delete), `MlKitTranslatorService` (`17.0.3`), `MlKitLanguageDetector` (`17.0.6`), `MlKitHandwritingService` (`19.0.0`, stroke-to-Ink recognition). | **Compile & R8-verified**; live downloads **NOT RUN** |
| **Repository & Domain** | `repositories/SpeakReadyRepository.kt`, `domain/EvaluationEngine.kt`, `LearningIntelligence.kt`, `GamificationEngine.kt` | Per-language profile switching, `recordSkillAttempt()`, Unicode + CJK LCS `compareSpokenSentence`, SM-2 recall scheduling, `VOICE_FINAL` speaking quest gating, Reading/Writing/Listening XP caps. | **Test-verified** (`SpeakReadyDomainTest` 13/13, `MultilingualPlatformTest` 10/10) |
| **Speech, TTS & AI Teacher** | `speech/SpeechServices.kt`, `ai/AiCompanionService.kt`, `ai/AppCheckHelper.kt` | Multi-engine/voice TTS discovery with strict BCP-47 matching (no silent `en-US` fallback for non-English), API 31+/33+ `SpeechRecognizer` probes, `PronunciationCapabilityRegistry` (`phoneticPronunciationSupported == false`), 10-mode `TeacherMode` AI prompts & structured JSON feedback. | **Unit/Robolectric-verified**; live hardware/AI **BLOCKED** |
| **Settings & Localization** | `settings/SettingsStore.kt`, `localization/LocalizedStrings.kt`, `LocalizationUtils.kt` | Independent `interfaceLanguage`, `nativeLanguage`, `targetLanguageId`, `preferredTtsEngine`, `preferredTtsVoiceName`, `wifiOnlyDownloads`, atomic `consumeAiQuotaTurnIfAvailable` quota lock + refund. | **Test-verified** (`MultilingualPlatformTest`, `SpeakReadyQaJourneyTest`) |
| **UI Screens (`16` files)** | `ui/screens/*.kt`, `ui/components/*.kt`, `ui/SpeakReadyViewModel.kt` | Existing 12 screens + `ReadingScreen`, `WritingScreen`, `ListeningScreen`, `LanguagePacksScreen`; RTL Arabic layout wrapping, `FlowRow` in `SettingsScreen`, radar + Reading/Writing/Listening pills in `GamificationComponents`. | **Test-verified** in Robolectric (`54/54` suite passes) |

---

## 2. Audit Issue Resolution Tracker (`SR-001` .. `SR-028`)

| ID | Summary | Status | Evidence |
| --- | --- | --- | --- |
| `SR-001`–`SR-025` | Prior core integrity, Room `v4`, SM-2 miss scheduling, LCS word order, `VOICE_FINAL` quest gating, isolated `AiHistoryDatabase`, atomic AI quota, Roleplay/Vocab/Settings fixes | **Resolved & Test-Verified** | Preserved across `v5` upgrade (`SpeakReadyDomainTest`, `SpeakReadyDatabaseMigrationTest`, `SpeakReadyRobolectricTest`, `SpeakReadyQaJourneyTest`). |
| `ML-001`–`ML-006` | Separate Interface vs Native vs Target Language, 10-language catalog, Reading/Writing/Listening/LanguagePacks studios, ML Kit Digital Ink/Translation/LanguageID, strict BCP-47 TTS/STT without silent `en-US` fallback, 10-mode AI teacher, `PronunciationCapabilityRegistry` honesty | **Resolved & Test-Verified** | Verified in `MultilingualPlatformTest` (10/10), `SpeakReadyDatabaseMigrationTest` (`4->5`), and release R8 (`minifyReleaseWithR8`). |
| `SR-026`–`SR-028` | Production AdMob IDs, Release Upload Keystore, Live Firebase App Check + ML Kit model downloads + Physical Device Mic/TTS QA | **BLOCKED / PENDING** | External credentials and physical Android hardware required; safe build/runtime guards active. |
