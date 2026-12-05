package com.example.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lessons",
    indices = [Index(value = ["trackId"])]
)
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
    val completedAt: Long? = null,
    val cefrLevel: String = "A1",
    val skillFocus: String = "SPEAKING"
)

@Entity(
    tableName = "vocabulary",
    indices = [Index(value = ["categoryId"])]
)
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
    val lastReviewedAt: Long? = null,
    val nextReviewAt: Long = 0L,
    val repetitionCount: Int = 0,
    val intervalDays: Int = 1,
    val easeFactor: Float = 2.5f,
    val cefrLevel: String = "A1",
    val skillFocus: String = "VOCABULARY"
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

@Entity(
    tableName = "grammar_quizzes",
    indices = [Index(value = ["grammarLessonId"])],
    foreignKeys = [
        ForeignKey(
            entity = GrammarLessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["grammarLessonId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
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

@Entity(
    tableName = "practice_logs",
    indices = [
        Index(value = ["dateKey"]),
        Index(value = ["attemptKey"], unique = true)
    ]
)
data class PracticeLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activityType: String,
    val title: String,
    val dateKey: String,
    val durationMinutes: Int,
    val scorePercent: Int? = null,
    val feedbackSummary: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val inputMode: String = "SESSION",
    val attemptKey: String? = null
)

@Entity(
    tableName = "quiz_results",
    indices = [
        Index(value = ["dateKey"]),
        Index(value = ["attemptKey"], unique = true)
    ]
)
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizTitle: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val scorePercent: Int,
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis(),
    val attemptKey: String? = null
)

@Entity(
    tableName = "xp_events",
    indices = [Index(value = ["sourceKey"], unique = true)]
)
data class XpEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceKey: String,
    val activityType: String,
    val xpAmount: Int,
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val badgeCategory: String,
    val xpReward: Int,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null
)

@Entity(tableName = "boss_results")
data class BossResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bossId: String,
    val title: String,
    val scorePercent: Int,
    val passed: Boolean,
    val feedback: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_conversation_turns")
data class AiConversationTurnEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val persona: String,
    val scenario: String,
    val userText: String,
    val correctedSentence: String,
    val whyBetter: String,
    val hindiExplanation: String,
    val gujaratiExplanation: String,
    val alternatives: String,
    val followUpQuestion: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "language_profiles")
data class LanguageProfileEntity(
    @PrimaryKey val targetLanguageId: String,
    val targetProficiency: String = "BEGINNER",
    val targetGoal: String = "EVERYDAY",
    val preferredVoiceName: String = "",
    val preferredVoiceLocale: String = "",
    val totalXp: Int = 0,
    val lessonsCompleted: Int = 0,
    val practiceCount: Int = 0,
    val lastActiveDateKey: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_models")
data class DownloadedModelEntity(
    @PrimaryKey val modelKey: String,
    val modelType: String,
    val bcp47Tag: String,
    val displayName: String,
    val status: String,
    val sizeMbHint: Int = 30,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "skill_attempts",
    indices = [
        Index(value = ["targetLanguageId"]),
        Index(value = ["skillType"]),
        Index(value = ["dateKey"]),
        Index(value = ["attemptKey"], unique = true)
    ]
)
data class SkillAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetLanguageId: String,
    val skillType: String,
    val itemId: String,
    val title: String,
    val scorePercent: Int,
    val userResponse: String = "",
    val feedbackSummary: String = "",
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis(),
    val attemptKey: String? = null
)

