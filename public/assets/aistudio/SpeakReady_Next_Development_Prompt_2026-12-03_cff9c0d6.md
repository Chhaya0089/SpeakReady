# SPEAKREADY — REPOSITORY-SPECIFIC NEXT DEVELOPMENT MASTER PROMPT

## 0. Mission

You are working inside the existing SpeakReady Android application project. The codebase is already populated and has prior implementation work and Markdown reports. Your job is to perform a second-pass, source-first audit and then implement a carefully prioritised improvement release.

Do not rebuild the app from scratch. Do not replace the technology stack just for fashion. Do not add a large feature before confirming that current features, counters, learning scores and data persistence are correct.

The product promise is:

**SpeakReady — Speak confidently. Learn continuously. Grow worldwide.**

Build a global English-learning application that an absolute beginner can understand immediately and that can support a learner through advanced communication. The app should be highly engaging and game-like because learning feels rewarding—not because the app uses guilt, pressure, addictive dark patterns or artificial urgency.

The repository audit has identified the following source locations as high-priority starting points. Re-open and verify the current workspace before editing; line numbers may have shifted:

- `app/src/main/java/com/example/domain/LearningIntelligence.kt`
- `app/src/main/java/com/example/domain/EvaluationEngine.kt`
- `app/src/main/java/com/example/domain/GamificationEngine.kt`
- `app/src/main/java/com/example/repositories/SpeakReadyRepository.kt`
- `app/src/main/java/com/example/ui/SpeakReadyViewModel.kt`
- `app/src/main/java/com/example/speech/SpeechServices.kt`
- `app/src/main/java/com/example/ai/AiCompanionService.kt`
- `app/src/main/java/com/example/ai/AppCheckHelper.kt`
- `app/src/main/java/com/example/settings/SettingsStore.kt`
- `app/src/main/java/com/example/notifications/ReminderScheduler.kt`
- `app/src/main/java/com/example/models/Models.kt`
- `app/src/main/java/com/example/database/Entities.kt`
- `app/src/main/res/xml/backup_rules.xml`
- `app/src/main/res/xml/data_extraction_rules.xml`
- `gradle/libs.versions.toml`
- `README.md`
- existing files under `docs/`

Treat those as audit entry points, not permission to blindly make assumptions. Confirm actual code and call sites.

---

## 1. Mandatory workflow: verify, plan, implement, test, document

### Step 1 — Establish the real baseline

1. Read every existing project Markdown file, including the README, all files under `docs/`, and the Play Store submission document.
2. Inventory screens, navigation, ViewModels, repositories, Room entities/DAOs/migrations, seed content, domain services, external SDKs, permissions, resources and build variants.
3. Inspect each existing documented feature against real source code. Classify it as:
   - implemented and source-verified;
   - test-verified;
   - partially implemented;
   - UI-only/mock data;
   - broken;
   - blocked by external configuration;
   - planned/not started;
   - undocumented.
4. Check whether “completed” reports are still true. Earlier reports are not proof of the current implementation.
5. Preserve Room v3 and migrations 1→2 and 2→3. Do not remove the XP ledger, data transactions, consent gate, test-ad release guard or any existing working flow.
6. Before any destructive database change, inspect existing migration paths and add a new migration with tests. Never solve a migration problem by destructive fallback or deleting user data.
7. Create an issue list with ID, priority, file/function, current behaviour, expected behaviour, user impact, fix, test and status.

### Step 2 — Fix correctness before feature expansion

Implement the P1 fixes below before starting any optional new feature. If a fix needs a design decision, choose the least destructive, user-trust-preserving solution and document it.

### Step 3 — Improve learning and UX

After core data correctness is stable, improve curriculum progression, first-time use, lessons, speaking/listening and localization.

### Step 4 — Refine gamification

Keep and repair existing XP, levels, quests, achievements, avatar unlocks, weekly challenges, boss challenges and rest-day recovery. Do not add another game layer until the existing event tracking is correct.

