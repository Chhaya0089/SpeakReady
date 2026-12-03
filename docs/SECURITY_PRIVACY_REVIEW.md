# SpeakReady — Security & Privacy Review

## 1. Data Storage, Permissions & Secrets Posture

| Surface | Control Implemented | Verification |
| --- | --- | --- |
| **API Keys & Secrets** | No hardcoded Gemini or third-party API keys in Kotlin/Gradle sources; Gemini features use Firebase AI Logic + App Check (`configureAppCheck`). | Verified in `app/build.gradle.kts`, `AiCoachService.kt`, `AppCheckHelper.kt` |
| **Backup & Cloud Extraction** | `backup_rules.xml` and `data_extraction_rules.xml` strictly whitelist only `speakready_database` and `datastore/speakready_settings.preferences_pb`; GMS/AdMob/Firebase internal prefs & measurement DBs remain excluded. | Verified with `0` `[FullBackupContent]` Lint errors |
| **Least-Privilege Permissions** | Manifest declares only `INTERNET`, `ACCESS_NETWORK_STATE`, `RECORD_AUDIO`, and `POST_NOTIFICATIONS`. Runtime `RECORD_AUDIO` requested strictly on mic activation; no storage/contacts/location permissions declared. | Verified in `AndroidManifest.xml` & `CommonComponents.kt` |
| **Destructive Data Reset** | Clearing progress in `SettingsScreen` requires explicit confirmation via `SpeakReadyConfirmationDialog(destructive = true)` and executes `clearAllUserProgress()` inside `database.withTransaction`. | Verified in `SpeakReadyQaJourneyTest` & `SpeakReadyDatabaseMigrationTest` |

---

## 2. Regulatory Compliance & Transparency (`InfoPageScreen`)

`InfoPageScreen` (`"privacy"`) provides clear, user-accessible privacy notices covering:
1. **Local-First Architecture:** Lessons, XP ledger (`xp_events`), quiz scores, saved sentences, SM-2 vocabulary intervals, and settings stay stored locally on-device in Room + DataStore unless optional AI coaching is explicitly enabled.
2. **India DPDP Act 2023:** Purpose limitation, explicit opt-in consent before any AI prompt transmission (`aiConsentGiven`), withdrawal of consent in Settings, and full one-tap local erasure.
3. **EU / UK GDPR & US State Privacy (CCPA/CPRA):** Consent management via Google User Messaging Platform (UMP) for AdMob, user control over personalized vs non-personalized ad preferences, and explicit disclosure of SDK categories (Google Mobile Ads Next-Gen, UMP, Android SpeechRecognizer/TTS, Firebase AI Logic, Firebase App Check).

---

## 3. AdMob Release Safety & R8 Integrity

- **Production Guard (`AdManager.isProductionAdConfigValid()`):** `app/build.gradle.kts` computes `BuildConfig.ADMOB_IS_TEST_CONFIG` at build time whenever any AdMob ID contains Google's test publisher prefix (`3940256099942544`). In release builds (`!BuildConfig.DEBUG`), `AdManager.requestConsentAndInitialize()` refuses to initialize or serve test ad IDs and surfaces a clear configuration alert (`configurationError`) in `SettingsScreen`.
- **ProGuard / R8 Rules (`app/proguard-rules.pro`):** Preserves `@Serializable` Navigation routes/models, Room entities/DAOs, `ViewModel` constructors, Google Mobile Ads Next-Gen / UMP classes, and Firebase AI / App Check classes.
