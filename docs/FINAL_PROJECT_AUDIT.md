# SpeakReady — Canonical Project Audit & Source-of-Truth Status

**Last Verified:** 2026-12-04  
**Application ID:** `com.aistudio.speakready.kvnxmq` (`namespace = "com.example"`)  
**Version:** `1.0.0` (`versionCode = 1`)  
**SDK Targets:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1`  
**Build & Architecture:** Kotlin `2.4.21` • AGP `9.1.1` • Jetpack Compose (BOM `2024.09.00`) • Material 3 • Room `2.7.0` (`version = 4`) • DataStore `1.1.7` • Navigation Compose `2.8.9` (`@Serializable`) • WorkManager `2.12.0` • Firebase BOM `35.1.0` (`firebase-ai`, `App Check`) • GMA Next-Gen `1.7.0` + UMP `4.0.0`  
**Overall Readiness Assessment:** **DEVELOPMENT / QA CANDIDATE** (NOT `RELEASE READY` — release signing keystore, production AdMob IDs, live App Check production verification, and physical-device mic/TTS QA remain pending).

---

## 1. Architecture Summary (Source-Verified)

| Module / Layer | Files | Responsibility & Key Fixes Applied | Verification Status |
| --- | --- | --- | --- |
| **Entry & Navigation** | `MainActivity.kt`, `SpeakReadyApplication.kt`, `navigation/SpeakReadyRoutes.kt` | Edge-to-edge UI, adaptive `NavigationBar`/`NavigationRail`, `reducedMotion`-guarded transitions, `configureAppCheck(this, intent)`, WorkManager channel setup, AI request cancellation wiring. | **Source-verified**; builds cleanly |
| **Main Database (`v4`)** | `database/SpeakReadyDatabase.kt`, `Entities.kt`, `Daos.kt` | Room `version = 4` (`MIGRATION_1_2` -> `MIGRATION_2_3` -> `MIGRATION_3_4`), `cefrLevel` & `skillFocus` on lessons/vocabulary, `inputMode` & unique `attemptKey` indices on `practice_logs` & `quiz_results`, `grammar_quizzes` FK cascade. | **Test-verified** (`SpeakReadyDatabaseMigrationTest` 3/3 + `SpeakReadyRobolectricTest` 1→4) |
| **Isolated AI History DB** | `database/AiHistoryDatabase.kt` | Dedicated SQLite DB (`speakready_ai_history_db`) excluded from Android Auto Backup & Device Transfer (`backup_rules.xml`, `data_extraction_rules.xml`), with automatic one-time legacy turn migration from main DB. | **Test-verified** (migration & clear tested in `SpeakReadyDatabaseMigrationTest`) |
| **Curriculum Seeds** | `data/LessonSeedData.kt`, `VocabularySeedPart1.kt`, `VocabularySeedPart2.kt`, `InterviewSeedData.kt`, `GrammarAndChallengeSeedData.kt`, `BossChallengeData.kt` | `65` lessons spanning `Pre-A1` through `C2` (`PRE_A1` phonics/alphabet/survival track included), `312` CEFR-tagged vocabulary words, `52` interview questions, `9` grammar lessons (`15` quizzes), `7` roleplays, `30`-day plan, `5` Boss Checkpoints. | **Test-verified** (seed counts & additive upgrade assertions pass) |
| **Repository** | `repositories/SpeakReadyRepository.kt` | Additive `ensureSeeded()` preserving existing completions/favorites, `withTransaction` atomicity, XP deduplication (`xp_events`), `attemptKey` double-tap/replay idempotency, strict quiz validation (`total >= 1`), separate `clearAiHistory()`. | **Test-verified** (`SpeakReadyDatabaseMigrationTest` & `SpeakReadyRobolectricTest`) |
| **Domain & Learning Engines** | `domain/EvaluationEngine.kt`, `LearningIntelligence.kt`, `GamificationEngine.kt`, `GlobalEnglishHelper.kt` | Order-aware LCS `orderedCoveragePercent`, transparent 5-indicator `InterviewEvaluation`, `evaluatePlacementLevel`, SM-2 spacing (`intervalDays`, `nextReviewAt`), `totalVocabularyRecalled` vs `totalVocabularyFamiliar`, `SkillProgress`, `VOICE_FINAL`-gated speaking quest. | **Test-verified** (`SpeakReadyDomainTest` 13/13 pass) |
| **Speech & AI Services** | `speech/SpeechServices.kt`, `ai/AiCompanionService.kt`, `ai/AppCheckHelper.kt` | Split `PartialTranscript` / `FinalTranscript` states, TTS/STT BCP 47 locale switching; buffered AI generation via `Firebase.ai`, `kotlinx.serialization` JSON validation, 3-turn prompt history, `MAX_INPUT_CHARS` sanitization, `isTransientAiFailure` gating. | **Partially test-verified** (consent/quota/parser/state panel tested; live Gemini & physical audio **BLOCKED**) |
| **Settings & Localization** | `settings/SettingsStore.kt`, `localization/LocalizedStrings.kt`, `LocalizationUtils.kt` | Atomic `consumeAiQuotaTurnIfAvailable` mutex/DataStore check, midnight rollover, HI/GU/EN UI & notification strings, Arabic (`values-ar`) CLDR plurals kept XML-only until full RTL translation passes. | **Test-verified** (`SpeakReadyRobolectricTest` & `SpeakReadyQaJourneyTest`) |
| **UI Screens (`12` files)** | `ui/screens/*.kt`, `ui/components/*.kt`, `ui/SpeakReadyViewModel.kt` | CEFR/`SkillFocus` badges, LCS ordered coverage + order tips, 5-indicator interview card, `Due Now`/`New`/`Tricky`/`Pre-A1..C2` vocab filters, AI request cancellation + Keep/Delete consent-off prompt, `zero-start` onboarding focus. | **Test-verified** in Robolectric (`12` + `13` tests pass) |

---

## 2. Audit Issue Resolution Tracker (`SR-001` .. `SR-028`)

| ID | Summary | Status | Evidence |
| --- | --- | --- | --- |
| `SR-001` | Vocab "Practise Again" kept `nextReviewAt = 0L` (immediately due again) | **Resolved & Test-Verified** | `LearningIntelligence.kt` schedules `>= 1` day even on review miss; tested in `SpeakReadyDomainTest`. |
| `SR-002` | Speaking score ignored word order & presented coverage as pronunciation accuracy | **Resolved & Test-Verified** | `EvaluationEngine` uses LCS `orderedCoveragePercent`, `orderPreserved`, `measurementNote` across Speaking/Lesson/Boss/Roleplay. |
| `SR-003` | Interview rubric lacked evidence transparency & non-certification disclaimer | **Resolved & Test-Verified** | `InterviewEvaluation` exposes 5 `InterviewIndicator`s, `evidenceNotes`, and disclaimer; tested in `SpeakReadyDomainTest`. |
| `SR-004` | "Speak 2 Sentences Aloud" quest counted non-aloud / typed interactions | **Resolved & Test-Verified** | `PracticeLogEntity.inputMode` (`VOICE_FINAL` required in `GamificationEngine.buildDailyQuests`); tested in `SpeakReadyDomainTest`. |
| `SR-005` | Repeated completions / double-taps duplicated `practice_logs` & `quiz_results` | **Resolved & Test-Verified** | `attemptKey` unique indices + `replay:lesson:*` idempotency in `OfflineSpeakReadyRepository`; tested in `SpeakReadyDatabaseMigrationTest`. |
| `SR-006` | Additive curriculum updates blocked by early `if (count > 0) return` in `ensureSeeded` | **Resolved & Test-Verified** | `OfflineSpeakReadyRepository.ensureSeeded` inserts missing rows via `IGNORE` while preserving user rows; tested in `SpeakReadyDatabaseMigrationTest`. |
| `SR-007` | Quiz persistence accepted `totalQuestions <= 0` / out-of-range counts | **Resolved & Test-Verified** | Validation in `recordQuizResult` throws `IllegalArgumentException`; tested in `SpeakReadyDatabaseMigrationTest`. |
| `SR-008` | `ProficiencyLevel` lacked true Pre-A1 starter (`Zero-Start`) and CEFR tagging | **Resolved & Test-Verified** | `CefrLevel` (`Pre-A1..C2`), `Zero-Start` placement & recommendations, `65` lessons + `312` vocab tagged. |
| `SR-009` | Vocab & Skill metrics overstated single exposure as "Mastered" | **Resolved & Test-Verified** | Replaced with `Recalled` (`repetitionCount >= 2` or `intervalDays >= 3`), `Familiar`, and `SkillProgress`. |
| `SR-010` | Home & Onboarding overwhelmed true beginners | **Resolved & Source-Verified** | Optional 4-question placement check, Pre-A1 track onboarding routing, expandable Daily Quests on Home. |
| `SR-011` | `SpeechRecognitionState` mixed partial/final states and lacked submit lock | **Resolved & Test-Verified** | Split `PartialTranscript` / `FinalTranscript` states; `SpeechInputPanel` disables submit until finalized; tested in `SpeakReadyRobolectricTest`. |
| `SR-012` | Concurrent taps could bypass 15/day AI quota & failed turns wasted quota | **Resolved & Source-Verified** | `SettingsStore.consumeAiQuotaTurnIfAvailable` atomic lock + refund on failed AI call in `SpeakReadyViewModel`. |
| `SR-013` | `AiCompanionService` lacked structured parser fallback safety, timeout, & 3-turn memory | **Resolved & Test-Verified** | Buffered generation, `kotlinx.serialization.json` strict validation, `buildPromptText` 3-turn history, cancel job support. |
| `SR-014` | AI conversation turns included in main DB & Android Auto Backup | **Resolved & Test-Verified** | Isolated `AiHistoryDatabase` (`speakready_ai_history_db`), excluded in `backup_rules.xml` & `data_extraction_rules.xml`, Keep/Delete prompt on consent off. |
| `SR-015` | `AppLocalizations` hardcoded reminders only partially & Arabic wasn't isolated | **Resolved & Test-Verified** | Hindi/Gujarati reminder strings wired via `AppLocalizations`; `AppLanguage` remains `EN/HI/GU` until full RTL localization. |
| `SR-016`–`SR-025` | UI consistency, replay UX, CEFR filters, Roleplay scoring, WorkManager window transparency, documentation reconciliation | **Resolved** | `RoleplayScreen` uses LCS `compareSpokenSentence`; `VocabularyScreen` adds `Due Now`/`New`/`Tricky`/`Pre-A1..C2`; docs & `README.md` updated. |
| `SR-026`–`SR-028` | Production AdMob IDs, Release Upload Keystore, Live Firebase App Check + Physical Device Mic/TTS QA | **BLOCKED / PENDING** | External production credentials and physical Android hardware required; safe runtime/build guards active. |
