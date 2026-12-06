# SpeakReady — Android Device & Hardware QA Matrix

**Last Updated:** 2026-12-05  
**Container Environment:** Headless Linux (`compileSdk = 36.1`, `targetSdk = 36`, `minSdk = 24`, Robolectric SDK `36`). **No ADB, streaming emulator, audio hardware, or live Play Integrity environment exists inside the build container.**

---

## 1. Honest Separation: Automated vs. Hardware Verification

### Automated Checks Executed (`PASS`)
- **`gradle :app:testDebugUnitTest --console=plain`:** `58` executed, `58` passed, `0` failed, `0` skipped (`ExampleUnitTest`, `ExampleRobolectricTest`, `SpeakReadyDomainTest`, `SpeakReadyDatabaseMigrationTest`, `SpeakReadyRobolectricTest`, `SpeakReadyQaJourneyTest`, `MultilingualPlatformTest`).
- **`gradle :app:lintDebug`:** `0` errors, `64` non-blocking advisory warnings.
- **`gradle :app:assembleDebug :app:bundleDebug`:** `BUILD SUCCESSFUL`.
- **`gradle :app:lintVitalRelease` & `gradle :app:minifyReleaseWithR8`:** `BUILD SUCCESSFUL` (`exit code 0`).
- **UI Layout Stress Covered in Robolectric:** Compact `320dp` width (`MultilingualPlatformTest`), `fontScale = 1.5f` (`SpeakReadyQaJourneyTest`), `fontScale = 1.75f` (`MultilingualPlatformTest`), `reducedMotion`, Dark Mode, Hindi (`hi`), and Arabic RTL (`ar`) resource wrapping.

### Physical Device & Hardware Checks (`NOT RUN / BLOCKED`)

| QA Category | Test Scenario | Status | Why / Required Hardware & Action |
| --- | --- | --- | --- |
| **Live Microphone & STT** | Grant `RECORD_AUDIO`, speak phrases in `en-IN`, `es-ES`, `hi-IN`, `ja-JP`, `ar-SA`; verify `PartialTranscript` -> `FinalTranscript`, noise timeout, permission denial recovery, and API 31+/33+ `isOnDeviceRecognitionAvailable`. | **NOT RUN** | Requires physical Android mic + Google Speech Services / OEM recognizer. |
| **Live Hardware TTS** | Play target audio in Lessons, Reading, Listening, Translator, Arcade; test missing voice detection (`voiceMissingForTarget`) and `ACTION_INSTALL_TTS_DATA` system flow across all 10 languages. | **NOT RUN** | Requires physical audio output + installed OEM/Google TTS engine voices. |
| **Live ML Kit Network Downloads** | Download/delete Translation (`~30 MB`) & Digital Ink (`~20 MB`) packs on Wi-Fi vs cellular (`wifiOnlyDownloads = true` block check); translate offline in Airplane Mode; write handwritten Japanese/Hindi/Arabic strokes. | **NOT RUN** | Requires real Google Play Services / ML Kit model CDN download and touch digitizer. |
| **Live Firebase AI Logic & App Check** | Complete consent flow -> send live prompts -> cancel mid-flight -> toggle Airplane Mode -> test Play Integrity / reCAPTCHA App Check attestation in release-configured build -> test quota limit at 15 turns. | **NOT RUN** | Requires live network, release SHA-256 registered in Firebase Console, and `recaptcha_site_key` / Play Integrity config. |
| **Monetization & UMP Consent** | Trigger EEA/UK UMP Consent dialog on first session after onboarding; verify banners/interstitials/rewarded ads with production IDs (`ADMOB_IS_TEST_CONFIG == false`) and verify zero ads during mic/TTS/onboarding. | **BLOCKED / NOT RUN** | Requires real production AdMob IDs and real Play Services / AdMob fill. |
| **Accessibility (TalkBack & Focus)** | Full TalkBack swipe traversal on Onboarding (4 steps), Beginner Home, 4 Studios, Live Translator, Arcade, AI Teacher; verify live announcements and RTL Arabic (`ar-SA`) focus order with embedded Latin/numbers. | **NOT RUN** | Robolectric assertions do not replace physical TalkBack screen-reader testing. |
| **System Lifecycle & Upgrades** | Install signed v4/prior APK -> populate lessons, vocab, AI history -> upgrade to v5 release AAB -> kill process (`adb shell am kill`) during quiz/writing draft -> verify WorkManager notification on Android 13+ (`POST_NOTIFICATIONS`) & `bmgr` Auto Backup excluding `speakready_ai_history_db`. | **BLOCKED / NOT RUN** | Requires signed release AAB (`my-upload-key.jks` absent) and physical Android `10`–`16` devices. |

---

## 2. Target Device Matrix for Pre-Launch Manual Sign-Off

| Tier | Representative Form Factor | Android OS | Required Checks |
| --- | --- | --- | --- |
| **Compact Phone** | `320dp`–`360dp` width (e.g., Pixel 4a / compact Android) | Android 11 / 12 | No clipped buttons, `FlowRow` chips wrap cleanly, keyboard (`adjustResize`) keeps Writing/Translator/AI composer visible. |
| **Mainstream Phone** | `411dp` width | Android 14 / 15 / 16 (API 34–36) | Edge-to-edge system bars, `POST_NOTIFICATIONS` permission flow in Settings, live Mic/TTS, ML Kit packs, UMP + AdMob. |
| **Tablet / Foldable** | `>= 840dp` expanded width | Android 15 / 16 | `NavigationRail` renders cleanly, wide grids and Live Translator panes stay readable without stretched distortion. |
| **RTL & Accessibility Config** | Device locale `ar-SA` + `fontScale = 1.75x` + TalkBack ON | Android 13+ | Reading RTL layout mirrors accurately, Latin/numbers remain coherent, all targets `>= 48dp`, zero cut-off captions. |

---

## 3. Release Blocking Summary

Do **NOT** mark SpeakReady as `RELEASE READY` until:
1. Upload keystore (`my-upload-key.jks`), `STORE_PASSWORD`, and `KEY_PASSWORD` build and sign `:app:bundleRelease`.
2. Production AdMob unit IDs are supplied (`BuildConfig.ADMOB_IS_TEST_CONFIG == false`).
3. Release Firebase App Check attestation passes on a physical Play-Store-installed or internal-test-track build.
4. Every **`NOT RUN`** row in Section 1 receives a physical-device `PASS` sign-off with device model, OS API, language, and date recorded.
