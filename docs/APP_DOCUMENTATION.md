# SpeakReady – Application Documentation

> **Verification Status Note (2026-12-04):** Implementation details below are **source-verified** and **JVM/Robolectric test-verified** where noted in `/docs/QA_TEST_RESULTS.md`. Hardware microphone/TTS playback, live Firebase App Check network calls, and signed release packaging remain **not verified / blocked** in the headless build container.

## 1. Overview
**SpeakReady – English Speaking & Interview Practice** is a free, offline-first native Android application built with **Kotlin** and **Jetpack Compose (Material 3)**. It helps adults (18+), Pre-A1 starters, college graduates, job seekers, customer service staff, and working professionals build a practical 10-minute daily English habit—with bilingual explanations in **English**, **Hindi**, and **Gujarati**.

- **Application ID**: `com.aistudio.speakready.kvnxmq`
- **Min / Target / Compile SDK**: `24` / `36` / `36.1`
- **Account Requirement**: None (starts immediately after a 6-step onboarding flow)
- **Offline Capability**: All `65` micro-lessons (`Pre-A1`–`C2`), `312` vocabulary words, `52` interview Q&As, `9` grammar lessons, `15` quizzes, `7` multi-turn workplace roleplay scenarios, `30`-day challenge, and `5` Boss Checkpoints run fully offline.

---

## 2. Package Architecture (`com.example.*`)
The app follows **MVVM** with unidirectional state flow (`StateFlow`) and clean separation across domain modules:

| Package | Responsibility |
| :--- | :--- |
| `models` | Domain enums (`AppLanguage`, `EnglishVariant`, `CefrLevel`, `SkillFocus`, `SpeechInputMode`, `ProficiencyLevel`, `LearningObjective`, `ThemeMode`, `TextSizePreference`) and evaluation, quest, and roleplay models. |
| `database` | `SpeakReadyDatabase` (**Room v4** with 13 entities, `MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`, indices, FK cascade, replay `attemptKey` uniqueness) + backup-excluded `AiHistoryDatabase` (`speakready_ai_history_db`). |
| `data` | Offline curriculum seed datasets (`LessonSeedData`, `VocabularySeedPart1/2`, `InterviewSeedData`, `GrammarAndChallengeSeedData`, `BossChallengeData`). |
| `repositories` | `SpeakReadyRepository` interface and `OfflineSpeakReadyRepository` coordinating additive seeding, transactional progress updates, replay logging (`replay:lesson:*`), XP deduplication (`xp_events`), SM-2 scheduling, legacy AI turn migration, and separate AI history erasure. |
| `domain` | `EvaluationEngine` (LCS order-aware speaking coverage + 5-indicator self-study `InterviewEvaluation`), `LearningIntelligence` (4-question placement check, CEFR & `SkillProgress` analytics, SM-2 recall scheduling, adaptive recommendations), `GamificationEngine` (`VOICE_FINAL`-gated speaking quest, XP caps, achievements), and `GlobalEnglishHelper`. |
| `settings` | `SettingsStore` backed by Jetpack DataStore Preferences with atomic `consumeAiQuotaTurnIfAvailable` concurrency check, midnight date rollover, consent state, and reminder config. |
| `localization` | `AppLocalizations` & `UiStrings` + `LocalizationUtils` providing English, Hindi, and Gujarati UI strings, locale-aware numbers/dates, and an RTL Arabic core test pack (`values-ar`). |
| `speech` | `TtsController` (`TextToSpeech` with `0.75x` / `1.0x` / `1.2x` speed presets and `en-IN`/`en-US`/`en-GB`) and `SpeechRecognitionController` with explicit `PartialTranscript` / `FinalTranscript` states and RMS amplitude telemetry. |
| `ai` | `AiCompanionService` (`Firebase.ai` `gemini-4-hydrogen` / `gemini-3.5-flash-lite` fallback, buffered `kotlinx.serialization` JSON validation, 3-turn context builder) + `AppCheckHelper`. |
| `ads` | `AdManager` integrating **Google Mobile Ads Next-Gen SDK (`1.7.0`)** + **UMP (`4.0.0`)**, release test-ID blocking (`ADMOB_IS_TEST_CONFIG`), audio-active suppression, and `SpeakReadyBannerAd` / `SpeakReadyNativeAdCard`. |
| `notifications` | `ReminderScheduler` + `DailyReminderWorker` using periodic WorkManager (`~24h` OS-scheduled window) and `POST_NOTIFICATIONS` runtime permission on Android 13+. |
| `navigation` | Type-safe `@Serializable` Compose navigation routes (`SpeakReadyRoute`). |
| `ui` | `SpeakReadyViewModel`, Material 3 theme (`DesignTokens.kt`, `Theme.kt`, `Color.kt`, `Type.kt`), shared components (`CommonComponents.kt`, `GamificationComponents.kt`), and all 12 Compose screen files. |

