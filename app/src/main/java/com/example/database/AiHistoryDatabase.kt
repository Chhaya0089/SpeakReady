package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Isolated Room store for AI Coach conversation turns (`speakready_ai_history_db`).
 * Deliberately NOT included in `res/xml/backup_rules.xml` or `res/xml/data_extraction_rules.xml`,
 * ensuring AI conversation prompts and replies never leave the device via Android Auto Backup
 * or device transfer.
 */
@Database(
    entities = [AiConversationTurnEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AiHistoryDatabase : RoomDatabase() {
    abstract fun aiConversationDao(): AiConversationDao

    companion object {
        const val DB_NAME = "speakready_ai_history_db"

        @Volatile
        private var INSTANCE: AiHistoryDatabase? = null

        fun getInstance(context: Context): AiHistoryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AiHistoryDatabase::class.java,
                    DB_NAME
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