### Step 5 — Verify and hand over

Run all tests possible in the current environment. If dependencies, network, secrets, emulator or account access prevent a test, mark it BLOCKED and record exact evidence. Never invent successful execution.

---

## 2. First implementation batch — P1 correctness and integrity

### 2.1 Fix vocabulary due-review logic

In `LearningIntelligence.countDueForRevision()`:

- A word is due because its review time is reached, not simply because it has a difficulty score above zero.
- Keep “difficult” as a distinct prioritisation attribute. It can increase a word's priority among due/next-up items, but must not turn a future review into an overdue review.
- Define a separate rule for never-reviewed/new words. Make the difference between “new”, “due now”, “overdue” and “difficult” explicit.
- Ensure Home count, vocabulary review queue and recommendation logic use the same source of truth.
- Add tests: future difficult word is not due; overdue difficult word is due; future easy word is not due; new/unreviewed word follows the documented rule.

### 2.2 Make speaking feedback honest and order-aware

In `EvaluationEngine.compareSpokenSentence()`:

- Replace set-only word comparison with tested sequence-aware token alignment so that word order matters.
- Account for repeated words correctly.
- Keep metrics explicit: recognised tokens, missed tokens, extra tokens, sequence similarity or word coverage.
- Rename the current overlap score so that it cannot be mistaken for pronunciation, accent, fluency or grammar accuracy.
- Explain to the UI that transcription can be affected by microphone quality, background noise, service model, language variant and device support.
- Do not generate a pronunciation grade from a text transcript alone.
- Add tests using reordered words, repeated words, punctuation, contractions, missing words, extra words, empty transcript and normal correct speech.

### 2.3 Repair the interview assessment

In `EvaluationEngine.evaluateInterviewAnswer()`:

- Do not present exact keyword count, answer length, punctuation, initial capital or average word length as a validated interview or English proficiency score.
- Rename heuristic output to “practice feedback indicators” if no validated evaluator is available.
- Create a transparent task-specific feedback rubric, for example:
  1. answer addresses the question;
  2. gives a relevant example/evidence;
  3. has an understandable structure;
  4. uses appropriate language for the situation;
  5. avoids a small set of confirmed common grammar errors.
- Explain each suggestion in plain language and show evidence from the user's answer.
- Do not punish a short but correct answer solely for being short; make length guidance scenario-dependent.
- If AI assessment is used, require explicit consent, validated schema, user-visible uncertainty, prompt safety, quota controls and an offline/local practice fallback.
- No claims of job readiness, fluency certification or formal CEFR grading.

### 2.4 Correct speaking quest tracking

In `GamificationEngine.buildDailyQuests()` and the practice event model:

- “Speak 2 Sentences Aloud” must only progress from a genuine spoken-sentence completion event.
- An AI Companion chat must not count if the learner typed.
- A session opening, a text transcript manually typed by the learner or a generic roleplay event must not automatically count as an utterance.
- Add explicit event types/metadata such as `spokenSentenceCompleted`, `inputMode`, `recognitionFinalized`, `sessionId` and event timestamp. Store no raw audio unless explicitly needed and consented.
- Only award the quest when two valid utterance events are recorded.
- For a simpler immediate repair, rename it to “Complete 2 speaking practices” and count completed sessions, not sentence counts. Do not keep the current contradictory title/subtitle logic.
- Add tests for voice practice, typed AI chat, partial STT transcript, roleplay, interview, two utterances in one session and duplicate callback.

### 2.5 Make completion logs idempotent

In `SpeakReadyRepository.completeLesson()`, `completeGrammarLesson()` and `completeChallengeDay()`:

