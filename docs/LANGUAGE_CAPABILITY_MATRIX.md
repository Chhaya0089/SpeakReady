# SpeakReady — Language Capability Matrix

**Last Updated:** 2026-12-05  
**Source of Truth:** `com.example.models.LanguageCatalog`, `com.example.data.MultilingualSeedData`, `com.example.speech.SpeechServices`, `com.example.mlkit.MlKitServices`

---

## 1. Active Target Languages (`10` Profiles / `8` Language Families)

Every target language uses an isolated `LanguageProfileEntity` in `Room v5` (`speakready_database`) so switching languages never overwrites or corrupts progress in another language.

| Target Language | `id` / BCP-47 | Native Name | Script / Dir | `CurriculumCoverageLevel` | App UI L10n (`AppLanguage`) | Reading / Writing / Listening / Speaking Studios | ML Kit Translate (`17.0.3`) | ML Kit Digital Ink (`19.0.0`) | Device TTS & STT | Phoneme Pronunciation Score |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| **English (India)** | `en-IN` | English (IN) | `Latn` (LTR) | **`FULL_A0_C2`** (`65` lessons `Pre-A1..C2`, `312` vocab, `52` interview Qs, `9` grammar, `7` roleplays, `30`-day plan, `5` Boss) | `en` (UI also supports `hi`, `gu` explanations) | Full studios + full course + Interview + Roleplay + Arcade | Verified (`en` model) | Model Download (`en`, ~20 MB) | Device Dependent (`en-IN` voice / `onDeviceSpeechSupported = true`) | **Unsupported** (Transcript LCS only) |
| **English (US)** | `en-US` | English (US) | `Latn` (LTR) | **`FULL_A0_C2`** | `en` (`hi`, `gu` explanations) | Full studios + full course | Verified (`en` model) | Model Download (`en`, ~20 MB) | Device Dependent (`en-US`) | **Unsupported** (Transcript LCS only) |
| **English (UK)** | `en-GB` | English (UK) | `Latn` (LTR) | **`FULL_A0_C2`** | `en` (`hi`, `gu` explanations) | Full studios + full course | Verified (`en` model) | Model Download (`en`, ~20 MB) | Device Dependent (`en-GB`) | **Unsupported** (Transcript LCS only) |
| **Spanish** | `es-ES` | Español | `Latn` (LTR) | **`STARTER_PACK`** (`Pre-A1..B1` studio items + AI Tutor) | No (`en`/`hi`/`gu` UI) | Starter Reading, Writing, Listening, Speaking + Arcade + AI | Model Download (`es`, ~30 MB) | Model Download (`es`, ~20 MB) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **Japanese** | `ja-JP` | 日本語 | `Jpan` (LTR) | **`STARTER_PACK`** (`Pre-A1..A2` studio items + CJK LCS + AI Tutor) | No (`en`/`hi`/`gu` UI) | Starter Reading (w/ romanization), Writing (Ink), Listening, Speaking + Arcade + AI | Model Download (`ja`, ~30 MB) | Model Download (`ja`, ~20 MB) | Device Dependent | **Unsupported** (Transcript CJK LCS only) |
| **French** | `fr-FR` | Français | `Latn` (LTR) | **`STARTER_PACK`** (`Pre-A1..B1` studio items + AI Tutor) | No (`en`/`hi`/`gu` UI) | Starter Reading, Writing, Listening, Speaking + Arcade + AI | Model Download (`fr`, ~30 MB) | Model Download (`fr`, ~20 MB) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **German** | `de-DE` | Deutsch | `Latn` (LTR) | **`STARTER_PACK`** (`Pre-A1..B1` studio items + AI Tutor) | No (`en`/`hi`/`gu` UI) | Starter Reading, Writing, Listening, Speaking + Arcade + AI | Model Download (`de`, ~30 MB) | Model Download (`de`, ~20 MB) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **Hindi** | `hi-IN` | हिन्दी | `Deva` (LTR) | **`STARTER_PACK`** (`Pre-A1..B1` studio items + Devanagari LCS + AI Tutor) | **Yes** (`hi` UI + notifications + explanations) | Starter Reading (w/ romanization), Writing (Deva Ink), Listening, Speaking + Arcade + AI | Model Download (`hi`, ~30 MB) | Model Download (`hi`, ~20 MB) | Device Dependent | **Unsupported** (Transcript LCS only) |
| **Gujarati** | `gu-IN` | ગુજરાતી | `Gujr` (LTR) | **`STARTER_PACK`** (`Pre-A1..A2` studio items + Gujarati LCS + AI Tutor) | **Yes** (`gu` UI + notifications + explanations) | Starter Reading (w/ romanization), Writing (Gujr Ink), Listening, Speaking + Arcade + AI | Model Download (`gu`, ~30 MB) | Model Download (`gu`, ~20 MB) | Device Dependent (`onDeviceSpeechSupported = false`) | **Unsupported** (Transcript LCS only) |
| **Arabic** | `ar-SA` | العربية | `Arab` (**RTL**) | **`STARTER_PACK`** (`Pre-A1..A2` RTL studio items + Arabic LCS + AI Tutor) | RTL string resources (`values-ar` CLDR plurals + RTL layout wrapping; `AppLanguage` picker remains `en`/`hi`/`gu`) | Starter Reading (`LayoutDirection.Rtl`), Writing (`Arab` Ink), Listening, Speaking + Arcade + AI | Model Download (`ar`, ~30 MB) | Model Download (`ar`, ~20 MB) | Device Dependent (`onDeviceSpeechSupported = false`) | **Unsupported** (Transcript LCS only) |

