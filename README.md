# SpeakReady – English Speaking & Interview Practice

**SpeakReady** is a free, offline-first native Android application built with **Kotlin** and **Jetpack Compose (Material 3)** to help adult learners, job seekers, freshers, and working professionals build a practical 10-minute daily English communication habit—with bilingual guidance in **English**, **Hindi**, and **Gujarati**, plus **Global English (`en-IN`, `en-US`, `en-GB`)** voice and usage support.

---

## Key Architecture & Features

- **Package / Application ID:** `com.aistudio.speakready.kvnxmq` (`namespace = "com.example"`)
- **SDK Targets:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1` (AGP `9.1.1`, Kotlin `2.4.21`)
- **Account-Free Offline Curriculum (`Pre-A1` through `C2`):**
  - `65+` micro-lessons across 6 tracks (`basics`, `daily`, `interview`, `workplace`, `customer_service`, `advanced`) including Pre-A1 literacy/phonics foundations and `Zero-Start (Pre-A1)` onboarding
  - `312+` CEFR-tagged vocabulary words with IPA phonetics, US/UK comparisons, favorites, and SM-2 spaced-repetition recall scheduling
  - `52` interview questions with STAR guide, timed mock practice, and transparent 5-indicator self-study feedback
  - `9` grammar modules (`15` multi-format quizzes), `7` multi-turn workplace roleplay scenarios, `30`-day speaking plan, and `5` Boss Checkpoints
- **Deterministic Speech & Evaluation:**
  - `TextToSpeech` (`0.75x` / `1.0x` / `1.2x`) and `SpeechRecognizer` with strict `PartialTranscript` / `FinalTranscript` state splitting, RMS metering, and instant typed fallback
  - Order-aware Longest Common Subsequence (`orderedCoveragePercent`) sentence comparison (`EvaluationEngine`)
- **Optional AI Conversation Companion (Firebase AI Logic):**
  - Uses **Firebase AI Logic (`Firebase.ai`)** authenticated with **Firebase App Check** (reCAPTCHA / debug provider via `app/google-services.json`); **no Gemini API key needs to be placed in `.env` or source code**
  - Explicit user opt-in consent (`aiCoachConsentGranted`), atomic concurrency-safe 15 turns/day local quota, buffered structured JSON validation via `kotlinx.serialization.json`, 3-turn context memory, and one-tap deletion
- **Privacy-Isolated Persistence:**
  - `SpeakReadyDatabase` (**Room v4**, `MIGRATION_1_2` -> `MIGRATION_2_3` -> `MIGRATION_3_4`) stores curriculum progress, XP deduplication (`xp_events`), and replay-idempotent activity/quiz logs
  - `AiHistoryDatabase` stores optional AI turns in a separate SQLite file excluded from Android Auto Backup (`backup_rules.xml` & `data_extraction_rules.xml`)
  - `SettingsStore` (Jetpack DataStore Preferences) persists user preferences and daily quota tracking
- **Conservative Monetization & Release Guardrails:**
  - Google Mobile Ads Next-Gen SDK (`1.7.0`) + UMP Consent (`4.0.0`) with zero ads during onboarding or active TTS/mic sessions
  - `BuildConfig.ADMOB_IS_TEST_CONFIG` prevents sample test AdMob IDs from serving in non-debug builds

---

## Developer Setup & Build Commands

> **Important Environment Notes:**
> - Run **`gradle`** directly rather than `./gradlew`.
> - Do **not** create or edit `local.properties` (`ANDROID_SDK_ROOT` is configured in the container environment).
> - Do **not** modify `debug.keystore`, `debug.keystore.base64`, or `signingConfigs` in `app/build.gradle.kts`.

### Common Commands
```bash
# Run all JVM unit, Room migration, and Robolectric Compose UI tests (offline GCS Maven mirror configured in app/build.gradle.kts)
gradle :app:testDebugUnitTest

# Run Android Lint on debug variant
gradle :app:lintDebug

# Build debug APK & Android App Bundle
gradle :app:assembleDebug :app:bundleDebug

# Verify Release R8 shrinking & vital lint (full signed packaging requires release keystore & secrets)
gradle :app:lintVitalRelease :app:minifyReleaseWithR8
```

### Release Configuration Environment Variables
Supply these securely via CI/build environment variables or AI Studio Secrets (never commit credentials):
- **AdMob Production IDs:** `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, `ADMOB_INTERSTITIAL_ID`, `ADMOB_REWARDED_ID`, `ADMOB_NATIVE_ID`
- **Release Upload Keystore:** `KEYSTORE_PATH` (default `${rootDir}/my-upload-key.jks`), `STORE_PASSWORD`, `KEY_PASSWORD`

---

## Documentation Index (`/docs/`)
- **Canonical Status & Audit:** [`/docs/FINAL_PROJECT_AUDIT.md`](docs/FINAL_PROJECT_AUDIT.md)
- **Verification Results:** [`/docs/QA_TEST_RESULTS.md`](docs/QA_TEST_RESULTS.md)
- **Release Checklist:** [`/docs/RELEASE_READINESS.md`](docs/RELEASE_READINESS.md)
- **Privacy & Security Review:** [`/docs/SECURITY_PRIVACY_REVIEW.md`](docs/SECURITY_PRIVACY_REVIEW.md)
- **App Feature Guide:** [`/docs/APP_DOCUMENTATION.md`](docs/APP_DOCUMENTATION.md)
- **Play Store Listing Pack:** [`/play_store/GOOGLE_PLAY_SUBMISSION.md`](play_store/GOOGLE_PLAY_SUBMISSION.md)
