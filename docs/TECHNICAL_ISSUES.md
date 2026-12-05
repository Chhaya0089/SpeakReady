# SpeakReady — Technical Issues Identified (Phase 1 Audit)

> **Superseded on 2026-12-04:** Historical pre-upgrade issue log preserved for reference. Issues `1–9` and `SR-001`–`SR-028` are tracked with verified statuses in [`/docs/FINAL_PROJECT_AUDIT.md`](FINAL_PROJECT_AUDIT.md).

1. **HIGH — Launcher Icon & Adaptive Monochrome Defect**
   - `res/drawable/ic_launcher_foreground.xml` references raster JPEG `@drawable/speakready_app_icon_1796273269513` with a white square background placed atop `#0E2D49` (`ic_launcher_background.xml`).
   - `res/mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml` point `<monochrome>` to the same raster-wrapped foreground XML, breaking Android 13+ themed monochrome icon tinting.
   - `res/drawable/speakready_app_icon_1796273269513.jpg`, `img_feature_graphic.jpg`, and `img_onboarding_hero.jpg` do not share SpeakReady's `#191B3A` / `#7568F5` / `#55D6B0` visual identity.

2. **HIGH — Release AdMob Safety & Production Config Separation**
   - `app/build.gradle.kts` falls back to Google sample test IDs (`ca-app-pub-3940256099942544...`) for both `debug` and `release` when `ADMOB_*` env vars are absent.
   - `AdManager` does not currently block or warn when a non-debug (`!BuildConfig.DEBUG`) build has only test/sample IDs, risking accidental release with test units if deployed without env configuration.

3. **HIGH — Missing Android Resource Localization & Hardcoded Screen Strings**
   - `res/values/strings.xml` only defines `app_name`; no `values-hi/strings.xml`, `values-gu/strings.xml`, or RTL test resource (`values-ar/strings.xml`) exist.
   - Numerous screen headers, labels, empty states, and helper messages across all 12 screen files remain hardcoded in English instead of using `AppLocalizations` / string resources.
   - `DateUtils.kt` hardcodes `Locale.US` for day names (`SimpleDateFormat("EEE", Locale.US)`) and English initials `("M","T","W","T","F","S","S")`.

4. **MEDIUM — Design Tokens & Motion Inconsistency**
   - Brand colors (`DeepIndigoPrimary = 0xFF1E1B4B`, `ElectricViolet = 0xFF7C3AED`, `FreshMint = 0xFF10B981`, `CleanOffWhite = 0xFFF8FAFC`) drift slightly from the canonical SpeakReady brand specification (`#191B3A`, `#7568F5`, `#55D6B0`, `#F6F6FB`).
   - Spacing, corner radii, border widths, elevations, icon sizes, and animation timings are hardcoded inline across composables instead of centralized in `DesignTokens.kt`.
   - `NavHost` in `MainActivity.kt` has instant transitions without reduced-motion-aware enter/exit animations.
   - No dedicated light/dark/splash brand mark composable or `values-night/themes.xml`.

5. **MEDIUM — Database Schema Indexing, Transactions & Backup Configuration**
   - `SpeakReadyDatabase` (`version = 2`, `exportSchema = false`) has no indexes on `lessons(trackId)`, `vocabulary(categoryId)`, `grammar_quizzes(grammarLessonId)`, `practice_logs(dateKey)`, `quiz_results(dateKey)`, or foreign key relation on `grammar_quizzes`.
   - Multi-step writes in `OfflineSpeakReadyRepository` (such as `completeLesson`, `recordVocabularyReview`, `clearAllUserProgress`) execute sequential DAO queries without `db.withTransaction { ... }`.
   - `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml` only contain commented-out template placeholders.

6. **MEDIUM — Reactive Midnight Rollover for Daily AI Quota**
   - `SettingsStore.settingsFlow` computes `dailyQuotaUsed` against `DateUtils.todayKey()` at DataStore emission time. If the app remains open across midnight without another DataStore write, UI displays yesterday's count until the next write.

7. **MEDIUM — Release ProGuard / R8 Rules & Shrinking**
   - `app/proguard-rules.pro` contains only stock Android comments, and `release` build type has `isMinifyEnabled = false`. Keep rules for `@Serializable` navigation routes, Room, GMA Next-Gen, UMP, and Firebase AI/App Check are missing.

8. **MEDIUM — Missing Global English (US vs UK) Support**
   - Vocabulary, Lessons, and Speaking/TTS do not currently expose US vs UK English variant comparisons (spelling, IPA/pronunciation tips, or `en-US` / `en-GB` / `en-IN` speech voice selection).

9. **LOW — Test Coverage Gaps**
   - Existing suite (`18` unit/Robolectric tests) tests domain logic, `MIGRATION_1_2`, and partial rendering of Onboarding, Home, Speaking, Interview, Progress, Boss, and AI screens—but lacks automated UI & Journey tests for Vocabulary, Grammar, Roleplay, Settings, InfoPage, RTL layout (`LayoutDirection.Rtl`), Hindi/Gujarati XML resources, large font scale (`1.5f`), offline failure states, and `MIGRATION_2_3`.
