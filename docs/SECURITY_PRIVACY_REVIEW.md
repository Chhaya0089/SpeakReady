# SpeakReady — Security & Privacy Review

**Last Verified:** 2026-12-05  
**Scope:** Data persistence (`Room v5`), Android Auto Backup isolation, AI consent/quota/history lifecycle, ML Kit on-device packs, permissions, and AdMob/R8 safety.

---

## 1. Data Storage, Backup Isolation & Permissions Posture (Source & Test Verified)

| Surface | Control Implemented | Verification Status |
| --- | --- | --- |
| **API Keys & Secrets** | No hardcoded Gemini or third-party API keys in Kotlin/Gradle sources; Gemini features use Firebase AI Logic (`Firebase.ai`) + App Check (`configureAppCheck`). | **Source-verified** in `app/build.gradle.kts`, `AiCompanionService.kt`, `AppCheckHelper.kt`, `.env.example` |
| **AI Conversation History Isolation** | `AiHistoryDatabase` (`speakready_ai_history_db`) stores optional AI conversation turns separately from `speakready_database` (`Room v5`) and migrates legacy v3 `ai_conversation_turns` cleanly out of the main DB. | **Test-verified** (`SpeakReadyDatabaseMigrationTest`) |
| **Backup & Cloud Extraction** | `backup_rules.xml` and `data_extraction_rules.xml` whitelist only `speakready_database` and `datastore/speakready_settings.preferences_pb`; `speakready_ai_history_db` and GMS/AdMob/Firebase/ML Kit caches are excluded. | **Source-verified** + **Lint-verified** (`0` errors); device cloud-backup restore **NOT RUN** |
| **On-Device ML Kit Models** | `MlKitLanguagePackManager` downloads Translation (`17.0.3`) and Digital Ink (`19.0.0`) models **only on explicit user action**, honoring `wifiOnlyDownloads` (`DownloadConditions.Builder().requireWifi()`), and supports user-initiated deletion (`deleteDownloadedModel`). | **Source & Compile-verified**; live model downloads **NOT RUN** |
| **Least-Privilege Permissions** | Manifest declares only `INTERNET`, `ACCESS_NETWORK_STATE`, `RECORD_AUDIO`, and `POST_NOTIFICATIONS`. No storage/camera/contacts/location permissions declared; handwriting runs in-memory on Jetpack Compose `Canvas`. | **Source-verified** in `AndroidManifest.xml` & `WritingScreen.kt` |
| **AI Consent & Erasure Lifecycle** | Turning `aiCoachConsentGranted` off offers Keep/Delete history; `clearAiHistory()` deletes `speakready_ai_history_db` independently; `clearAllUserProgress()` wipes Room `v5` tables (`language_profiles`, `skill_attempts`, lessons, vocab, logs) in `withTransaction`. | **Test-verified** (`SpeakReadyDatabaseMigrationTest`, `SpeakReadyQaJourneyTest`) |

---

## 2. Regulatory Compliance & Transparency (`InfoPageScreen`)

`InfoPageScreen` (`"privacy"`) discloses local Room + DataStore storage, India DPDP Act 2023 explicit AI consent & erasure rights, EU/UK GDPR & CCPA/CPRA UMP ad controls, ML Kit on-device model storage/deletion, and honest speech boundaries (transcript word matching vs non-existent phoneme scoring).

---

## 3. AdMob Release Safety & R8 Integrity

- **Production Guard (`AdManager.isProductionAdConfigValid()`):** Refuses to initialize/serve Google sample AdMob IDs (`BuildConfig.ADMOB_IS_TEST_CONFIG`) in non-debug builds.
- **ProGuard / R8 Rules (`app/proguard-rules.pro`):** Preserves `@Serializable` routes/models, Room `v5` entities/DAOs, `ViewModel` constructors, ML Kit Translation / Language ID / Digital Ink classes, Google Mobile Ads Next-Gen / UMP, and Firebase AI / App Check classes. Verified via `gradle :app:minifyReleaseWithR8`.
