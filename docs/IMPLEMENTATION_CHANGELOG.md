# SpeakReady — Implementation Changelog

## 2026-12-05 — Free-First Multilingual Platform Upgrade & Room v5

### Architecture, Persistence (`Room v5`) & Settings Separation
- **Multilingual Models & Catalog (`MultilingualModels.kt`, `MultilingualSeedData.kt`):**
  - Added `LanguageCatalog` supporting 10 target languages across 8 language families (`en-IN`, `en-US`, `en-GB`, `es-ES`, `ja-JP`, `fr-FR`, `de-DE`, `hi-IN`, `gu-IN`, `ar-SA` RTL) with explicit per-capability `SupportStatus` flags, CEFR reading passages, writing/handwriting ink prompts, listening drills, and speaking prompts.
- **Room v5 Additive Migration (`SpeakReadyDatabase.kt`, `Entities.kt`, `Daos.kt`, `SpeakReadyRepository.kt`):**
  - Added `LanguageProfileEntity` (`language_profiles`) and `SkillAttemptEntity` (`skill_attempts`) via `MIGRATION_4_5`, migrating v4 user XP/streaks into isolated per-language profiles while preserving all existing v4 curriculum progress, vocabulary recall intervals, and quiz logs.
  - Added `recordSkillAttempt(...)` and `selectTargetLanguage(...)` maintaining independent per-language progress isolation and daily activity tracking for `READING`, `WRITING`, and `LISTENING`.
- **Independent Preferences (`SettingsStore.kt`):**
  - Decoupled `interfaceLanguage`, `nativeLanguage`, `targetLanguageId`, `preferredTtsEngine`, `preferredTtsVoiceName`, and `wifiOnlyDownloads`.

### Studios, ML Kit On-Device Packs, Speech & 10-Mode AI Teacher
- **Google ML Kit On-Device Stack (`MlKitServices.kt`, `LanguagePacksScreen.kt`):**
  - Added `MlKitLanguagePackManager`, `MlKitTranslatorService` (`translate:17.0.3`), `MlKitLanguageDetector` (`language-id:17.0.6`), and `MlKitHandwritingService` (`digital-ink-recognition:19.0.0`, package `com.google.mlkit.vision.digitalink.recognition.*`).
  - Added `LanguagePacksScreen` with Wi-Fi-only toggle, per-language download/delete controls, TTS engine/voice picker, and `ACTION_INSTALL_TTS_DATA` / system TTS settings launchers.
- **Dedicated Skill Studios & Dashboard Integration:**
  - Built `ReadingScreen.kt` (passages, romanization, tap-to-reveal meaning, glossary, comprehension quizzes), `WritingScreen.kt` (Compose ink stroke canvas + ML Kit Digital Ink candidates + keyboard IME accuracy scoring), and `ListeningScreen.kt` (synthetic device TTS drills with speed controls, Listen & Choose, Missing Word, Word Order, Dictation, and explicit missing-voice prompts).
  - Updated `HomeScreen.kt`, `OnboardingScreen.kt`, `LearnAndLessonScreens.kt`, `ProgressScreen.kt`, `GamificationComponents.kt`, and `ProfileAndSettingsScreens.kt` (including replacing nested `LazyRow`s inside `SettingsScreen` vertical scroll with `FlowRow`).
- **Speech Honesty & Unicode Scoring (`SpeechServices.kt`, `EvaluationEngine.kt`):**
  - Added `PronunciationCapabilityRegistry` (`phoneticPronunciationSupported == false`), strict BCP-47 TTS voice matching without silent `en-US` fallback for non-English targets, API 31+/33+ on-device `SpeechRecognizer` availability probing, and Unicode / CJK character-chunk normalization in `EvaluationEngine.compareSpokenSentence`.
- **10-Mode AI Teacher (`AiCompanionService.kt`, `AiCompanionScreen.kt`):**
  - Expanded AI prompts and `kotlinx.serialization` structured JSON parsing for all 10 `TeacherMode` personas (`Conversation Partner`, `Grammar Teacher`, `Speaking & Stress Tips`, `Writing Reviewer`, `Reading Tutor`, `Vocabulary Builder`, `Roleplay Mentor`, `Level Check Tutor`, `Mistake Explainer`, `Translation Helper`) while keeping TopAppBar `"AI Conversation Companion"`, explicit consent, and atomic daily quota reserve/refund.
- **Verification:** `54/54` unit, Room `1..5` migration, and Robolectric UI tests pass (`gradle :app:testDebugUnitTest`), `lintDebug` passes (`0` errors, `64` warnings), `assembleDebug` + `bundleDebug` + `minifyReleaseWithR8` pass.

---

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
