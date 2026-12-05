# SpeakReady — Localization & Multilingual Separation Report

**Last Verified:** 2026-12-05

## 1. Three-Layer Language Separation (`SettingsStore`)

SpeakReady decouples UI chrome, learner explanation language, and study target language so learners never lose interface comprehensibility when studying an unfamiliar script:

| Dimension | Supported Values | Storage & Runtime | Verification |
| --- | --- | --- | --- |
| **Interface Language** (`interfaceLanguage`) | `en` (English), `hi` (हिन्दी), `gu` (ગુજરાતી) | `SettingsStore` + `AppLocalizations` + `res/values{,-hi,-gu}/strings.xml` | **Test-verified** (`SpeakReadyRobolectricTest`, `MultilingualPlatformTest`) |
| **Native / Explanation Language** (`nativeLanguage`) | `en`, `hi`, `gu` | `SettingsStore` + AI Teacher explanations + grammar/vocab translations | **Test-verified** (`MultilingualPlatformTest`) |
| **Target Learning Language** (`targetLanguageId`) | `en-IN`, `en-US`, `en-GB`, `es-ES`, `ja-JP`, `fr-FR`, `de-DE`, `hi-IN`, `gu-IN`, `ar-SA` | `LanguageCatalog` + `Room v5` `language_profiles` + `TtsController` + `SpeechRecognitionController` | **Test-verified** (`MultilingualPlatformTest`, `SpeakReadyDatabaseMigrationTest`) |

---

## 2. RTL & Unicode Support

- **Arabic (`ar-SA`) Study Content:** `ReadingScreen`, `WritingScreen`, `ListeningScreen`, `SpeakingPracticeScreen`, and `AiCompanionScreen` wrap target-language cards and input fields with `LocalLayoutDirection provides LayoutDirection.Rtl` when `WritingDirection.RTL` is active. Full-app Arabic UI localization remains intentionally excluded from `interfaceLanguage` until human-translated UI strings cover all screens.
- **Unicode & CJK Scoring (`EvaluationEngine`):** `normalizeWords()` handles Unicode letters (`\p{L}` / `\p{N}`) cleanly across Devanagari, Gujarati, Arabic, Latin diacritics, and splits non-spaced CJK runs (such as Japanese Hiragana/Katakana/Kanji) into character tokens so LCS scoring degrades gracefully without inflating scores.