- Ensure a rapid double tap or duplicate callback cannot create duplicate “first completion” activity logs or inflated practice minutes.
- Preserve XP deduplication; make activity-log semantics equally explicit.
- For genuine replay, record a separate replay attempt with a unique attempt/session ID and accurate duration. Do not silently treat replay as first completion.
- Use DAO update row counts or transactionally inspect state as needed.
- Add regression tests for first completion, repeat completion, rapid concurrent calls, intentional replay and app restart.

### 2.6 Make seed-content updates safe for existing users

In `OfflineSpeakReadyRepository.ensureSeeded()`:

- Remove the all-or-nothing “only insert when table count is zero” behaviour for new content releases.
- Add stable content IDs and idempotent `INSERT OR IGNORE`/versioned content migrations.
- Never overwrite user progress, favourites, review intervals, best scores or custom learning state when updating content.
- Add upgrade tests with an already-populated Room database: new content appears; existing records and learner state remain unchanged; repeated seed execution is idempotent.

### 2.7 Validate quiz results

At the repository boundary:

- Reject invalid `totalQuestions <= 0`, negative values and `correctCount > totalQuestions`.
- Compute percentages safely and ensure the persisted value is 0–100.
- Prevent duplicate submissions caused by repeated button taps using an attempt ID or explicit attempt model. Keep legitimate retakes as separate attempts.
- Test zero, negative, over-total and large inputs.

---

## 3. Second implementation batch — real progress and CEFR learning

### 3.1 Remove the false CEFR category mapping

Current word categories and string lengths are not CEFR proficiency evidence. Do not map short daily words to A1 and business categories to B2/C1.

Implement:

- Reviewed CEFR metadata for each learning item, or a curriculum mapping table with clear provenance.
- Skill-specific can-do outcomes: speaking, listening, reading, writing, interaction, vocabulary range, grammar control and phonological control where genuinely assessed.
- The complete path: Pre-A1, A1, A2, B1, B2, C1 and C2.
- Clear distinction between app-internal progress estimates and formal CEFR certification.
- Content QA for level fit and progression.

Use official CEFR illustrative “can-do” descriptors as the source framework. Map learning objectives to observable user tasks. Do not just label an entire category with a CEFR level.

### 3.2 Stop calling activity completion “mastery”

In the progress model:

- Keep lesson completion as course progress.
- Keep self-marked vocabulary as “learner says known” or “familiarity” until recall is demonstrated.
- Track initial learning, correct recall, delayed recall, contextual use and repeated production separately.
- Interview practice scores must not be presented as job readiness unless the rubric is validated.
- Speaking word match must not be presented as pronunciation mastery.
- Show the evidence behind every progress indicator in learner-friendly language.

### 3.3 Review the spaced-repetition implementation

The current scheduler is a custom binary “known / practise again” algorithm while comments call it “Real SM-2”.

Choose one:

- Implement a documented SM-2 variant with a valid quality rating input and well-tested ease/interval update; or
- Clearly rename it “SM-2-inspired spaced review” and retain binary feedback, with the exact custom schedule documented.

Do not change the learning schedule for existing users without a migration strategy. Use an injectable clock. Test due and future intervals, failed recall, long gaps, time changes, max interval and data migration.

### 3.4 Build a genuine adaptive path

- Keep beginner / intermediate / advanced as friendly broad labels if useful, but add finer skill-specific progression behind them.
- Let an absolute beginner select “Start from zero” immediately.
- Provide a short optional placement activity; allow the app to refine the estimate through normal learning.
- Baseline each skill separately; never assume reading level equals speaking level.
- Recommend the next activity from observed performance, due reviews, learner goal and difficulty. Explain the recommendation in one short sentence.
- If a learner struggles, provide a simpler example and scaffold. If performance is stable, increase difficulty gradually.
- Do not make a user repeat the same question endlessly.

---

## 4. Third implementation batch — beginner-first user experience

The most important first-session question is: “What should I do next?” The app must answer immediately.

### Home screen

