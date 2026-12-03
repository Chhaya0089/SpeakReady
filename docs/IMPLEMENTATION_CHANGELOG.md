# SpeakReady — Implementation Changelog

## Summary of Changes Completed in SPEAKREADY GLOBAL Upgrade

### 1. Brand Assets, Drawables, and App Theme XML
- Added source vector & raster brand assets under `/docs/brand_assets/`.
- Added Android VectorDrawables (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `ic_launcher_monochrome.xml`, `ic_speakready_mark.xml`, `ic_speakready_mark_mono.xml`, `ic_speakready_splash.xml`, `ic_empty_state.xml`, `ic_milestone_trophy.xml`).
- Updated `mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml` with `<monochrome>` layers and generated `mdpi`–`xxxhdpi` PNG launcher assets.
- Updated `res/values/colors.xml`, `res/values/themes.xml`, and `res/values-night/themes.xml` to align native splash and window bars with SpeakReady's `#191B3A` / `#7568F5` / `#55D6B0` / `#F6F6FB` palette.
- Added WebP graphics `img_onboarding_hero.webp` and `img_feature_graphic.webp`.

### 2. Design System, Motion, and Reusable Components
- Added `ui/theme/DesignTokens.kt` (`SpeakReadyBrandPalette`, `SpeakReadySpacing`, `SpeakReadyRadii`, `SpeakReadyElevation`, `SpeakReadyBorders`, `SpeakReadyIconSizes`, `SpeakReadyMotion`).
- Updated `ui/theme/Color.kt`, `ui/theme/Theme.kt` (optional `useDynamicColor` toggle defaulting to brand theme), and `ui/theme/Type.kt`.
- Upgraded `ui/components/CommonComponents.kt` and `ui/components/GamificationComponents.kt` with `SpeakReadyBrandLogo`, `SpeakReadyCard`, `LoadingStateCard`, `EmptyStateCard`, `ErrorStateCard`, `SpeakReadyConfirmationDialog`, `GlobalEnglishComparisonCard`, animated progress indicators, and `MilestoneCelebrationOverlay` honoring `reducedMotion`.

### 3. Screen-by-Screen Modernization
- **Navigation (`MainActivity.kt`):** Added branded splash state, `NavHost` slide/fade transitions guarded by `reducedMotion`, and clean top/bottom/rail navigation wiring.
- **Onboarding & Home (`OnboardingScreen.kt`, `HomeScreen.kt`):** Added Global English variant selector, `SpeakReadyBrandLogo`, midnight quota rollover checks, streak/XP summary cards, and adaptive spacing.
- **Learning Core (`LearnAndLessonScreens.kt`, `SpeakingPracticeScreen.kt`, `VocabularyScreen.kt`, `GrammarAndChallengeScreens.kt`):** Adopted `DesignTokens`, `SpeakReadyCard`, `GlobalEnglishComparisonCard`, `EmptyStateCard`, SM-2 spaced repetition boost flows, and `LocalActivity.current` for rewarded ad triggers.
- **Career, AI & Gamification (`InterviewSimulatorScreen.kt`, `RoleplayScreen.kt`, `BossChallengeScreen.kt`, `AiCompanionScreen.kt`, `ProgressScreen.kt`):** Adopted `DesignTokens`, `LoadingStateCard`/`ErrorStateCard`/`EmptyStateCard`, `reducedMotion`-aware progress bars and timer gauges, locale-formatted dates, and Global English pronunciation tips.
- **Profile, Settings & Privacy (`ProfileAndSettingsScreens.kt`):** Added `EnglishVariant` selector, `useDynamicColor` toggle, `AdManager.configurationError` alert card, destructive `SpeakReadyConfirmationDialog` for data reset, and expanded DPDP Act 2023 / GDPR / US privacy & SDK disclosures in `InfoPageScreen`.

### 4. Domain, Speech, Localization, and Persistence Hardening
- Added `domain/GlobalEnglishHelper.kt` and updated `models/Models.kt` + `settings/SettingsStore.kt` with `EnglishVariant` (`INDIA`, `US`, `UK`) and `useDynamicColor`.
- Updated `speech/SpeechServices.kt` to switch `TextToSpeech` and `SpeechRecognizer` locales dynamically (`en-IN`, `en-US`, `en-GB`).
- Added `localization/LocalizationUtils.kt` and `res/values{,-hi,-gu,-ar}/strings.xml` (including full Arabic CLDR plurals `zero`, `one`, `two`, `few`, `many`, `other`).
- Upgraded `SpeakReadyDatabase` to `version = 3` with `MIGRATION_2_3` (5 query indices, `grammar_quizzes` FK + `ON DELETE CASCADE`, orphan cleanup).
- Wrapped multi-table mutations in `OfflineSpeakReadyRepository` inside `database.withTransaction`.
- Added reactive midnight rollover tracking in `SpeakReadyViewModel`.

### 5. Build, Privacy Backup Rules, Ad Safety & Tests
- Updated `app/build.gradle.kts` (`ADMOB_IS_TEST_CONFIG`, R8 `isMinifyEnabled = true` and `isShrinkResources = true` for `release`, preserving `signingConfigs`).
- Expanded `app/proguard-rules.pro` for Kotlinx Serialization, Room, ViewModel, Google Mobile Ads Next-Gen SDK, UMP, Firebase AI Logic, and App Check.
- Updated `backup_rules.xml` and `data_extraction_rules.xml` to whitelist only `speakready_database` and `datastore/speakready_settings.preferences_pb`.
- Fixed all 7 Android Lint errors (backup XMLs, `LocalActivity.current`, Arabic plurals).
- Expanded tests across `SpeakReadyDomainTest`, `SpeakReadyDatabaseMigrationTest`, `SpeakReadyRobolectricTest`, and `SpeakReadyQaJourneyTest`.
