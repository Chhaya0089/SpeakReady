# SpeakReady — Release Readiness Checklist

**Application ID:** `com.aistudio.speakready.kvnxmq`  
**Version:** `1.0.0` (`versionCode = 1`)  
**Minimum / Target SDK:** Android 7.0 (`minSdk = 24`) / Android 16 (`targetSdk = 36`, `compileSdk = 36.1`)  
**Current Classification:** **DEVELOPMENT / QA CANDIDATE (NOT `RELEASE READY`)**

---

## 1. Verification Gate Status (Observed 2026-12-05)

| Gate | Command / Check | Status | Details |
| --- | --- | --- | --- |
| **Unit + Migration + Robolectric UI Tests** | `gradle :app:testDebugUnitTest` | **PASS** | `54` executed, `54` passed, `0` failed, `0` skipped |
| **Android Lint (Debug)** | `gradle :app:lintDebug` | **PASS** | `0` errors, `64` non-blocking advisory warnings |
| **Debug APK & AAB** | `gradle :app:assembleDebug :app:bundleDebug` | **PASS** | Built debug APK & AAB cleanly |
| **Release Vital Lint & R8 Shrinking** | `gradle :app:minifyReleaseWithR8` (+ `lintVitalRelease`) | **PASS** | R8 shrinking with ML Kit, Room v5, Kotlinx Serialization, and Firebase rules passed (`exit code 0`) |
| **Signed Release APK / AAB** | `:app:packageRelease` / `:app:bundleRelease` | **BLOCKED** | External upload keystore `/app/applet/my-upload-key.jks` and `STORE_PASSWORD` / `KEY_PASSWORD` secrets absent (`signingConfigs` preserved untouched) |
| **Production AdMob IDs** | `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, etc. | **PENDING DEPLOYMENT CONFIG** | Defaults use Google test IDs; release runtime safely blocks serving test IDs via `BuildConfig.ADMOB_IS_TEST_CONFIG` |
| **Live Emulator / Physical Device QA** | Mic/TTS/ML Kit Downloads/App Check/TalkBack | **NOT RUN / BLOCKED** | No ADB or streaming Android Emulator access in container |

---

## 2. Mandatory Steps Before Play Store Production Release

1. **Provision Release Signing:** Supply `KEYSTORE_PATH` (or place `my-upload-key.jks` at repo root) along with `STORE_PASSWORD` and `KEY_PASSWORD` environment variables.
2. **Configure Live AdMob Unit IDs:** Inject production `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, `ADMOB_INTERSTITIAL_ID`, `ADMOB_REWARDED_ID`, and `ADMOB_NATIVE_ID` environment variables at release build time so `BuildConfig.ADMOB_IS_TEST_CONFIG == false`.
3. **Verify Firebase App Check & AI Logic:** Register release SHA-256 certificate in Firebase Console for Play Integrity / reCAPTCHA App Check and verify live quota/rate limits in Firebase Console.
4. **Replace Placeholder Support & Policy Links:** Update `support@speakready-app.example` in `ProfileAndSettingsScreens.kt` and `/play_store/GOOGLE_PLAY_SUBMISSION.md`, and host a live Privacy Policy URL covering ML Kit on-device downloads, speech APIs, and backup-excluded AI history.
5. **Execute Physical-Device QA:** Test live `RECORD_AUDIO` speech recognition, `TextToSpeech` voice install flows (`ACTION_INSTALL_TTS_DATA`) across all 10 `LanguageCatalog` targets, ML Kit Translation & Digital Ink downloads/inference, UMP consent, TalkBack traversal, and `bundleRelease` on physical Android hardware.