- One primary action: Continue Learning / Start Today's Practice.
- Show current goal, next recommended activity, estimated duration and one meaningful progress indicator.
- Do not show many competing cards and statistics above the primary action.
- Explain why a recommendation appears, e.g. “Review 4 words you learned two days ago.”
- Never display inflated due counts or unsupported mastery scores.

### Onboarding

- Ask only for essential choices: learning goal, starting level (including zero), explanation language and optional daily practice goal.
- Allow skipping non-essential preferences and changing them later.
- Do not ask for microphone access before a microphone feature is used.
- Explain that speech recognition may depend on a device/network service and give a typing option.
- Do not promise exact reminder delivery times when using WorkManager periodic requests. Say “around your selected time”.

### Lesson experience

Each lesson should make the following obvious:

1. What am I learning?
2. Why is it useful?
3. What does it mean?
4. How do I listen to it?
5. What do I practise?
6. How do I know whether I understood it?
7. What should I do next?

Use plain language, examples and short instructions. Introduce technical grammar terms only with a simple explanation. Add “Explain in Hindi/Gujarati” where that translation exists; do not make translation mandatory.

### Navigation and controls

- Every button should have a real action and immediate feedback.
- Remove dead ends and unexplained icons.
- Clarify back navigation, loading, empty, permission denied, offline and retry states.
- Keep touch targets, text scaling, TalkBack semantics, contrast and reduced-motion settings in mind.
- Use consistent components and design tokens across all screens.

### Testability

Write a small beginner usability journey that can be tested manually: install → choose “start from zero” → start the first lesson → understand an example → answer a practice task → receive clear feedback → finish → return to Home and understand the next step.

---

## 5. Fourth batch — speaking, listening and voice lifecycle

### Speech state model

Update `SpeechRecognitionState` so that partial and final transcripts are different states. Include a Processing state after speech ends. Partial results must never be confused with final output and must never award XP or quest completion.

### Lifecycle and errors

- Ensure `SpeechRecognizer.destroy()` is called in every terminal and disposal path.
- Add timeouts and recovery for recognizer hangs.
- Handle permission denial/revocation, no service, network errors, no match, audio failure, recognizer busy, interruption, backgrounding and process recreation.
- Keep typed input fallback available.
- Explain the selected English variant honestly. If a locale is not supported and the platform falls back, disclose the actual variant where possible.
- Test with actual Android devices/emulators; source inspection is not enough.

### Listening curriculum

Add or refine short dialogues, audio playback speeds, transcript toggle, key phrases, comprehension questions, repeat difficult segments and level-specific listening. Do not claim the user's pronunciation was assessed when only speech-to-text ran.

### Pronunciation

Use pronunciation-level scores only if the project integrates an assessment service that actually supports the claimed measurements and has been validated for the target accents. Otherwise provide honest speech-to-text/word-coverage feedback and model audio.

---

## 6. Fifth batch — AI Companion reliability, consent and privacy

### Request and quota correctness

- Add an in-flight guard/mutex and atomic quota reservation so repeated taps cannot bypass a local limit.
- Handle concurrent failure/success and release reservations safely.
- Treat local quota as a user-facing guard only; add Firebase/project-side quotas, billing alerts and abuse protection. App Check is helpful but not a guarantee against all abuse.
- Apply input-size/context limits and safe cancellation.

### Conversation history

- Use explicit learner and coach role/content messages.
- Include the correction, short explanation and follow-up question as actual coach content.
- Do not send the follow-up question as if it were the whole assistant response.
- Limit history and omit unnecessary personal data.

### Structured AI output

- Validate mandatory fields and meaningful content.
- Missing correction must be an error or a clearly labelled fallback, not a fake successful correction equal to the original input.
- Do not return “Clear sentence” as a fallback score/feedback when the model failed to provide one.
- Add malformed output tests, truncation tests, safety filters, network fallback and timeout/cancel tests.

### User consent and data controls

