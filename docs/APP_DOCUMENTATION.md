# SpeakReady – Application Documentation

## 1. Overview
**SpeakReady – English Speaking & Interview Practice** is a free, offline-first native Android application built with **Kotlin** and **Jetpack Compose (Material 3)**. It helps adults (18+), freshers, job seekers, customer service staff, and working professionals build a practical 10-minute daily English habit—with bilingual explanations in **English**, **Hindi**, and **Gujarati**.

- **Application ID**: `com.aistudio.speakready.kvnxmq`
- **Min / Target / Compile SDK**: `24` / `36` / `36.1`
- **Account Requirement**: None (starts immediately after a 6-step onboarding flow)
- **Offline Capability**: All 60+ micro-lessons, 300+ vocabulary words, 52 interview Q&As, 9 grammar lessons, 15 quizzes, 7 multi-turn workplace roleplay scenarios, and the 30-day challenge run fully offline.

---

## 2. Package Architecture (`com.example.*`)
The app follows **MVVM** with unidirectional state flow (`StateFlow`) and clean separation across domain modules:

| Package | Responsibility |
| :--- | :--- |
| `models` | Domain enums (`AppLanguage`, `ProficiencyLevel`, `LearningObjective`, `ThemeMode`, `TextSizePreference`, `LearningTrack`, `InterviewCategory`, `VocabCategory`) and evaluation/roleplay models. |
| `database` | Room entities (`LessonEntity`, `VocabularyEntity`, `SavedSentenceEntity`, `InterviewQuestionEntity`, `GrammarLessonEntity`, `GrammarQuizEntity`, `ChallengeDayEntity`, `PracticeLogEntity`, `QuizResultEntity`), DAOs, and `SpeakReadyDatabase`. |
| `data` | Offline curriculum seed datasets (`LessonSeedData`, `VocabularySeedPart1/2`, `InterviewSeedData`, `GrammarAndChallengeSeedData`). |
| `repositories` | `SpeakReadyRepository` interface and `OfflineSpeakReadyRepository` coordinating seeding, progress updates, streak logging, favorites, and user data reset. |
| `domain` | `EvaluationEngine` (deterministic word-overlap speaking comparison + 6-dimension interview scoring rubric) and gated `FutureFirebaseAiCoachGateway`. |
| `settings` | `SettingsStore` backed by Jetpack DataStore Preferences (`onboardingCompleted`, language, level, goal minutes, theme, text size, speech speed, reminder config, AI consent). |
| `localization` | `AppLocalizations` & `UiStrings` providing English, Hindi, and Gujarati UI strings with an extensible language enum structure. |
| `speech` | `TtsController` (`TextToSpeech` with `0.75x` / `1.0x` / `1.2x` speed presets) and `SpeechRecognitionController` (`SpeechRecognizer` lifecycle with safe fallback to manual typing). |
| `ads` | `AdManager` integrating **Google Mobile Ads Next-Gen SDK (`1.7.0`)** + **UMP (`4.0.0`)**, main-thread callback dispatching, UMP/SDK readiness gating, deferred video ad loading, and `SpeakReadyBannerAd` / `SpeakReadyNativeAdCard`. |
| `notifications` | `ReminderScheduler` + `DailyReminderWorker` using WorkManager and `POST_NOTIFICATIONS` runtime permission on Android 13+. |
| `navigation` | Type-safe `@Serializable` Compose navigation routes (`SpeakReadyRoute`). |
| `ui` | `SpeakReadyViewModel`, Material 3 theme (`Theme.kt`, `Color.kt`, `Type.kt` with local `Outfit` + `Plus Jakarta Sans`), shared components (`CommonComponents.kt`), and all Compose screens. |

---

## 3. Core User Features

### A. 6-Step Account-Free Onboarding
1. **Welcome**: Optional first name + offline & no-login assurance.
2. **Native Language**: English, Hindi, or Gujarati.
3. **Proficiency Level**: Beginner, Intermediate, or Advanced.
4. **Learning Objective**: Everyday English, Job Interviews, Workplace English, Confidence, or Vocabulary & Grammar.
5. **Daily Target**: 5, 10, 15, or 20 minutes/day.
6. **Optional Daily Reminder**: Gentle 8:00 PM nudge via WorkManager (`POST_NOTIFICATIONS` requested only if toggled on).

