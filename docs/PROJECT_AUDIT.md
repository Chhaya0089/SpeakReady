# SpeakReady — Phase 1 Project Audit

> **Superseded on 2026-12-04:** Historical pre-upgrade baseline preserved for reference. See [`/docs/FINAL_PROJECT_AUDIT.md`](FINAL_PROJECT_AUDIT.md) for the canonical verified status (`Room v4`, `Pre-A1..C2` curriculum, `AiHistoryDatabase`, and `SR-001`–`SR-028` status).

**Audit Date:** 2026-12-03  
**Package / Application ID:** `com.example` (namespace) / `com.aistudio.speakready.kvnxmq` (`applicationId`)  
**Version:** `1.0.0` (`versionCode = 1`)  
**SDK Targets:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1`

---

## 1. Architecture & Codebase Inventory
The current project is a Kotlin + Jetpack Compose Material 3 Android application structured cleanly under MVVM (`SpeakReadyApplication` → `OfflineSpeakReadyRepository` / `SettingsStore` → `SpeakReadyViewModel` → Jetpack Compose screens + Navigation Compose `@Serializable` type-safe routes).

### Key Modules Audited
- **Entry & Navigation:** `MainActivity.kt`, `SpeakReadyApplication.kt`, `navigation/SpeakReadyRoutes.kt`
- **Data & Persistence:** `database/Entities.kt` (13 Room entities), `database/Daos.kt` (9 DAOs), `database/SpeakReadyDatabase.kt` (Room v2, `MIGRATION_1_2`, `exportSchema = false`), `settings/SettingsStore.kt` (DataStore Preferences)
- **Curriculum Seed Content:** `data/LessonSeedData.kt` (60+ lessons), `data/VocabularySeedPart1.kt` & `VocabularySeedPart2.kt` (300+ words), `data/InterviewSeedData.kt` (52 questions), `data/GrammarAndChallengeSeedData.kt` (9 grammar topics, 15 quizzes, 30-day challenge, 7 roleplay scenarios), `data/BossChallengeData.kt` (5 boss challenges)
- **Domain Engines:** `domain/EvaluationEngine.kt` (word-overlap & 6-dimension interview rubric), `domain/GamificationEngine.kt` (XP, levels, daily quests, weekly challenges, 12 achievements, avatar unlocks), `domain/LearningIntelligence.kt` (SM-2 spaced repetition, 5-axis skill breakdown, next-best activity recommender), `utilities/DateUtils.kt`
- **Services & Integrations:** `speech/SpeechServices.kt` (`TtsController`, `SpeechRecognitionController`), `ai/AiCompanionService.kt` + `ai/AppCheckConfig.kt` (Firebase AI Logic + App Check), `ads/AdManager.kt` (GMA Next-Gen `1.7.0` + UMP `4.0.0`), `notifications/ReminderScheduler.kt` (WorkManager)
- **UI & Resources:** `ui/theme/{Color.kt,Theme.kt,Type.kt}`, `ui/components/{CommonComponents.kt,GamificationComponents.kt}`, 12 files in `ui/screens/`, `res/font/{outfit.ttf,plus_jakarta_sans.ttf}`, `res/values/{strings.xml,colors.xml,themes.xml}`, `res/drawable/`, `res/mipmap-*/`
- **Tests:** `SpeakReadyDomainTest.kt`, `SpeakReadyRobolectricTest.kt` (plus template `ExampleUnitTest.kt`, `ExampleRobolectricTest.kt`)

---

## 2. Dependency & Compatibility Audit
| Stack Component | Version | Status | Assessment |
| :--- | :--- | :--- | :--- |
| Android Gradle Plugin | `9.1.1` | Compatible | Built-in Kotlin support; compileSdk 36.1 & targetSdk 36 meet Play 2026 requirements. |
| Kotlin / KSP | `2.4.21` / `2.3.14` | Compatible | Aligned with Compose compiler plugin and Room KSP annotation processing. |
| Jetpack Compose BOM | `2024.09.00` | Compatible | Material 3, Navigation Compose `2.8.9`, Activity Compose `1.10.1`, Lifecycle `2.8.7`. |
| Room / DataStore | `2.7.0` / `1.1.7` | Compatible | Offline DB & preference persistence functional; KSP compiler active. |
| Coroutines / Serialization | `1.10.2` / `1.8.1` | Compatible | Used across repositories, flows, and type-safe `@Serializable` routes. |
| WorkManager | `2.12.0` | Compatible | Used for optional practice reminder scheduling (`DailyReminderWorker`). |
| Firebase BOM / AI / App Check | `35.1.0` | Compatible | `firebase-ai`, `firebase-appcheck-recaptcha`, `firebase-appcheck-debug` active. |
| Google Mobile Ads / UMP | `1.7.0` / `4.0.0` | Needs Config Separation | Official GMA Next-Gen SDK; needs explicit test-vs-production configuration guard. |
| JUnit / Robolectric | `4.13.2` / `4.16.1` | Compatible | JVM unit + Robolectric UI tests (`sdk = [36]`). |

Unused optional dependencies (`camera`, `retrofit`, `okhttp`, `moshi`, `coil`, `location`, `accompanist-permissions`, `firebase-firestore`, `firebase-auth`) are already commented out in `app/build.gradle.kts` to keep APK size minimal.

---

## 3. Summary Verdict (Pre-Redesign Baseline)
- **Strengths:** Strong offline-first architecture, real Room + DataStore persistence, deterministic evaluation engine, explicit AI consent/quota gates, non-intrusive ad placement policies, and passing baseline unit/Robolectric tests.
- **Critical Gaps Requiring Remediation:**
  1. **Brand Identity & Launcher Assets:** Launcher icon wraps a square JPEG inside a mismatched `#0E2D49` background and reuses the raster JPEG layer as `<monochrome>`, alongside an off-palette theme (`#1E1B4B` / `#7C3AED` / `#10B981` instead of SpeakReady `#191B3A` / `#7568F5` / `#55D6B0` / `#F6F6FB`).
  2. **Localization & Global English:** `res/values/strings.xml` contains only `app_name` (no `values-hi`, `values-gu`, or RTL `values-ar` Android XML resources); Compose screens hardcode dozens of English strings; `DateUtils` hardcodes `Locale.US` day labels; no US vs UK spelling/pronunciation comparison UI.
  3. **Design Tokenization & Motion:** Spacing, corner radii, borders, elevation, and motion durations are duplicated across screens; `NavHost` lacks animated destination transitions; loading/empty/error states and celebration overlays are inconsistent across sub-screens.
  4. **Database & Reliability Hardening:** Room v2 lacks table indexes on frequently queried columns (`lessons.trackId`, `vocabulary.categoryId`, `practice_logs.dateKey`, `grammar_quizzes.grammarLessonId`) and `withTransaction` wrappers on multi-DAO updates; `SettingsStore` AI quota rollover uses DataStore read time rather than reactive date rollover.
  5. **Production & Release Readiness:** `proguard-rules.pro` has only comments (`isMinifyEnabled = false`), `backup_rules.xml` & `data_extraction_rules.xml` are template-only, and `AdManager` needs explicit protection preventing Google sample/test IDs from silently serving in release builds.