- AI processing must remain off until the user makes an informed choice.
- Explain what text is sent, to which service, and why.
- Provide a visible option to delete AI conversation history.
- Define what happens to existing history when AI consent is disabled.
- Inspect backup rules: the entire Room database includes the `ai_conversation_turns` table. Decide whether the AI history is permitted in device/cloud backup. If it is not, isolate it in a separately managed store excluded from backup; database-level backup include cannot omit just one table.
- Never claim “local only” if content is transmitted to Firebase AI Logic or included in system backup.

### AI UX

The current service collects streamed chunks in a buffer and only returns the complete payload. Either implement actual progressive UI streaming with incremental validation or label it as a normal buffered response. Show a calm loading state, allow cancel/retry and avoid fake response text.

---

## 7. Sixth batch — localisation and inclusive design

Current app selection exposes English, Hindi and Gujarati. Arabic XML resources exist, but Arabic is not currently in the `AppLanguage` enum; many Compose labels remain hardcoded.

- Inventory every user-visible string in all screens and notifications.
- Move visible strings into a consistent Android resource/localization layer.
- Complete and review English/Hindi/Gujarati translations; preserve correct plural rules and formatting.
- Do not expose Arabic until all relevant UI strings are translated and RTL is tested end-to-end.
- Never advertise ten languages because a roadmap mentions them; only list selectable and reviewed languages.
- Use BCP 47 tags for speech locales, but keep the native explanation language distinct from English speaking variant.
- Test long translations, plural forms, date/number formatting, TalkBack and RTL mirroring.
- Respect font scaling, reduced motion, contrast, large touch targets and screen reader semantics.

---

## 8. Seventh batch — ethical engagement and game design

Existing features include XP, levels, daily quests, weekly challenges, achievements, avatar unlocks, boss challenges and rest-day recovery. First correct the event definitions and score semantics.

Then improve the game experience using:

### Learning world and progression

Organise learning journeys around useful communication contexts: Everyday English, City & Travel, Social Conversations, Education, Workplace, Business, Interview Practice, Global Communication and Advanced Discussion. Each unlock must correspond to learning objectives, not just screen visits.

### Meaningful rewards

- XP for a valid completed lesson, real recall, meaningful speaking practice and task achievement.
- No unlimited XP farming from repeated taps or the same trivial action.
- Levels should represent app journey progress, not official CEFR certification.
- Achievements must correspond to genuine milestones.
- Personal bests should compare the learner to their own previous performance.

### Quests

- Daily goals should be small, optional, adjustable and level-appropriate.
- Weekly goals may reward regular revision, real utterance practice and learning completion.
- Every quest must clearly explain what counts.
- Provide a satisfying finish and allow users to stop; do not create an endless feed.

### Streaks and rest

- Keep rest-day recovery if it works reliably.
- Never erase course progress when a streak ends.
- No shame, threats, fake urgency or paid streak repair.
- User controls reminder frequency and can pause reminders.
- Missing a day should lead to a friendly “Welcome back” experience.

### Psychology principles to apply

- Autonomy: user chooses the goal, pace, reminders and participation.
- Competence: visible progress, helpful feedback and achievable next steps.
- Relatedness: optional safe cooperation or small groups, only with consent.
- Goal clarity: tell the learner what a task improves.
- Immediate feedback: show how to improve, not only right/wrong.
- Habit support: small repeatable sessions and user-controlled reminders.
- Celebration: praise genuine effort and real improvement.

Do not add loot boxes, gambling-like variable rewards, fake scarcity, manipulative countdowns, shame-based streaks, forced social sharing, dark-pattern subscriptions or notifications designed to create anxiety. Optimize for learning retention and voluntary return—not minutes on screen.

---

## 9. Curriculum requirements: Pre-A1 through C2

Build a real curriculum that grows in complexity. Do not simply add more questions.

