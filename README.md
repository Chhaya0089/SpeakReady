# SpeakReady – Multilingual Language Learning & Speaking Studio

**SpeakReady** is a free-first, offline-capable native Android application built with **Kotlin** and **Jetpack Compose (Material 3)**. It pairs a beginner-first guided experience (`LearnerExperienceMode`, 4-step Onboarding + Quick Start, calm Home with progressive disclosure) with a full English course (`Pre-A1`–`C2`) and **10 target languages** (`English (IN/US/GB)`, `Spanish`, `Japanese`, `French`, `German`, `Hindi`, `Gujarati`, and RTL `Arabic`) across **Speaking, Reading, Writing (Handwriting Ink), Listening, Live Translator, Practice Arcade, Vocabulary, Interview, Roleplay, and AI Teacher** studios.

---

## Key Architecture & Features

- **Package / Application ID:** `com.aistudio.speakready.kvnxmq` (`namespace = "com.example"`)
- **SDK Targets:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1` (AGP `9.1.1`, Kotlin `2.4.21`)
- **Beginner-First Progressive Disclosure (`LearnerExperienceMode`):**
  - **4-Step Onboarding (`OnboardingScreen`):** Interface/explanation language + one-tap Quick Start -> Target language with honest `CurriculumCoverageLevel` disclosure -> Comfort level + optional 4-Q check -> Daily pace & experience mode (zero `POST_NOTIFICATIONS` prompts during onboarding).
  - **Calm Home (`HomeScreen`):** Top target-language switcher pill, **Continue Learning** hero, **Today's Plan**, **4 Core Skills 2×2 Grid** (`Reading`, `Writing`, `Listening`, `Speaking`), compact progress summary, weekly streak, and collapsible **More Tools & Advanced Practice** (`home_more_tools_toggle`).
- **Independent Multilingual Settings (`SettingsStore`):**
  - Separate **Interface Language** (`en`, `hi`, `gu`), **Native/Explanation Language**, **Target Learning Language** (`LanguageCatalog`: 10 targets / 8 families), **Learner Experience Mode**, **TTS Engine & Voice**, **Wi-Fi-only Offline Model Downloads**, and bounded local **Writing Drafts** (`writingDrafts`).
- **Account-Free Offline Curriculum (`Pre-A1` through `C2`):**
  - **Full English (`FULL_A0_C2`):** `65` micro-lessons (`Pre-A1`–`C2`), `312` CEFR-tagged vocabulary words with SM-2-inspired spaced repetition, `52` interview Q&As with 5-indicator self-study feedback, `9` grammar modules (`15` quizzes), `7` roleplays, `30`-day plan, and `5` Boss Checkpoints.
  - **Starter Studio Packs (`STARTER_PACK` for 7 non-English targets):** Bundled Reading, Writing, Listening, Speaking prompts & AI tutor context with transparent coverage labeling.
  - **Reading Studio (`ReadingScreen`):** 5-step guided flow (`1. See -> 2. Listen -> 3. Tap Word -> 4. Translate -> 5. Check`), RTL Arabic layout support, glossary `Listen`, and `Save Word` (`SavedSentenceEntity`).
  - **Writing Studio (`WritingScreen`):** Custom Jetpack Compose ink canvas backed by **Google ML Kit Digital Ink Recognition (`19.0.0`)** + keyboard IME fallback + persistent local `Save Draft` + recent writing attempts.
  - **Listening Studio (`ListeningScreen`):** Adjustable-speed synthetic device TTS drills with explicit synthetic-audio disclosure and missing-voice install launcher.
  - **Live Translator (`LiveTranslatorScreen`):** Offline-first **ML Kit Translation (`17.0.3`)** + **Language ID (`17.0.6`)** + **SpeechRecognizer** + locale-matched TTS + `Save Phrase`.
  - **Practice Arcade (`ArcadeGameScreen`):** 3 curriculum-linked modes (`Word Match`, `Sentence Builder`, `Listen & Pick`), 5-question rounds, and `PracticeActivityType.ARCADE_GAME` (`20 XP`, `8/day` cap).
  - **Language Packs Manager (`LanguagePacksScreen`):** Per-language coverage disclosure, ML Kit Translation & Digital Ink download/delete controls, and device TTS/STT inspector.
- **Honest Speech & Evaluation (`SpeechServices.kt` & `EvaluationEngine.kt`):**
  - Strict `PartialTranscript` / `FinalTranscript` state split, BCP-47 locale targeting without silent `en-US` fallback for non-English targets, API 31+/33+ on-device recognition checks, and Unicode + CJK character-chunk LCS scoring (`compareSpokenSentence`).
  - `PronunciationCapabilityRegistry` explicitly marks phoneme-level pronunciation scoring as unsupported on standard `SpeechRecognizer` (`"Not assessed"`).
- **10-Mode Multilingual AI Teacher (`AiCompanionScreen`):**
  - Uses **Firebase AI Logic (`Firebase.ai`)** + **Firebase App Check** (no Gemini API key in `.env` or source).
  - One-tap beginner starter prompt chips + collapsible `TeacherMode`/Persona/Scenario panel (`ai_mode_selector_toggle`), explicit opt-in consent, atomic mutex-protected 15 turns/day quota with failure refund, and backup-excluded `AiHistoryDatabase`.
- **Per-Language Isolated Persistence (`Room v5`):**
  - `SpeakReadyDatabase` (**Room v5**, `MIGRATION_1_2` -> `MIGRATION_2_3` -> `MIGRATION_3_4` -> `MIGRATION_4_5`) isolates `language_profiles` and logs `skill_attempts` while preserving all prior user progress.
- **Conservative Monetization & Release Guardrails:**
  - Google Mobile Ads Next-Gen SDK (`1.7.0`) + UMP Consent (`4.0.0`) with zero ads during onboarding or active TTS/mic sessions and `BuildConfig.ADMOB_IS_TEST_CONFIG` release guard.

---

## Developer Setup & Build Commands

> **Important Environment Notes:**
> - Run **`gradle`** directly rather than `./gradlew`.
> - Do **not** create or edit `local.properties` (`ANDROID_SDK_ROOT` is configured in the container environment).
> - Do **not** modify `debug.keystore`, `debug.keystore.base64`, or `signingConfigs` in `app/build.gradle.kts`.

```bash
# Run all 58 JVM unit, Room v1..v5 migration, and Robolectric Compose UI tests
gradle :app:testDebugUnitTest

