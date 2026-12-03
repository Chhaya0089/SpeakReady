package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val trackId: String,
    val orderInTrack: Int,
    val title: String,
    val objective: String,
    val englishSentence: String,
    val hindiTranslation: String,
    val gujaratiTranslation: String,
    val explanation: String,
    val conversationSpeakerA: String,
    val conversationSpeakerB: String,
    val practicePrompt: String,
    val quizQuestion: String,
    val quizOptionA: String,
    val quizOptionB: String,
    val quizOptionC: String,
    val quizOptionD: String,
    val quizCorrectIndex: Int,
    val quizExplanation: String,
    val estimatedMinutes: Int = 4,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

@Entity(tableName = "vocabulary")
data class VocabularyEntity(
    @PrimaryKey val id: String,
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meaning: String,
    val hindiTranslation: String,
    val gujaratiTranslation: String,
    val exampleSentence: String,
    val synonyms: String,
    val relatedWords: String,
    val categoryId: String,
    val isFavorite: Boolean = false,
    val isLearned: Boolean = false,
    val difficultyScore: Int = 0,
    val lastReviewedAt: Long? = null
)

@Entity(tableName = "saved_sentences")
data class SavedSentenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val englishText: String,
    val hindiNote: String = "",
    val gujaratiNote: String = "",
    val sourceLabel: String = "Speaking Practice",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "interview_questions")
data class InterviewQuestionEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val question: String,
    val hindiExplanation: String,
    val gujaratiExplanation: String,
    val exampleAnswer: String,
    val keyVocabulary: String,
    val improvementTips: String,
    val practiceCount: Int = 0,
    val bestScore: Int = 0,
    val lastPracticedAt: Long? = null
)

@Entity(tableName = "grammar_lessons")
data class GrammarLessonEntity(
    @PrimaryKey val id: String,
    val topicTitle: String,
    val summaryEnglish: String,
    val summaryHindi: String,
    val summaryGujarati: String,
    val keyRule: String,
    val correctExample: String,
    val commonMistake: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "grammar_quizzes")
data class GrammarQuizEntity(
    @PrimaryKey val id: String,
    val grammarLessonId: String,
    val format: String,
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String,
    val explanation: String
)

@Entity(tableName = "challenge_days")
data class ChallengeDayEntity(
    @PrimaryKey val dayNumber: Int,
    val title: String,
    val lessonTopic: String,
    val lessonSentence: String,
    val vocabWord: String,
    val vocabMeaning: String,
    val speakingPrompt: String,
    val grammarTip: String,
    val quizQuestion: String,
    val quizOptionA: String,
    val quizOptionB: String,
    val quizOptionC: String,
    val quizCorrectIndex: Int,
    val quizExplanation: String,
    val rewardBadge: String,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

@Entity(tableName = "practice_logs")
data class PracticeLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activityType: String,
    val title: String,
    val dateKey: String,
    val durationMinutes: Int,
    val scorePercent: Int? = null,
    val feedbackSummary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizTitle: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val scorePercent: Int,
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis()
)
