# SpeakReady — Performance & Stability Report

**Last Verified:** 2026-12-05

## 1. Startup, Threading, and UI Composition Optimizations

- **Non-Blocking Startup:** `SpeakReadyApplication` configures notification channels while `MainActivity.onCreate()` defers UMP consent, AdMob initialization (`isProductionAdConfigValid()`), and `configureAppCheck(this, intent)`.
- **Structured Concurrency & Cancellability:** Database seeding, ML Kit model inventory checks/downloads, TTS engine enumeration, atomic AI quota reservation (`Mutex`), and Firebase AI requests execute off the main thread (`Dispatchers.IO` / `Task.await()`), with cancellable AI jobs (`cancelAiTurn`).
- **Scroll & Layout Performance:** Vertical screens (`SettingsScreen`, `LanguagePacksScreen`, `ReadingScreen`, `WritingScreen`, `ListeningScreen`) use `LazyColumn` + `FlowRow` (replacing nested horizontal `LazyRow`s inside `SettingsScreen` vertical scroll) and `remember` memoization across `65` lessons, `312` vocabulary entries, and 10-language studio datasets.
- **Reduced Motion Compliance:** `SpeakReadyMotion` collapses animation durations to `0 ms` when `reducedMotion = true`.

---

## 2. Database Query, Migration & Storage Performance (`Room v5` + `AiHistoryDatabase`)

- **Room v5 Migrations (`MIGRATION_1_2` -> `MIGRATION_2_3` -> `MIGRATION_3_4` -> `MIGRATION_4_5`):**
  - Preserves all v1–v4 user rows and indices while adding `language_profiles` (`targetLanguageId` unique index) and `skill_attempts` (`targetLanguageId`, `skillType`, `dateKey` indices) for instant per-language analytics.
- **Isolated AI History Store (`AiHistoryDatabase`):** Separates `ai_conversation_turns` into `speakready_ai_history_db` (excluded from Auto Backup).
- **Release R8 Shrinking Verified (2026-12-05):** `minifyReleaseWithR8` (`isMinifyEnabled = true`, `isShrinkResources = true`) passed with updated ML Kit, Firebase AI, Room v5, and Kotlinx Serialization ProGuard rules.
