# SpeakReady — Speech, TTS & Honest Pronunciation Boundaries

**Last Verified:** 2026-12-05

## 1. Strict BCP-47 Text-to-Speech (`TtsController`)

- **Engine & Voice Enumeration**: Discovers installed system TTS engines (`tts.engines`) and voices (`tts.voices`), exposing them in `TtsProviderState` and `LanguagePacksScreen`.
- **Strict Target Locale Matching**: Targets exact `bcp47Tag` (e.g., `es-ES`, `ja-JP`, `ar-SA`, `hi-IN`, `gu-IN`, `en-IN`). Never silently falls back to `en-US` when a non-English target voice is missing or unavailable.
- **Missing Voice Recovery**: Sets `voiceMissingForTarget = true` and provides direct one-tap launchers to `TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA` and `com.android.settings.TTS_SETTINGS`.
- **Synthetic Audio Disclosure**: `ListeningScreen` explicitly discloses that listening drills use synthetic device Text-to-Speech voices (offline where downloaded on device) rather than pre-recorded studio voice actors.

---

## 2. Speech Recognition (`SpeechRecognitionController`)

- **Locale Targeting**: Passes `RecognizerIntent.EXTRA_LANGUAGE` and `EXTRA_LANGUAGE_PREFERENCE` using the active target language's `bcp47Tag`.
- **Split Partial / Final State**: Keeps `PartialTranscript` strictly separate from `FinalTranscript` (`SpeechInputPanel` disables submit while partial speech is still streaming).
- **On-Device Probes**: Uses API 31+ `SpeechRecognizer.isOnDeviceRecognitionAvailable(context)` and API 33+ `checkRecognitionSupport(...)` when available to surface accurate offline/cloud speech status in `SpeechProviderStatus`.

---

## 3. Honest Pronunciation Boundaries (`PronunciationCapabilityRegistry`)

Standard Android `SpeechRecognizer` returns recognized text hypotheses, **not** phoneme-level acoustic scores or prosody ratings. SpeakReady enforces strict scientific honesty:

- `PronunciationCapabilityRegistry.capabilityFor(bcp47Tag)` sets:
  - `transcriptComparisonSupported = true`
  - `phoneticPronunciationSupported = false`
  - `status = SupportStatus.UNSUPPORTED`
  - `disclosure = "Pronunciation scoring: Not assessed by device SpeechRecognizer. Ordered word coverage compares recognised transcript text only."`
- `EvaluationEngine.compareSpokenSentence()` computes order-aware Longest Common Subsequence (`orderedCoveragePercent`) over normalized Unicode words and CJK character tokens, labeled explicitly in the UI as **Ordered Word Coverage (Transcript)** rather than a fake accent or phoneme score.