---

## 2. Independent Role Separation (`SettingsStore`)

SpeakReady decouples three distinct language axes:
1. **Interface Language (`interfaceLanguage`):** Controls menus, tabs, buttons, and notifications (`en`, `hi`, `gu`).
2. **Native / Explanation Language (`nativeLanguage`):** Controls meaning hints and AI Teacher explanation language.
3. **Target Learning Language (`targetLanguageId`):** Controls active studio content, BCP-47 TTS voice selection, SpeechRecognizer `EXTRA_LANGUAGE`, and active `LanguageProfileEntity`.

---

## 3. Translation, Speech & Coverage Limitations (Honest Disclosure)

- **Curriculum Parity Boundary:** Only English (`en-IN`, `en-US`, `en-GB`) ships with `65` structured lessons (`Pre-A1..C2`), `312` spaced-review vocabulary cards, `52` interview questions, `9` grammar modules, `7` roleplays, `30`-day plan, and `5` Boss Checkpoints. The 7 non-English targets currently deliver `STARTER_PACK` studios + AI Tutor + Live Translator and explicitly show this badge in `OnboardingScreen` and `LanguagePacksScreen`.
- **ML Kit Translation Scope:** ML Kit On-Device Translation supports 50+ languages in SDK (`LiveTranslatorScreen` exposes quick-pick targets among SpeakReady's catalog plus bidirectional translation across downloaded pairs), but **translation availability does not imply a full language-learning curriculum**.
- **Strict BCP-47 TTS & STT Rules (`SpeechServices.kt`):**
  - If a device lacks a voice matching the selected target `bcp47Tag`, `TtsController` sets `voiceMissingForTarget = true`, surfaces an explicit missing-voice banner, and provides `ACTION_INSTALL_TTS_DATA` rather than silently speaking non-English text with an `en-US` voice.
  - Standard Android `SpeechRecognizer` accuracy, background noise resilience, and offline availability vary by OEM/Google app version; typing fallback is always visible.
  - `PronunciationCapabilityRegistry` keeps `phoneticPronunciationSupported = false` across all 10 languages; spoken checks measure **Ordered Word Coverage (Transcript)** via Unicode/CJK LCS (`EvaluationEngine.compareSpokenSentence`).
- **Live Hardware Caveat:** All live microphone, device TTS voice installation, and ML Kit network model downloads remain **`NOT RUN / BLOCKED`** in the headless build container and must be exercised on physical Android hardware (`docs/ANDROID_DEVICE_QA.md`).

---

## 4. Future Language Candidates *(Not Implemented / Roadmap Only)*

Future batch expansion requires authored `MultilingualSeedData`, verified BCP-47 TTS/STT behavior, ML Kit Translate/Digital Ink support checks, and script/RTL layout tests before promotion:
- **Candidate Batch A (Indic & Global High Demand):** Bengali (`bn-IN`), Marathi (`mr-IN`), Tamil (`ta-IN`), Telugu (`te-IN`), Portuguese (`pt-BR`), Korean (`ko-KR`). *(Status: Not implemented; architectural hooks only.)*
- **Candidate Batch B:** Italian (`it-IT`), Mandarin Chinese (`zh-CN`), Urdu (`ur-PK`, RTL). *(Status: Not implemented.)*
