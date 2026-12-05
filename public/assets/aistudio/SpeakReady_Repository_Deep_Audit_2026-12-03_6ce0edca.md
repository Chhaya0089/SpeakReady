# SpeakReady — Repository Deep Audit

**Audit date:** 3 December 2026  
**Source examined:** User-provided `speakready-dec-3-2026-6-36-36-pm.zip`  
**Scope:** Source tree, Android/Gradle configuration, Room entities/DAOs/migrations, repositories, ViewModel, Compose screens, domain engines, speech/AI/ads/notifications, resources, and the supplied Markdown documentation.

## 1. Executive verdict

SpeakReady is a substantial native Android application, not an empty prototype. The supplied source includes Kotlin, Jetpack Compose, Material 3, a ViewModel/repository structure, Room v3, DataStore, Navigation Compose, WorkManager reminders, Android speech recognition/text-to-speech, Firebase AI Logic with App Check, AdMob/UMP integration, gamification, seed curriculum content, brand assets, and a considerable documentation set.

**Overall assessment: DEVELOPMENT READY FOR A PRIORITISED FIX PASS; NOT YET VERIFIED AS RELEASE READY.**

The most important problem is not a lack of features. It is that some user-facing scores, counters and missions give a stronger impression of learning evidence than their underlying calculations justify. A few data-integrity defects can also distort daily goals and activity history. These should be corrected before adding more game mechanics or expanding the feature count.

The next work should prioritise, in order:

1. Correct learning counters, evaluation labels, mission event tracking and repeated-completion logging.
2. Make seed-data updates safe for existing users.
3. Make the learning progress model honest, evidence-based and CEFR-aligned.
4. Simplify the beginner journey and finish UI localisation.
5. Harden voice/AI lifecycle, consent, quotas, backup and App Check configuration.
6. Reconcile documentation and re-run tests in a complete Android build environment.

## 2. Audit scope and limitations

### What was inspected

The ZIP contains 46 Kotlin source files under the main application package, 13 Room entities, 9 DAO interfaces, Room schema version 3 with migrations 1→2 and 2→3, 15 Markdown documents under `docs`, a Play Store submission document, Gradle configuration, Android resources, and brand assets.

The primary architecture includes:

- `MainActivity.kt` and `SpeakReadyApplication.kt` — application entry and Compose host.
- `database/Entities.kt`, `Daos.kt`, `SpeakReadyDatabase.kt` — local persistence.
- `repositories/SpeakReadyRepository.kt` — transactional application data operations.
- `ui/SpeakReadyViewModel.kt` — screen state and actions.
- `ui/screens/*` — learning, speaking, vocabulary, grammar, progress, profile, AI and challenge screens.
- `domain/EvaluationEngine.kt`, `LearningIntelligence.kt`, `GamificationEngine.kt`, `GlobalEnglishHelper.kt` — learning, evaluation and game logic.
- `speech/SpeechServices.kt` — Android speech recognition and TTS.
- `ai/AiCompanionService.kt`, `AppCheckHelper.kt` — Firebase AI Logic and App Check.
- `ads/AdManager.kt` — Google Mobile Ads Next-Gen and UMP.
- `notifications/ReminderScheduler.kt` — reminders using WorkManager.

### What could not be independently verified

- The ZIP does not contain a `.git` directory. Commit history, branches, tags, pull requests, CI history and exact change chronology cannot be audited from this archive.
- The build/test command was attempted with `bash ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`. Gradle attempted to download Gradle 9.3.1 and failed with `java.net.UnknownHostException: services.gradle.org`. This is an **environment/network blocker**, not proof that the project code fails to compile.
- No Android emulator, physical device, ADB, live Firebase Console, Play Integrity, App Check enforcement dashboard, production AdMob account or Play Console was available. Runtime voice behaviour, production AI requests, ad consent, notification delivery, install/upgrade behaviour and release signing therefore remain unverified here.
- Existing test results are documentation claims unless explicitly noted otherwise below. The repository documents 37 tests passing, 0 lint errors and successful debug build tasks, but these results could not be reproduced in this session.

## 3. Existing strengths worth preserving