# Run Android Lint on debug variant
gradle :app:lintDebug

# Build debug APK & Android App Bundle
gradle :app:assembleDebug :app:bundleDebug

# Verify Release R8 shrinking & vital lint (signed :app:bundleRelease requires release keystore & secrets)
gradle :app:lintVitalRelease
gradle :app:minifyReleaseWithR8
```

---

## Documentation Index (`/docs/` & `/play_store/`)
- **Product Roadmap (Android & Future iOS):** [`/docs/NEXT_PHASE_PRODUCT_ROADMAP.md`](docs/NEXT_PHASE_PRODUCT_ROADMAP.md)
- **Beginner-First UX & Screen Redesign:** [`/docs/BEGINNER_UX_REDESIGN.md`](docs/BEGINNER_UX_REDESIGN.md)
- **Language Capability Matrix:** [`/docs/LANGUAGE_CAPABILITY_MATRIX.md`](docs/LANGUAGE_CAPABILITY_MATRIX.md)
- **Game & Learning Evidence Design:** [`/docs/GAME_LEARNING_DESIGN.md`](docs/GAME_LEARNING_DESIGN.md)
- **Google Integrations, Quotas & Costs:** [`/docs/GOOGLE_INTEGRATIONS_AND_COSTS.md`](docs/GOOGLE_INTEGRATIONS_AND_COSTS.md)
- **Android Device QA Matrix:** [`/docs/ANDROID_DEVICE_QA.md`](docs/ANDROID_DEVICE_QA.md)
- **Google Play Launch Plan:** [`/play_store/GOOGLE_PLAY_LAUNCH_PLAN.md`](play_store/GOOGLE_PLAY_LAUNCH_PLAN.md)
- **Canonical Status & Audit:** [`/docs/FINAL_PROJECT_AUDIT.md`](docs/FINAL_PROJECT_AUDIT.md)
- **Verification Results:** [`/docs/QA_TEST_RESULTS.md`](docs/QA_TEST_RESULTS.md)
- **Release Checklist:** [`/docs/RELEASE_READINESS.md`](docs/RELEASE_READINESS.md)
- **Implementation Changelog:** [`/docs/IMPLEMENTATION_CHANGELOG.md`](docs/IMPLEMENTATION_CHANGELOG.md)
- **Security & Privacy Review:** [`/docs/SECURITY_PRIVACY_REVIEW.md`](docs/SECURITY_PRIVACY_REVIEW.md)
- **App Feature Guide:** [`/docs/APP_DOCUMENTATION.md`](docs/APP_DOCUMENTATION.md)
- **Multilingual Architecture & Speech Honesty:** [`/docs/MULTILINGUAL_ARCHITECTURE.md`](docs/MULTILINGUAL_ARCHITECTURE.md), [`/docs/SPEECH_AND_PRONUNCIATION.md`](docs/SPEECH_AND_PRONUNCIATION.md)
