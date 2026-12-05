# SpeakReady — Free Tier & Cost Guardrails

**Last Verified:** 2026-12-05

## 1. Zero-Cost Core Design

SpeakReady is structured so learners can study all 10 languages **without creating an account or triggering recurring API bills**:

- **100% Free Offline Core:**
  - All `65` English lessons (`Pre-A1`–`C2`), `312` vocabulary entries with SM-2 recall scheduling, `52` interview questions, `9` grammar modules (`15` quizzes), `7` roleplays, `30`-day plan, and all `ReadingPassage`, `WritingExercise`, `ListeningExercise`, and `MultilingualSpeakingPrompt` studio packs are bundled on device in Room `v5` + seed files.
  - **Device TTS & SpeechRecognizer:** Uses built-in Android OS speech providers at zero per-call API cost.
  - **Google ML Kit On-Device SDKs:** Translation (`17.0.3`), Language ID (`17.0.6`), and Digital Ink Recognition (`19.0.0`) run locally on the user's device after one-time model downloads.

---

## 2. Cloud AI Quota & Abuse Guardrails

- **Explicit Opt-In Consent (`aiCoachConsentGranted`):** Zero cloud AI calls execute unless the user explicitly enables AI Coach consent.
- **Atomic Daily Turn Quota (`SettingsStore`):**
  - Enforces `AiCompanionService.MAX_DAILY_TURNS = 15` turns/day per device via a coroutine `Mutex` (`consumeAiQuotaTurnIfAvailable`) so double-taps cannot bypass the cap.
  - Failed transient or network requests automatically call `refundAiDailyQuota()` so users never lose turns on errors.
- **Input & Context Caps:**
  - `sanitizeInput()` caps user prompts at `MAX_INPUT_CHARS = 600`.
  - Conversation context is bounded to `RECENT_HISTORY_LIMIT = 3` prior turns to keep token usage predictable and low.
- **Offline Model Bandwidth Protection:**
  - `SettingsStore.wifiOnlyDownloads` defaults to `true`, enforcing `DownloadConditions.Builder().requireWifi()` in `MlKitLanguagePackManager` unless the user opts into cellular downloads in `LanguagePacksScreen` or `SettingsScreen`.
