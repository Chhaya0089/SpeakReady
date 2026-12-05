package com.example

import android.app.Application
import com.example.database.AiHistoryDatabase
import com.example.database.SpeakReadyDatabase
import com.example.notifications.ReminderScheduler
import com.example.repositories.OfflineSpeakReadyRepository
import com.example.repositories.SpeakReadyRepository
import com.example.settings.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SpeakReadyApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: SpeakReadyDatabase by lazy {
        SpeakReadyDatabase.getInstance(this)
    }

    val aiHistoryDatabase: AiHistoryDatabase by lazy {
        AiHistoryDatabase.getInstance(this)
    }

    val repository: SpeakReadyRepository by lazy {
        OfflineSpeakReadyRepository(database, aiHistoryDatabase)
    }

    val settingsStore: SettingsStore by lazy {
        SettingsStore(this)
    }

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.ensureNotificationChannel(this)
        applicationScope.launch {
            repository.ensureSeeded()
        }
    }
}
