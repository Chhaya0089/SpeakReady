# SpeakReady — QA Test Plan

**Last Updated:** 2026-12-05 (aligned with [`/docs/QA_TEST_RESULTS.md`](QA_TEST_RESULTS.md) and [`/docs/ANDROID_DEVICE_QA.md`](ANDROID_DEVICE_QA.md))

## 1. Test Pyramid & Verification Strategy

Because the build container runs headless JVM and Robolectric Compose UI tests without an interactive Android Emulator or `adb`, automated verification covers four layers plus a documented physical-device manual QA checklist:

1. **Pure Domain & Localization Unit Tests (`SpeakReadyDomainTest`, `ExampleUnitTest`):** Deterministic validation of LCS order-aware sentence coverage (`orderedCoveragePercent`, `orderPreserved`), 5-indicator `InterviewEvaluation`, SM-2-inspired spacing (`>= 1` day miss scheduling), 4-question placement (`Zero-Start`..`Advanced`), `VOICE_FINAL` quest gating, `XP_ARCADE_GAME = 20` & `dailyCapFor(ARCADE_GAME) = 8`, `GlobalEnglishHelper`, `LocalizationUtils`, `DateUtils`, and `AiCompanionService` buffered JSON validation + 3-turn prompt history.
2. **Room v1→v2→v3→v4→v5 Migration & AI Isolation Tests (`SpeakReadyDatabaseMigrationTest`):** SQLite `SupportSQLiteOpenHelper` schema upgrades (`MIGRATION_1_2` through `MIGRATION_4_5`), `language_profiles` & `skill_attempts` per-language isolation, v3 indices & FK `ON DELETE CASCADE`, `withTransaction` atomic rollback, additive seeding preserving user progress, legacy AI turn migration to isolated `AiHistoryDatabase`, `attemptKey` replay idempotency, strict quiz validation, and independent `clearAiHistory()`.
3. **Robolectric UI, Multilingual, Accessibility, RTL & Critical User Journeys (`SpeakReadyRobolectricTest`, `SpeakReadyQaJourneyTest`, `MultilingualPlatformTest`, `ExampleRobolectricTest`):** Compose UI verification of **4-step onboarding + Quick Start**, **Beginner-First Home (`4 Core Skills` + `home_more_tools_toggle`)**, localized Hindi/Dark Home, Speaking Studio LCS UI + `SpeechInputPanel` partial-transcript submit lock, **Reading Studio (5-step flow + glossary Save Word)**, **Writing Studio (Digital Ink + Save Draft)**, **Listening Studio**, **LanguagePacks (`packs_coverage_note`)**, **LiveTranslatorScreen**, **ArcadeGameScreen (full 5-question round)**, **AI Companion (starter chips + collapsible `ai_mode_selector_toggle`)**, Interview STAR + 60s mock timer, Vocabulary search/empty reset/SM-2 deck, Grammar quiz recording, 30-Day Challenge, Roleplay turns, Settings + destructive confirmation dialog, DPDP/GDPR disclosures, `320dp` width, `fontScale = 1.5f` / `1.75f` + `reducedMotion`, monochrome notification icon, and Arabic RTL layout/resources.
4. **Static Analysis & Build Verification:** `gradle :app:lintDebug`, `:app:assembleDebug`, `:app:bundleDebug`, `:app:lintVitalRelease`, and `:app:minifyReleaseWithR8`.

---

## 2. Critical User Journey Coverage Matrix

| Journey | Scope | Automated Suite Coverage | Device Status |
| --- | --- | --- | --- |
| **A — Onboarding & Beginner Home** | 4-step onboarding, Quick Start skip, `LearnerExperienceMode`, `4 Core Skills` + `home_more_tools_toggle`, dark mode & Hindi Home | `SpeakReadyRobolectricTest`, `SpeakReadyDomainTest` | Robolectric PASS; Device **NOT RUN** |
| **B & C — Structured Track & Lesson Mastery** | Track cards (`Pre-A1..C2`), lesson replay idempotency, Global English card, additive seeding | `SpeakReadyQaJourneyTest`, `SpeakReadyDatabaseMigrationTest` | Robolectric PASS; Device **NOT RUN** |
| **D — Multilingual Studios, Translator & Arcade** | 10 languages (`FULL_A0_C2` vs `STARTER_PACK`), Reading glossary Save Word, Writing Save Draft, Listening, `LiveTranslatorScreen`, `ArcadeGameScreen` | `MultilingualPlatformTest` (`13/13`), `SpeakReadyDomainTest` | Robolectric PASS; Live ML Kit / TTS / Mic **NOT RUN** |
| **E — Speaking, Grammar, Challenge & Vocab** | `SpeechInputPanel` partial-transcript lock, LCS coverage, Grammar quiz persistence, Challenge day claim, Vocab SM-2 future miss (`>= 1` day) | `SpeakReadyRobolectricTest`, `SpeakReadyQaJourneyTest`, `SpeakReadyDomainTest` | Robolectric PASS; Mic Hardware **NOT RUN** |
| **F — Interview Simulator, Roleplay & Boss** | 5-indicator self-study rubric + disclaimer, STAR guide, 60s timer, Roleplay LCS scoring, Boss checkpoint | `SpeakReadyRobolectricTest`, `SpeakReadyQaJourneyTest`, `SpeakReadyDomainTest` | Robolectric PASS; Device **NOT RUN** |
| **G — AI Companion Safety & Progressive Disclosure** | Starter prompt chips, collapsible `ai_mode_selector_toggle`, consent gate, atomic daily quota + refund, `kotlinx.serialization` validation, `AiHistoryDatabase` wipe | `SpeakReadyDomainTest`, `SpeakReadyRobolectricTest`, `SpeakReadyDatabaseMigrationTest`, `MultilingualPlatformTest` | Robolectric PASS; Live Gemini **BLOCKED / NOT RUN** |
| **H — Settings, Accessibility, RTL & Privacy** | Independent languages, Keep/Delete consent-off dialog, DPDP/GDPR info page, `320dp`, `fontScale = 1.5f` / `1.75f`, AR RTL | `SpeakReadyQaJourneyTest`, `MultilingualPlatformTest` | Robolectric PASS; TalkBack **NOT RUN** |

---

## 3. Manual / Live-Device Checks Remaining (`BLOCKED` / `NOT RUN` in Container)

See [`/docs/ANDROID_DEVICE_QA.md`](ANDROID_DEVICE_QA.md) for full hardware protocols:
- Live `SpeechRecognizer` microphone capture & `TextToSpeech` voice playback/installation across all 10 `LanguageCatalog` targets.
- Live Google ML Kit Translation & Digital Ink network downloads and offline inference.
- Live Firebase App Check + Gemini network calls (`AiCompanionService`), cancellation latency, and quota exhaustion UX.
- Live UMP Consent Form, production AdMob fill, WorkManager notification delivery, Android Auto Backup exclusion verification, TalkBack traversal, and signed `:app:bundleRelease` install/upgrade testing.