- The app uses a native Android/Kotlin/Compose implementation with a clear separation between screens, ViewModel, repository and domain logic.
- Room is already at schema version 3 and includes migrations 1→2 and 2→3. Do not replace or bypass these migrations.
- Repository operations use Room transactions in multiple multi-entity flows and XP is tracked with a deduplication ledger. Preserve this architecture while improving event idempotency.
- The app contains a meaningful set of learning and practice surfaces: Home, Learn/Lessons, Vocabulary, Grammar/Challenges, Speaking, Roleplay, Interview, AI Companion, Progress, Profile/Settings, Boss Challenges and Avatar/Gamification elements.
- Seed data is described in the project as 60+ lessons, 300+ vocabulary items, 52 interview questions, 9 grammar topics, 15 quizzes, a 30-day challenge, 7 roleplay scenarios, 5 boss challenges and 12 achievements. Counts should be validated against the seed data and documented as content inventory, not quality certification.
- The gamification system is already more substantial than simple XP: levels, daily quests, weekly challenges, achievements, avatar unlocks, boss challenges and a rest-day recovery mechanic exist. Correct its measurement semantics before expanding it.
- AI consent defaults to false and AI turns are gated. Firebase AI Logic is used rather than a hard-coded Gemini API key in client source.
- The AdMob build configuration has a release guard for Google sample/test ad IDs. Preserve this protection; production ad IDs remain a deployment configuration item.
- The Room migration and data transaction work, brand assets and the design-system documentation are useful foundations.

## 4. Verified code findings

Severity meanings: **P0** critical; **P1** high; **P2** medium; **P3** low / polish. “Verified in source” means the relevant code path was inspected. It does not mean a runtime reproduction was possible.

### P1 — Learning counters and score semantics

#### SR-001 — Difficult vocabulary is counted as due even when its next review is in the future

**File:** `app/src/main/java/com/example/domain/LearningIntelligence.kt`, lines 80–85.  
`countDueForRevision()` counts a word when `(lastReviewedAt != null && nextReviewAt <= nowMillis) || difficultyScore > 0`.

A word marked difficult therefore remains in the due count even after it has been scheduled for a future retry, including the 12-hour retry path. This can inflate the Home due counter and cause incorrect next-activity recommendations.

**Required fix:** define “due now” from the scheduled timestamp only, with explicit handling for never-reviewed/new words. Represent “difficult” as a separate recommendation signal rather than adding it to the due count. Add tests for a difficult word scheduled in the future, an overdue word, a new word and a normally scheduled future word.

#### SR-002 — Speaking comparison is a set-overlap score, not an order-aware sentence match

**File:** `app/src/main/java/com/example/domain/EvaluationEngine.kt`, lines 9–70.  
The target and transcript are converted to word sets; each expected token is considered matched if it occurs anywhere in the transcript. Word order and repeated-token position are ignored. A transcript with the same words in the wrong order can receive a very high score.

The current score is not pronunciation accuracy, phoneme accuracy, fluency or grammatical correctness. Android speech-to-text output alone cannot prove those properties.

**Required fix:** call the current value `word coverage` or `recognised-word coverage`; use sequence-aware token alignment (for example, a tested edit-distance/LCS approach) if the product needs order-sensitive comparison. Separate transcription match from pronunciation assessment. Do not display “pronunciation score” unless a validated pronunciation-capable system is implemented and tested.

#### SR-003 — Interview evaluation scores are heuristics, not a reliable six-dimension language assessment

**File:** `app/src/main/java/com/example/domain/EvaluationEngine.kt`, lines 98–175.  
The six scores are derived from keyword overlap, politeness word hits, response word count, initial capitalisation, terminal punctuation, a few hard-coded phrases, vocabulary term hits, unique-word ratio, average word length and a small slang list. These rules cannot reliably assess semantic relevance, grammar, answer structure, clarity, actual speech delivery or professional readiness.

**Required fix:** rename the output to “practice feedback indicators” until a credible rubric is validated. Use task-specific transparent criteria (e.g. answer relevance, example/evidence, structure, language accuracy) and explain why each criterion changed. An optional AI evaluation may be added only with explicit consent, defined rubric, robust output validation, clear uncertainty and cost controls. Never imply employment readiness or formal certification from these heuristics.

#### SR-004 — “Speak 2 Sentences Aloud” counts sessions, including typed AI chat

**File:** `app/src/main/java/com/example/domain/GamificationEngine.kt`, lines 130–159 and 200–204.  
The daily quest counts `SPEAKING`, `ROLEPLAY` and `AI_COMPANION` practice-log rows. One practice session counts as one unit, and an AI companion interaction may be text-only. The quest title says two spoken sentences aloud, so its progress can be false.

**Required fix:** record typed and spoken events separately, including a verified final speech-recognition result or another explicit user-confirmed spoken-sentence event. Quest progress must count the event actually named. Until event instrumentation exists, rename the quest to something honest such as “Complete 2 speaking practices” and make sure text-only chat does not satisfy an aloud-speaking goal.

