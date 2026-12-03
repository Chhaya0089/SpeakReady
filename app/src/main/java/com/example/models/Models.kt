package com.example.models

import kotlinx.serialization.Serializable

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String) {
    ENGLISH("en", "English", "English"),
    HINDI("hi", "Hindi", "हिन्दी"),
    GUJARATI("gu", "Gujarati", "ગુજરાતી")
    // Architecture ready for BENGALI, MARATHI, TAMIL, TELUGU in future releases
}

enum class ProficiencyLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class LearningObjective(val id: String, val label: String) {
    EVERYDAY("everyday", "Improve everyday English"),
    INTERVIEWS("interviews", "Prepare for job interviews"),
    WORKPLACE("workplace", "Improve workplace English"),
    CONFIDENCE("confidence", "Improve speaking confidence"),
    VOCAB_GRAMMAR("vocab_grammar", "Improve vocabulary and grammar")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class TextSizePreference(val label: String, val scale: Float) {
    COMPACT("Small", 0.92f),
    STANDARD("Standard", 1.0f),
    LARGE("Large", 1.12f),
    EXTRA_LARGE("Extra Large", 1.24f)
}

enum class ReminderFrequency(val label: String, val intervalDays: Long) {
    DAILY("Every day", 1L),
    WEEKDAYS("Weekdays (Mon-Fri)", 1L),
    ALTERNATE("Every 2 days", 2L)
}

enum class LearningTrack(val id: String, val title: String, val subtitle: String, val level: String) {
    BASICS("basics", "English Basics", "Greetings, sentences & core verbs", "Beginner"),
    DAILY_CONVERSATION("daily", "Daily Conversation", "Shopping, travel & phone calls", "Beginner"),
    JOB_INTERVIEW("interview", "Job Interview English", "HR answers, goals & salary talk", "Intermediate"),
    WORKPLACE("workplace", "Workplace English", "Meetings, emails & team updates", "Intermediate"),
    CUSTOMER_SALES("customer", "Customer Service & Sales", "Support, complaints & pitching", "Intermediate"),
    ADVANCED("advanced", "Advanced Communication", "Presentations, negotiation & leadership", "Advanced")
}

enum class VocabCategory(val id: String, val label: String) {
    EVERYDAY("everyday", "Everyday English"),
    BUSINESS("business", "Business English"),
    INTERVIEW("interview", "Interview English"),
    OFFICE("office", "Office English"),
    PROFESSIONAL("professional", "Professional English")
}

enum class InterviewCategory(val id: String, val label: String) {
    HR("hr", "HR Interview"),
    FRESHER("fresher", "Fresher Interview"),
    TECHNICAL("technical", "Technical Communication"),
    CUSTOMER_SERVICE("customer_service", "Customer Service"),
    SALES("sales", "Sales Interview"),
    MANAGEMENT("management", "Management Interview"),
    GENERAL("general", "General Professional")
}

enum class QuizFormat {
    MULTIPLE_CHOICE,
    FILL_BLANK,
    ARRANGE_SENTENCE,
    CORRECT_MISTAKE,
    BEST_RESPONSE
}

enum class PracticeActivityType {
    LESSON,
    SPEAKING,
    INTERVIEW,
    ROLEPLAY,
    GRAMMAR_QUIZ,
    VOCAB_REVISION,
    CHALLENGE
}

@Serializable
data class RoleplayStep(
    val stepIndex: Int,
    val speakerName: String,
    val promptEnglish: String,
    val promptHindi: String,
    val promptGujarati: String,
    val suggestedResponses: List<String>,
    val betterAlternative: String,
    val vocabularyTip: String
)

@Serializable
data class RoleplayScenario(
    val id: String,
    val title: String,
    val roleContext: String,
    val difficulty: String,
    val hindiSummary: String,
    val gujaratiSummary: String,
    val steps: List<RoleplayStep>
)

data class SpeakingComparisonResult(
    val expected: String,
    val spoken: String,
    val matchedWordsCount: Int,
    val totalExpectedWords: Int,
    val wordOverlapPercent: Int,
    val missingWords: List<String>,
    val suggestions: List<String>
)

data class InterviewEvaluation(
    val relevanceScore: Int,
    val completenessScore: Int,
    val grammarScore: Int,
    val vocabularyScore: Int,
    val clarityScore: Int,
    val professionalToneScore: Int,
    val overallScore: Int,
    val strengths: List<String>,
    val improvements: List<String>
)

data class UserSettingsState(
    val onboardingCompleted: Boolean = false,
    val userName: String = "Learner",
    val nativeLanguage: AppLanguage = AppLanguage.ENGLISH,
    val proficiencyLevel: ProficiencyLevel = ProficiencyLevel.BEGINNER,
    val learningObjective: LearningObjective = LearningObjective.EVERYDAY,
    val dailyGoalMinutes: Int = 10,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val reminderFrequency: ReminderFrequency = ReminderFrequency.DAILY,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val textSize: TextSizePreference = TextSizePreference.STANDARD,
    val speechSpeed: Float = 0.95f,
    val soundEffectsEnabled: Boolean = true,
    val aiCoachConsentGranted: Boolean = false,
    val aiCoachDailyQuotaUsed: Int = 0,
    val aiCoachQuotaDate: String = ""
)

data class ProgressSummary(
    val totalLessonsCompleted: Int = 0,
    val totalPracticeSessions: Int = 0,
    val totalVocabularyLearned: Int = 0,
    val favoriteVocabularyCount: Int = 0,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val todayMinutes: Int = 0,
    val dailyGoalMinutes: Int = 10,
    val weeklyMinutes: List<Pair<String, Int>> = emptyList(),
    val monthlyActiveDays: Int = 0,
    val averageQuizScore: Int = 0,
    val interviewSessionsCount: Int = 0
)
