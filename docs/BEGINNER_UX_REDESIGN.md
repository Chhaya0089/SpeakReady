# SpeakReady — Beginner-First UX Redesign & Progressive Disclosure

**Last Updated:** 2026-12-05  
**Goal:** Help first-time learners start learning in under 30 seconds without losing any of SpeakReady's depth (`65` lessons, `312` words, `52` interview Qs, `10` languages, `10` AI modes, `4` studios, Live Translator, Practice Arcade).

---

## 1. Progressive Disclosure Model (`LearnerExperienceMode`)

Introduced `LearnerExperienceMode` in `Models.kt` and persisted in `SettingsStore`:

| Mode | Default Behavior on Home & AI Coach | Target Audience |
| --- | --- | --- |
| **`BEGINNER` (`Beginner-First (Guided)`)** | Shows **Continue Learning**, **Today's Plan**, **4 Core Skills**, **Compact Progress**, and **Weekly Streak**; collapses `More Tools & Advanced Practice` (`home_more_tools_toggle`) and collapses AI Coach's 10 `TeacherMode`s/Persona/Scenario selector (`ai_mode_selector_toggle`). | Zero-Start (`Pre-A1`) & Beginner (`A1–A2`) learners |
| **`REGULAR` (`Balanced Learner`)** | Shows core dashboard + expands quick practice pathways cleanly. | Intermediate (`B1`) learners |
| **`ADVANCED` (`All Tools Expanded`)** | Automatically expands `More Tools & Advanced Practice` (Interview, Roleplay, 30-Day Plan, Grammar, Vocab, Translator, Arcade, Boss Checkpoints) and full AI Coach mode selectors. | Advanced (`B2–C2`) & job-interview learners |

Users can switch `LearnerExperienceMode` anytime during onboarding (Step 4), in **Profile**, or in **Settings**.

---

## 2. Streamlined 4-Step Onboarding (`OnboardingScreen.kt`)

Reduced from 6 dense steps to **4 calm, clear steps** with a one-tap **Quick Start** option on Step 1:

1. **Step 1 — Welcome, Name & Explanation Language:** Choose `English`, `हिन्दी`, or `ગુજરાતી`, optional name, or tap **Quick Start (`onboarding_quick_start_button`)** to jump straight into `Pre-A1` / `A1` English (`Beginner-First` defaults) with zero friction.
2. **Step 2 — Target Language & Honest Coverage Disclosure:** Select from all 10 `LanguageCatalog` targets. Displays the `CurriculumCoverageLevel` badge (`Full Course (Pre-A1–C2)` for `en-IN`/`en-US`/`en-GB` vs `Starter Studio Pack` for `es`/`ja`/`fr`/`de`/`hi`/`gu`/`ar`) and `curriculumCoverageNote` upfront—no misleading parity claims.
3. **Step 3 — Comfort Level & Optional 4-Question Check:** Pick `Start from Zero (Pre-A1)` through `Advanced (B2–C2)`, or expand an optional 4-question placement check (`LearningIntelligence.evaluatePlacementLevel`).
4. **Step 4 — Daily Pace & Guided vs All-Tools Mode:** Choose daily minute goal (`5` / `10` / `15` / `20` mins), primary focus, and `Beginner-First` vs `All Tools`.
   - **Notification Permission Removed from Onboarding:** `POST_NOTIFICATIONS` is **never** prompted during onboarding (`reminderEnabled = false` by default). Users opt into reminders later inside `SettingsScreen`.
   - **Zero Ads During Onboarding:** `AdManager` strictly suppresses all ads until `onboardingCompleted == true`.

---

## 3. Navigation Architecture (5 Clear Bottom/Rail Destinations)

Preserved 5 clean top-level tabs in `MainActivity.kt` (`NavigationBar` on compact screens, `NavigationRail` on expanded screens):
1. **`Home`** (`SpeakReadyRoute.Home`) — Daily starting point
2. **`Learn`** (`SpeakReadyRoute.Learn`) — Journey Map (`Pre-A1`..`C2`), tracks, vocabulary, grammar, 4 studios, translator & arcade launchers
3. **`Speak`** (`SpeakReadyRoute.Speak`) — Microphone practice + quick shortcuts to Practice Studios & Labs
4. **`Progress`** (`SpeakReadyRoute.Progress`) — Evidence-based skill progress, CEFR vocab breakdown, XP/Quests/Achievements/Boss Checkpoints
5. **`Profile`** (`SpeakReadyRoute.Profile`) — Learner mode, Avatar Studio, saved phrases, Privacy/Data controls, Settings

