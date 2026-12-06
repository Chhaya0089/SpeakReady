# SpeakReady — Game & Learning Evidence Design

**Last Updated:** 2026-12-05  
**Source of Truth:** `com.example.domain.GamificationEngine`, `com.example.domain.LearningIntelligence`, `com.example.repositories.OfflineSpeakReadyRepository`

---

## 1. Ethical Gamification Principles

SpeakReady uses autonomy, competence, clear short-term goals, and visible progress—**never** manipulative retention traps:
- **No streak-loss wipeouts:** Ending a streak never resets lessons, vocabulary recall intervals, or XP. Users get friendly Rest-Day recovery shields.
- **No fake urgency or shame copy:** Reminders are opt-in in Settings (removed from onboarding) and pause/resume cleanly.
- **No loot boxes or gambling mechanics:** Every XP reward, level badge, achievement, and avatar accessory has transparent, deterministic unlock criteria.
- **No unlimited XP farming:** Daily per-activity XP caps (`GamificationEngine.dailyCapFor`) and Room `attemptKey` idempotency prevent double-taps or replay loops from inflating progress.

---

## 2. XP Rewards & Daily Caps (`GamificationEngine`)

| Activity (`PracticeActivityType`) | Base XP | Daily Cap (`dailyCapFor`) | Notes |
| --- | --- | --- | --- |
| `VOCAB_REVISION` | `10 XP` | `12 / day` | SM-2-inspired review updates `difficultyScore`, `intervalDays`, `nextReviewAt`. |
| `LESSON` | `15 XP` | `15 / day` | Micro-lesson completion & replay logs (`replay:lesson:*` idempotent per event). |
| `AI_COMPANION` | `15 XP` | `15 / day` | Also bounded by `AiCompanionService.MAX_DAILY_TURNS = 15` atomic quota. |
| `GRAMMAR_QUIZ` | `20 XP` | `10 / day` | Multi-format grammar quizzes (`quizResult` score bounds `0..100` validated). |
| `READING` | `20 XP` | `10 / day` | Guided passage completion & comprehension check. |
| `LISTENING` | `20 XP` | `10 / day` | Adjustable-speed synthetic TTS listening drills. |
| `ARCADE_GAME` | `20 XP` | `8 / day` | 5-question curriculum round (`Word Match`, `Sentence Builder`, `Listen & Pick`). |
| `SPEAKING` | `25 XP` | `10 / day` | Ordered word coverage logged with explicit `SpeechInputMode` (`VOICE_FINAL` vs `TYPED`). |
| `WRITING` | `25 XP` | `10 / day` | Compose Digital Ink / keyboard exercise + saved local draft support. |
| `INTERVIEW` | `35 XP` | `8 / day` | `52` job interview Q&As with transparent 5-indicator `InterviewEvaluation`. |
| `BOSS_CHALLENGE` | `60 XP` | `5 / day` | Track Milestone Checkpoints (`>= 70%` pass criteria). |
| `ROLEPLAY` / `CHALLENGE` | Tracked via quest/challenge logs | `6` / `5 / day` | Workplace turn roleplays & 30-Day Challenge claims. |

`XP_QUEST_BONUS = 20 XP` is awarded on completing verified daily quests.

---

## 3. Progression Tiers (Levels `1`–`8`)

| Level | Title | Minimum XP |
| --- | --- | --- |
| `1` | Starter Explorer | `0 XP` |
| `2` | Daily Learner | `100 XP` |
| `3` | Sentence Builder | `250 XP` |
| `4` | Active Speaker | `450 XP` |
| `5` | Workplace Communicator | `750 XP` |
| `6` | Interview Challenger | `1,150 XP` |
| `7` | Confident Speaker | `1,650 XP` |
| `8` | Global Communicator | `2,300 XP` |

---

## 4. Daily Quests, Weekly Challenges & Anti-Cheat Rules

