# SpeakReady — Security & Privacy Review

**Last Verified:** 2026-12-04  
**Scope:** Data persistence, Android Auto Backup isolation, AI consent/quota/history lifecycle, permissions, and AdMob/R8 safety.

---

## 1. Data Storage, Backup Isolation & Permissions Posture (Source & Test Verified)

| Surface | Control Implemented | Verification Status |
| --- | --- | --- |
| **API Keys & Secrets** | No hardcoded Gemini or third-party API keys in Kotlin/Gradle sources; Gemini features use Firebase AI Logic (`Firebase.ai`) + App Check (`configureAppCheck`). | **Source-verified** in `app/build.gradle.kts`, `AiCompanionService.kt`, `AppCheckHelper.kt`, `.env.example` |
| **AI Conversation History Isolation** | `AiHistoryDatabase` (`speakready_ai_history_db`) stores optional AI conversation turns separately from `speakready_database` and migrates legacy v3 `ai_conversation_turns` cleanly out of the main DB. | **Test-verified** (`SpeakReadyDatabaseMigrationTest`) |
| **Backup & Cloud Extraction** | `backup_rules.xml` and `data_extraction_rules.xml` whitelist only `speakready_database` and `datastore/speakready_settings.preferences_pb`; `speakready_ai_history_db` and GMS/AdMob/Firebase internal caches are excluded. | **Source-verified** + **Lint-verified** (`0` `[FullBackupContent]` errors); device cloud-backup restore **NOT RUN** |
| **Least-Privilege Permissions** | Manifest declares only `INTERNET`, `ACCESS_NETWORK_STATE`, `RECORD_AUDIO`, and `POST_NOTIFICATIONS`. Runtime `RECORD_AUDIO` requested strictly on mic activation; no storage/contacts/location permissions declared. | **Source-verified** in `AndroidManifest.xml` & `CommonComponents.kt`; device prompt **NOT RUN** |
| **AI Consent & Erasure Lifecycle** | Turning `aiCoachConsentGranted` off offers an explicit **Keep History / Delete History** prompt; `clearAiHistory()` deletes `speakready_ai_history_db` independently; `clearAllUserProgress()` wipes all local progress in `withTransaction` behind `SpeakReadyConfirmationDialog(destructive = true)`. | **Test-verified** (`SpeakReadyDatabaseMigrationTest`, `SpeakReadyQaJourneyTest`) |
| **AI Input, Concurrency & Validation** | Inputs sanitized (`MAX_INPUT_CHARS = 600`); atomic `SettingsStore.consumeAiQuotaTurnIfAvailable` reserves quota before sending and refunds on failed AI requests; `AiCompanionService` validates buffered JSON strictly via `kotlinx.serialization.json` and sends at most 3 recent turns. | **Source-verified** & **Unit-test-verified** (`SpeakReadyDomainTest`, `SpeakReadyRobolectricTest`); live App Check **NOT RUN** |

---

## 2. Regulatory Compliance & Transparency (`InfoPageScreen`)

`InfoPageScreen` (`"privacy"`) provides user-accessible privacy notices covering:
1. **Local-First Curriculum Storage:** Lessons, XP ledger (`xp_events`), quiz scores, saved sentences, SM-2 vocabulary intervals, and settings stay on-device in Room + DataStore.
2. **India DPDP Act 2023:** Purpose limitation, explicit opt-in consent before any AI turn (`aiCoachConsentGranted`), one-tap withdrawal with Keep/Delete history choice, independent AI history deletion, and complete local progress reset.
3. **EU / UK GDPR & US State Privacy (CCPA/CPRA):** Ad consent via Google User Messaging Platform (UMP), user control over personalized vs non-personalized ad preferences, non-backed-up AI history, and SDK inventory disclosure (Google Mobile Ads Next-Gen, UMP, Android SpeechRecognizer/TTS, Firebase AI Logic, Firebase App Check).

---

## 3. AdMob Release Safety & R8 Integrity

- **Production Guard (`AdManager.isProductionAdConfigValid()`):** `app/build.gradle.kts` computes `BuildConfig.ADMOB_IS_TEST_CONFIG` whenever any AdMob ID contains Google's sample prefix (`3940256099942544`). In non-debug builds (`!BuildConfig.DEBUG`), `AdManager` refuses to initialize or serve test ad IDs and surfaces `configurationError` in `SettingsScreen`.
- **ProGuard / R8 Rules (`app/proguard-rules.pro`):** Preserves `@Serializable` routes/models, Room entities/DAOs, `ViewModel` constructors, Google Mobile Ads Next-Gen / UMP, and Firebase AI / App Check classes. Verified via `gradle :app:minifyReleaseWithR8`.
- **Pending Production Actions:** Replace `support@speakready-app.example`, host public Privacy Policy URL, verify release SHA-256 Play Integrity App Check in Firebase Console, and verify Android Auto Backup exclusion via `bmgr` on physical hardware.
