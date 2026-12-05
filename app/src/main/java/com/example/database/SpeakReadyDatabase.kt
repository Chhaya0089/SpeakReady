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
        AiConversationTurnEntity::class,
        LanguageProfileEntity::class,
        DownloadedModelEntity::class,
        SkillAttemptEntity::class
    ],
    version = 5,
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
    abstract fun languageProfileDao(): LanguageProfileDao
    abstract fun downloadedModelDao(): DownloadedModelDao
    abstract fun skillAttemptDao(): SkillAttemptDao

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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_lessons_trackId ON lessons(trackId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_vocabulary_categoryId ON vocabulary(categoryId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_practice_logs_dateKey ON practice_logs(dateKey)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_quiz_results_dateKey ON quiz_results(dateKey)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS grammar_quizzes_new (
                        id TEXT NOT NULL PRIMARY KEY,
                        grammarLessonId TEXT NOT NULL,
                        format TEXT NOT NULL,
                        prompt TEXT NOT NULL,
                        optionA TEXT NOT NULL,
                        optionB TEXT NOT NULL,
                        optionC TEXT NOT NULL,
                        optionD TEXT NOT NULL,
                        correctAnswer TEXT NOT NULL,
                        explanation TEXT NOT NULL,
                        FOREIGN KEY(grammarLessonId) REFERENCES grammar_lessons(id) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO grammar_quizzes_new (id, grammarLessonId, format, prompt, optionA, optionB, optionC, optionD, correctAnswer, explanation)
                    SELECT q.id, q.grammarLessonId, q.format, q.prompt, q.optionA, q.optionB, q.optionC, q.optionD, q.correctAnswer, q.explanation
                    FROM grammar_quizzes q
                    INNER JOIN grammar_lessons l ON q.grammarLessonId = l.id
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE grammar_quizzes")
                db.execSQL("ALTER TABLE grammar_quizzes_new RENAME TO grammar_quizzes")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_grammar_quizzes_grammarLessonId ON grammar_quizzes(grammarLessonId)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE lessons ADD COLUMN cefrLevel TEXT NOT NULL DEFAULT 'A1'")
                db.execSQL("ALTER TABLE lessons ADD COLUMN skillFocus TEXT NOT NULL DEFAULT 'SPEAKING'")
                db.execSQL("ALTER TABLE vocabulary ADD COLUMN cefrLevel TEXT NOT NULL DEFAULT 'A1'")
                db.execSQL("ALTER TABLE vocabulary ADD COLUMN skillFocus TEXT NOT NULL DEFAULT 'VOCABULARY'")
                db.execSQL("ALTER TABLE practice_logs ADD COLUMN inputMode TEXT NOT NULL DEFAULT 'SESSION'")
                db.execSQL("ALTER TABLE practice_logs ADD COLUMN attemptKey TEXT")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_practice_logs_attemptKey ON practice_logs(attemptKey)")
                db.execSQL("ALTER TABLE quiz_results ADD COLUMN attemptKey TEXT")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_quiz_results_attemptKey ON quiz_results(attemptKey)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS language_profiles (
                        targetLanguageId TEXT NOT NULL PRIMARY KEY,
                        targetProficiency TEXT NOT NULL,
                        targetGoal TEXT NOT NULL,
                        preferredVoiceName TEXT NOT NULL,
                        preferredVoiceLocale TEXT NOT NULL,
                        totalXp INTEGER NOT NULL,
                        lessonsCompleted INTEGER NOT NULL,
                        practiceCount INTEGER NOT NULL,
                        lastActiveDateKey TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS downloaded_models (
                        modelKey TEXT NOT NULL PRIMARY KEY,
                        modelType TEXT NOT NULL,
                        bcp47Tag TEXT NOT NULL,
                        displayName TEXT NOT NULL,
                        status TEXT NOT NULL,
                        sizeMbHint INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS skill_attempts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        targetLanguageId TEXT NOT NULL,
                        skillType TEXT NOT NULL,
                        itemId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        scorePercent INTEGER NOT NULL,
                        userResponse TEXT NOT NULL,
                        feedbackSummary TEXT NOT NULL,
                        dateKey TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        attemptKey TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_skill_attempts_targetLanguageId ON skill_attempts(targetLanguageId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_skill_attempts_skillType ON skill_attempts(skillType)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_skill_attempts_dateKey ON skill_attempts(dateKey)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_skill_attempts_attemptKey ON skill_attempts(attemptKey)")
            }
        }

        fun getInstance(context: Context): SpeakReadyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SpeakReadyDatabase::class.java,
                    "speakready_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
