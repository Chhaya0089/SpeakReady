# SpeakReady — Implementation Changelog

## 2026-12-05 (Phase B) — Beginner-First UX Transformation, Progressive Disclosure, Live Translator & Practice Arcade

### UX Progressive Disclosure & Honest Language Coverage
- **Learner Experience Modes (`Models.kt`, `SettingsStore.kt`, `SpeakReadyViewModel.kt`, `ProfileAndSettingsScreens.kt`):**
  - Added `LearnerExperienceMode` (`BEGINNER`, `REGULAR`, `ADVANCED`) persisted in DataStore (`SettingsStore.setLearnerExperienceMode`) with immediate toggling in Onboarding, Profile, and Settings.
- **Honest Curriculum Coverage (`MultilingualModels.kt`, `OnboardingScreen.kt`, `LanguagePacksScreen.kt`):**
  - Added `CurriculumCoverageLevel` (`FULL_A0_C2` for English `en-IN`/`en-US`/`en-GB`; `STARTER_PACK` for Spanish, Japanese, French, German, Hindi, Gujarati, Arabic) and surfaced clear coverage badges/disclosures (`packs_coverage_note`) so non-English packs never masquerade as full `Pre-A1..C2` courses.
- **4-Step Beginner Onboarding (`OnboardingScreen.kt`):**
  - Streamlined onboarding from 6 steps to 4 steps (`Language & Quick Start -> Target Language -> Comfort Level & Optional 4-Q Check -> Daily Pace & Experience Mode`) and removed `POST_NOTIFICATIONS` permission interruption from onboarding (reminders remain strictly opt-in in Settings).
- **Calm Beginner Home (`HomeScreen.kt`):**
  - Collapsed the 10-language switcher into a compact top header pill (`home_target_lang_pill` -> `home_language_switcher_panel`), highlighted **Continue Learning**, **Today's Plan**, **4 Core Skills 2×2 Grid** (`Reading`, `Writing`, `Listening`, `Speaking`), compact progress summary, weekly streak, and gated secondary tools behind `More Tools & Advanced Practice` (`home_more_tools_toggle`).

### Studios, AI Progressive Disclosure & Two New Compose Features
- **Reading Studio (`ReadingScreen.kt`):** Added a 5-step guided flow (`1. See -> 2. Listen -> 3. Tap Word -> 4. Translate -> 5. Check`) and per-glossary `Listen` + `Save Word` (`reading_save_glossary_word_button`) persisting target-language words into `SavedSentenceEntity`.
- **Writing Studio (`WritingScreen.kt`, `SettingsStore.kt`):** Added persistent local drafts (`SettingsStore.saveWritingDraft`, bounded to 40 entries), automatic draft prefill per exercise, explicit `Save Draft` feedback (`writing_save_draft_button`), and recent `WRITING` attempt history.
- **AI Teacher (`AiCompanionScreen.kt`):** Added 3 one-tap beginner starter prompt chips (`ai_starter_chip_0..2`) and collapsed the 10 `TeacherMode`s, `AiPersona`, and `AiScenario` selectors inside `ai_mode_selector_toggle` when `learnerExperienceMode == BEGINNER`.
- **Speaking Studio Hub (`SpeakingPracticeScreen.kt`):** Added quick shortcuts to Reading, Writing, Listening, Live Translator, Practice Arcade, Interview, Roleplay, AI Coach, and Boss Rounds.
- **Live Translator (`LiveTranslatorScreen.kt`, `SpeakReadyRoute.LiveTranslator`):** Added native Compose on-device ML Kit Translation (`17.0.3`), ML Kit Language ID (`17.0.6`), SpeechRecognizer mic input, locale-matched `speakTextInLocale` TTS, `Save Phrase`, and missing-pack recovery link to `LanguagePacks`.
- **Practice Arcade (`ArcadeGameScreen.kt`, `SpeakReadyRoute.ArcadeGame`, `GamificationEngine.kt`):** Added 3 curriculum-linked game modes (`Word Match`, `Sentence Builder`, `Listen & Pick`) in 5-question rounds + `PracticeActivityType.ARCADE_GAME` (`XP_ARCADE_GAME = 20`, `8/day` cap).
- **Documentation & Verification:** Authored 7 new strategic/QA/Play Store docs (`/docs/NEXT_PHASE_PRODUCT_ROADMAP.md`, `BEGINNER_UX_REDESIGN.md`, `LANGUAGE_CAPABILITY_MATRIX.md`, `GAME_LEARNING_DESIGN.md`, `GOOGLE_INTEGRATIONS_AND_COSTS.md`, `ANDROID_DEVICE_QA.md`, `play_store/GOOGLE_PLAY_LAUNCH_PLAN.md`), reconciled existing docs, and verified **`58/58` tests pass** (`gradle :app:testDebugUnitTest`), `lintDebug` (`0` errors, `64` warnings), `assembleDebug`, `bundleDebug`, `lintVitalRelease`, and `minifyReleaseWithR8`.

---

## 2026-12-05 (Phase A) — Free-First Multilingual Platform Upgrade & Room v5

### Architecture, Persistence (`Room v5`) & Settings Separation
- Added 10-target `LanguageCatalog` (`en-IN`, `en-US`, `en-GB`, `es-ES`, `ja-JP`, `fr-FR`, `de-DE`, `hi-IN`, `gu-IN`, `ar-SA` RTL), Room `v5` (`MIGRATION_4_5`: `language_profiles` + `skill_attempts`), independent `interfaceLanguage`/`nativeLanguage`/`targetLanguageId`, ML Kit (`translate:17.0.3`, `language-id:17.0.6`, `digital-ink-recognition:19.0.0`), Reading/Writing/Listening/LanguagePacks studios, strict BCP-47 TTS/STT without silent English fallback, `PronunciationCapabilityRegistry`, and 10-mode `TeacherMode` AI support.

---

## 2026-12-04 — Audit Remediation, Room v4 & Learning Integrity Upgrade (`SR-001`–`SR-025`)

- Added `MIGRATION_3_4` (`cefrLevel`, `skillFocus`, `inputMode`, unique `attemptKey`), isolated `AiHistoryDatabase`, additive `Pre-A1`–`C2` curriculum (`65` lessons, `312` vocab, `52` interview Qs), LCS `orderedCoveragePercent`, 5-indicator `InterviewEvaluation`, SM-2-inspired future miss scheduling (`>= 1` day), `VOICE_FINAL` speaking quest gating, and buffered `kotlinx.serialization.json` AI parsing with mutex daily quota + refund.

---

## 2026-12-03 — SPEAKREADY GLOBAL Brand, Design Tokens & Room v3 Upgrade

- Created brand vector/raster assets (`/docs/brand_assets/`), adaptive `<monochrome>` launcher icons, `DesignTokens.kt`, shared state cards, `GlobalEnglishHelper` (`en-IN`/`en-US`/`en-GB`), `LocalizationUtils` + HI/GU/AR XML resources, Room `version = 3` (`MIGRATION_2_3`), `ADMOB_IS_TEST_CONFIG` release guard, R8 ProGuard rules, and DPDP/GDPR privacy disclosures.