- **Pre-A1:** alphabet/sounds, isolated words, greetings, names, numbers, simple personal information and basic expressions.
- **A1:** personal details, daily routines, simple present, basic questions, common verbs and familiar exchanges.
- **A2:** past/future basics, shopping, directions, travel, descriptions, simple opinions and short conversations.
- **B1:** explaining experience, reasons, plans, opinions, narratives, everyday problem solving and longer interactions.
- **B2:** presentations, interviews, negotiation, detailed opinions, formal/informal registers, phrasal verbs and complex conversations.
- **C1:** nuanced language, complex discussions, persuasive communication, professional writing, negotiation and flexible expression.
- **C2:** precise high-level expression, subtle differences in meaning, advanced interpretation, sophisticated writing and fluent adaptation across contexts.

Track separately:

- speaking;
- listening;
- reading;
- writing;
- vocabulary;
- grammar;
- pronunciation/phonological competence where genuinely assessed;
- interaction and pragmatic communication.

Every lesson should have a content ID, level, skill, objective, prerequisite, examples, answer key/rationale, translation review status and evaluation criteria. Use delayed recall and productive use, not only recognition questions.

---

## 10. Dependency, SDK and release work

- Do not randomly update dependencies.
- The current Compose BOM (`2024.09.00`) is old compared with Android's current November 2026 stable Compose BOM (`2026.11.01`), but the newer stable release requires `compileSdk 37.1`; this project uses 36.1. Make a separate compatibility change after verifying AGP, Gradle, Kotlin, Java toolchain, Room/KSP, Firebase and Android SDK compatibility.
- `targetSdk = 36` meets the current Google Play API 36 submission threshold as of 31 August 2026. Do not treat `compileSdk` and `targetSdk` as interchangeable.
- Keep R8/ProGuard configuration and run release shrinking tests after dependency changes.
- The application ID currently is `com.aistudio.speakready.kvnxmq` and the Firebase config package matches it. Confirm this is the permanent Play Store package before first public release. Do not change it without coordinating Firebase and signing identities.
- Production AdMob IDs and release signing are configuration gates. Preserve the release guard that prevents Google sample ad IDs from silently serving in release.
- Do not commit secrets or embed private server credentials in the Android client.
- Update README because its current `.env` / `GEMINI_API_KEY` instructions conflict with Firebase AI Logic and it tells developers to remove a signing config that the Gradle file explicitly says to preserve.

---

## 11. Testing and verification rules

Run, where the environment supports them:

1. `:app:testDebugUnitTest`
2. `:app:lintDebug`
3. `:app:assembleDebug`
4. Room migrations 1→2 and 2→3
5. repository idempotency and seed update tests
6. AI quota concurrency, structured output and consent tests
7. speech partial/final state tests
8. gamification event tests
9. Compose UI and accessibility tests
10. release R8/shrinking and bundle tasks
11. emulator smoke tests
12. physical-device speaking/audio/permission tests

Run these full journeys:

- New install → choose Start from Zero → first lesson → practice → feedback → completion → Home next action.
- Review vocabulary → “Practise Again” → verify future review is not due immediately.
- Complete one lesson → tap complete again → verify no duplicate first-completion event.
- Speaking task → interim transcript → final transcript → quest update only after final event.
- Typed AI Companion → verify it does not count as an aloud sentence.
- AI consent off → verify no AI request occurs.
- Turn consent on → send two rapid messages → verify quota/in-flight protection.
- Delete AI history → verify the local table is cleared.
- App backup/restore → verify data matches the documented retention policy.
- Leave the app open across midnight / change timezone → verify daily UI refresh.
- Select Hindi/Gujarati → verify every visible screen, dialogs, errors and notifications are translated.
- Arabic must not appear as selectable until the full RTL journey passes.
- Offline/network loss → recover without losing lesson state.
- Large font, TalkBack, reduced motion, dark/light theme and low-end device checks.

For every check report:

- exact command or manual steps;
- environment/device/API level;
- PASS / FAIL / BLOCKED / NOT RUN;
- observed result;
- log/test evidence;
- issue ID if it fails.

