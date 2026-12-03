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
import com.example.models.AppLanguage
import com.example.models.LearningObjective
import com.example.models.ProficiencyLevel
import com.example.models.ReminderFrequency
import com.example.models.TextSizePreference
import com.example.models.ThemeMode
import com.example.models.UserSettingsState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "speakready_settings")

class SettingsStore(private val context: Context) {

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
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val SPEECH_SPEED = floatPreferencesKey("speech_speed")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val AI_CONSENT = booleanPreferencesKey("ai_consent")
        val AI_QUOTA_USED = intPreferencesKey("ai_quota_used")
        val AI_QUOTA_DATE = stringPreferencesKey("ai_quota_date")
    }

    val settingsFlow: Flow<UserSettingsState> = context.dataStore.data.map { prefs ->
        UserSettingsState(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "Learner",
            nativeLanguage = prefs[Keys.NATIVE_LANGUAGE]?.let { name ->
                AppLanguage.entries.firstOrNull { it.name == name }
            } ?: AppLanguage.ENGLISH,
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
            textSize = prefs[Keys.TEXT_SIZE]?.let { name ->
                TextSizePreference.entries.firstOrNull { it.name == name }
            } ?: TextSizePreference.STANDARD,
            speechSpeed = prefs[Keys.SPEECH_SPEED] ?: 0.95f,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS] ?: true,
            aiCoachConsentGranted = prefs[Keys.AI_CONSENT] ?: false,
            aiCoachDailyQuotaUsed = prefs[Keys.AI_QUOTA_USED] ?: 0,
            aiCoachQuotaDate = prefs[Keys.AI_QUOTA_DATE] ?: ""
        )
    }

    suspend fun completeOnboarding(
        userName: String,
        language: AppLanguage,
        proficiency: ProficiencyLevel,
        objective: LearningObjective,
        dailyGoalMinutes: Int,
        reminderEnabled: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.USER_NAME] = userName.trim().ifBlank { "Learner" }
            prefs[Keys.NATIVE_LANGUAGE] = language.name
            prefs[Keys.PROFICIENCY] = proficiency.name
            prefs[Keys.OBJECTIVE] = objective.name
            prefs[Keys.DAILY_GOAL_MINUTES] = dailyGoalMinutes
            prefs[Keys.REMINDER_ENABLED] = reminderEnabled
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.NATIVE_LANGUAGE] = language.name }
    }

    suspend fun setProficiency(level: ProficiencyLevel) {
        context.dataStore.edit { it[Keys.PROFICIENCY] = level.name }
    }

    suspend fun setDailyGoal(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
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

    suspend fun clearAllSettings() {
        context.dataStore.edit { it.clear() }
    }
}
