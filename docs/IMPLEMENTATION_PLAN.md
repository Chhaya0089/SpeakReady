# SpeakReady — Implementation Plan (Phases 2–23)

> **Superseded on 2026-12-04:** Historical implementation plan completed and followed by the `SR-001`–`SR-028` upgrade. See [`/docs/IMPLEMENTATION_CHANGELOG.md`](IMPLEMENTATION_CHANGELOG.md) and [`/docs/FINAL_PROJECT_AUDIT.md`](FINAL_PROJECT_AUDIT.md) for what actually shipped.

## Phase 3: Original Brand Identity & Assets
1. **SVG Sources (`/docs/brand_assets/`):** Create clean vector SVGs for Primary Horizontal Logo, Square Brand Mark, Adaptive Foreground, Adaptive Background, Monochrome Icon, Light/Dark/Transparent Logos, Splash Mark, Social Mark, and App Store Feature Graphic using `#191B3A`, `#7568F5`, `#55D6B0`, `#FFFFFF`, `#F6F6FB`.
2. **Android VectorDrawables & Launcher Icons:**
   - Replace raster JPEG foreground with crisp Android `VectorDrawable` XMLs (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `ic_launcher_monochrome.xml`, `ic_speakready_mark.xml`, `ic_speakready_splash.xml`, `ic_empty_state.xml`, `ic_milestone_trophy.xml`).
   - Update `mipmap-anydpi-v26/ic_launcher*.xml` with `<monochrome>`.
   - Render square & circular-masked PNGs (`ic_launcher.png`, `ic_launcher_round.png`) across `mdpi`..`xxxhdpi` via ImageMagick; remove unused template raster icon files.
   - Add `values-night/themes.xml` and splash styling in `values/themes.xml`.
   - Refresh `img_onboarding_hero` and `img_feature_graphic` in SpeakReady's palette as optimized WebP/PNG assets.

## Phases 4–6: Design System, Motion & Complete UI/UX Redesign
1. Create `ui/theme/DesignTokens.kt` centralizing colors, spacing, shapes, elevation, borders, icon sizes, and reduced-motion-aware specs; update `Color.kt`, `Theme.kt` (add dynamic color option + canonical `#191B3A`/`#7568F5`/`#55D6B0`/`#F6F6FB`), and `Type.kt`.
2. Expand `CommonComponents.kt` and `GamificationComponents.kt` with `SpeakReadyBrandLogo`, `SpeakReadyCard` (press scale + elevation feedback), `LoadingStateCard`, `EmptyStateCard`, `ErrorStateCard`, `ConfirmationDialog`, animated XP/level counters, and `MilestoneCelebrationOverlay` (optional lightweight confetti respecting `reducedMotion`).
3. Add animated `NavHost` transitions in `MainActivity.kt` (respecting `reducedMotion`) plus branded splash loader.
4. Redesign all screens (`Onboarding`, `Home`, `Learn` & `LessonDetail`, `SpeakingPractice`, `Vocabulary`, `Grammar` & `Challenge30Day`, `InterviewSimulator`, `Roleplay`, `BossChallenge`, `AiCompanion`, `Progress`, `Profile`, `AvatarStudio`, `Settings`, `InfoPage`) preserving all verified `testTag`s and test labels.

## Phases 7–14: Global English, Learning, i18n, Database Reliability
1. Add `domain/GlobalEnglishHelper.kt` + `EnglishVariant` (`INDIA`, `US`, `UK`) in `Models.kt` & `SettingsStore.kt` + `TtsController` / `SpeechRecognitionController` locale switching (`en-IN`, `en-US`, `en-GB`).
2. Add `res/values/strings.xml`, `res/values-hi/strings.xml`, `res/values-gu/strings.xml`, and `res/values-ar/strings.xml` (RTL verification) + locale-aware `DateUtils` & `LocalizationUtils` (`NumberFormat`, `BCP 47`, `AppLocalizations` alignment).
3. Upgrade `SpeakReadyDatabase` to `version = 3` with `MIGRATION_2_3` adding indices & FK safely, `withTransaction` in `OfflineSpeakReadyRepository`, midnight rollover safety in `SpeakReadyViewModel`, and explicit `backup_rules.xml` / `data_extraction_rules.xml`.

## Phases 15–17: AdMob Production Guard, Privacy/Security & R8
1. Add `BuildConfig.ADMOB_IS_TEST_CONFIG` in `app/build.gradle.kts` (preserving `signingConfigs`/`signingConfig`); in release (`!BuildConfig.DEBUG`) when real IDs are missing, `AdManager` exposes explicit configuration warning and safely disables production serving.
2. Add comprehensive `proguard-rules.pro` rules and verify release minification/shrinking where compatible without breaking debug/release builds.
3. Expand `InfoPageScreen` with complete DPDP, GDPR/UK, US privacy disclosures, Speech/AI processing details, and SDK inventory.

## Phases 18–23: Static Analysis, Automated QA, Release Verification & Final Docs
1. Run `gradle :app:lintDebug`, fix any critical/high findings.
2. Expand unit, Room migration (`1->2` & `2->3`), UI component, screen, RTL, HI/GU locale, font scale `1.5f`, offline/failure, and Journeys A–H Robolectric tests; run `gradle :app:testDebugUnitTest`.
3. Verify `:app:assembleDebug`, `:app:bundleDebug`, `:app:assembleRelease`, `:app:bundleRelease` (recording exact signing status if external upload keystore is absent).
4. Write all Phase 22 docs in `/docs/` and deliver the Phase 23 A–R Executive Report strictly grounded in measured outputs.