#### SR-005 — Repeating completed lessons/grammar/challenge days can create duplicate activity logs

**Files:** `repositories/SpeakReadyRepository.kt`, lines 167–181, 324–342, and 375–394.  
The completion methods unconditionally insert a new activity log each time they are called. XP is deduplicated by a source key, but the activity logs are not. Reopening and completing the same item again may inflate practice minutes, daily quest counts and weekly activity totals even though XP does not increase.

**Required fix:** decide which repeat actions count as genuine new practice and which are duplicate completion callbacks. Use an attempt/session ID or transactionally check completion state before inserting the first-completion log. For deliberate replay, log a separate practice attempt with its own event ID, not another first-completion event. Add rapid double-tap and repeat-completion tests.

#### SR-006 — CEFR vocabulary tiers are assigned from category and word length

**File:** `domain/LearningIntelligence.kt`, lines 253–267; `VocabularyScreen.kt` consumes this breakdown.  
Everyday words are placed in A1/A2 based on character length; office/business/interview/professional categories map to fixed CEFR tiers. This is not a defensible CEFR classification method. The breakdown also omits Pre-A1 and C2.

**Required fix:** store reviewed level metadata against individual content items or validated learning objectives. Map lessons to observable CEFR “can-do” outcomes across skill areas; include Pre-A1 through C2. Do not derive CEFR from word length or broad business category. Clearly state that app progress is an estimate, not official certification.

#### SR-007 — “Skill mastery” values overstate what the stored data proves

**File:** `domain/LearningIntelligence.kt`, lines 87–135.  
Vocabulary mastery uses `isLearned` counts; an item can be marked learned by a single self-report. Interview readiness uses the heuristic interview score; speaking uses the word-overlap measure; lesson completion is included as a skill percentage. Those values are useful progress indicators but do not establish durable mastery.

**Required fix:** rename unsupported “mastery”/“readiness” labels to “practice progress” or “activity progress”. Add evidence from delayed recall, repeated correct production, spaced reviews and task-based assessment before claiming a skill is mastered. Show separate measures for exposure, practice and demonstrated retention.

### P1/P2 — Data and event integrity

#### SR-008 — New seed content is skipped for users who already have any rows in a table

**File:** `repositories/SpeakReadyRepository.kt`, lines 77–99.  
`ensureSeeded()` inserts each content family only when the corresponding table count is zero. An existing installation with 1 or more lessons/vocabulary items will not receive new seed items added in a future app version.

**Required fix:** give each seed item a stable content ID and use versioned content upserts or `INSERT OR IGNORE` for new content. Never overwrite user progress, favourites, review intervals or local customisations. Add upgrade tests from a pre-existing non-empty database.

#### SR-009 — AI quota can race under rapid concurrent sends

**File:** `ui/SpeakReadyViewModel.kt`, lines 428–465.  
The method captures quota/settings before launching a coroutine and has no visible in-flight mutex/reservation guard before allowing another request. Rapid repeated sends may start multiple requests based on the same quota state before success increments the counter.

**Required fix:** add an atomic in-flight/request reservation gate, enforce the quota transactionally, handle failures by releasing reservations, and test simultaneous invocations. Treat the local daily quota as a UX limit, not a hard cost-protection boundary; set project-level provider quotas/budget alerts and suitable backend/service-side controls where available.

#### SR-010 — Quiz result input is not validated at the repository boundary

**File:** `repositories/SpeakReadyRepository.kt`, lines 344–365.  
`recordQuizResult()` computes a percentage from `totalQuestions` and `correctCount` but does not visibly clamp/validate negative values or `correctCount > totalQuestions` before persisting. Invalid caller values could create nonsensical history.

**Required fix:** reject invalid totals and counts, clamp only where a documented product rule requires it, and add repository tests for zero, negative and over-total inputs. Avoid integer overflow in percentage calculation by using safe numeric arithmetic.

### P2 — AI, speech and user-trust issues

#### SR-011 — AI conversation history supplies the coach follow-up question instead of the complete coach response

**File:** `ui/SpeakReadyViewModel.kt`, lines 433–449.  
History pairs are assembled as `userText to followUpQuestion`. The database also stores `correctedSentence`, `whyBetter`, language explanations and alternatives, but these are not used as the prior assistant response. Context can therefore omit the corrections the learner saw and make follow-up continuity weaker.

**Required fix:** represent conversation history as explicit role/content messages. Include a concise assistant turn containing the correction, explanation and follow-up question; apply a strict context window and remove sensitive/irrelevant fields.

