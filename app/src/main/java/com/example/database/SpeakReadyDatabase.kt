package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
        QuizResultEntity::class
    ],
    version = 1,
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

    companion object {
        @Volatile
        private var INSTANCE: SpeakReadyDatabase? = null

        fun getInstance(context: Context): SpeakReadyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SpeakReadyDatabase::class.java,
                    "speakready_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
