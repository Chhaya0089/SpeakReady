# SpeakReady — QA Test Plan

## 1. Test Pyramid & Verification Strategy

Because the build container runs headless JVM and Robolectric Compose UI tests without an interactive Android Emulator or `adb`, automated verification covers four layers plus a documented physical-device manual QA checklist:

1. **Pure Domain & Localization Unit Tests (`SpeakReadyDomainTest`, `ExampleUnitTest`):** Deterministic validation of LCS order-aware sentence coverage (`orderedCoveragePercent`, `orderPreserved`), 5-indicator `InterviewEvaluation`, SM-2 spacing (`>= 1` day miss scheduling), 4-question placement (`Zero-Start`..`Advanced`), `VOICE_FINAL` quest gating, `GlobalEnglishHelper`, `LocalizationUtils`, `DateUtils`, and `AiCompanionService` buffered JSON validation + 3-turn prompt history.
2. **Room v1→v2→v3→v4 Migration & AI Isolation Tests (`SpeakReadyDatabaseMigrationTest`):** SQLite `SupportSQLiteOpenHelper` schema upgrades (`MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`), v3 indices & FK `ON DELETE CASCADE`, `withTransaction` atomic rollback, additive seeding preserving user progress, legacy AI turn migration to isolated `AiHistoryDatabase`, `attemptKey` replay idempotency, strict quiz validation, and independent `clearAiHistory()`.
3. **Robolectric UI, Accessibility, RTL & Critical User Journeys (`SpeakReadyRobolectricTest`, `SpeakReadyQaJourneyTest`, `ExampleRobolectricTest`):** Compose UI verification of Onboarding, localized Hindi/Dark Home, Speaking Studio LCS UI + `SpeechInputPanel` partial-transcript submit lock, Interview STAR + 60s mock timer, Vocabulary search/empty reset/SM-2 deck, Grammar quiz recording, 30-Day Challenge, Roleplay turns, AI Consent/Error cards, Settings + destructive confirmation dialog, DPDP/GDPR disclosures, `fontScale = 1.5f` + `reducedMotion`, monochrome notification icon + reminder strings, and Arabic RTL XML resources.
4. **Static Analysis & Build Verification:** `gradle :app:lintDebug`, `:app:assembleDebug`, `:app:bundleDebug`, `:app:lintVitalRelease`, and `:app:minifyReleaseWithR8`.

---

## 2. Critical User Journey Coverage Matrix

| Journey | Scope | Automated Suite Coverage | Device Status |
| --- | --- | --- | --- |
| **A — Onboarding & Theme/Locale** | 6-step onboarding, `Zero-Start` placement, dark mode & Hindi localized Home | `SpeakReadyRobolectricTest`, `SpeakReadyDomainTest` | Robolectric PASS; Device **NOT RUN** |
| **B & C — Structured Track & Lesson Mastery** | Track cards (`Pre-A1..C2`), lesson replay idempotency, Global English card, additive seeding | `SpeakReadyQaJourneyTest`, `SpeakReadyDatabaseMigrationTest` | Robolectric PASS; Device **NOT RUN** |
| **Speaking Practice** | `SpeechInputPanel` partial-transcript submit lock, LCS coverage + order notice | `SpeakReadyRobolectricTest`, `SpeakReadyDomainTest` | Robolectric PASS; Mic Hardware **NOT RUN** |
| **D — Grammar & 30-Day Challenge** | Grammar quiz validation & submission, Challenge day 1 unlock & badge claim | `SpeakReadyQaJourneyTest`, `SpeakReadyDatabaseMigrationTest` | Robolectric PASS; Device **NOT RUN** |
| **E — Vocabulary SM-2 & Roleplay** | Vocab filters/reset & SM-2 `nextReviewAt >= 1` day; Roleplay LCS custom scoring | `SpeakReadyQaJourneyTest`, `SpeakReadyDomainTest` | Robolectric PASS; Device **NOT RUN** |
| **F — Interview Simulator & Boss** | 5-indicator self-study rubric + disclaimer, STAR guide, 60s mock timer, Boss checkpoint | `SpeakReadyRobolectricTest`, `SpeakReadyDomainTest` | Robolectric PASS; Device **NOT RUN** |
| **G — AI Companion Safety & Isolation** | Consent gate, atomic daily quota, strict `kotlinx.serialization` JSON validation, `AiHistoryDatabase` wipe | `SpeakReadyDomainTest`, `SpeakReadyRobolectricTest`, `SpeakReadyDatabaseMigrationTest`, `SpeakReadyQaJourneyTest` | Robolectric PASS; Live Gemini **BLOCKED** |
| **H — Settings, Accessibility, RTL & Privacy** | `EnglishVariant`, dynamic color, Keep/Delete consent-off dialog, DPDP/GDPR info page, `fontScale = 1.5f`, AR RTL | `SpeakReadyQaJourneyTest` | Robolectric PASS; TalkBack **NOT RUN** |

---

## 3. Manual / Live-Device Checks Remaining (`BLOCKED` / `NOT RUN` in Container)

- Live `SpeechRecognizer` microphone capture & `TextToSpeech` playback across `en-IN` / `en-US` / `en-GB`.
- Live Firebase App Check + Gemini network calls (`AiCompanionService`), cancellation latency, and quota exhaustion UX.
- Live UMP Consent Form rendering, production AdMob fill, WorkManager reminder delivery across midnight/Doze, Android Auto Backup exclusion verification, and TalkBack traversal.
- Signed `:app:bundleRelease` build using production upload keystore and Play Console internal track pre-launch report.
