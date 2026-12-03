# SpeakReady — Performance & Stability Report

## 1. Startup, Threading, and UI Composition Optimizations

- **Non-Blocking Startup:** `SpeakReadyApplication` creates notification channels cleanly while `MainActivity.onCreate()` defers UMP consent and AdMob initialization safely with `isProductionAdConfigValid()` checks and `configureAppCheck(this, intent)` initialization.
- **Structured Concurrency:** Database seeding, daily/weekly streak computations, XP deduplication, and AI requests execute off the main thread (`Dispatchers.IO` / Room suspend DAOs & Flow streams), consumed via `collectAsStateWithLifecycle()`.
- **Lazy List Efficiency & Derivation:** Primary feeds (`LearnScreen`, `VocabularyScreen`, `InterviewSimulatorScreen`, `RoleplayScreen`, `AiCompanionScreen`) use `LazyColumn` and `LazyRow` with `remember(...)` memoization for filtered/derived lists (`posCounts`, `dueWords`, `filteredVocab`).
- **Reduced Motion Compliance:** `SpeakReadyMotion` collapses animation durations to `0 ms` when `reducedMotion = true`, preventing excessive GPU overdraw or vestibular discomfort on lower-end devices.

---

## 2. Database Query & Storage Performance (Room v3)

- **Indexed Lookups:** `MIGRATION_2_3` added explicit SQLite indices on:
  - `lessons(trackId)`
  - `vocabulary(categoryId)`
  - `practice_logs(dateKey)`
  - `quiz_results(dateKey)`
  - `grammar_quizzes(grammarLessonId)`
- **Referential Integrity Without Orphan Bloat:** `grammar_quizzes` enforces `FOREIGN KEY(grammarLessonId) REFERENCES grammar_lessons(id) ON DELETE CASCADE`, and `MIGRATION_2_3` prunes any pre-existing orphaned quiz records.
- **Transactional Atomicity:** `OfflineSpeakReadyRepository` executes multi-table completion flows (`completeLesson`, `recordQuiz`, `completeChallengeDay`, `recordBossAttempt`, `clearAllUserProgress`) inside `database.withTransaction`, eliminating partial state writes and reducing SQLite journal flushes.

---

## 3. Release Shrinking & Size Optimization

- **R8 & Resource Shrinking Verified:** `release` build type enables `isMinifyEnabled = true` and `isShrinkResources = true` alongside custom keep rules in `app/proguard-rules.pro`.
- **Gradle Verification:** `:app:minifyReleaseWithR8`, `:app:convertShrunkResourcesToBinaryRelease`, and `:app:optimizeReleaseResources` executed and passed cleanly during `:app:assembleRelease`.
- **Disabled Unused Dependencies:** Unused template libraries (`camera`, `coil`, `retrofit`, `moshi`, `okhttp`, `location`, `accompanist`) remain commented out in `app/build.gradle.kts` to minimize DEX count and APK footprint.
- **Ad Lifecycle Hygiene:** Rewarded ads defer video preloading until user-triggered screens/actions, banners pause during active voice recognition (`isSpeechOrAudioActive`), and native/banner widgets release cleanly on `DisposableEffect.onDispose`.
