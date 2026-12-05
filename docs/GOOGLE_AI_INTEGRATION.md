# SpeakReady — Google AI Logic & On-Device ML Kit Integration

**Last Verified:** 2026-12-05

## 1. Cloud AI Teacher (`Firebase.ai` + App Check)

- **SDK & Models (`app/build.gradle.kts`, `AiCompanionService.kt`):**
  - Uses **Firebase BOM `35.1.0`** (`firebase-ai`, `firebase-appcheck-recaptcha`, `firebase-appcheck-debug`).
  - No Gemini API key is stored in `.env` or source code; `AppCheckHelper.configureAppCheck(context, intent)` attaches App Check attestation.
  - Primary model `gemini-4-hydrogen` with resilient `gemini-3.5-flash-lite` fallback for transient failures (`isTransientAiFailure`).
- **10 Pedagogical Teacher Modes (`TeacherMode`):**
  `CONVERSATION_PARTNER`, `GRAMMAR_TEACHER`, `PRONUNCIATION_COACH` (text articulatory guidance only), `WRITING_REVIEWER`, `READING_COMPREHENSION`, `VOCABULARY_BUILDER`, `ROLEPLAY`, `PLACEMENT_CHECK`, `MISTAKE_EXPLAINER`, `TRANSLATION_HELPER`.
- **Context & Structured Output:**
  - `buildMultilingualPromptText(...)` embeds active target language, native explanation language, learner CEFR/proficiency band, active `TeacherMode`, `AiPersona`, `AiScenario`, and at most 3 recent turns (`RECENT_HISTORY_LIMIT = 3`).
  - `parseStructuredFeedback(...)` parses strictly validated JSON via `kotlinx.serialization.json` returning `correctedSentence`, `whyBetter`, `hindiExplanation`, `gujaratiExplanation`, `alternatives`, `followUpQuestion`, `grammarErrors`, `vocabularySuggestions`, and `pronunciationGuidance`.
- **Privacy Isolation:** Conversation turns persist solely inside backup-excluded `AiHistoryDatabase` (`speakready_ai_history_db`).

---

## 2. On-Device Google ML Kit Stack (`MlKitServices.kt`)

| Capability | Artifact & Version | Usage in SpeakReady | Model Management |
| --- | --- | --- | --- |
| **Offline Translation** | `com.google.mlkit:translate:17.0.3` | Translates phrases/glosses on device between catalog pairs without cloud cost (`MlKitTranslatorService`) | Explicit user download/delete via `MlKitLanguagePackManager` (`~30 MB` hint, `wifiOnlyDownloads` honored) |
| **Language Identification** | `com.google.mlkit:language-id:17.0.6` | Identifies typed input BCP-47 language tag on device (`MlKitLanguageDetector`) | Bundled thin library; runs offline |
| **Handwriting Ink Recognition** | `com.google.mlkit:digital-ink-recognition:19.0.0` | Converts touch strokes drawn on `WritingScreen` `Canvas` (`com.google.mlkit.vision.digitalink.recognition.*`) into top candidate characters/words (`MlKitHandwritingService`) | Explicit user download/delete per script tag (`~20 MB` hint, `wifiOnlyDownloads` honored) |
