# SpeakReady — Release Readiness Checklist

**Application ID:** `com.aistudio.speakready.kvnxmq`  
**Version:** `1.0.0` (`versionCode = 1`)  
**Minimum / Target SDK:** Android 7.0 (`minSdk = 24`) / Android 16 (`targetSdk = 36`, `compileSdk = 36.1`)  
**Current Classification:** **DEVELOPMENT / DEVICE-QA CANDIDATE (NOT `RELEASE READY`)**

---

## 1. Verification Gate Status (Observed 2026-12-05)

| Gate | Command / Check | Status | Details |
| --- | --- | --- | --- |
| **Unit + Migration + Robolectric UI Tests** | `gradle :app:testDebugUnitTest --console=plain` | **PASS** | `58` executed, `58` passed, `0` failed, `0` skipped |
| **Android Lint (Debug)** | `gradle :app:lintDebug --console=plain` | **PASS** | `0` errors, `64` non-blocking advisory warnings |
| **Debug APK & AAB** | `gradle :app:assembleDebug :app:bundleDebug --console=plain` | **PASS** | Built debug APK & AAB cleanly |
| **Release Vital Lint** | `gradle :app:lintVitalRelease --console=plain` | **PASS** | Exit code `0` |
| **Release R8 Code Shrinking** | `gradle :app:minifyReleaseWithR8 --console=plain` | **PASS** | R8 shrinking with ML Kit, Room v5, Kotlinx Serialization, Navigation routes, and Firebase rules passed (`exit code 0`) |
| **Signed Release APK / AAB** | `:app:packageRelease` / `:app:bundleRelease` | **BLOCKED** | External upload keystore `/app/applet/my-upload-key.jks` and `STORE_PASSWORD` / `KEY_PASSWORD` secrets absent (`signingConfigs` preserved untouched) |
| **Production AdMob IDs** | `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, etc. | **PENDING DEPLOYMENT CONFIG** | Defaults use Google test IDs; release runtime safely blocks serving test IDs via `BuildConfig.ADMOB_IS_TEST_CONFIG` |
| **Live Emulator / Physical Device QA** | Mic/TTS/ML Kit Downloads/App Check/TalkBack | **NOT RUN / BLOCKED** | No ADB or streaming Android Emulator access in container (`docs/ANDROID_DEVICE_QA.md`) |

---

## 2. Mandatory Steps Before Play Store Production Release

1. **Provision Release Signing:** Supply `KEYSTORE_PATH` (or place `my-upload-key.jks` at repo root) along with `STORE_PASSWORD` and `KEY_PASSWORD` environment variables.
2. **Configure Live AdMob Unit IDs:** Inject production `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, `ADMOB_INTERSTITIAL_ID`, `ADMOB_REWARDED_ID`, and `ADMOB_NATIVE_ID` environment variables at release build time so `BuildConfig.ADMOB_IS_TEST_CONFIG == false`.
3. **Verify Firebase App Check & AI Logic:** Register release SHA-256 certificate in Firebase Console for Play Integrity / reCAPTCHA App Check (`Nov 2, 2026` automatic Firebase AI Logic enforcement milestone) and verify live quota/rate limits in Firebase Console.
4. **Replace Placeholder Support & Policy Links:** Update `support@speakready-app.example` in `ProfileAndSettingsScreens.kt` and `/play_store/GOOGLE_PLAY_LAUNCH_PLAN.md`, and host a live Privacy Policy URL covering ML Kit on-device downloads, speech APIs, and backup-excluded AI history.
5. **Execute Physical-Device QA:** Complete all `NOT RUN` rows in [`/docs/ANDROID_DEVICE_QA.md`](ANDROID_DEVICE_QA.md), capture live 4–8 Play Store screenshots (`play_store/GOOGLE_PLAY_LAUNCH_PLAN.md`), and verify signed `:app:bundleRelease` on physical Android 10–16 hardware.
