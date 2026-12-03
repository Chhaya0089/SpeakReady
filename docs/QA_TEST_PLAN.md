# SpeakReady — QA Test Plan

## 1. Test Pyramid & Verification Strategy

Because the execution environment provides local JVM + Robolectric Android resource execution without an interactive Android Emulator or `adb`, automated verification focuses on:
1. **Pure Domain & Localization Unit Tests (`SpeakReadyDomainTest`, `ExampleUnitTest`):** Deterministic validation of curriculum integrity, speaking word-overlap comparison, interview STAR scoring, SM-2 spaced repetition intervals, gamification XP/levels, streak shield logic, `GlobalEnglishHelper`, `LocalizationUtils`, and `DateUtils`.
2. **Room Schema Migration & Transaction Integrity Tests (`SpeakReadyDatabaseMigrationTest`):** SQLite `SupportSQLiteOpenHelper` schema creation from `version = 1` -> `MIGRATION_1_2` -> `MIGRATION_2_3` -> Room `version = 3`, orphan cleanup, index creation (`PRAGMA index_list`), `PRAGMA foreign_keys = ON` enforcement + `ON DELETE CASCADE`, `withTransaction` rollback behavior, and `clearAllUserProgress()` reset.
3. **Robolectric UI, Navigation, Compliance & End-to-End Journey Tests (`SpeakReadyRobolectricTest`, `SpeakReadyQaJourneyTest`, `ExampleRobolectricTest`):** Compose UI test rule verification of state components, onboarding, speaking comparison, interview simulator + STAR guide + mock timer, AI consent/quota gates, Journeys A–H, dark theme, Arabic RTL layout direction, large font scale (`1.5f`), reduced motion (`reducedMotion = true`), and production AdMob guard behavior.
4. **Static Analysis & Build Verification:** `gradle :app:lintDebug`, `:app:assembleDebug`, `:app:bundleDebug`, `:app:lintVitalRelease`, and `:app:minifyReleaseWithR8`.

---

## 2. Critical User Journey Coverage Matrix

| Journey | Scope | Automated Suite Coverage |
| --- | --- | --- |
| **A — Onboarding & Theme/Locale** | Multi-step onboarding flow, goal selection, completion persistence, dark mode & localized Home render | `SpeakReadyRobolectricTest` |
| **B & C — Structured Track & Lesson Mastery** | Track filter chips, lesson selection, lesson completion + Global English card display | `SpeakReadyQaJourneyTest` |
| **Speaking Practice** | Speech comparison word overlap chips & empty-input fallback | `SpeakReadyRobolectricTest`, `SpeakReadyDomainTest` |
| **D — Grammar & 30-Day Challenge** | Grammar topic quiz submission + quiz result recording, Challenge day 1 unlock + badge claim | `SpeakReadyQaJourneyTest` |
| **E — Vocabulary SM-2 & Roleplay** | Vocab search, empty state reset, SM-2 revision deck; roleplay speaker turns & professional alternative | `SpeakReadyQaJourneyTest`, `SpeakReadyDomainTest` |
| **F — Interview Simulator & Boss Challenge** | STAR guide, mock 60s timer, boss/progress card states | `SpeakReadyRobolectricTest`, `SpeakReadyDomainTest` |
| **G — AI Companion Safety & Errors** | Explicit AI consent gate, daily quota enforcement, structured `ErrorStateCard` retry flow | `SpeakReadyRobolectricTest`, `SpeakReadyQaJourneyTest` |
| **H — Settings, Accessibility, RTL & Privacy** | English variant chips, dynamic color switch, destructive confirmation dialog, DPDP/GDPR info page, `fontScale = 1.5f`, Arabic RTL resources | `SpeakReadyQaJourneyTest` |

---

## 3. Manual / Live-Device Checks Marked `BLOCKED` in Container

- Live `SpeechRecognizer` microphone acoustic capture & hardware TTS audio output on physical Android devices (no ADB/emulator audio loop in cloud build container).
- Live UMP Consent Form EEA/India network rendering and real AdMob test-ad fill on physical hardware.
- Play Console internal track upload & pre-launch report with production upload keystore (`my-upload-key.jks`).
