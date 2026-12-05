# SpeakReady – Multilingual Language Learning & Speaking Studio

**SpeakReady** is a free-first, offline-capable native Android application built with **Kotlin** and **Jetpack Compose (Material 3)**. It helps adults, students, and working professionals build a daily language habit across **10 target languages** (`English (IN/US/GB)`, `Spanish`, `Japanese`, `French`, `German`, `Hindi`, `Gujarati`, and RTL `Arabic`) with dedicated **Speaking, Reading, Writing (Handwriting Ink), Listening, Vocabulary, Interview, Roleplay, and 10-Mode AI Teacher** studios.

---

## Key Architecture & Features

- **Package / Application ID:** `com.aistudio.speakready.kvnxmq` (`namespace = "com.example"`)
- **SDK Targets:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1` (AGP `9.1.1`, Kotlin `2.4.21`)
- **Independent Multilingual Settings (`SettingsStore`):**
  - Separate **Interface Language** (`en`, `hi`, `gu`), **Native/Explanation Language**, **Target Learning Language** (`LanguageCatalog`: 10 targets / 8 language families), **TTS Engine & Voice**, **Proficiency Level**, and **Wi-Fi-only Offline Model Downloads**.
- **Account-Free Offline Curriculum (`Pre-A1` through `C2`):**
  - Full preserved English curriculum: `65` micro-lessons across 6 tracks (`Pre-A1`–`C2`), `312` CEFR-tagged vocabulary words with SM-2 spaced repetition, `52` interview Q&As with 5-indicator self-study feedback, `9` grammar modules (`15` quizzes), `7` roleplays, `30`-day plan, and `5` Boss Checkpoints.
  - **Reading Studio (`ReadingScreen`):** Original-script passages (including RTL Arabic), romanization, tap-to-reveal native meanings, inline glossaries, TTS playback, and comprehension quizzes.
  - **Writing Studio (`WritingScreen`):** Custom Jetpack Compose ink canvas backed by **Google ML Kit Digital Ink Recognition (`19.0.0`)** + keyboard IME fallback + script accuracy scoring.
  - **Listening Studio (`ListeningScreen`):** Adjustable-speed synthetic device TTS drills (Listen & Choose, Missing Word, Word Order, Dictation) with explicit synthetic-audio disclosure and missing-voice install launcher.
  - **Language Packs Manager (`LanguagePacksScreen`):** Per-language **ML Kit On-Device Translation (`17.0.3`)** and **Digital Ink (`19.0.0`)** download/delete controls plus TTS engine/voice and SpeechRecognizer on-device inspector.
- **Honest Speech & Evaluation (`SpeechServices.kt` & `EvaluationEngine.kt`):**
  - Strict `PartialTranscript` / `FinalTranscript` state split, BCP-47 locale targeting without silent `en-US` fallback for non-English targets, API 31+/33+ on-device recognition checks, and Unicode + CJK character-chunk LCS scoring (`compareSpokenSentence`).
  - `PronunciationCapabilityRegistry` explicitly marks phoneme-level pronunciation scoring as unsupported on standard `SpeechRecognizer` (`"Not assessed"`).
- **10-Mode Multilingual AI Teacher (Firebase AI Logic):**
  - Uses **Firebase AI Logic (`Firebase.ai`)** + **Firebase App Check** (reCAPTCHA / debug provider; no Gemini API key needed in `.env` or code).
  - Explicit opt-in consent, atomic mutex-protected 15 turns/day quota with failure refund, 10 `TeacherMode` personas, native-language explanations, structured JSON grammar/vocabulary/stress-tip parsing, and backup-excluded `AiHistoryDatabase`.
- **Per-Language Isolated Persistence (`Room v5`):**
  - `SpeakReadyDatabase` (**Room v5**, `MIGRATION_1_2` -> `MIGRATION_2_3` -> `MIGRATION_3_4` -> `MIGRATION_4_5`) adds `language_profiles` and `skill_attempts` while migrating and preserving all v4 user records.
- **Conservative Monetization & Release Guardrails:**
  - Google Mobile Ads Next-Gen SDK (`1.7.0`) + UMP Consent (`4.0.0`) with zero ads during onboarding or active TTS/mic sessions and `BuildConfig.ADMOB_IS_TEST_CONFIG` release guard.

---

## Developer Setup & Build Commands

> **Important Environment Notes:**
> - Run **`gradle`** directly rather than `./gradlew`.
> - Do **not** create or edit `local.properties` (`ANDROID_SDK_ROOT` is configured in the container environment).
> - Do **not** modify `debug.keystore`, `debug.keystore.base64`, or `signingConfigs` in `app/build.gradle.kts`.

```bash
# Run all 54 JVM unit, Room v1..v5 migration, and Robolectric Compose UI tests
gradle :app:testDebugUnitTest

# Run Android Lint on debug variant
gradle :app:lintDebug

# Build debug APK & Android App Bundle
gradle :app:assembleDebug :app:bundleDebug

# Verify Release R8 shrinking & vital lint (full signed packaging requires release keystore & secrets)
gradle :app:lintVitalRelease :app:minifyReleaseWithR8
```

---

## Documentation Index (`/docs/`)
- **Multilingual Architecture:** [`/docs/MULTILINGUAL_ARCHITECTURE.md`](docs/MULTILINGUAL_ARCHITECTURE.md)
- **Language Support & Capability Matrix:** [`/docs/LANGUAGE_SUPPORT_MATRIX.md`](docs/LANGUAGE_SUPPORT_MATRIX.md)
- **Speech, TTS & Pronunciation Honesty:** [`/docs/SPEECH_AND_PRONUNCIATION.md`](docs/SPEECH_AND_PRONUNCIATION.md)
- **Google AI & ML Kit Integration:** [`/docs/GOOGLE_AI_INTEGRATION.md`](docs/GOOGLE_AI_INTEGRATION.md)
- **Free Tier & Quota Guardrails:** [`/docs/FREE_TIER_AND_COST_LIMITS.md`](docs/FREE_TIER_AND_COST_LIMITS.md)
- **Canonical Status & Audit:** [`/docs/FINAL_PROJECT_AUDIT.md`](docs/FINAL_PROJECT_AUDIT.md)
- **Verification Results:** [`/docs/QA_TEST_RESULTS.md`](docs/QA_TEST_RESULTS.md)
- **Release Checklist:** [`/docs/RELEASE_READINESS.md`](docs/RELEASE_READINESS.md)
- **Privacy & Security Review:** [`/docs/SECURITY_PRIVACY_REVIEW.md`](docs/SECURITY_PRIVACY_REVIEW.md)
- **App Feature Guide:** [`/docs/APP_DOCUMENTATION.md`](docs/APP_DOCUMENTATION.md)
- **Play Store Listing Pack:** [`/play_store/GOOGLE_PLAY_SUBMISSION.md`](play_store/GOOGLE_PLAY_SUBMISSION.md)
