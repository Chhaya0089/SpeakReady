package com.example

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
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
            .addMigrations(SpeakReadyDatabase.MIGRATION_1_2, SpeakReadyDatabase.MIGRATION_2_3)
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
        Unit
    }

    @Test
    fun `transaction rolls back atomically on failure and repository resets all user progress`() = runBlocking {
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