#### SR-012 — AI response parsing converts missing required fields into plausible-looking success

**File:** `ai/AiCompanionService.kt`, lines 177–211.  
Missing `correctedSentence` defaults to the user's original text and missing `whyBetter` becomes “Clear sentence.” Empty alternatives are accepted. A malformed but parseable payload can look like a successful correction.

**Required fix:** validate required fields, allowed lengths and meaningful differences; retry once with a constrained response contract or show a clear recoverable error. Never present fallback placeholders as actual AI feedback. Add malformed JSON, missing field, empty answer and overlong response tests.

#### SR-013 — AI “stream” is collected and buffered before UI receives anything

**File:** `ai/AiCompanionService.kt`, lines 177–184.  
`generateContentStream()` chunks are appended to a StringBuilder and returned only after collection finishes. This is not user-visible progressive streaming. Document it as buffered generation or implement progressive status/text updates with safe incremental parsing, cancellation and a timeout strategy.

#### SR-014 — Speech partial results are represented as final results

**File:** `speech/SpeechServices.kt`, lines 114–118 and 187–203.  
`onPartialResults()` emits `SpeechRecognitionState.Result`, the same state type used by `onResults()`. UI code cannot reliably distinguish interim transcript from final transcript. There is no explicit `Processing`/`Final` distinction in the state model.

**Required fix:** add explicit Listening, PartialTranscript, Processing, FinalTranscript, Error and Idle states; prevent a partial transcript from completing the task or awarding progress. Verify release/cancel/timeout behaviour across lifecycle transitions and real devices.

#### SR-015 — Speech recognition and TTS need device-level lifecycle/privacy verification

**File:** `speech/SpeechServices.kt` and speaking UI lifecycle callers.  
Static code inspection cannot prove recognizer availability, manufacturer-specific behaviour, network dependence, microphone permission recovery, language support or audio interruption handling. Android speech recognition implementations may use remote processing depending on the device/service.

**Required fix:** disclose the possibility of remote speech processing; offer typing fallback; test permissions denied/revoked, no service, no match, network loss, rapid stop/start, backgrounding, Bluetooth/audio focus and device process recreation. Confirm `destroy()` is called on every terminal lifecycle path.

#### SR-016 — AI history is included in Android backup because the whole Room database is included

**Files:** `res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml`, `database/Entities.kt` (the `ai_conversation_turns` table).  
Both backup files include the full `speakready_database`; that SQLite database also contains AI conversation turns, including learner text and generated corrections. A database-level include is not selective by table. The privacy document should not imply that only the learning subset is backed up.

**Required fix:** decide and document whether AI chat history may be included in device/cloud backup. If not, move it to a separately managed store/database excluded from backup or implement a supported explicit data-protection strategy. Provide an in-app delete AI history control and define what disabling AI consent does to existing stored conversation history.

#### SR-017 — Consent withdrawal does not visibly establish deletion of existing AI conversation history

**Files:** `SettingsStore.kt`, `SpeakReadyRepository.kt`, AI consent UI and `AiConversationTurnEntity`.  
AI consent gates future requests, but the inspected consent flow does not establish that previously saved conversation turns are deleted when consent is withdrawn.

**Required fix:** make the user choice explicit: disabling future AI processing should stop new requests immediately; separately provide a clear option to delete stored AI history, with a truthful explanation of what is retained and for how long. Do not silently retain more than the user expects.

#### SR-018 — Local midnight rollover depends on a DataStore emission

**File:** `settings/SettingsStore.kt`, lines 63–110; combined state construction in `SpeakReadyViewModel.kt`.  
The “today” quota/date is recalculated while mapping DataStore emissions. A continuously open app is not guaranteed to receive a new DataStore emission at local midnight. Daily UI counters/quota may stay stale until another upstream emission occurs.

**Required fix:** refresh date-sensitive state on app resume and at the next local day boundary using an injectable clock/time provider. Test midnight, timezone/DST changes, date changes and returning after a long background period.

#### SR-019 — Reminder copy implies exact delivery although WorkManager is inexact

**Files:** `ui/screens/OnboardingScreen.kt`, around lines 340–368; `notifications/ReminderScheduler.kt`, lines 31–60.  
The onboarding copy says a reminder arrives at 8:00 PM. The implementation uses a periodic WorkManager request; Android documents that periodic execution can be delayed by battery optimisation/Doze.

**Required fix:** phrase it as “around your selected reminder time” unless a separately justified exact-alarm design is implemented and policy requirements are met. Use the configured time in a transparent, non-guaranteed way.