Secondary tools (`LessonDetail`, `Vocabulary`, `Grammar`, `Interview`, `Roleplay`, `Challenge30Day`, `AiCompanion`, `BossChallenge`, `Reading`, `Writing`, `Listening`, `LanguagePacks`, `LiveTranslator`, `ArcadeGame`, `AvatarStudio`, `Settings`, `InfoPage`) launch cleanly via type-safe `@Serializable` Navigation Compose routes with backstack restoration.

---

## 4. Screen-by-Screen UX Improvements

| Screen | Key Beginner-First & UX Changes |
| --- | --- |
| **`HomeScreen`** | Collapsed 10-language switcher into top pill (`home_target_lang_pill` -> `home_language_switcher_panel`); promoted **Continue Learning** hero CTA (`home_continue_learning_button`), **Today's Plan** (`home_next_best_card` + `home_todays_plan_steps`), **4 Core Skills 2×2 Grid** (`Reading`, `Writing`, `Listening`, `Speaking`), **Compact Progress Summary** (`home_progress_summary_card`), **Weekly Streak**, and progressive **More Tools & Advanced Practice** (`home_more_tools_toggle`). |
| **`SpeakingPracticeScreen`** | Clarifies microphone vs typed fallback (`SpeechInputPanel`), displays `PronunciationCapabilityRegistry` disclosure (`Ordered Word Coverage (Transcript)`—no fake phoneme scoring), and adds compact **Practice Studios & Labs** launcher chips (`Reading`, `Writing`, `Listening`, `Translator`, `Arcade`, `Interview`, `Roleplay`, `AI Coach`, `Boss`). |
| **`ReadingScreen`** | Adds 5-step guided flow indicator (`1. See -> 2. Listen -> 3. Tap Word -> 4. Translate -> 5. Check`) and one-tap **Listen** + **Save Word (`reading_save_glossary_word_button`)** buttons inside glossary rows so learners save target-language words directly to `SavedSentenceEntity`. |
| **`WritingScreen`** | Automatically restores saved draft text per exercise from `SettingsStore.writingDrafts`, adds **Save Draft (`writing_save_draft_button`)** feedback, shows up to 3 recent `WRITING` `skillAttempts` (`writing_recent_attempts_card`), and keeps keyboard fallback alongside ML Kit Digital Ink canvas. |
| **`ListeningScreen`** | Keeps synthetic device TTS disclosure, adjustable speed (`0.75x`, `1.0x`, `1.2x`), transcript reveal toggle, and missing-voice install launcher (`ACTION_INSTALL_TTS_DATA`). |
| **`AiCompanionScreen`** | Adds 3 beginner-friendly starter prompt chips (`ai_starter_chip_0..2`) above the composer and collapses the 10 `TeacherMode`s, `AiPersona`, and `AiScenario` controls inside `ai_mode_selector_toggle` when `learnerExperienceMode == BEGINNER`. Retains consent toggle, Keep/Delete history prompt, and 15 turns/day atomic quota guard. |
| **`LanguagePacksScreen`** | Displays active target `CurriculumCoverageLevel` badge & `curriculumCoverageNote` (`packs_coverage_note`), Wi-Fi-only switch, ML Kit Translation + Digital Ink download/delete controls, and device TTS/STT inspector. |
| **`LiveTranslatorScreen`** *(New)* | Offline-first ML Kit Translation + Language ID + SpeechRecognizer mic + locale-matched TTS (`speakTextInLocale`) + Save Phrase + link to `LanguagePacks` when an offline model is missing. |
| **`ArcadeGameScreen`** *(New)* | Curriculum-backed 5-question rounds across **Word Match**, **Sentence Builder**, and **Listen & Pick** with TTS playback, immediate explanation, XP award (`XP_ARCADE_GAME = 20`), and replay. |
| **`ProfileScreen` & `SettingsScreen`** | Adds `LearnerExperienceMode` switcher alongside `UiExperienceMode`, language pack shortcut, notification toggles, AI consent & independent history deletion, and clear confirmation dialogs before wiping user data. |
