# SpeakReady — Implementation Changelog

## 2026-12-04 — Audit Remediation, Room v4 & Learning Integrity Upgrade (`SR-001`–`SR-025`)

### Batch A & B: Learning Accuracy, Persistence & Curriculum (`Pre-A1`–`C2`)
- **Room v4 & Isolated AI Storage (`SpeakReadyDatabase.kt`, `AiHistoryDatabase.kt`, `Entities.kt`, `Daos.kt`):**
  - Added `MIGRATION_3_4` introducing `cefrLevel` and `skillFocus` on `lessons` and `vocabulary`, plus `inputMode` and unique `attemptKey` indices on `practice_logs` and `quiz_results`.
  - Moved AI conversation history into backup-excluded `AiHistoryDatabase` (`speakready_ai_history_db`) and added automatic legacy turn migration + independent `clearAiHistory()`.
  - Upgraded `OfflineSpeakReadyRepository.ensureSeeded()` to additively seed new lessons/vocab/questions without overwriting existing completions or favorites, validated `recordQuizResult` bounds, and added replay logging (`replay:lesson:*`, `replay:grammar:*`).
- **Curriculum Expansion (`LessonSeedData.kt`, `VocabularySeedPart1/2.kt`):**
  - Expanded curriculum to **65 micro-lessons** spanning **`Pre-A1` through `C2`** (including `pre_a1_sounds` literacy & phonics) and **312 vocabulary entries** tagged by CEFR level and `SkillFocus`.
- **Evaluation & Adaptive Learning (`EvaluationEngine.kt`, `LearningIntelligence.kt`):**
  - Replaced set-overlap word matching with Longest Common Subsequence (`orderedCoveragePercent`) + word-order feedback (`orderPreserved`, `measurementNote`).
  - Replaced opaque interview score claims with a 5-indicator self-study rubric (`InterviewEvaluation` with `evidenceNotes` and disclaimer).
  - Fixed SM-2 review miss scheduling (`>= 1` day instead of `0L` immediate re-due), introduced 4-question placement (`evaluatePlacementLevel`), and split `totalVocabularyRecalled` vs `totalVocabularyFamiliar` + `SkillProgress`.

### Batch C, D & E: Speech, AI Reliability, Gamification & Screen Polish
- **Speech & AI Hardening (`SpeechServices.kt`, `AiCompanionService.kt`, `SettingsStore.kt`, `SpeakReadyViewModel.kt`):**
  - Split `SpeechRecognitionState` into `PartialTranscript` and `FinalTranscript` and gated submission in `SpeechInputPanel` while recognition is partial/processing.
  - Updated `AiCompanionService` to buffered `kotlinx.serialization.json` parsing (JVM + Android compatible), bounded 3-turn conversation memory (`buildPromptText`), strict field validation, and cancellable AI jobs (`cancelAiTurn`).
  - Added atomic `consumeAiQuotaTurnIfAvailable` quota reservation with automatic refund on failure.
- **Ethical Gamification & UI Screens (`GamificationEngine.kt`, `ui/screens/*.kt`):**
  - Gated "Speak 2 Sentences Aloud" strictly on `PracticeActivityType.SPEAKING` + `SpeechInputMode.VOICE_FINAL`.
  - Updated all 12 screen modules with CEFR/`SkillFocus` indicators, `Ordered Word Coverage`, repeatable quizzes, `Due Now`/`New`/`Tricky`/`Pre-A1..C2` vocabulary chips, `CEFR Vocabulary Coverage` progress breakdown, Keep/Delete AI history consent prompt, and LCS-backed Roleplay reply scoring.
- **Documentation & Verification:**
  - Reconciled `/README.md`, `/docs/*`, and `/play_store/GOOGLE_PLAY_SUBMISSION.md`; executed `43` unit, migration, and Robolectric Compose UI tests (`43/43` pass) plus `lintDebug` (`0` errors) and release R8 verification (`minifyReleaseWithR8` pass).

---

## 2026-12-03 — SPEAKREADY GLOBAL Brand, Design Tokens & Room v3 Upgrade

- Created brand vector/raster assets (`/docs/brand_assets/`), adaptive `<monochrome>` launcher icons, `DesignTokens.kt`, `SpeakReadyCard` / `LoadingStateCard` / `EmptyStateCard` / `ErrorStateCard` / `SpeakReadyConfirmationDialog`, `GlobalEnglishHelper` (`en-IN`/`en-US`/`en-GB`), `LocalizationUtils` + HI/GU/AR XML resources, Room `version = 3` (`MIGRATION_2_3`), `ADMOB_IS_TEST_CONFIG` release guard, R8 ProGuard rules, and DPDP/GDPR privacy disclosures.