#### SR-020 — Notification uses the launcher icon as the small status-bar icon

**File:** `notifications/ReminderScheduler.kt`, line 121.  
`setSmallIcon(R.mipmap.ic_launcher_round)` uses the full launcher artwork. Android notification status-bar small icons are monochrome silhouettes; create a dedicated simple vector notification icon and test it on Android versions and themes.

### P2/P3 — Product completeness and maintainability

#### SR-021 — Localization documentation overstates selectable UI language coverage

**Files:** `models/Models.kt`, lines 5–15; `localization/LocalizedStrings.kt`; `res/values*/strings.xml`; all `ui/screens/*.kt`.  
The `AppLanguage` enum exposes English, Hindi and Gujarati. Arabic resource XML exists, but Arabic is not selectable through this enum. The four base/hi/gu/ar `strings.xml` files each have only a small common resource set (16 `<string>` entries), while Compose screens still contain numerous user-facing hardcoded English strings. `LocalizedStrings.kt` has 34 `val` declarations, which is not a complete screen-wide localization layer.

**Required fix:** inventory every user-visible string, move it to a consistent localization source, add Hindi/Gujarati translations, and either expose Arabic only after full UI and RTL validation or document it accurately as a partial resource scaffold. Never mark all UI localized when only a subset is translated. Localize notification copy, dates, pluralisation and error messages too.

#### SR-022 — Adaptive proficiency is much coarser than the stated beginner-to-advanced product promise

**File:** `models/Models.kt`, lines 23–27; `LearningIntelligence.kt` recommendation functions.  
The learner's proficiency selection is only Beginner, Intermediate or Advanced. Current recommendation rules use a small number of deterministic conditions and do not establish a detailed CEFR level or skill-specific baseline.

**Required fix:** introduce a low-friction placement process and separate skill baselines (speaking, listening, reading, writing, vocabulary, grammar). Do not force a lengthy placement test at first launch; allow “start from zero” and refine the level from demonstrated performance. Build adaptive difficulty using correct/incorrect attempts, delayed recall and task completion evidence.

#### SR-023 — The spaced-repetition engine is called “Real SM-2” but is a custom binary schedule

**File:** `domain/LearningIntelligence.kt`, lines 37–77.  
The method uses binary “knew it / did not know it” feedback and a custom interval/ease adjustment. The comment labels this “Real SM-2”, but this is not the full classic quality-rating SM-2 algorithm.

**Required fix:** either implement a documented and tested canonical algorithm with a suitable quality rating scale, or rename it “SM-2-inspired binary scheduler”. Do not change schedules for existing users without a migration/compatibility plan. Test edge cases and delayed retention.

#### SR-024 — README setup instructions are stale and conflict with the real build configuration

**File:** `README.md`, lines 12–16.  
The README tells developers to put `GEMINI_API_KEY` in `.env` even though the AI service uses Firebase AI Logic and its source comment says no client API key is used. It also instructs developers to remove `signingConfig = signingConfigs.getByName("debugConfig")`, while `app/build.gradle.kts` explicitly warns not to remove or modify that AI Studio signing configuration.

**Required fix:** rewrite README around the actual native Android build, Firebase AI Logic/App Check setup, local test configuration, environment variables that are genuinely read by Gradle, and safe signing practices. Do not follow the obsolete signing instruction.

#### SR-025 — Project documentation contains mutually incompatible baselines and overclaims

**Files:** `docs/PROJECT_AUDIT.md`, `EXISTING_FEATURES.md`, `TECHNICAL_ISSUES.md`, `FINAL_PROJECT_AUDIT.md`, `IMPLEMENTATION_CHANGELOG.md`, `LOCALIZATION_COMPLETENESS.md`, `SECURITY_PRIVACY_REVIEW.md`, `PERFORMANCE_REPORT.md`, `QA_TEST_RESULTS.md`, `RELEASE_READINESS.md`, `IMPLEMENTATION_PLAN.md`.  
The earlier audit files describe Room v2, missing migrations/indexes/transactions, missing backup XML, missing localisations and absent R8 rules. Current code has Room v3, migrations, indices/transaction paths, backup XML and custom R8 rules. Later documents claim completion but overstate localisation and privacy semantics. The implementation plan still contains work that code/docs later claim is complete. `QA_TEST_RESULTS.md` and `RELEASE_READINESS.md` say 37 tests passed while earlier audit documents reference 18 tests.

