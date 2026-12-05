# SpeakReady — Release Readiness Checklist

**Application ID:** `com.aistudio.speakready.kvnxmq`  
**Version:** `1.0.0` (`versionCode = 1`)  
**Minimum / Target SDK:** Android 7.0 (`minSdk = 24`) / Android 16 (`targetSdk = 36`, `compileSdk = 36.1`)  
**Current Classification:** **DEVELOPMENT / QA CANDIDATE (NOT `RELEASE READY`)**

---

## 1. Verification Gate Status (Observed 2026-12-04)

| Gate | Command / Check | Status | Details |
| --- | --- | --- | --- |
| **Unit + Migration + Robolectric UI Tests** | `gradle :app:testDebugUnitTest` | **PASS** | `43` executed, `43` passed, `0` failed, `0` skipped |
| **Android Lint (Debug)** | `gradle :app:lintDebug` | **PASS** | `0` errors, `62` non-blocking advisory warnings |
| **Debug APK & AAB** | `gradle :app:assembleDebug :app:bundleDebug` | **PASS** | Built `app-debug.apk` & `app-debug.aab` cleanly |
| **Release Vital Lint & R8 Shrinking** | `gradle :app:lintVitalRelease :app:minifyReleaseWithR8` | **PASS** | R8 shrinking and release vital lint passed (`BUILD SUCCESSFUL`) |
| **Signed Release APK / AAB** | `:app:packageRelease` / `:app:bundleRelease` | **BLOCKED** | External upload keystore `/app/applet/my-upload-key.jks` and `STORE_PASSWORD` / `KEY_PASSWORD` secrets absent (`signingConfigs` preserved untouched) |
| **Production AdMob IDs** | `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, etc. | **PENDING DEPLOYMENT CONFIG** | Defaults use Google test IDs; release runtime safely blocks serving test IDs via `BuildConfig.ADMOB_IS_TEST_CONFIG` |
| **Live Emulator / Physical Device QA** | Mic/TTS/TalkBack/AdMob/WorkManager/App Check | **NOT RUN / BLOCKED** | No ADB or streaming Android Emulator access in container |

---

## 2. Mandatory Steps Before Play Store Production Release

1. **Provision Release Signing:** Supply `KEYSTORE_PATH` (or place `my-upload-key.jks` at repo root) along with `STORE_PASSWORD` and `KEY_PASSWORD` environment variables.
2. **Configure Live AdMob Unit IDs:** Inject production `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, `ADMOB_INTERSTITIAL_ID`, `ADMOB_REWARDED_ID`, and `ADMOB_NATIVE_ID` environment variables at release build time so `BuildConfig.ADMOB_IS_TEST_CONFIG == false`.
3. **Verify Firebase App Check & AI Logic:** Register release SHA-256 certificate in Firebase Console for Play Integrity / reCAPTCHA App Check, confirm `app/google-services.json`, and verify live quota alerts in Firebase Console.
4. **Replace Placeholder Support & Policy Links:** Update `support@speakready-app.example` in `ProfileAndSettingsScreens.kt` and `GOOGLE_PLAY_SUBMISSION.md`, and host a live Privacy Policy URL matching Android Auto Backup & AI history disclosures.
5. **Execute Physical-Device QA:** Test live `RECORD_AUDIO` mic speech recognition (`PartialTranscript` -> `FinalTranscript`), `TextToSpeech` (`en-IN`/`en-US`/`en-GB`), UMP consent form, WorkManager reminders, TalkBack traversal, and `bundleRelease` on real Android hardware before promoting beyond Internal Testing.
