package com.example

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.database.AiHistoryDatabase
import com.example.database.PracticeLogEntity
import com.example.database.SpeakReadyDatabase
import com.example.models.PracticeActivityType
import com.example.repositories.OfflineSpeakReadyRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SpeakReadyDatabaseMigrationTest {

    @Test
    fun `full migration 1 to 2 to 3 preserves data, creates v3 indices, and enforces grammar FK cascade`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_1_to_3_test.db"
        context.deleteDatabase(dbName)

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS lessons (id TEXT NOT NULL PRIMARY KEY, trackId TEXT NOT NULL, orderInTrack INTEGER NOT NULL, title TEXT NOT NULL, objective TEXT NOT NULL, englishSentence TEXT NOT NULL, hindiTranslation TEXT NOT NULL, gujaratiTranslation TEXT NOT NULL, explanation TEXT NOT NULL, conversationSpeakerA TEXT NOT NULL, conversationSpeakerB TEXT NOT NULL, practicePrompt TEXT NOT NULL, quizQuestion TEXT NOT NULL, quizOptionA TEXT NOT NULL, quizOptionB TEXT NOT NULL, quizOptionC TEXT NOT NULL, quizOptionD TEXT NOT NULL, quizCorrectIndex INTEGER NOT NULL, quizExplanation TEXT NOT NULL, estimatedMinutes INTEGER NOT NULL, isCompleted INTEGER NOT NULL, completedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS vocabulary (id TEXT NOT NULL PRIMARY KEY, word TEXT NOT NULL, phonetic TEXT NOT NULL, partOfSpeech TEXT NOT NULL, meaning TEXT NOT NULL, hindiTranslation TEXT NOT NULL, gujaratiTranslation TEXT NOT NULL, exampleSentence TEXT NOT NULL, synonyms TEXT NOT NULL, relatedWords TEXT NOT NULL, categoryId TEXT NOT NULL, isFavorite INTEGER NOT NULL, isLearned INTEGER NOT NULL, difficultyScore INTEGER NOT NULL, lastReviewedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS saved_sentences (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, englishText TEXT NOT NULL, hindiNote TEXT NOT NULL, gujaratiNote TEXT NOT NULL, sourceLabel TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS interview_questions (id TEXT NOT NULL PRIMARY KEY, categoryId TEXT NOT NULL, question TEXT NOT NULL, hindiExplanation TEXT NOT NULL, gujaratiExplanation TEXT NOT NULL, exampleAnswer TEXT NOT NULL, keyVocabulary TEXT NOT NULL, improvementTips TEXT NOT NULL, practiceCount INTEGER NOT NULL, bestScore INTEGER NOT NULL, lastPracticedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS grammar_lessons (id TEXT NOT NULL PRIMARY KEY, topicTitle TEXT NOT NULL, summaryEnglish TEXT NOT NULL, summaryHindi TEXT NOT NULL, summaryGujarati TEXT NOT NULL, keyRule TEXT NOT NULL, correctExample TEXT NOT NULL, commonMistake TEXT NOT NULL, isCompleted INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS grammar_quizzes (id TEXT NOT NULL PRIMARY KEY, grammarLessonId TEXT NOT NULL, format TEXT NOT NULL, prompt TEXT NOT NULL, optionA TEXT NOT NULL, optionB TEXT NOT NULL, optionC TEXT NOT NULL, optionD TEXT NOT NULL, correctAnswer TEXT NOT NULL, explanation TEXT NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS challenge_days (dayNumber INTEGER NOT NULL PRIMARY KEY, title TEXT NOT NULL, lessonTopic TEXT NOT NULL, lessonSentence TEXT NOT NULL, vocabWord TEXT NOT NULL, vocabMeaning TEXT NOT NULL, speakingPrompt TEXT NOT NULL, grammarTip TEXT NOT NULL, quizQuestion TEXT NOT NULL, quizOptionA TEXT NOT NULL, quizOptionB TEXT NOT NULL, quizOptionC TEXT NOT NULL, quizCorrectIndex INTEGER NOT NULL, quizExplanation TEXT NOT NULL, rewardBadge TEXT NOT NULL, isCompleted INTEGER NOT NULL, completedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS practice_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityType TEXT NOT NULL, title TEXT NOT NULL, dateKey TEXT NOT NULL, durationMinutes INTEGER NOT NULL, scorePercent INTEGER, feedbackSummary TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS quiz_results (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, quizTitle TEXT NOT NULL, totalQuestions INTEGER NOT NULL, correctCount INTEGER NOT NULL, scorePercent INTEGER NOT NULL, dateKey TEXT NOT NULL, createdAt INTEGER NOT NULL)")

                    db.execSQL(
                        "INSERT INTO lessons VALUES ('l1', 'basics', 1, 'Greetings', 'Greet politely', 'Hello', 'नमस्ते', 'નમસ્તે', 'Greeting', 'Hi', 'Hello', 'Say hello', 'Best greeting?', 'Hi', 'Bye', 'Stop', 'No', 0, 'Hi is warm', 4, 1, 1700000000000)"
                    )
                    db.execSQL(
                        "INSERT INTO vocabulary VALUES ('v_legacy', 'Confident', '/ˈkɒnfɪdənt/', 'Adjective', 'Feeling sure', 'आत्मविश्वासी', 'આત્મવિશ્વાસુ', 'She feels confident.', 'assured', 'poised', 'everyday', 1, 1, 0, 1700000000000)"
                    )
                    db.execSQL(
                        "INSERT INTO grammar_lessons VALUES ('g1', 'Present Simple', 'Used for habits', 'आदतों के लिए', 'ટેવો માટે', 'Verb base', 'I work daily.', 'I works', 0)"
                    )
                    db.execSQL(
                        "INSERT INTO grammar_quizzes VALUES ('gq_valid', 'g1', 'MULTIPLE_CHOICE', 'Pick right form', 'work', 'works', 'working', 'worked', 'work', 'Plural/I uses base verb')"
                    )
                    db.execSQL(
                        "INSERT INTO grammar_quizzes VALUES ('gq_orphan', 'missing_parent', 'MULTIPLE_CHOICE', 'Orphan prompt', 'a', 'b', 'c', 'd', 'a', 'Orphan row')"
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        val v1Helper = FrameworkSQLiteOpenHelperFactory().create(config)
        v1Helper.writableDatabase.close()
        v1Helper.close()

        val migratedDb = Room.databaseBuilder(context, SpeakReadyDatabase::class.java, dbName)
            .addMigrations(
                SpeakReadyDatabase.MIGRATION_1_2,
                SpeakReadyDatabase.MIGRATION_2_3,
                SpeakReadyDatabase.MIGRATION_3_4,
                SpeakReadyDatabase.MIGRATION_4_5
            )
            .allowMainThreadQueries()
            .build()

        // Verify data preserved & orphan cleaned by FK migration
        val lessons = migratedDb.lessonDao().observeAllLessons().first()
        assertEquals(1, lessons.size)
        assertTrue(lessons.first().isCompleted)

        val quizzes = migratedDb.grammarDao().observeAllQuizzes().first()
        assertEquals(1, quizzes.size)
        assertEquals("gq_valid", quizzes.first().id)

        // Verify all v3 indices exist via PRAGMA index_list
        val writable = migratedDb.openHelper.writableDatabase
        assertTrue(hasIndex(writable, "lessons", "index_lessons_trackId"))
        assertTrue(hasIndex(writable, "vocabulary", "index_vocabulary_categoryId"))
        assertTrue(hasIndex(writable, "practice_logs", "index_practice_logs_dateKey"))
        assertTrue(hasIndex(writable, "quiz_results", "index_quiz_results_dateKey"))
        assertTrue(hasIndex(writable, "grammar_quizzes", "index_grammar_quizzes_grammarLessonId"))

        // Verify Foreign Key enforcement and ON DELETE CASCADE
        writable.execSQL("PRAGMA foreign_keys = ON")
        var fkBlockedOrphan = false
        try {
            writable.execSQL(
                "INSERT INTO grammar_quizzes VALUES ('gq_bad', 'nonexistent', 'MULTIPLE_CHOICE', 'Prompt', 'a', 'b', 'c', 'd', 'a', 'Exp')"
            )
        } catch (_: SQLiteConstraintException) {
            fkBlockedOrphan = true
        }
        assertTrue("Foreign key constraint should block orphan quiz insert", fkBlockedOrphan)

        writable.execSQL("DELETE FROM grammar_lessons WHERE id = 'g1'")
        assertTrue(migratedDb.grammarDao().observeAllQuizzes().first().isEmpty())

        migratedDb.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `transaction rolls back atomically on failure and repository resets all user progress`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SpeakReadyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = OfflineSpeakReadyRepository(db)
        repo.ensureSeeded()

        var rolledBack = false
        try {
            db.withTransaction {
                db.activityDao().insertPracticeLog(
                    PracticeLogEntity(
                        activityType = PracticeActivityType.SPEAKING.name,
                        title = "Should roll back",
                        dateKey = "2026-12-03",
                        durationMinutes = 5
                    )
                )
                error("Simulated write failure mid-transaction")
            }
        } catch (_: IllegalStateException) {
            rolledBack = true
        }
        assertTrue(rolledBack)
        assertTrue(repo.observePracticeLogs().first().isEmpty())

        // Seed user progress across tables and verify reset
        val lesson = repo.observeLessons().first().first()
        repo.completeLesson(lesson.id, lesson.title, 4)
        repo.saveSentence("I appreciate your patience.", "Speaking Studio")
        repo.recordBossResult("boss_1", "Everyday Boss", 85, true, "Passed")
        assertFalse(repo.observePracticeLogs().first().isEmpty())
        assertFalse(repo.observeSavedSentences().first().isEmpty())
        assertFalse(repo.observeBossResults().first().isEmpty())

        repo.clearAllUserProgress()
        assertTrue(repo.observePracticeLogs().first().isEmpty())
        assertTrue(repo.observeSavedSentences().first().isEmpty())
        assertTrue(repo.observeBossResults().first().isEmpty())
        assertFalse(repo.observeLessons().first().any { it.isCompleted })

        db.close()
    }

    @Test
    fun `migration 3 to 4 adds curriculum columns and idempotent replay keys`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_3_to_4_test.db"
        context.deleteDatabase(dbName)

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(3) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS lessons (id TEXT NOT NULL PRIMARY KEY, trackId TEXT NOT NULL, orderInTrack INTEGER NOT NULL, title TEXT NOT NULL, objective TEXT NOT NULL, englishSentence TEXT NOT NULL, hindiTranslation TEXT NOT NULL, gujaratiTranslation TEXT NOT NULL, explanation TEXT NOT NULL, conversationSpeakerA TEXT NOT NULL, conversationSpeakerB TEXT NOT NULL, practicePrompt TEXT NOT NULL, quizQuestion TEXT NOT NULL, quizOptionA TEXT NOT NULL, quizOptionB TEXT NOT NULL, quizOptionC TEXT NOT NULL, quizOptionD TEXT NOT NULL, quizCorrectIndex INTEGER NOT NULL, quizExplanation TEXT NOT NULL, estimatedMinutes INTEGER NOT NULL, isCompleted INTEGER NOT NULL, completedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS vocabulary (id TEXT NOT NULL PRIMARY KEY, word TEXT NOT NULL, phonetic TEXT NOT NULL, partOfSpeech TEXT NOT NULL, meaning TEXT NOT NULL, hindiTranslation TEXT NOT NULL, gujaratiTranslation TEXT NOT NULL, exampleSentence TEXT NOT NULL, synonyms TEXT NOT NULL, relatedWords TEXT NOT NULL, categoryId TEXT NOT NULL, isFavorite INTEGER NOT NULL, isLearned INTEGER NOT NULL, difficultyScore INTEGER NOT NULL, lastReviewedAt INTEGER, nextReviewAt INTEGER NOT NULL, repetitionCount INTEGER NOT NULL, intervalDays INTEGER NOT NULL, easeFactor REAL NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS saved_sentences (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, englishText TEXT NOT NULL, hindiNote TEXT NOT NULL, gujaratiNote TEXT NOT NULL, sourceLabel TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS interview_questions (id TEXT NOT NULL PRIMARY KEY, categoryId TEXT NOT NULL, question TEXT NOT NULL, hindiExplanation TEXT NOT NULL, gujaratiExplanation TEXT NOT NULL, exampleAnswer TEXT NOT NULL, keyVocabulary TEXT NOT NULL, improvementTips TEXT NOT NULL, practiceCount INTEGER NOT NULL, bestScore INTEGER NOT NULL, lastPracticedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS grammar_lessons (id TEXT NOT NULL PRIMARY KEY, topicTitle TEXT NOT NULL, summaryEnglish TEXT NOT NULL, summaryHindi TEXT NOT NULL, summaryGujarati TEXT NOT NULL, keyRule TEXT NOT NULL, correctExample TEXT NOT NULL, commonMistake TEXT NOT NULL, isCompleted INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS grammar_quizzes (id TEXT NOT NULL PRIMARY KEY, grammarLessonId TEXT NOT NULL, format TEXT NOT NULL, prompt TEXT NOT NULL, optionA TEXT NOT NULL, optionB TEXT NOT NULL, optionC TEXT NOT NULL, optionD TEXT NOT NULL, correctAnswer TEXT NOT NULL, explanation TEXT NOT NULL, FOREIGN KEY(grammarLessonId) REFERENCES grammar_lessons(id) ON DELETE CASCADE)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS challenge_days (dayNumber INTEGER NOT NULL PRIMARY KEY, title TEXT NOT NULL, lessonTopic TEXT NOT NULL, lessonSentence TEXT NOT NULL, vocabWord TEXT NOT NULL, vocabMeaning TEXT NOT NULL, speakingPrompt TEXT NOT NULL, grammarTip TEXT NOT NULL, quizQuestion TEXT NOT NULL, quizOptionA TEXT NOT NULL, quizOptionB TEXT NOT NULL, quizOptionC TEXT NOT NULL, quizCorrectIndex INTEGER NOT NULL, quizExplanation TEXT NOT NULL, rewardBadge TEXT NOT NULL, isCompleted INTEGER NOT NULL, completedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS practice_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityType TEXT NOT NULL, title TEXT NOT NULL, dateKey TEXT NOT NULL, durationMinutes INTEGER NOT NULL, scorePercent INTEGER, feedbackSummary TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS quiz_results (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, quizTitle TEXT NOT NULL, totalQuestions INTEGER NOT NULL, correctCount INTEGER NOT NULL, scorePercent INTEGER NOT NULL, dateKey TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS xp_events (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, sourceKey TEXT NOT NULL, activityType TEXT NOT NULL, xpAmount INTEGER NOT NULL, dateKey TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS achievements (id TEXT PRIMARY KEY NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, badgeCategory TEXT NOT NULL, xpReward INTEGER NOT NULL, isUnlocked INTEGER NOT NULL, unlockedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS boss_results (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, bossId TEXT NOT NULL, title TEXT NOT NULL, scorePercent INTEGER NOT NULL, passed INTEGER NOT NULL, feedback TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS ai_conversation_turns (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, persona TEXT NOT NULL, scenario TEXT NOT NULL, userText TEXT NOT NULL, correctedSentence TEXT NOT NULL, whyBetter TEXT NOT NULL, hindiExplanation TEXT NOT NULL, gujaratiExplanation TEXT NOT NULL, alternatives TEXT NOT NULL, followUpQuestion TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_lessons_trackId ON lessons(trackId)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_vocabulary_categoryId ON vocabulary(categoryId)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_practice_logs_dateKey ON practice_logs(dateKey)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_quiz_results_dateKey ON quiz_results(dateKey)")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_xp_events_sourceKey ON xp_events(sourceKey)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_grammar_quizzes_grammarLessonId ON grammar_quizzes(grammarLessonId)")

                    db.execSQL("INSERT INTO lessons VALUES ('b1', 'basics', 1, 'Polite Greetings', 'Greet', 'Hello', 'नमस्ते', 'નમસ્તે', 'Exp', 'A', 'B', 'Hello', 'Q?', 'A', 'B', 'C', 'D', 0, 'Exp', 4, 1, 1700000000000)")
                    db.execSQL("INSERT INTO vocabulary VALUES ('v_01', 'Clarity', '/kl/', 'Noun', 'Clearness', 'स्पष्टता', 'સ્પષ્ટતા', 'Clarity helps.', 'clear', 'focus', 'everyday', 1, 1, 0, 1700000000000, 1700086400000, 2, 6, 2.58)")
                    db.execSQL("INSERT INTO ai_conversation_turns (persona, scenario, userText, correctedSentence, whyBetter, hindiExplanation, gujaratiExplanation, alternatives, followUpQuestion, createdAt) VALUES ('friendly', 'everyday', 'hi', 'Hello!', 'Warm', 'h', 'g', 'Hi there!', 'How are you?', 1700000000000)")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        FrameworkSQLiteOpenHelperFactory().create(config).apply {
            writableDatabase.close()
            close()
        }

        val migratedDb = Room.databaseBuilder(context, SpeakReadyDatabase::class.java, dbName)
            .addMigrations(
                SpeakReadyDatabase.MIGRATION_1_2,
                SpeakReadyDatabase.MIGRATION_2_3,
                SpeakReadyDatabase.MIGRATION_3_4,
                SpeakReadyDatabase.MIGRATION_4_5
            )
            .allowMainThreadQueries()
            .build()
        val aiDb = Room.inMemoryDatabaseBuilder(context, AiHistoryDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        val repo = OfflineSpeakReadyRepository(migratedDb, aiHistoryDb = aiDb)
        repo.ensureSeeded()

        val allLessons = repo.observeLessons().first()
        assertTrue("Additive seed adds missing Pre-A1..C2 lessons", allLessons.size >= 65)
        val existingLesson = allLessons.first { it.id == "b1" }
        assertTrue("Existing completion preserved", existingLesson.isCompleted)

        val existingWord = repo.observeVocabulary().first().first { it.id == "v_01" }
        assertTrue("Existing favourite preserved", existingWord.isFavorite)
        assertEquals(2, existingWord.repetitionCount)

        // Legacy AI turn migrated to isolated AiHistoryDatabase and wiped from main DB
        assertEquals(1, aiDb.aiConversationDao().getAllTurnsOnce().size)
        assertTrue(migratedDb.aiConversationDao().getAllTurnsOnce().isEmpty())

        // Replay logging & double-tap idempotency
        val firstReplayXp = repo.completeLesson("b1", "Polite Greetings", 4, replayAttemptKey = "r1")
        assertEquals(0, firstReplayXp)
        assertEquals(1, repo.observePracticeLogs().first().count { it.attemptKey == "replay:lesson:b1:r1" })
        repo.completeLesson("b1", "Polite Greetings", 4, replayAttemptKey = "r1")
        assertEquals(1, repo.observePracticeLogs().first().count { it.attemptKey == "replay:lesson:b1:r1" })

        // Quiz validation & deduplication
        repo.recordQuizResult("Daily Quiz", 5, 4, attemptKey = "q_attempt_1")
        repo.recordQuizResult("Daily Quiz", 5, 4, attemptKey = "q_attempt_1")
        assertEquals(1, repo.observeQuizResults().first().size)

        var invalidRejected = false
        try {
            repo.recordQuizResult("Bad Quiz", 0, 0)
        } catch (_: IllegalArgumentException) {
            invalidRejected = true
        }
        assertTrue(invalidRejected)

        // Independent AI history wipe
        repo.clearAiHistory()
        assertTrue(aiDb.aiConversationDao().getAllTurnsOnce().isEmpty())

        aiDb.close()
        migratedDb.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `migration 4 to 5 preserves v4 rows and creates multilingual tables, indices, and isolated language profiles`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_4_to_5_test.db"
        context.deleteDatabase(dbName)

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(4) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS lessons (id TEXT NOT NULL PRIMARY KEY, trackId TEXT NOT NULL, orderInTrack INTEGER NOT NULL, title TEXT NOT NULL, objective TEXT NOT NULL, englishSentence TEXT NOT NULL, hindiTranslation TEXT NOT NULL, gujaratiTranslation TEXT NOT NULL, explanation TEXT NOT NULL, conversationSpeakerA TEXT NOT NULL, conversationSpeakerB TEXT NOT NULL, practicePrompt TEXT NOT NULL, quizQuestion TEXT NOT NULL, quizOptionA TEXT NOT NULL, quizOptionB TEXT NOT NULL, quizOptionC TEXT NOT NULL, quizOptionD TEXT NOT NULL, quizCorrectIndex INTEGER NOT NULL, quizExplanation TEXT NOT NULL, estimatedMinutes INTEGER NOT NULL, isCompleted INTEGER NOT NULL, completedAt INTEGER, cefrLevel TEXT NOT NULL DEFAULT 'A1', skillFocus TEXT NOT NULL DEFAULT 'SPEAKING')")
                    db.execSQL("CREATE TABLE IF NOT EXISTS vocabulary (id TEXT NOT NULL PRIMARY KEY, word TEXT NOT NULL, phonetic TEXT NOT NULL, partOfSpeech TEXT NOT NULL, meaning TEXT NOT NULL, hindiTranslation TEXT NOT NULL, gujaratiTranslation TEXT NOT NULL, exampleSentence TEXT NOT NULL, synonyms TEXT NOT NULL, relatedWords TEXT NOT NULL, categoryId TEXT NOT NULL, isFavorite INTEGER NOT NULL, isLearned INTEGER NOT NULL, difficultyScore INTEGER NOT NULL, lastReviewedAt INTEGER, nextReviewAt INTEGER NOT NULL, repetitionCount INTEGER NOT NULL, intervalDays INTEGER NOT NULL, easeFactor REAL NOT NULL, cefrLevel TEXT NOT NULL DEFAULT 'A1', skillFocus TEXT NOT NULL DEFAULT 'VOCABULARY')")
                    db.execSQL("CREATE TABLE IF NOT EXISTS saved_sentences (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, englishText TEXT NOT NULL, hindiNote TEXT NOT NULL, gujaratiNote TEXT NOT NULL, sourceLabel TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS interview_questions (id TEXT NOT NULL PRIMARY KEY, categoryId TEXT NOT NULL, question TEXT NOT NULL, hindiExplanation TEXT NOT NULL, gujaratiExplanation TEXT NOT NULL, exampleAnswer TEXT NOT NULL, keyVocabulary TEXT NOT NULL, improvementTips TEXT NOT NULL, practiceCount INTEGER NOT NULL, bestScore INTEGER NOT NULL, lastPracticedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS grammar_lessons (id TEXT NOT NULL PRIMARY KEY, topicTitle TEXT NOT NULL, summaryEnglish TEXT NOT NULL, summaryHindi TEXT NOT NULL, summaryGujarati TEXT NOT NULL, keyRule TEXT NOT NULL, correctExample TEXT NOT NULL, commonMistake TEXT NOT NULL, isCompleted INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS grammar_quizzes (id TEXT NOT NULL PRIMARY KEY, grammarLessonId TEXT NOT NULL, format TEXT NOT NULL, prompt TEXT NOT NULL, optionA TEXT NOT NULL, optionB TEXT NOT NULL, optionC TEXT NOT NULL, optionD TEXT NOT NULL, correctAnswer TEXT NOT NULL, explanation TEXT NOT NULL, FOREIGN KEY(grammarLessonId) REFERENCES grammar_lessons(id) ON DELETE CASCADE)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS challenge_days (dayNumber INTEGER NOT NULL PRIMARY KEY, title TEXT NOT NULL, lessonTopic TEXT NOT NULL, lessonSentence TEXT NOT NULL, vocabWord TEXT NOT NULL, vocabMeaning TEXT NOT NULL, speakingPrompt TEXT NOT NULL, grammarTip TEXT NOT NULL, quizQuestion TEXT NOT NULL, quizOptionA TEXT NOT NULL, quizOptionB TEXT NOT NULL, quizOptionC TEXT NOT NULL, quizCorrectIndex INTEGER NOT NULL, quizExplanation TEXT NOT NULL, rewardBadge TEXT NOT NULL, isCompleted INTEGER NOT NULL, completedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS practice_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, activityType TEXT NOT NULL, title TEXT NOT NULL, dateKey TEXT NOT NULL, durationMinutes INTEGER NOT NULL, scorePercent INTEGER, feedbackSummary TEXT NOT NULL, createdAt INTEGER NOT NULL, inputMode TEXT NOT NULL DEFAULT 'SESSION', attemptKey TEXT)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS quiz_results (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, quizTitle TEXT NOT NULL, totalQuestions INTEGER NOT NULL, correctCount INTEGER NOT NULL, scorePercent INTEGER NOT NULL, dateKey TEXT NOT NULL, createdAt INTEGER NOT NULL, attemptKey TEXT)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS xp_events (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, sourceKey TEXT NOT NULL, activityType TEXT NOT NULL, xpAmount INTEGER NOT NULL, dateKey TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS achievements (id TEXT PRIMARY KEY NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, badgeCategory TEXT NOT NULL, xpReward INTEGER NOT NULL, isUnlocked INTEGER NOT NULL, unlockedAt INTEGER)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS boss_results (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, bossId TEXT NOT NULL, title TEXT NOT NULL, scorePercent INTEGER NOT NULL, passed INTEGER NOT NULL, feedback TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS ai_conversation_turns (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, persona TEXT NOT NULL, scenario TEXT NOT NULL, userText TEXT NOT NULL, correctedSentence TEXT NOT NULL, whyBetter TEXT NOT NULL, hindiExplanation TEXT NOT NULL, gujaratiExplanation TEXT NOT NULL, alternatives TEXT NOT NULL, followUpQuestion TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_lessons_trackId ON lessons(trackId)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_vocabulary_categoryId ON vocabulary(categoryId)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_practice_logs_dateKey ON practice_logs(dateKey)")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_practice_logs_attemptKey ON practice_logs(attemptKey)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_quiz_results_dateKey ON quiz_results(dateKey)")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_quiz_results_attemptKey ON quiz_results(attemptKey)")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_xp_events_sourceKey ON xp_events(sourceKey)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS index_grammar_quizzes_grammarLessonId ON grammar_quizzes(grammarLessonId)")

                    db.execSQL("INSERT INTO practice_logs (activityType, title, dateKey, durationMinutes, scorePercent, feedbackSummary, createdAt, inputMode, attemptKey) VALUES ('LESSON', 'Legacy Lesson', '2026-12-01', 5, 100, 'Great', 1700000000000, 'SESSION', 'legacy_key_1')")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        FrameworkSQLiteOpenHelperFactory().create(config).apply {
            writableDatabase.close()
            close()
        }

        val migratedDb = Room.databaseBuilder(context, SpeakReadyDatabase::class.java, dbName)
            .addMigrations(
                SpeakReadyDatabase.MIGRATION_1_2,
                SpeakReadyDatabase.MIGRATION_2_3,
                SpeakReadyDatabase.MIGRATION_3_4,
                SpeakReadyDatabase.MIGRATION_4_5
            )
            .allowMainThreadQueries()
            .build()

        val writable = migratedDb.openHelper.writableDatabase
        assertTrue(hasIndex(writable, "skill_attempts", "index_skill_attempts_targetLanguageId"))
        assertTrue(hasIndex(writable, "skill_attempts", "index_skill_attempts_skillType"))
        assertTrue(hasIndex(writable, "skill_attempts", "index_skill_attempts_dateKey"))
        assertTrue(hasIndex(writable, "skill_attempts", "index_skill_attempts_attemptKey"))

        val repo = OfflineSpeakReadyRepository(migratedDb)
        repo.ensureSeeded()

        val logs = repo.observePracticeLogs().first()
        assertTrue(logs.any { it.title == "Legacy Lesson" })

        val profiles = repo.observeLanguageProfiles().first()
        assertEquals(10, profiles.size)

        repo.recordSkillAttempt(
            targetLanguageId = "es-ES",
            skillType = PracticeActivityType.READING,
            itemId = "read_es_1",
            title = "En la cafetería",
            scorePercent = 100,
            attemptKey = "read_es_1_test"
        )
        val updatedProfiles = repo.observeLanguageProfiles().first()
        val esXp = updatedProfiles.first { it.targetLanguageId == "es-ES" }.totalXp
        val jaXp = updatedProfiles.first { it.targetLanguageId == "ja-JP" }.totalXp
        assertTrue("Spanish profile XP should increase", esXp > 0)
        assertEquals("Japanese profile XP should stay isolated at 0", 0, jaXp)

        migratedDb.close()
        context.deleteDatabase(dbName)
    }

    private fun hasIndex(db: SupportSQLiteDatabase, table: String, indexName: String): Boolean {
        db.query("PRAGMA index_list($table)").use { cursor ->
            val nameIdx = cursor.getColumnIndex("name")
            while (cursor.moveToNext()) {
                if (nameIdx >= 0 && cursor.getString(nameIdx) == indexName) {
                    return true
                }
            }
        }
        return false
    }
}
