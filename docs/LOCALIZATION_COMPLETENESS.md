# SpeakReady — Localization & Global English Completeness

## 1. Dual-Layer Localization Architecture

SpeakReady separates **UI Language** (learner's interface language) from **Target Global English Variant** (the accent, TTS voice locale, STT recognition locale, and spelling/usage notes):

| Dimension | Supported Values | Storage & Runtime |
| --- | --- | --- |
| Interface Language (`AppLanguage`) | `en` (English), `hi` (Hindi / हिन्दी), `gu` (Gujarati / ગુજરાતી) | `SettingsStore.languageFlow` + `LocalizedStrings.kt` + Android `res/values{,-hi,-gu,-ar}/strings.xml` |
| Target English Variant (`EnglishVariant`) | `INDIA` (`en-IN`), `US` (`en-US`), `UK` (`en-GB`) | `SettingsStore.englishVariantFlow` + `TtsController` + `SpeechRecognitionController` + `GlobalEnglishHelper` |

---

## 2. Android String Resources & Pluralization Audit

| Resource File | Locale | Status | Verification Notes |
| --- | --- | --- | --- |
| `res/values/strings.xml` | Default (`en`) | Complete | App name, nav labels, content descriptions, ad labels, `lessons_completed_count`, `streak_days_count` |
| `res/values-hi/strings.xml` | Hindi (`hi`) | Complete | Full Hindi strings & plurals matching default keys |
| `res/values-gu/strings.xml` | Gujarati (`gu`) | Complete | Full Gujarati strings & plurals matching default keys |
| `res/values-ar/strings.xml` | Arabic (`ar`, RTL) | Core + CLDR Plurals Complete | Full Arabic strings + all 6 CLDR plural forms (`zero`, `one`, `two`, `few`, `many`, `other`) for `lessons_completed_count` and `streak_days_count`; verified cleanly by Android Lint (`0` `MissingQuantity` errors) and Robolectric RTL test |

---

## 3. Locale-Aware Formatting (`LocalizationUtils.kt` & `DateUtils.kt`)

- **Numbers & Percentages:** `LocalizationUtils.formatNumber()` and `LocalizationUtils.formatPercent()` use `NumberFormat.getIntegerInstance(localeFor(language))` and `NumberFormat.getPercentInstance(...)`.
- **Short Dates:** `LocalizationUtils.formatShortDate(millis, language)` uses `DateFormat.getDateInstance(DateFormat.MEDIUM, localeFor(language))` across quiz history and progress logs.
- **Activity Log Keys:** `DateUtils.todayKey()`, `weekKey()`, and `previousDateKey()` stay locale-independent (`Locale.US` ISO `yyyy-MM-dd`) so Room keys never break across script/numeral changes.
- **RTL Mirroring:** `AndroidManifest.xml` enables `android:supportsRtl="true"`, directional icons use `Icons.AutoMirrored.*`, and `SpeakReadyQaJourneyTest` verifies RTL layout direction under Arabic locale.

---

## 4. Global Expansion Roadmap (`LocalizationUtils.globalRoadmap()`)

| BCP 47 | Language | RTL | UI Strings | Curriculum Status |
| --- | --- | --- | --- | --- |
| `en` | English | No | Complete | Complete (20+ lessons, vocab, grammar, interviews, roleplay, 30-day challenge) |
| `hi` | Hindi (हिन्दी) | No | Complete (XML + UI) | Bilingual meanings & explanations |
| `gu` | Gujarati (ગુજરાતી) | No | Complete (XML + UI) | Bilingual meanings & explanations |
| `ar` | Arabic (العربية) | Yes | RTL XML Core Ready | Pending human curriculum translation |
| `es`, `fr`, `de`, `pt`, `ja`, `ko` | Tier-2 Global Locales | No | BCP 47 Scaffold | Pending human curriculum translation |
