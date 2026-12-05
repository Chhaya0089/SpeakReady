# SpeakReady — Performance & Stability Report

**Last Verified:** 2026-12-04

## 1. Startup, Threading, and UI Composition Optimizations

- **Non-Blocking Startup:** `SpeakReadyApplication` configures notification channels while `MainActivity.onCreate()` defers UMP consent and AdMob initialization safely behind `isProductionAdConfigValid()` checks and `configureAppCheck(this, intent)`.
- **Structured Concurrency & Cancellability:** Database seeding, daily/weekly streak computations, XP deduplication, atomic AI quota reservation, and AI requests execute off the main thread (`Dispatchers.IO` / Room suspend DAOs / `Flow`), with cancellable in-flight AI jobs (`cancelAiTurn`).
- **Lazy List Efficiency & Derivation:** Feeds (`LearnScreen`, `VocabularyScreen`, `InterviewSimulatorScreen`, `RoleplayScreen`, `AiCompanionScreen`) use `LazyColumn`/`LazyRow` with `remember(...)` memoization across 65 lessons and 312 vocabulary items.
- **Reduced Motion Compliance:** `SpeakReadyMotion` collapses animation durations to `0 ms` when `reducedMotion = true`.

---

## 2. Database Query, Migration & Storage Performance (`Room v4` + `AiHistoryDatabase`)

- **Room v4 Migrations (`MIGRATION_1_2` -> `MIGRATION_2_3` -> `MIGRATION_3_4`):**
  - Indexed lookups on `lessons(trackId)`, `vocabulary(categoryId)`, `practice_logs(dateKey)`, `quiz_results(dateKey)`, and `grammar_quizzes(grammarLessonId)`.
  - Unique idempotency indices on `xp_events(sourceKey)`, `practice_logs(attemptKey)`, and `quiz_results(attemptKey)` to eliminate duplicate logs/quizzes on double-taps or repeated lesson replays.
  - `grammar_quizzes` `FOREIGN KEY(grammarLessonId) REFERENCES grammar_lessons(id) ON DELETE CASCADE`.
- **Isolated AI History Store (`AiHistoryDatabase`):** Separates `ai_conversation_turns` into `speakready_ai_history_db` (excluded from Auto Backup) with bounded 3-turn context queries.
- **Transactional Atomicity:** `OfflineSpeakReadyRepository` executes multi-table completion, seeding, quiz, SM-2 review, and wipe operations inside `database.withTransaction`.

---

## 3. Release Shrinking & Size Verification

- **R8 & Resource Shrinking Verified:** `release` build type enables `isMinifyEnabled = true` and `isShrinkResources = true` alongside custom keep rules in `app/proguard-rules.pro`.
- **Command Verification (2026-12-04):** `gradle :app:lintVitalRelease :app:minifyReleaseWithR8` **PASSED** (`BUILD SUCCESSFUL`).
- **Ad Lifecycle Hygiene:** Rewarded ads defer loading until explicitly requested, banners pause during active voice recognition (`isSpeechOrAudioActive`), and unused optional libraries remain commented out in `app/build.gradle.kts`.