### Daily Quests (`GamificationEngine.buildDailyQuests`)
1. **`Speak 2 Sentences Aloud`** (`target = 2`, `+20 XP`): **Strictly gated** on `PracticeActivityType.SPEAKING` **AND** `SpeechInputMode.VOICE_FINAL`. Partial streaming hypotheses (`PartialTranscript`), typed speaking drills (`TYPED`), and typed AI Companion chats do **not** increment this quest.
2. **`Review 3 Vocabulary Words`** (`target = 3`, `+20 XP`): Spaced-review card completions.
3. **`Complete 1 Lesson or Quiz`** (`target = 1`, `+20 XP`): Lesson or Grammar Quiz completion.
4. **`1 Career Answer or Checkpoint`** (`target = 1`, `+20 XP`): Interview or Boss Checkpoint completion.

### Weekly Challenges (`GamificationEngine.buildWeeklyChallenges`)
- **`5 Active Days This Week`** (`+50 XP`)
- **`7 Communication Sessions`** (`+45 XP` — Speaking, Interview, or Roleplay)
- **`45 Weekly Learning Minutes`** (`+40 XP`)
- **`Pass 1 Track Checkpoint`** (`+60 XP`)

### Achievements (`12` Milestones) & Avatar Rewards
12 seeded achievements (`first_lesson`, `streak_3`, `streak_7`, `vocab_15`, `vocab_50`, `speaking_5`, `interview_3`, `grammar_3`, `challenge_5`, `boss_first`, `ai_starter`, `xp_500`) unlock avatar styles (`XP`), accessories (`Achievements count`), and backgrounds (`Longest streak days`).

---

## 5. Learning Evidence vs. Activity Completion (`LearningIntelligence`)

SpeakReady explicitly separates **engagement/activity** from **demonstrated recall**:
- **Vocabulary Distinctions:**
  - `New` (`lastReviewedAt == null`)
  - `Due Now` (`lastReviewedAt != null && nextReviewAt <= nowMillis`)
  - `Overdue` (`lastReviewedAt != null && nextReviewAt < nowMillis`)
  - `Difficult` (`difficultyScore > 0`)
  - **Future-miss fix:** Answering `"Practise Again"` (`knewIt = false`) schedules retry `+12 hours` in the future (`>= 1` day interval reset, ease reduced `0.2f`), so missed cards appear under `Difficult` without corrupting immediate due counts.
  - **Familiar vs. Recalled:** `totalVocabularyFamiliar` (`isLearned && repetitionCount < 2`) is tracked separately from `totalVocabularyRecalled` (`isLearned && repetitionCount >= 2`).
- **Spaced-Repetition Naming Honesty:** `computeNextSpacedReview` is accurately documented as an **SM-2-inspired binary spaced-review scheduler** (`1d -> 6d -> interval * easeFactor`, capped at `90d`), rather than claiming unmodified 0–5 SM-2 grading.
- **Per-Skill Progress (`SkillProgressBreakdown`):** Combines lesson completion %, grammar quiz scores, spaced vocabulary recall %, speaking transcript coverage, interview indicators, and `SkillAttemptEntity` performance across `READING`, `WRITING`, `LISTENING`, and `ARCADE_GAME`. No screen claims official CEFR certification.

---

## 6. SpeakReady Practice Arcade (`ArcadeGameScreen.kt`)

- **3 Curriculum-Tied Modes (5 questions per round):**
  1. **Word Match:** Match target-language vocabulary/glosses to native meanings (never random gibberish).
  2. **Sentence Builder:** Reorder word chips to reconstruct natural target-language sentences.
  3. **Listen & Pick:** Hear target-language audio via locale-matched Android `TextToSpeech` and choose the matching phrase.
- Shows immediate feedback after every answer, logs `PracticeActivityType.ARCADE_GAME` (`20 XP`, `8/day` cap) once per completed round (`roundRecorded` guard prevents duplicate submission taps), and supports instant replay.