---

## 3. Core User Features

### A. 6-Step Account-Free Onboarding
1. **Welcome**: Optional first name + offline & no-login assurance.
2. **Native Language & English Variant**: English, Hindi, or Gujarati UI + India (`en-IN`), US (`en-US`), or UK (`en-GB`) target English variant.
3. **Proficiency & Placement Check**: `Zero-Start (Pre-A1)`, `Beginner (A1–A2)`, `Intermediate (B1–B2)`, `Advanced (C1–C2)`, plus an optional 4-question placement check.
4. **Learning Objective**: Everyday English, Job Interviews, Workplace English, Confidence, or Vocabulary & Grammar.
5. **Daily Target**: 5, 10, 15, or 20 minutes/day + UI experience mode (`Standard` or `Focus`).
6. **Optional Daily Reminder**: Periodic WorkManager reminder around the user's chosen time (`POST_NOTIFICATIONS` requested only if toggled on).

### B. Five Primary Tabs & Adaptive Layout
Uses `BoxWithConstraints` to switch automatically between a bottom `NavigationBar` (`< 600.dp`) and a side `NavigationRail` (`>= 600.dp` tablets/foldables) with `enableEdgeToEdge()`:
1. **Home**: Focus-clean greeting, streak pill, dynamic daily goal ring, `Your Next Best Activity` recommender, expandable Daily Quests, Quick Tools, Daily Word (with US/UK comparison), Daily Challenge, and Recent Completed lessons.
2. **Journey (Learn)**: 6 tracks (`65` lessons `Pre-A1`–`C2`), CEFR + `SkillFocus` tags, live search with reset, Boss Checkpoints, and interactive Lesson Detail (TTS, bilingual notes, dialogue, voice/text practice with LCS word chips, repeatable mini-quiz, and XP-deduplicated completion / replay logging).
3. **Practice (Speaking Studio)**: Track & Saved-Sentence filterable prompts, TTS playback presets, `SpeechRecognizer` mic input (`PartialTranscript` banner locking submission until finalized) + typed fallback, and `Ordered Word Coverage` + word-order feedback.
4. **Progress**: Live Room-backed metrics (`Vocab Recall`, `SkillProgress` across 5 skills, `CEFR Vocabulary Coverage Pre-A1 – C2`, 7-day chart, Milestones, Quiz History, Practice Logs).
5. **Profile**: Recalled word & lesson stats, Saved Sentences manager, In-app Guide, Privacy Policy, Terms, Support, Avatar Studio, and Settings (with Keep/Delete history prompt on AI consent off, independent AI history erasure, and full progress reset).

### C. Specialized Modules
- **Vocabulary Builder (`312` Words `Pre-A1`–`C2`)**: Categories, `Due Now` / `New` / `Tricky` & per-CEFR (`Pre-A1`–`C2`) filters, SM-2 recall scheduling (`I Remembered This` vs `Needs Another Review`), IPA phonetics, and Favourites.
- **Job Interview Simulator (`52` Questions)**: 7 categories, interactive 60-second mock timer, expandable STAR framework guide, bilingual guidance, model answers with TTS, and a 5-indicator self-study rubric (`interview_evaluation`) with explicit non-certification disclaimer.
- **Workplace Roleplay (`7` Scenarios)**: Multi-turn conversational dialogue using LCS similarity (`EvaluationEngine.compareSpokenSentence`) for custom replies and polished alternatives.
- **Grammar & Quiz Engine + 30-Day Challenge**: 9 grammar topics (`15` quizzes) + 30 progressive daily speaking/quiz milestones.
- **Optional AI Conversation Companion**: Explicit consent gate, 15 turns/day atomic quota, 3-turn conversation memory, in-flight request cancellation, error retry state, and independent history wipe.

---

## 4. Monetization, Privacy & Play Store Notes
- **Non-Intrusive Ad Rules**: Zero ads during onboarding or active TTS/mic sessions; interstitials capped (`>= 3` lessons completed, `>= 15 min` cooldown, `<= 3/day`); rewarded ads strictly opt-in.
- **Privacy & Backup Isolation**: `AiHistoryDatabase` (`speakready_ai_history_db`) is stored separately and excluded from Android Auto Backup and cloud extraction. Core progress and preferences reside in `speakready_database` and `datastore/speakready_settings.preferences_pb`.
- **Production Gates**: Replace Google sample AdMob unit IDs via env vars (`ADMOB_*`), supply upload keystore (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`), register release SHA-256 with Firebase App Check, update `support@speakready-app.example`, host a public Privacy Policy URL, and run physical-device audio/network QA before Play Store release.
