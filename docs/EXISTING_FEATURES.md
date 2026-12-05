# SpeakReady — Existing Features Inventory

> **Superseded on 2026-12-04:** Historical baseline inventory preserved for reference. See [`/docs/FINAL_PROJECT_AUDIT.md`](FINAL_PROJECT_AUDIT.md) and [`/docs/APP_DOCUMENTATION.md`](APP_DOCUMENTATION.md) for current implemented & verified features.

Classification Legend:
- **Fully implemented and tested**: Working end-to-end logic with automated verification.
- **Implemented but needing improvement**: Working functionality requiring visual, localization, UX, or reliability polish.
- **Partially implemented**: Core flow exists but lacks full edge-case handling or global variants.
- **Blocked by external configuration**: Requires external service keys, upload keystore, or hardware emulator.

| Area | Feature | Classification | Notes & Evidence |
| :--- | :--- | :--- | :--- |
| **Onboarding** | 6-step account-free onboarding (name, language, level, goal, daily mins, reminder, UI mode) | **Implemented but needing improvement** | Tested in `SpeakReadyRobolectricTest`; uses raster image `img_onboarding_hero.jpg` and lacks design-token motion/Global English option. |
| **Navigation** | Adaptive `NavigationBar` (`<600dp`) / `NavigationRail` (`>=600dp`) + 17 `@Serializable` routes | **Implemented but needing improvement** | Backstack works cleanly; `NavHost` lacks animated enter/exit transitions respecting `reducedMotion`. |
| **Home Dashboard** | Greeting, streak pill, goal ring, Weekly Streak Strip, Next Best Activity, Daily Quests, Quick Tools, Daily Word, Daily Challenge, Recommendations | **Implemented but needing improvement** | Tested for rendering & tags; needs brand mark header, Global English US/UK tip on Daily Word, consistent token cards, and full XML/in-app localization. |
| **Curriculum & Learn** | 60+ offline micro-lessons across 6 tracks, live search, Lesson Detail (TTS, bilingual card, dialogue, voice/type check, mini-quiz, XP) | **Implemented but needing improvement** | Real Room CRUD & XP deduplication; needs clearer stage/milestone framing, animated quiz feedback, and US/UK variant notes. |
| **Vocabulary** | 300+ words, 5 categories, favorites, IPA phonetics, synonyms, SM-2 spaced repetition revision | **Implemented but needing improvement** | SM-2 math tested in `SpeakReadyDomainTest`; needs dedicated revision quiz/active-recall polish and US/UK spelling comparisons. |
| **Grammar & 30-Day Plan** | 9 grammar topics, common mistakes, 15 multi-format quizzes, 30-day progressive challenge | **Implemented but needing improvement** | Functional quizzes & badges; needs animated answer states, explanation clarity, and richer completion feedback. |
| **Speaking Arena** | 8 speaking modes, `TtsController` (0.75x/1.0x/1.2x), `SpeechRecognitionController`, RMS live waveform, manual typing fallback, word-overlap comparison | **Implemented but needing improvement** | Tested in Robolectric; TTS/STT currently default to `en-IN` without user-selectable US/UK speech accent toggle. |
| **Interview Simulator** | 52 questions across 7 categories, STAR framework guide, 60s mock timer, 6-factor rubric | **Implemented but needing improvement** | Tested in `SpeakReadyDomainTest` & `SpeakReadyRobolectricTest`; UI needs upgraded hierarchy and animated timer/score rings. |
| **Workplace Roleplay** | 7 multi-turn conversation scenarios with voice/text replies & alternatives | **Implemented but needing improvement** | Real step progression & score saving; UI cards and step indicators need visual polish. |
| **Boss Challenges** | 5 mixed quiz + speaking milestone assessments | **Implemented but needing improvement** | Rendered in test; needs stronger pass/fail milestone presentation and replay clarity. |
| **Gamification & Avatar** | XP system, levels, daily quests, weekly challenges, 12 achievements, Rest-Day Shield, Avatar Studio | **Implemented but needing improvement** | Core rules unit-tested; needs animated XP counters, milestone celebration modal/confetti (respecting `reducedMotion`). |
| **Optional AI Coach** | Firebase AI Logic (`gemini-4-hydrogen` / `gemini-3.5-flash-lite` fallback) + App Check, consent toggle, 15/day quota | **Blocked by external configuration** (live network/App Check) / **Implemented & unit-tested for gating** | Consent & quota gates tested; live Gemini calls require provisioned Firebase/App Check & network. |
| **Localization** | English, Hindi, Gujarati UI strings (`AppLocalizations`) + bilingual lesson data | **Partially implemented** | Missing `res/values-hi/strings.xml`, `res/values-gu/strings.xml`, RTL locale resources/tests, and localized `DateUtils`/number formatting. |
| **Database & Preferences** | Room v2 (`13` entities) with `MIGRATION_1_2` + DataStore `SettingsStore` | **Implemented but needing improvement** | Missing table indexes/FKs, transaction wrappers, explicit backup XML rules, and reactive midnight AI quota reset. |
| **Notifications** | WorkManager `DailyReminderWorker` + Android 13+ `POST_NOTIFICATIONS` request | **Implemented but needing improvement** | Respects permission & frequency settings; untested on physical OS notification shade without emulator. |
| **AdMob & UMP** | GMA Next-Gen SDK `1.7.0`, UMP `4.0.0`, `Banner`, `Native`, capped `Interstitial`, optional `Rewarded` | **Blocked by external configuration** (live AdMob IDs) / **Implemented with test IDs** | Needs release-mode test-ID guard so test ads never silently ship to production. |
| **Privacy & Legal** | Settings Data Clear, Consent Manager button, in-app `InfoPageScreen` | **Implemented but needing improvement** | Needs expanded DPDP/GDPR/US disclosures, SDK inventory, and complete R8 ProGuard keep rules. |
