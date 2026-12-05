# SpeakReady — Localization & Global English Completeness

**Last Verified:** 2026-12-04

## 1. Dual-Layer Localization Architecture

SpeakReady separates **UI Language** (`AppLanguage`: `en`, `hi`, `gu`) from **Target Global English Variant** (`EnglishVariant`: `INDIA`, `US`, `UK`):

| Dimension | Supported Values | Storage & Runtime | Verification |
| --- | --- | --- | --- |
| Interface Language (`AppLanguage`) | `en` (English), `hi` (Hindi / हिन्दी), `gu` (Gujarati / ગુજરાતી) | `SettingsStore.languageFlow` + `LocalizedStrings.kt` + `res/values{,-hi,-gu}/strings.xml` | **Test-verified** (`SpeakReadyRobolectricTest`, `SpeakReadyQaJourneyTest`) |
| Target English Variant (`EnglishVariant`) | `INDIA` (`en-IN`), `US` (`en-US`), `UK` (`en-GB`) | `SettingsStore.englishVariantFlow` + `TtsController` + `SpeechRecognitionController` + `GlobalEnglishHelper` | **Source & Unit-test verified** (`SpeakReadyDomainTest`); live audio **NOT RUN** |

---

## 2. Android String Resources, Notifications & Pluralization

| Resource / Component | Locale | Status | Verification Notes |
| --- | --- | --- | --- |
| `res/values/strings.xml` + `AppLocalizations` | English (`en`) | Complete | Nav labels, accessibility descriptions, reminder titles/body, ad disclosures, plurals |
| `res/values-hi/strings.xml` + `AppLocalizations` | Hindi (`hi`) | Complete | Full UI, home CTA (`"आज का अभ्यास शुरू करें"`), dialogs, reminder channel/body |
| `res/values-gu/strings.xml` + `AppLocalizations` | Gujarati (`gu`) | Complete | Full UI, dialogs, reminder channel/body |
| `res/values-ar/strings.xml` | Arabic (`ar`, RTL) | Core XML + CLDR Plurals Only (**Not selectable in `AppLanguage` UI**) | Intentionally excluded from user language picker until full human translation of all 65 lessons / 312 words and live RTL device QA pass (`SpeakReadyQaJourneyTest` verifies RTL XML layout cleanly) |

---

## 3. Locale-Aware Formatting & RTL Readiness

- **Numbers & Dates:** `LocalizationUtils.formatNumber()`, `formatPercent()`, and `formatShortDate()` adapt cleanly to `en`, `hi`, and `gu` locales.
- **Database Date Keys:** `DateUtils.todayKey()`, `weekKey()`, and `previousDateKey()` stay strictly `Locale.US` ISO (`yyyy-MM-dd`) so Room keys remain consistent across locales.
- **Notification Strings:** `ReminderScheduler` / `DailyReminderWorker` resolve reminder channel names and notification copy through `AppLocalizations.forLanguage(...)` rather than hardcoded English strings (`SpeakReadyRobolectricTest` verified).
