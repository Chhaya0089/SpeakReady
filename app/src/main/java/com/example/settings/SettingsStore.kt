package com.example.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.models.AccentTheme
import com.example.models.AppLanguage
import com.example.models.AvatarAccessory
import com.example.models.AvatarBackground
import com.example.models.AvatarConfig
import com.example.models.AvatarStyle
import com.example.models.EnglishVariant
import com.example.models.LearnerExperienceMode
import com.example.models.LearningObjective
import com.example.models.ProficiencyLevel
import com.example.models.ReminderFrequency
import com.example.models.TextSizePreference
import com.example.models.ThemeMode
import com.example.models.UiExperienceMode
import com.example.models.UserSettingsState
import com.example.utilities.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "speakready_settings")

class SettingsStore(
    private val context: Context,
    private val nowMillisProvider: () -> Long = { System.currentTimeMillis() }
) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val USER_NAME = stringPreferencesKey("user_name")
        val NATIVE_LANGUAGE = stringPreferencesKey("native_language")
        val PROFICIENCY = stringPreferencesKey("proficiency")
        val OBJECTIVE = stringPreferencesKey("objective")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val REMINDER_FREQUENCY = stringPreferencesKey("reminder_frequency")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val UI_EXPERIENCE_MODE = stringPreferencesKey("ui_experience_mode")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val SPEECH_SPEED = floatPreferencesKey("speech_speed")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val REST_DAY_RECOVERY = booleanPreferencesKey("rest_day_recovery")
        val AVATAR_STYLE = stringPreferencesKey("avatar_style")
        val AVATAR_ACCESSORY = stringPreferencesKey("avatar_accessory")
        val AVATAR_BG = stringPreferencesKey("avatar_bg")
        val AI_CONSENT = booleanPreferencesKey("ai_consent")
        val AI_QUOTA_USED = intPreferencesKey("ai_quota_used")
        val AI_QUOTA_DATE = stringPreferencesKey("ai_quota_date")
        val ENGLISH_VARIANT = stringPreferencesKey("english_variant")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val PLACEMENT_COMPLETED = booleanPreferencesKey("placement_completed")
        val INTERFACE_LANGUAGE = stringPreferencesKey("interface_language")
        val TARGET_LANGUAGE_ID = stringPreferencesKey("target_language_id")
        val PREFERRED_TTS_ENGINE = stringPreferencesKey("preferred_tts_engine")
        val PREFERRED_TTS_VOICE = stringPreferencesKey("preferred_tts_voice")
        val WIFI_ONLY_DOWNLOADS = booleanPreferencesKey("wifi_only_downloads")
        val LEARNER_EXPERIENCE_MODE = stringPreferencesKey("learner_experience_mode")
        val WRITING_DRAFTS_JSON = stringPreferencesKey("writing_drafts_json")
    }

    private val quotaMutex = Mutex()

    val settingsFlow: Flow<UserSettingsState> = context.dataStore.data.map { prefs ->
        val today = DateUtils.todayKey(nowMillisProvider())
        val storedQuotaDate = prefs[Keys.AI_QUOTA_DATE] ?: ""
        val dailyQuotaUsed = if (storedQuotaDate == today) prefs[Keys.AI_QUOTA_USED] ?: 0 else 0

        val nativeLang = prefs[Keys.NATIVE_LANGUAGE]?.let { name ->
            AppLanguage.entries.firstOrNull { it.name == name }
        } ?: AppLanguage.ENGLISH
        val uiLang = prefs[Keys.INTERFACE_LANGUAGE]?.let { name ->
            AppLanguage.entries.firstOrNull { it.name == name }
        } ?: nativeLang
        val engVariant = prefs[Keys.ENGLISH_VARIANT]?.let { n ->
            EnglishVariant.entries.firstOrNull { it.name == n }
        } ?: EnglishVariant.INDIA
        val targetId = prefs[Keys.TARGET_LANGUAGE_ID] ?: engVariant.bcp47Tag
        val learnerMode = prefs[Keys.LEARNER_EXPERIENCE_MODE]?.let { name ->
            LearnerExperienceMode.entries.firstOrNull { it.name == name }
        } ?: LearnerExperienceMode.BEGINNER
        val draftsMap = prefs[Keys.WRITING_DRAFTS_JSON]?.let { raw ->
            runCatching { Json.decodeFromString<Map<String, String>>(raw) }.getOrNull()
        }.orEmpty()

        UserSettingsState(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "Learner",
            nativeLanguage = nativeLang,
            interfaceLanguage = uiLang,
            targetLanguageId = targetId,
            preferredTtsEngine = prefs[Keys.PREFERRED_TTS_ENGINE] ?: "",
            preferredTtsVoiceName = prefs[Keys.PREFERRED_TTS_VOICE] ?: "",
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY_DOWNLOADS] ?: true,
            proficiencyLevel = prefs[Keys.PROFICIENCY]?.let { name ->
                ProficiencyLevel.entries.firstOrNull { it.name == name }
            } ?: ProficiencyLevel.BEGINNER,
            learningObjective = prefs[Keys.OBJECTIVE]?.let { name ->
                LearningObjective.entries.firstOrNull { it.name == name }
            } ?: LearningObjective.EVERYDAY,
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 10,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            reminderFrequency = prefs[Keys.REMINDER_FREQUENCY]?.let { name ->
                ReminderFrequency.entries.firstOrNull { it.name == name }
            } ?: ReminderFrequency.DAILY,
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                ThemeMode.entries.firstOrNull { it.name == name }
            } ?: ThemeMode.SYSTEM,
            accentTheme = prefs[Keys.ACCENT_THEME]?.let { name ->
                AccentTheme.entries.firstOrNull { it.name == name }
            } ?: AccentTheme.INDIGO_VIOLET,
            uiExperienceMode = prefs[Keys.UI_EXPERIENCE_MODE]?.let { name ->
                UiExperienceMode.entries.firstOrNull { it.name == name }
            } ?: UiExperienceMode.PLAY,
            learnerExperienceMode = learnerMode,
            writingDrafts = draftsMap,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            textSize = prefs[Keys.TEXT_SIZE]?.let { name ->
                TextSizePreference.entries.firstOrNull { it.name == name }
            } ?: TextSizePreference.STANDARD,
            speechSpeed = prefs[Keys.SPEECH_SPEED] ?: 0.95f,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS] ?: true,
            restDayRecoveryEnabled = prefs[Keys.REST_DAY_RECOVERY] ?: true,
            avatarConfig = AvatarConfig(
                style = prefs[Keys.AVATAR_STYLE]?.let { n -> AvatarStyle.entries.firstOrNull { it.name == n } } ?: AvatarStyle.EXPLORER,
                accessory = prefs[Keys.AVATAR_ACCESSORY]?.let { n -> AvatarAccessory.entries.firstOrNull { it.name == n } } ?: AvatarAccessory.NONE,
                background = prefs[Keys.AVATAR_BG]?.let { n -> AvatarBackground.entries.firstOrNull { it.name == n } } ?: AvatarBackground.INDIGO
            ),
            aiCoachConsentGranted = prefs[Keys.AI_CONSENT] ?: false,
            aiCoachDailyQuotaUsed = dailyQuotaUsed,
            aiCoachQuotaDate = storedQuotaDate.ifBlank { today },
            englishVariant = engVariant,
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            placementCompleted = prefs[Keys.PLACEMENT_COMPLETED] ?: false
        )
    }

    suspend fun completeOnboarding(
        userName: String,
        language: AppLanguage,
        proficiency: ProficiencyLevel,
        objective: LearningObjective,
        dailyGoalMinutes: Int,
        reminderEnabled: Boolean,
        uiExperienceMode: UiExperienceMode = UiExperienceMode.PLAY,
        learnerExperienceMode: LearnerExperienceMode = when (proficiency) {
            ProficiencyLevel.ZERO_START, ProficiencyLevel.BEGINNER -> LearnerExperienceMode.BEGINNER
            ProficiencyLevel.INTERMEDIATE -> LearnerExperienceMode.REGULAR
            ProficiencyLevel.ADVANCED -> LearnerExperienceMode.ADVANCED
        }
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.USER_NAME] = userName.trim().ifBlank { "Learner" }
            prefs[Keys.NATIVE_LANGUAGE] = language.name
            prefs[Keys.INTERFACE_LANGUAGE] = language.name
            prefs[Keys.PROFICIENCY] = proficiency.name
            prefs[Keys.OBJECTIVE] = objective.name
            prefs[Keys.DAILY_GOAL_MINUTES] = dailyGoalMinutes
            prefs[Keys.REMINDER_ENABLED] = reminderEnabled
            prefs[Keys.UI_EXPERIENCE_MODE] = uiExperienceMode.name
            prefs[Keys.LEARNER_EXPERIENCE_MODE] = learnerExperienceMode.name
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.NATIVE_LANGUAGE] = language.name }
    }

    suspend fun setProficiency(level: ProficiencyLevel) {
        context.dataStore.edit { it[Keys.PROFICIENCY] = level.name }
    }

    suspend fun setPlacementCompleted(level: ProficiencyLevel) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFICIENCY] = level.name
            prefs[Keys.PLACEMENT_COMPLETED] = true
        }
    }

    suspend fun setDailyGoal(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentTheme(accent: AccentTheme) {
        context.dataStore.edit { it[Keys.ACCENT_THEME] = accent.name }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setEnglishVariant(variant: EnglishVariant) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ENGLISH_VARIANT] = variant.name
            val currentTarget = prefs[Keys.TARGET_LANGUAGE_ID]
            if (currentTarget == null || currentTarget.startsWith("en", ignoreCase = true)) {
                prefs[Keys.TARGET_LANGUAGE_ID] = variant.bcp47Tag
            }
        }
    }

    suspend fun setInterfaceLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.INTERFACE_LANGUAGE] = language.name }
    }

    suspend fun setTargetLanguageId(targetLanguageId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TARGET_LANGUAGE_ID] = targetLanguageId
            prefs[Keys.PREFERRED_TTS_VOICE] = ""
            EnglishVariant.entries.firstOrNull { it.bcp47Tag.equals(targetLanguageId, ignoreCase = true) }?.let { v ->
                prefs[Keys.ENGLISH_VARIANT] = v.name
            }
        }
    }

    suspend fun setPreferredTtsEngine(packageName: String) {
        context.dataStore.edit {
            it[Keys.PREFERRED_TTS_ENGINE] = packageName
            it[Keys.PREFERRED_TTS_VOICE] = ""
        }
    }

    suspend fun setPreferredTtsVoice(voiceName: String) {
        context.dataStore.edit { it[Keys.PREFERRED_TTS_VOICE] = voiceName }
    }

    suspend fun setWifiOnlyDownloads(wifiOnly: Boolean) {
        context.dataStore.edit { it[Keys.WIFI_ONLY_DOWNLOADS] = wifiOnly }
    }

    suspend fun setUiExperienceMode(mode: UiExperienceMode) {
        context.dataStore.edit { it[Keys.UI_EXPERIENCE_MODE] = mode.name }
    }

    suspend fun setLearnerExperienceMode(mode: LearnerExperienceMode) {
        context.dataStore.edit { it[Keys.LEARNER_EXPERIENCE_MODE] = mode.name }
    }

    suspend fun saveWritingDraft(exerciseId: String, draftText: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WRITING_DRAFTS_JSON]?.let { raw ->
                runCatching { Json.decodeFromString<Map<String, String>>(raw) }.getOrNull()
            }.orEmpty().toMutableMap()
            val cleaned = draftText.take(600)
            if (cleaned.isBlank()) {
                current.remove(exerciseId)
            } else {
                current[exerciseId] = cleaned
            }
            // Keep bounded to 40 drafts max to keep DataStore small
            while (current.size > 40) {
                val oldestKey = current.keys.firstOrNull() ?: break
                current.remove(oldestKey)
            }
            prefs[Keys.WRITING_DRAFTS_JSON] = Json.encodeToString(current)
        }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setRestDayRecovery(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REST_DAY_RECOVERY] = enabled }
    }

    suspend fun setAvatarConfig(config: AvatarConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AVATAR_STYLE] = config.style.name
            prefs[Keys.AVATAR_ACCESSORY] = config.accessory.name
            prefs[Keys.AVATAR_BG] = config.background.name
        }
    }

    suspend fun setTextSize(size: TextSizePreference) {
        context.dataStore.edit { it[Keys.TEXT_SIZE] = size.name }
    }

    suspend fun setSpeechSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.SPEECH_SPEED] = speed.coerceIn(0.6f, 1.4f) }
    }

    suspend fun setSoundEffects(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    suspend fun setReminderConfig(enabled: Boolean, hour: Int, minute: Int, frequency: ReminderFrequency) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
            prefs[Keys.REMINDER_HOUR] = hour
            prefs[Keys.REMINDER_MINUTE] = minute
            prefs[Keys.REMINDER_FREQUENCY] = frequency.name
        }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim().ifBlank { "Learner" } }
    }

    suspend fun setAiConsent(granted: Boolean) {
        context.dataStore.edit { it[Keys.AI_CONSENT] = granted }
    }

    suspend fun incrementAiDailyQuota() {
        val today = DateUtils.todayKey(nowMillisProvider())
        quotaMutex.withLock {
            context.dataStore.edit { prefs ->
                val currentDate = prefs[Keys.AI_QUOTA_DATE] ?: ""
                val currentCount = if (currentDate == today) prefs[Keys.AI_QUOTA_USED] ?: 0 else 0
                prefs[Keys.AI_QUOTA_DATE] = today
                prefs[Keys.AI_QUOTA_USED] = currentCount + 1
            }
        }
    }

    suspend fun consumeAiQuotaTurnIfAvailable(maxDailyTurns: Int): Boolean {
        val today = DateUtils.todayKey(nowMillisProvider())
        return quotaMutex.withLock {
            var granted = false
            context.dataStore.edit { prefs ->
                val currentDate = prefs[Keys.AI_QUOTA_DATE] ?: ""
                val currentCount = if (currentDate == today) prefs[Keys.AI_QUOTA_USED] ?: 0 else 0
                if (currentCount < maxDailyTurns) {
                    prefs[Keys.AI_QUOTA_DATE] = today
                    prefs[Keys.AI_QUOTA_USED] = currentCount + 1
                    granted = true
                }
            }
            granted
        }
    }

    suspend fun refundAiDailyQuota() {
        val today = DateUtils.todayKey(nowMillisProvider())
        quotaMutex.withLock {
            context.dataStore.edit { prefs ->
                val currentDate = prefs[Keys.AI_QUOTA_DATE] ?: ""
                val currentCount = if (currentDate == today) prefs[Keys.AI_QUOTA_USED] ?: 0 else 0
                prefs[Keys.AI_QUOTA_DATE] = today
                prefs[Keys.AI_QUOTA_USED] = (currentCount - 1).coerceAtLeast(0)
            }
        }
    }

    suspend fun clearAllSettings() {
        context.dataStore.edit { it.clear() }
    }
}