**Required fix:** preserve historic documents but mark superseded baseline reports with dates. Establish one canonical current-state report, link old reports to it, and mark each claim as source-verified, test-verified, environment-blocked or not verified. Update all docs from the final code state. Do not delete historical audit evidence.

#### SR-026 — Compose dependency baseline is stale relative to the current official stable BOM

**Files:** `gradle/libs.versions.toml` (`composeBom = "2024.09.00"`); `app/build.gradle.kts` (`compileSdk 36.1`).  
The official Android Compose documentation currently lists BOM `2026.11.01`; the November 2026 stable Compose release requires `compileSdk 37.1`. Therefore the existing Compose BOM is substantially behind, but blindly copying the latest BOM without the required compile SDK/plugin compatibility would be unsafe.

**Required fix:** create a separate compatibility upgrade plan. Inspect all dependency constraints, AGP/Kotlin/Gradle compatibility and the available Android SDK before upgrading. Upgrade in a focused branch/step with unit, UI, lint, R8 and device regression tests. Keep target API requirements separate from compile SDK requirements.

#### SR-027 — App Check release provider and Firebase Console state require urgent live verification

**Files:** `ai/AppCheckHelper.kt`, lines 19–60; Firebase AI Logic setup in `AiCompanionService.kt`; `app/build.gradle.kts`.  
Release code installs the Android reCAPTCHA Enterprise App Check provider; debug uses the debug provider. Firebase documentation identifies reCAPTCHA Enterprise on Android as Preview, while Play Integrity is a supported Android provider. Firebase AI Logic App Check was automatically enforced on 2 November 2026; invalid/missing App Check attestations can block AI requests.

**Required fix:** before public distribution, confirm the Firebase Android app registration, app ID/package, reCAPTCHA configuration, release signing identity and enforcement metrics in the actual Firebase Console. Evaluate Play Integrity as the production provider, with debug provider restricted to debug builds. Do not disable App Check merely to make a failing request work. Test a release-signed build with valid attestation.

#### SR-028 — CEFR progress and curriculum data need expert content validation

**Files:** `data/*SeedData.kt`, `LearningIntelligence.kt`, all lesson/quiz screens.  
The available tests check structural counts and selected examples but do not establish the accuracy/naturalness of every translation, grammar explanation, quiz answer, CEFR assignment or conversation scenario.

**Required fix:** run content QA as a separate workstream. Create a machine-readable content schema with stable IDs, level, skill, learning objective, language variant, reviewed translation, answer rationale and source/reviewer status. Add deterministic validators for malformed entries/duplicate IDs/missing translations and educator/native-speaker review for language quality.

## 5. Documentation reconciliation matrix

| Document | Current assessment | Required action |
|---|---|---|
| `PROJECT_AUDIT.md` | Historic Phase 1 baseline; several “missing” items now exist in source | Keep as history; mark superseded and link to current audit |
| `EXISTING_FEATURES.md` | Feature inventory labels some items incomplete using old baseline | Re-audit each feature against code and test evidence |
| `TECHNICAL_ISSUES.md` | Contains issues now resolved in source (Room v2, no backup rules, no R8 rules) | Close resolved items with evidence; retain still-open hardcoded strings and other issues |
| `FINAL_PROJECT_AUDIT.md` | Useful later architecture summary but overstates a few feature claims | Correct localisation, scoring, CEFR and privacy claims |
| `IMPLEMENTATION_CHANGELOG.md` | Useful change record | Verify each claim against actual code and date it |
| `IMPLEMENTATION_PLAN.md` | Contains completed work described as future work | Reconcile into completed / pending / deferred |
| `LOCALIZATION_COMPLETENESS.md` | Overstates UI language readiness | Distinguish 3 selectable native languages from Arabic resource scaffold and hardcoded screen text |
| `SECURITY_PRIVACY_REVIEW.md` | Backup statement is too broad; AI history is in included database | Clarify table-level implications, consent withdrawal and delete controls |
| `PERFORMANCE_REPORT.md` | Reports R8/build outcomes that could not be reproduced here | Keep as historical execution evidence with environment/date; do not present as independently re-run |
| `QA_TEST_RESULTS.md` | Documents 37 passing tests, but not reproducible in this session | Preserve previous results; add a new 2026-12-03 attempt marked BLOCKED by Gradle download DNS |
| `RELEASE_READINESS.md` | Correctly identifies missing release signing/deployment configuration | Add App Check live verification, production ad configuration and device QA gates |
| `README.md` | Conflicting API-key and signing instructions | Replace with accurate project-specific setup |

## 6. Platform and research checks (3 December 2026)

