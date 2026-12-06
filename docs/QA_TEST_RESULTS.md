# SpeakReady — QA Test & Lint Results

**Date:** 2026-12-05  
**Environment:** Headless Linux Container (`compileSdk = 36.1`, `targetSdk = 36`, `minSdk = 24`, Robolectric SDK `36` via GCS Maven Central mirror configured in `app/build.gradle.kts`, no ADB/emulator or live hardware audio/network).

---

## 1. Command Execution Summary

| Verification Gate | Command | Outcome | Observed Result |
| --- | --- | --- | --- |
| **Unit, Migration & Robolectric UI Tests** | `gradle :app:testDebugUnitTest --console=plain` | **PASS** | `58` executed, `58` passed, `0` failed, `0` skipped (`BUILD SUCCESSFUL`) |
| **Android Lint (Debug)** | `gradle :app:lintDebug --console=plain` | **PASS** | `0` errors, `64` non-blocking advisory warnings (`app/build/reports/lint-results-debug.xml`) |
| **Debug APK & AAB Packaging** | `gradle :app:assembleDebug :app:bundleDebug --console=plain` | **PASS** | `BUILD SUCCESSFUL` |
| **Release Vital Lint** | `gradle :app:lintVitalRelease --console=plain` | **PASS** | `BUILD SUCCESSFUL` (`exit code 0`) |
| **Release R8 Code Shrinking** | `gradle :app:minifyReleaseWithR8 --console=plain` | **PASS** | `BUILD SUCCESSFUL` (`exit code 0`) |
| **Signed Release APK / AAB Packaging** | `:app:packageRelease` / `:app:bundleRelease` | **BLOCKED** | External upload keystore `/app/applet/my-upload-key.jks` and `STORE_PASSWORD`/`KEY_PASSWORD` env vars absent (`signingConfigs` untouched) |
| **Physical Device / Emulator Hardware & SDK QA** | Manual Hardware QA (`docs/ANDROID_DEVICE_QA.md`) | **NOT RUN / BLOCKED** | No ADB, live microphone loop, physical TTS voices, ML Kit model download network calls, TalkBack traversal, or live Firebase App Check attestation in build container |

---

## 2. Automated Test Breakdown (`testDebugUnitTest`)

| Test Suite | Executed | Passed | Failed | Skipped | Focus |
| --- | --- | --- | --- | --- | --- |
| `com.example.ExampleUnitTest` | `1` | `1` | `0` | `0` | Baseline arithmetic sanity check |
| `com.example.ExampleRobolectricTest` | `1` | `1` | `0` | `0` | App resource resolution (`R.string.app_name` = `SpeakReady`) |
| `com.example.SpeakReadyDomainTest` | `13` | `13` | `0` | `0` | LCS `orderedCoveragePercent`, 5-indicator `InterviewEvaluation`, SM-2-inspired miss scheduling (`>= 1` day), placement level (`Zero-Start`..`Advanced`), `VOICE_FINAL` quest gating, `XP_ARCADE_GAME = 20` & `dailyCapFor(ARCADE_GAME) = 8`, `GlobalEnglishHelper`, `LocalizationUtils`, `DateUtils`, `AiCompanionService` `kotlinx.serialization.json` strict validation & 3-turn history |
| `com.example.SpeakReadyDatabaseMigrationTest` | `4` | `4` | `0` | `0` | Room `1->2->3->4->5` migrations (`language_profiles` & `skill_attempts` creation + v4 row preservation + per-language isolation), v3 indices + FK `ON DELETE CASCADE`, `withTransaction` atomic rollback, additive Pre-A1..C2 seeding, legacy AI turn migration to `AiHistoryDatabase`, replay `attemptKey` idempotency, quiz input validation, independent `clearAiHistory()` |
| `com.example.SpeakReadyRobolectricTest` | `13` | `13` | `0` | `0` | Seeding counts (`>= 65` / `>= 312`), XP deduplication, `1->5` vocab migration, AI consent & quota gates, **4-step onboarding**, **Quick Start skip**, **Beginner-First Home (`4 Core Skills` + `home_more_tools_toggle`)**, Dark Mode + Hindi localized Home, Speaking Studio LCS coverage UI, Interview STAR + 60s mock timer, Progress & Boss screens, AI Consent card, monochrome notification icon + localized reminder strings, `SpeechInputPanel` partial-transcript submit lock |
| `com.example.SpeakReadyQaJourneyTest` | `13` | `13` | `0` | `0` | State cards, `LearnScreen`, `LessonDetailScreen` Global English card, `VocabularyScreen` empty-state & SM-2 deck, Grammar quiz persistence, 30-Day Challenge claim, Roleplay turns, AI error retry card, Settings switches & destructive confirmation dialog, DPDP/GDPR info page, Profile (`fontScale = 1.5f` + `reducedMotion`), Avatar Studio, Arabic RTL resource verification & `AdManager` prod guard |
| `com.example.MultilingualPlatformTest` | `13` | `13` | `0` | `0` | 10-language / 8-family catalog & **`CurriculumCoverageLevel` (`FULL_A0_C2` vs `STARTER_PACK`) matrix**, Unicode (`es`, `hi`, `gu`, `ar`) + Japanese character-chunk LCS scoring, `PronunciationCapabilityRegistry` honest non-phonetic boundaries, 10 `TeacherMode` prompt construction & structured JSON parsing, separate `interfaceLanguage`/`nativeLanguage`/`targetLanguageId`/`learnerExperienceMode`/`writingDrafts`/`wifiOnlyDownloads` persistence + atomic quota reserve/refund, Reading (incl. **glossary Save Word**), Writing (incl. **Save Draft**), Listening, LanguagePacks (`packs_coverage_note`), AI screen (**starter chips + `ai_mode_selector_toggle`**), **`LiveTranslatorScreen`**, **`ArcadeGameScreen` full 5-question round**, plus `320dp`, `1.75f` fontScale & RTL Arabic layout rendering |
| **Total** | **`58`** | **`58`** | **`0`** | **`0`** | **100% Automated Pass Rate** |

---

## 3. Manual / Device QA Required Before Store Launch (`NOT RUN`)

See [`/docs/ANDROID_DEVICE_QA.md`](ANDROID_DEVICE_QA.md) for the full pre-launch device verification protocol:
1. Live `SpeechRecognizer` (`RECORD_AUDIO`, API 31+/33+ on-device checks) and acoustic `TextToSpeech` voice switching + `ACTION_INSTALL_TTS_DATA` across all 10 `LanguageCatalog` targets.
2. Live **Google ML Kit** on-device model downloads & inference (`Translate`, `LanguageIdentification`, `DigitalInkRecognition`) over Wi-Fi-only vs cellular networks.
3. Live **Firebase AI Logic** + **App Check** production attestation (`Play Integrity` / `reCAPTCHA`), request cancellation, and consent-off deletion.
4. Live **UMP Consent Form**, production **AdMob** rendering (`ADMOB_IS_TEST_CONFIG == false`), TalkBack screen-reader traversal, RTL Arabic focus order, and upgrade/`bmgr` backup exclusion checks.
