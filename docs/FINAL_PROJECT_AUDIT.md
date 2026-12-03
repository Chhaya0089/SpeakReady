# SpeakReady — Final Project Audit

**Application ID:** `com.aistudio.speakready.kvnxmq`  
**Namespace:** `com.example`  
**Version:** `1.0.0` (`versionCode = 1`)  
**SDK Targets:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36` (Minor API Level 1)  
**Architecture:** Native Kotlin + Jetpack Compose + Material 3 + MVVM + Room v3 + DataStore + Navigation Compose (`@Serializable`)

---

## 1. Executive Architecture Summary

SpeakReady – English Speaking & Interview Practice is a structured, offline-first Android application designed around a focused 10-minute daily speaking, vocabulary, grammar, interview, and workplace roleplay workflow, with optional Firebase AI Logic coaching and Google Mobile Ads Next-Gen SDK monetization.

### Core Modules & Packages (`app/src/main/java/com/example/`)
| Package / File | Responsibility |
| --- | --- |
| `MainActivity.kt`, `SpeakReadyApplication.kt` | Single-activity Compose host, edge-to-edge setup, UMP/AdMob startup hook, App Check initialization (`configureAppCheck`), WorkManager reminder channel setup, adaptive navigation shell (`NavigationBar` / `NavigationRail`). |
| `navigation/SpeakReadyRoutes.kt` | `@Serializable` type-safe Navigation Compose route keys across 16 destinations (`Onboarding`, `Home`, `Learn`, `LessonDetail`, `Speaking`, `Vocabulary`, `Grammar`, `Challenge30Day`, `Interview`, `Roleplay`, `BossChallenge`, `AiCompanion`, `Progress`, `Profile`, `AvatarStudio`, `Settings`, `InfoPage`). |
| `database/Entities.kt`, `database/SpeakReadyDatabase.kt` | Room database (`version = 3`), 13 entities, 9 DAOs, explicit `MIGRATION_1_2` and `MIGRATION_2_3`, 5 query indices, and `grammar_quizzes` foreign key with `ON DELETE CASCADE`. |
| `repositories/SpeakReadyRepository.kt` | Repository interface + `OfflineSpeakReadyRepository` enforcing atomic `database.withTransaction` updates across lessons, quizzes, boss challenges, XP deduplication ledger (`xp_events`), achievements, SM-2 vocabulary scheduling, and data reset. |
| `domain/GlobalEnglishHelper.kt`, `domain/LearningIntelligence.kt`, `domain/EvaluationEngine.kt`, `domain/GamificationEngine.kt` | Deterministic speaking comparison, STAR interview rubric scoring, SM-2 spaced repetition intervals, US/UK/Indian Global English comparisons, XP/level calculations, and Rest-Day Shield streak protection. |
| `speech/SpeechServices.kt` | Real `TextToSpeech` and `SpeechRecognizer` controllers supporting dynamic BCP 47 locale switching (`en-IN`, `en-US`, `en-GB`), RMS audio telemetry, and graceful fallback when speech recognition services are unavailable. |
| `settings/SettingsStore.kt` | DataStore Preferences persistence for language (`en`, `hi`, `gu`), English variant (`INDIA`, `US`, `UK`), daily minutes, focus/minimal modes, dynamic color opt-in, reduced motion, sound feedback, privacy/AI consents, midnight rollover date tracking, and avatar selection. |
| `ai/AiCoachService.kt`, `ai/AppCheckHelper.kt` | Firebase AI Logic (`Firebase.ai`) conversational coach gated by explicit user opt-in and midnight-resettable daily turn quota, protected by App Check (reCAPTCHA / debug provider). |
| `ads/AdManager.kt` | Google Mobile Ads Next-Gen SDK + UMP Consent manager with conservative placement guards, audio-active suppression, and release test-ID blocking (`ADMOB_IS_TEST_CONFIG`). |
| `localization/LocalizationUtils.kt`, `localization/LocalizedStrings.kt` | Bilingual UI copy engine (`en`, `hi`, `gu`), `NumberFormat`/`DateFormat` wrappers, RTL verification (`ar` XML resources), and 10-language global expansion roadmap. |
| `ui/theme/DesignTokens.kt`, `Color.kt`, `Theme.kt`, `Type.kt` | Centralized spacing, radii, elevation, borders, icon sizes, motion specs (`reducedMotion`), brand palette, Material 3 color schemes, and typography scale. |
| `ui/components/CommonComponents.kt`, `GamificationComponents.kt` | Reusable brand header, press-animated `SpeakReadyCard`, `LoadingStateCard`, `EmptyStateCard`, `ErrorStateCard`, `SpeakReadyConfirmationDialog`, `GlobalEnglishComparisonCard`, `SpeechInputPanel`, and milestone overlays. |
| `ui/screens/*.kt` | 12 Jetpack Compose screen files implementing all primary, practice, career, AI, progress, avatar, settings, and privacy flows. |

---

## 2. Audit Resolution Status

| Category | Pre-Upgrade Gap | Resolved State |
| --- | --- | --- |
| Brand Identity & Launcher | Generic/uncoordinated launcher assets and inline mock visuals | Custom SVGs (`/docs/brand_assets/`), VectorDrawables (`ic_launcher*`, `ic_speakready_mark*`, `ic_empty_state`, `ic_milestone_trophy`), `<monochrome>` adaptive icons, mipmap PNGs across `mdpi`–`xxxhdpi`, WebP hero/feature graphics. |
| Design System & Screens | Scattered inline dimensions, basic empty boxes, inconsistent motion | Centralized `DesignTokens.kt`; `SpeakReadyCard`, `LoadingStateCard`, `EmptyStateCard`, `ErrorStateCard`, and `SpeakReadyConfirmationDialog` adopted across all screens; `reducedMotion` respected across transitions and animations. |
| Database Reliability | Room v2 missing query indices, no `grammar_quizzes` FK constraint, non-transactional multi-table writes | Upgraded to Room v3 (`MIGRATION_2_3`), added 5 indices (`trackId`, `categoryId`, `dateKey` x2, `grammarLessonId`), `ON DELETE CASCADE` FK with orphan cleanup, and `database.withTransaction` in repository mutations. |
| Global English & Locale UX | Fixed English accent and hardcoded formatting in places | Added `EnglishVariant` (`INDIA`, `US`, `UK`), `GlobalEnglishHelper` + `GlobalEnglishComparisonCard`, TTS/STT `en-IN`/`en-US`/`en-GB` switching, `LocalizationUtils` locale formatting, and Arabic (`values-ar`) RTL resource verification. |
| AdMob & Release Safety | Test IDs could silently serve if shipped in release | Added `BuildConfig.ADMOB_IS_TEST_CONFIG` guard blocking test IDs in release builds, `AdManager.configurationError` banner in Settings, explicit backup rules, and comprehensive `proguard-rules.pro`. |
| Privacy & Play Readiness | Partial policy copy, basic confirmation text | Full India DPDP Act 2023, EU/UK GDPR, US State Privacy, and third-party SDK/storage disclosure in `InfoPageScreen`, destructive `SpeakReadyConfirmationDialog` for data wipe, and whitelisted backup XMLs. |
