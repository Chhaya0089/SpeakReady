# SpeakReady — Release Readiness Checklist

**Application ID:** `com.aistudio.speakready.kvnxmq`  
**Version:** `1.0.0` (`versionCode = 1`)  
**Minimum / Target SDK:** Android 7.0 (`minSdk = 24`) / Android 16 (`targetSdk = 36`)

---

## 1. Verification Gate Status

| Gate | Command / Check | Status | Details |
| --- | --- | --- | --- |
| **Android Lint** | `gradle :app:lintDebug` | **PASS** | `0` errors, `62` advisory warnings |
| **Release Vital Lint** | `gradle :app:lintVitalRelease` | **PASS** | Passed during `:app:assembleRelease` |
| **Unit + Migration + UI Tests** | `gradle :app:testDebugUnitTest` | **PASS** | `37` executed, `37` passed, `0` failed, `0` skipped |
| **Debug APK & AAB** | `gradle :app:assembleDebug :app:bundleDebug` | **PASS** | Generated `app/build/outputs/apk/debug/app-debug.apk` & `app/build/outputs/bundle/debug/app-debug.aab` |
| **R8 Shrinking & Resource Opt.** | `gradle :app:minifyReleaseWithR8` | **PASS** | Code & resource shrinking completed cleanly under `:app:assembleRelease` |
| **Signed Release APK / AAB** | `:app:packageRelease` / `:app:bundleRelease` | **BLOCKED** | Missing upload keystore `/app/applet/my-upload-key.jks` (`STORE_PASSWORD` / `KEY_PASSWORD` env vars not configured in container) |
| **Live Emulator / Physical Device** | Hardware mic/TTS/AdMob visual QA | **BLOCKED** | Container environment has no ADB or streaming Android Emulator access |
| **Production AdMob IDs** | `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, etc. | **PENDING DEPLOYMENT CONFIG** | Defaults use Google test IDs; release runtime safely blocks serving test IDs via `ADMOB_IS_TEST_CONFIG` |

---

## 2. Pre-Play-Store Deployment Steps for Release Owner

1. **Provision Release Signing:** Supply `KEYSTORE_PATH` (or place `my-upload-key.jks` at repo root) along with `STORE_PASSWORD` and `KEY_PASSWORD` environment variables.
2. **Configure Live AdMob Unit IDs:** Inject production `ADMOB_APP_ID`, `ADMOB_BANNER_ID`, `ADMOB_INTERSTITIAL_ID`, `ADMOB_REWARDED_ID`, and `ADMOB_NATIVE_ID` environment variables at release CI/build time so `BuildConfig.ADMOB_IS_TEST_CONFIG == false`.
3. **Verify Firebase App Check & AI Logic:** Ensure release SHA-256 certificate is registered in Firebase Console for Play Integrity / reCAPTCHA App Check and `google-services.json` matches the live project.
4. **Build Signed Play Bundle:** Run `gradle :app:bundleRelease` and upload the signed `.aab` along with `/docs/brand_assets/speakready_icon_512.png` and `/docs/brand_assets/speakready_feature_graphic.png` to Google Play Console Internal Testing first.
5. **Run Device Hardware Smoke Check:** On a physical Android device, verify `RECORD_AUDIO` prompt, live `SpeechRecognizer` + `TextToSpeech` across `en-IN` / `en-US` / `en-GB`, UMP privacy dialog, and WorkManager daily reminder notifications.
