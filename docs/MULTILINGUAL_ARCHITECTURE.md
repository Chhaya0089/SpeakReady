# SpeakReady — Multilingual Architecture (`Room v5` + Studios)

**Last Verified:** 2026-12-05

## 1. Architectural Separation of Concerns

SpeakReady treats language learning across four independent axes so changing any single setting never corrupts UI clarity or another language's progress:

1. **Interface Language (`SettingsStore.interfaceLanguage`)**: Controls menus, buttons, navigation, and notifications (`AppLanguage`: `en`, `hi`, `gu`).
2. **Native / Explanation Language (`SettingsStore.nativeLanguage`)**: Controls glossary hints, grammar notes, and AI Teacher explanations.
3. **Target Learning Language (`SettingsStore.targetLanguageId`)**: Selects one of 10 `LanguageDescriptor` entries from `LanguageCatalog` (`en-IN`, `en-US`, `en-GB`, `es-ES`, `ja-JP`, `fr-FR`, `de-DE`, `hi-IN`, `gu-IN`, `ar-SA`).
4. **Device Speech & Model Layer**: `TtsController` (engine & BCP-47 voice), `SpeechRecognitionController` (BCP-47 recognizer locale + on-device capability check), and `MlKitLanguagePackManager` (per-language offline Translation & Digital Ink downloads gated by `wifiOnlyDownloads`).

---

## 2. Data Model & Additive Room `v5` Isolation

- **`LanguageProfileEntity` (`language_profiles`)**: Keyed uniquely by `targetLanguageId` (`en-IN`, `es-ES`, `ja-JP`, etc.), storing isolated `proficiencyLevel`, `totalXp`, `currentStreakDays`, `longestStreakDays`, `readingScoreSum`, `writingScoreSum`, `listeningScoreSum`, `speakingScoreSum`, and `practiceCount`.
- **`SkillAttemptEntity` (`skill_attempts`)**: Indexed by `(targetLanguageId)`, `(skillType)`, and `(dateKey)`, recording `READING`, `WRITING`, `LISTENING`, and `SPEAKING` practice sessions per target language.
- **Preservation Guarantee (`MIGRATION_4_5`)**: Upgrades existing v1–v4 databases additively without touching existing English lesson completions, SM-2 vocabulary recall intervals, interview records, grammar quiz scores, XP ledger (`xp_events`), or saved sentences, while seeding an initial `language_profiles` row from v4 user stats.

---

## 3. Navigation & Skill Studios

`MainActivity` and `SpeakReadyRoutes.kt` route cleanly into:
- **Home (`HomeScreen`)**: Displays active target language banner, Reading/Writing/Listening studio quick-launchers, Language Packs manager shortcut, and preserved English curriculum highlights when an English target is active.
- **Journey (`LearnScreen` & `LessonDetailScreen`)**: Preserves the 65-lesson English curriculum when English is active and guides non-English learners directly to their Reading, Writing, Listening, Speaking, AI Teacher, and Language Packs studios.
- **Four-Skill Studios**: `ReadingScreen`, `WritingScreen` (ML Kit Digital Ink canvas + IME fallback), `ListeningScreen` (synthetic TTS drills), `SpeakingPracticeScreen`, plus `AiCompanionScreen` (10 `TeacherMode`s) and `LanguagePacksScreen`.
- **Progress (`ProgressScreen` & `GamificationComponents`)**: Renders the 5-axis capability radar alongside explicit **Reading / Writing / Listening** indicator pills and per-language isolated profile cards (`progress_multilingual_card`).