- Google Play requires new apps and updates to target Android 16 / API 36 or higher from 31 August 2026. This project has `targetSdk = 36`, so the inspected target API is currently aligned with that threshold; other release requirements still remain. [Official Play requirements](https://support.google.com/googleplay/android-developer/answer/11926878)
- Current Android Compose documentation lists Compose BOM `2026.11.01`. The November 2026 stable release notes specify `compileSdk 37.1`; this project currently uses 36.1. Treat this as a staged dependency/SDK migration, not an isolated BOM number change. [Compose setup](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler) · [November 2026 release](https://developer.android.google.cn/blog/posts/jetpack-compose-november-2026-release?hl=en)
- Firebase says AI Logic App Check was automatically enforced on 2 November 2026. It lists Play Integrity and reCAPTCHA Enterprise for Android; its Android reCAPTCHA Enterprise integration is in Preview. Verify the production provider in Firebase Console and test real release attestation. [Firebase AI Logic App Check](https://firebase.google.com/docs/ai-logic/app-check) · [Android App Check overview](https://firebase.google.com/docs/app-check)
- A 2025 meta-analysis included 38 mobile-game language-learning studies and 4,102 participants. It reported positive overall results, with clearer gains for vocabulary and pronunciation than for speaking, reading, writing or grammar. Game mechanics must support real instruction and practice rather than be assumed to improve every skill. [Liu, Zhang & Dai (2025)](https://doi.org/10.1080/09588221.2025.2528786)
- A second-language spaced-practice meta-analysis covered 48 experiments and 3,411 learners; it found medium-to-large effects and better delayed-test performance with longer spacing than shorter spacing. [Kim & Webb (2022)](https://doi.org/10.1111/lang.12479)
- CEFR is structured around illustrative “can-do” descriptors, and the 2020 Companion Volume adds Pre-A1 and expands A1/C-level and skill descriptors. Use observable learner outcomes, not word length or business category, to assign CEFR progress. [Council of Europe descriptors](https://www.coe.int/en/web/common-european-framework-reference-languages/cefr-descriptors) · [Companion Volume](https://www.coe.int/en/web/education/-/common-european-framework-of-reference-for-languages-learning-teaching-assessment-14)
- WorkManager periodic work may be delayed by OS battery optimisation/Doze. Do not promise exact reminder delivery times when using periodic WorkManager. [PeriodicWorkRequest API](https://developer.android.com/reference/androidx/work/PeriodicWorkRequest.html)

## 7. Prioritised development roadmap

### Phase 0 — Correctness and data integrity (first)

1. Fix due-vocabulary logic and add regression tests.
2. Replace misleading speaking word-overlap metric with sequence-aware word coverage and honest labels.
3. Rework or relabel interview scoring as transparent practice feedback.
4. Instrument actual spoken events and repair the “speak aloud” quest.
5. Prevent duplicate completion logs while preserving intentional replay sessions.
6. Validate quiz counts and result percentages.
7. Make seed-content rollout idempotent for existing databases.

**Exit criteria:** all named counters are supported by the event data; progress/XP/log totals remain correct under double taps, retries, app restarts and upgrades.

### Phase 1 — Honest learning progress and curriculum

1. Remove category/word-length CEFR inference.
2. Add reviewed CEFR metadata and “can-do” milestones from Pre-A1 to C2.
3. Separate practice activity from demonstrated mastery.
4. Rename the binary scheduler as SM-2-inspired or implement canonical SM-2 with appropriate ratings.
5. Add skill-specific baseline and low-friction placement.
6. Add delayed recall/content quality QA.

**Exit criteria:** scores explain what was measured, why a learner progressed and what evidence is still missing.

### Phase 2 — Beginner UX and localization

1. Test onboarding with absolute beginners; reduce choices and explain one primary action.
2. Make every lesson's objective, meaning, example, audio, practice and next step clear.
3. Reduce hardcoded screen strings and complete English/Hindi/Gujarati UI translation.
4. Keep Arabic unavailable until Arabic UI, RTL layouts and end-to-end tests are complete.
5. Improve empty/loading/error/retry states and touch-target/accessibility semantics.
6. Keep advanced content available without overwhelming new users.

**Exit criteria:** a new learner can independently start and finish a beginner lesson, understand an error and find the next recommended activity.

### Phase 3 — Speaking/listening integrity

1. Separate partial and final speech-recognition states.
2. Add lifecycle cancellation/timeouts and retry handling.
3. Test microphone permission, device capabilities, language tags, audio focus and offline/remote recognition differences.
4. Keep a text-input fallback at every speech entry point.
5. Do not call transcript matching pronunciation assessment.
6. Add listening lessons with transcript controls, slower playback and comprehension evidence.

**Exit criteria:** speech tasks never award completion from partial text or typed AI dialogue; failures are recoverable and honestly explained.

### Phase 4 — AI companion safety and continuity

1. Add atomic in-flight/quota protection and failure handling.
2. Persist actual assistant response context and limit history.
3. Validate all required structured-response fields.
4. Show honest progress/loading states; add cancel/retry and useful fallback.
5. Define consent withdrawal, history deletion and backup behaviour.
6. Configure project-side Firebase quotas/cost alerts and App Check.
7. Verify release Play Integrity / App Check in Firebase Console.

**Exit criteria:** AI requests are consented, rate-limited, recoverable, contextual and privacy-described.

### Phase 5 — Ethical gamification refinement

Keep the existing XP/level/quest/achievement/avatars/boss challenge systems. Fix their event semantics before adding more game layers.

Add only features that improve learning: optional weekly journeys, cooperative goals, personal bests, challenge unlocks tied to demonstrated skill, restorative breaks, user-controlled reminders and clear celebration of progress. Avoid guilt, shame, fake scarcity, loot boxes, manipulative variable rewards, infinite engagement loops and punitive streak losses.

**Exit criteria:** a reward can be traced to a valid learning event and does not imply mastery without evidence.

### Phase 6 — Data privacy and platform readiness

1. Decide backup policy for AI conversation history; implement it accurately.
2. Add explicit delete-AI-history functionality and consent explanation.
3. Verify App Check provider/configuration for production.
4. Correct reminder wording and notification small icon.
5. Correct README and version/build documentation.
6. Perform dependency/Compose SDK upgrade as a separate tested change.
7. Verify application ID and Firebase package registration before first Play release; do not change the ID casually.
8. Configure production AdMob IDs and release signing only when actual account credentials are supplied securely.

### Phase 7 — Release verification

Run debug unit/Robolectric tests, Room migration tests, Android lint, debug assembly, release R8/shrinking, release bundle/signing, emulator tests, physical-device tests, accessibility, network failure, speech and App Check. Keep each outcome as PASS/FAIL/BLOCKED/NOT RUN with date and environment.

**Release gate:** no unresolved P0/P1 issue; no misleading learning score; no user-data migration/backup uncertainty; real speech and AI behaviours tested; production App Check configured; signed artifact verified; privacy disclosures reviewed.

## 8. Recommended acceptance tests

- Difficult word with `nextReviewAt` tomorrow is not shown as due now.
- Difficult word with `nextReviewAt` in the past is due.
- Wrong word order cannot receive full ordered sentence-match score.
- UI never calls transcript word overlap “pronunciation accuracy”.
- Text-only AI chat does not progress “sentences spoken aloud”.
- One lesson's first completion generates one first-completion log and one XP award; repeated UI callback does not duplicate it; explicit replay is recorded as a replay event.
- Installing a content update into a database with existing user data inserts new seed IDs without resetting review/progress/favourites.
- Invalid quiz counts are rejected and percentages remain 0–100.
- Two rapid AI send taps cannot bypass quota/in-flight policy.
- AI conversation history contains actual coach feedback, not just a follow-up question.
- Invalid AI JSON produces a recoverable error rather than fake “Clear sentence” feedback.
- Partial speech transcript is visibly provisional and cannot complete an exercise.
- Turning off AI consent blocks further AI requests; existing history is clearly handled according to the user's deletion/retention choice.
- The user can understand whether AI conversation data is included in OS backup.
- Returning after midnight/timezone change refreshes daily counters and AI quota.
- Reminder wording promises an approximate selected time, not exact delivery.
- Arabic cannot be selected until all relevant screens are translated and RTL tested.
- CEFR placement is based on reviewed content and demonstrated “can-do” behaviour, not character count/category.
- Release build App Check receives a valid production attestation before AI Logic requests are expected to work.

## 9. Final conclusion

The repository already contains a meaningful amount of engineering and product work. The best next version is not “more screens and more points.” It is a more trustworthy SpeakReady: accurate learning feedback, clear beginner UX, reliable practice history, genuine spoken-event tracking, well-reviewed curriculum, complete language support and privacy-aware AI.

Fix measurement and persistence first. Then improve lesson quality and speaking practice. Finally expand the game layer in ways that visibly reward real learning. This order will make SpeakReady easier to understand, more motivating and more credible for long-term use.