A written test plan is not a test run. A test that could not execute is not PASS. If the Gradle distribution or SDK cannot download, say exactly so; do not infer a source-code failure or success.

---

## 12. Documentation updates

Do not create duplicate documents just to make the documentation directory look larger.

Inspect and reconcile the current files. Preserve historical reports but add a clear “superseded by current audit” note to old baselines. Maintain one canonical source-of-truth status document.

Update or create, only where genuinely needed:

- current project audit and feature inventory;
- bug/technical issue register with stable IDs;
- learning curriculum and CEFR mapping;
- score and evaluation methodology;
- UX/accessibility findings;
- gamification event and reward rules;
- privacy/backup/AI consent review;
- implementation roadmap;
- QA plan and dated execution results;
- changelog and release readiness.

Every statement must say whether it is source-verified, test-verified, blocked, planned or not verified. Update the README to describe the actual Android project and safe developer setup.

---

## 13. Prioritised execution plan

**Batch A — P1 correctness:** due-review calculation, speaking comparison naming/alignment, interview feedback label/rubric, spoken quest events, duplicate activity logs, seed updates, quiz validation.

**Batch B — learning truth:** CEFR mapping, mastery labels, spaced-repetition naming/algorithm, skill-specific assessment and adaptive recommendations.

**Batch C — beginner experience:** home simplification, onboarding, lesson clarity, localisation, accessibility and consistent feedback states.

**Batch D — speech/AI reliability:** partial/final transcript states, lifecycle, quota concurrency, conversation history, schema validation, consent deletion, backup policy and App Check.

**Batch E — ethical game polish:** missions, levels, progress map and rewards built only on verified learning events.

**Batch F — platform/release:** reminder accuracy, notification icon, README, dependency/SDK migration, production configuration, build and device verification.

Complete the highest-priority coherent vertical slice first. If the full plan cannot be finished in one run, implement Batch A fully, test it, document the rest as an actionable backlog and do not pretend all phases are done.

---

## 14. Definition of done

A task is complete only when:

- source code implements the behaviour;
- the correct screen and user journey call it;
- state and persistence are correct;
- loading/success/error/permission/offline states are handled;
- accessibility is addressed;
- tests have been executed and results recorded;
- migrations and backward compatibility are safe;
- documentation matches what actually shipped.

A designed screen is not a completed feature. A mock score is not a learning assessment. A transcript is not pronunciation analysis. A quest label is not evidence that its event is tracked. A code comment is not proof of implementation.

## 15. Final handover report

At completion provide:

1. **Audit summary:** current app maturity, architecture and key risks.
2. **Issues:** every P0/P1/P2/P3 issue with ID, source file, cause, user effect and fix status.
3. **Files changed:** exact file list and purpose.
4. **Learning changes:** curriculum, progression, scoring and review logic.
5. **UX changes:** onboarding, Home, lesson and navigation improvements.
6. **Game changes:** event definitions, XP/quest/achievement integrity and ethical guardrails.
7. **Privacy/security:** consent, AI history, backup, App Check and secrets review.
8. **Test evidence:** exact commands, counts and PASS/FAIL/BLOCKED/NOT RUN statuses.
9. **Remaining backlog:** priority, dependencies, acceptance criteria and blockers.
10. **Release assessment:** NOT READY / DEVELOPMENT READY / QA READY / RELEASE CANDIDATE / RELEASE READY, with evidence.

Do not claim RELEASE READY while any P0/P1 remains, build/test/device checks are blocked, production App Check is unverified, user-data migration/backup behaviour is uncertain or production signing/ad configuration is missing.

**Final product standard:** SpeakReady should feel simple on the first day, useful every day and deep enough for long-term improvement. Users should return because they can see and feel their English getting better. Build trust through accurate feedback, clear learning, genuine progress and a respectful game experience.
