package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LessonEntity::class,
        VocabularyEntity::class,
        SavedSentenceEntity::class,
        InterviewQuestionEntity::class,
        GrammarLessonEntity::class,
        GrammarQuizEntity::class,
        ChallengeDayEntity::class,
        PracticeLogEntity::class,
        QuizResultEntity::class,
        XpEventEntity::class,
        AchievementEntity::class,
        BossResultEntity::class,
        AiConversationTurnEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SpeakReadyDatabase : RoomDatabase() {
    abstract fun lessonDao(): LessonDao
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun savedSentenceDao(): SavedSentenceDao
    abstract fun interviewDao(): InterviewDao
    abstract fun grammarDao(): GrammarDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun activityDao(): ActivityDao
    abstract fun gamificationDao(): GamificationDao
    abstract fun aiConversationDao(): AiConversationDao

    companion object {
        @Volatile
        private var INSTANCE: SpeakReadyDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vocabulary ADD COLUMN nextReviewAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE vocabulary ADD COLUMN repetitionCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE vocabulary ADD COLUMN intervalDays INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE vocabulary ADD COLUMN easeFactor REAL NOT NULL DEFAULT 2.5")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS xp_events (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        sourceKey TEXT NOT NULL,
                        activityType TEXT NOT NULL,
                        xpAmount INTEGER NOT NULL,
                        dateKey TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_xp_events_sourceKey ON xp_events(sourceKey)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS achievements (
                        id TEXT PRIMARY KEY NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        badgeCategory TEXT NOT NULL,
                        xpReward INTEGER NOT NULL,
                        isUnlocked INTEGER NOT NULL,
                        unlockedAt INTEGER
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS boss_results (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        bossId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        scorePercent INTEGER NOT NULL,
                        passed INTEGER NOT NULL,
                        feedback TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ai_conversation_turns (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        persona TEXT NOT NULL,
                        scenario TEXT NOT NULL,
                        userText TEXT NOT NULL,
                        correctedSentence TEXT NOT NULL,
                        whyBetter TEXT NOT NULL,
                        hindiExplanation TEXT NOT NULL,
                        gujaratiExplanation TEXT NOT NULL,
                        alternatives TEXT NOT NULL,
                        followUpQuestion TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): SpeakReadyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SpeakReadyDatabase::class.java,
                    "speakready_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
