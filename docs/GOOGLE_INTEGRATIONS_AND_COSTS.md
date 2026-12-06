# SpeakReady — Google Integrations, Free-Tier Limits & Cost Guardrails

**Last Updated:** 2026-12-05  
**Core Principle:** SpeakReady remains **100% usable offline and without payment**. Cloud AI is an optional, consent-gated companion—never a prerequisite for lessons, vocabulary, studios, or translator basics.

---

## 1. Integration Inventory & Current Configuration

| Google Technology | Artifact / Version | Current Code Status | Cost & Quota Model | Live Verification Status |
| --- | --- | --- | --- | --- |
| **Firebase AI Logic (`Firebase.ai`)** | `com.google.firebase:firebase-bom:35.1.0` (`firebase-ai`) | `AiCompanionService.kt` (`gemini-4-hydrogen` primary / `gemini-3.5-flash-lite` fallback), strict JSON `Schema.obj`, `600`-char prompt cap, `3`-turn history cap, atomic `15` turns/day UX quota with failure refund, backup-excluded `AiHistoryDatabase`. | SDK integration has no per-app fee; Gemini model usage, rate limits, and billing eligibility depend on the connected Firebase project's active tier/quota. Never promise unlimited free AI. | Unit/Robolectric verified (consent, quota lock/refund, JSON parser, cancel, retry); **live cloud inference NOT RUN** in container. |
| **Firebase App Check** | `firebase-appcheck-debug`, `firebase-appcheck-recaptcha` | `AppCheckHelper.configureAppCheck(context, intent)` attaches `DebugAppCheckProviderFactory` in debug builds and `RecaptchaAppCheckProviderFactory` in release when `recaptcha_site_key` is present. | Included with Firebase; protects project quota from abusive automated traffic. | **NEEDS PRODUCTION CONSOLE SETUP:** Automatic Firebase AI Logic App Check enforcement documented from **2 Nov 2026**; verify Play Integrity / reCAPTCHA site key and release SHA-256 in Firebase Console before release. |
| **ML Kit On-Device Translation** | `com.google.mlkit:translate:17.0.3` | `MlKitTranslatorService` + `MlKitLanguagePackManager` (`LanguagePacksScreen`, `LiveTranslatorScreen`) with explicit download/delete, `wifiOnlyDownloads` default `true`, and unavailable-pack guidance. | **Free on-device inference** after ~30 MB per-language model download. | Compile, R8 & screen-UI verified; **live model download network flow NOT RUN** in container. |
| **ML Kit Language Identification** | `com.google.mlkit:language-id:17.0.6` | `MlKitLanguageDetector` used in `LiveTranslatorScreen` to suggest likely source language without silently overriding user course choice. | **Free bundled thin on-device model.** | Compile, R8 & fallback tested; **live inference NOT RUN** in container. |
| **ML Kit Digital Ink Recognition** | `com.google.mlkit:digital-ink-recognition:19.0.0` | `MlKitHandwritingService` (`com.google.mlkit.vision.digitalink.recognition.*`) backing `WritingScreen` ink canvas + keyboard fallback. | **Free on-device inference** after ~20 MB script model download. | Compile, R8 & canvas fallback tested; **live stroke download/recognition NOT RUN** in container. |
| **Android `TextToSpeech` (OS Built-In)** | Framework API | `TtsController` enumerates installed engines/voices, enforces exact `bcp47Tag`, triggers `ACTION_INSTALL_TTS_DATA` on missing voice (never silent `en-US` fallback). | **Free OS capability** (voice packs downloaded via user's device TTS engine). | Unit/UI tested; **physical hardware voice playback NOT RUN** in container. |
| **Android `SpeechRecognizer` (OS Built-In)** | Framework API | `SpeechRecognitionController` strictly splits `PartialTranscript` / `FinalTranscript`, probes API 31+ `isOnDeviceRecognitionAvailable` & API 33+ `checkRecognitionSupport`. | **Free OS / Google App service** (offline support depends on OEM/device packs). | Unit/Robolectric tested; **live microphone loop NOT RUN** in container. |
| **Google Mobile Ads Next-Gen + UMP** | `ads-mobile-sdk:1.7.0`, `user-messaging-platform:4.0.0` | `AdManager` suppresses ads on Onboarding, Recording, TTS, AI Chat, Boss, Minimal Mode; caps interstitials (`3` lessons / `15m` / `3/day`); `BuildConfig.ADMOB_IS_TEST_CONFIG` blocks sample test IDs in release. | Monetization optional; production `ADMOB_*` IDs required before release. | `AdManager` prod guard unit-tested; **live UMP form & ad render NOT RUN**. |

---

## 2. Optional Cloud Services Evaluation (Not Added — Deliberate Cost Protection)

- **Google Cloud Text-to-Speech & Cloud Speech-to-Text:** Evaluated for future optional premium voice fidelity. **Not integrated** in `v1.0.0` because:
  1. Both are meter-billed Google Cloud APIs once monthly character/audio free allowances are exceeded.
  2. Embedding static Cloud service-account keys in an Android APK is insecure; production use would require a dedicated authenticated backend proxy and hard user spend caps.
  3. Built-in Android `TextToSpeech` + `SpeechRecognizer` + ML Kit cover SpeakReady's offline, free-first requirements without exposing billing risk.
- **Experimental ML Kit GenAI (Gemini Nano / AICore):** Not required for core learning; device coverage varies across `minSdk = 24`–`36` hardware, so SpeakReady keeps stable `ML Kit Translate/LangID/Ink` + optional `Firebase.ai`.

---

## 3. Security & Cost Safeguards Summary

1. **Zero hardcoded API keys:** `.env` / source contain zero Gemini or Cloud API keys; `AiCompanionService` relies solely on Firebase project config (`app/google-services.json`) + App Check.
2. **Double quota defense:** Client-side `SettingsStore.consumeAiQuotaTurnIfAvailable` coroutine `Mutex` caps UX turns (`15/day`, `600` chars/input, `3`-turn history), while Firebase Console + App Check enforce backend quota protection.
3. **Consent & Erasure:** Zero AI traffic runs when `aiCoachConsentGranted == false`, and `AiHistoryDatabase` (`speakready_ai_history_db`) stays excluded from Android Auto Backup (`backup_rules.xml`, `data_extraction_rules.xml`) with independent `clearAiHistory()`.