### B. Five Primary Tabs & Adaptive Layout
Uses `BoxWithConstraints` to switch automatically between a bottom `NavigationBar` (`< 600.dp`) and a side `NavigationRail` (`>= 600.dp` tablets/foldables), with full `enableEdgeToEdge()` status bar and navigation bar safe insets:
1. **Home**: Personalized greeting, streak pill, dynamic daily goal ring (`5m`/`10m`/`15m`/`20m`), 3-step daily habit checklist, Quick Tools grid (Speak, Interview, Roleplay, 30-Day Plan, Vocabulary, Grammar), Word of the Day, Daily Challenge, Interview Q of the Day, Recommended & Recently Completed lessons.
2. **Learn**: Hub cards with live completion counts, live lesson search with empty-state reset, 6 learning tracks (60 lessons), Native & Banner ad integration, and interactive Lesson Detail (TTS audio, bilingual cards, dialogue player, voice/text practice with word-match chips, mini-quiz logging, and completion).
3. **Speak (Speaking Studio)**: Track & Saved-Sentence filterable prompts, TTS playback speed presets, `SpeechRecognizer` mic input + typing fallback, and visual word-by-word match feedback (`✓ matched`, `○ missed`).
4. **Progress**: Live Room-backed analytics including 2x2 summary cards, 7-day activity bar chart, 6 data-driven Milestones & Achievements, Quiz Performance History, and Practice/Interview logs.
5. **Profile**: Quick summary stats, Saved Sentences manager (listen/delete), In-app **Learning Guide**, Privacy Policy, Terms, About, Support, and **Settings** (display name, language, level, daily target, Light/Dark/System theme, 4 text scales, playback speed, reminders, ad consent form, and Clear Local Learning Data).

### C. Specialized Modules
- **Vocabulary Builder (300+ Words)**: 5 categories (`Daily`, `Office`, `Interview`, `Travel`, `Customer Service`), Hindi/Gujarati meanings, IPA phonetics, synonyms, Smart Revision flashcard deck (with optional 30-word rewarded boost), and Favourites filter.
- **Job Interview Simulator (52 Questions)**: 7 categories (`HR`, `Fresher`, `IT`, `Customer Service`, `Behavioral`, `Weaknesses & Mistakes`, `Salary & Career`), interactive **60-second mock timer**, expandable **STAR framework guide**, bilingual guidance, model answers with TTS, and a transparent 6-factor scoring rubric.
- **Workplace Roleplay (7 Scenarios)**: Multi-turn conversational UI with partner bubbles, suggested replies, custom voice/text input, polished professional alternatives, and score tracking.
- **Grammar & Quiz Engine + 30-Day Challenge**: 9 grammar rules with common mistakes & quizzes + 30 progressive daily speaking/quiz milestones.

---

## 4. Monetization, Privacy & Play Store Notes
- **Non-Intrusive Ad Rules**:
  - Zero ads during onboarding or active TTS / microphone speech sessions.
  - Interstitials capped (`>= 3` lessons completed, `>= 15 min` cooldown, `<= 3/day`) and never preloaded on cold launch.
  - Rewarded ads are strictly optional and loaded on demand when requested by the user.
- **Privacy Controls**:
  - No mandatory login or server database.
  - Raw voice audio is never permanently saved on device.
  - Includes Google Play submission checklist and Data Safety guidance in `/play_store/GOOGLE_PLAY_SUBMISSION.md`.
- **Production Checklist**:
  1. Replace Google test AdMob App ID and unit IDs in `app/build.gradle.kts` (`ADMOB_APP_ID`, `ADMOB_BANNER_ID`, `ADMOB_INTERSTITIAL_ID`, `ADMOB_REWARDED_ID`, `ADMOB_NATIVE_ID`) with live AdMob IDs.
  2. Update `support@speakready-app.example` and host a live Privacy Policy URL before Google Play submission.
  3. Configure Firebase & App Check before enabling `ENABLE_AI_COACH` (currently `false`).
