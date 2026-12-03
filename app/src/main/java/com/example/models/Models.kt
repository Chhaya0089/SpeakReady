package com.example.models

import kotlinx.serialization.Serializable

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val bcp47Tag: String = code
) {
    ENGLISH("en", "English", "English", "en-US"),
    HINDI("hi", "Hindi", "हिन्दी", "hi-IN"),
    GUJARATI("gu", "Gujarati", "ગુજરાતી", "gu-IN")
    // Architecture scalable to ar, es, fr, de, pt, ja, ko, bn, mr, ta, te via Android resource locales & LocalizationUtils
}

enum class EnglishVariant(val bcp47Tag: String, val label: String, val badge: String) {
    INDIA("en-IN", "Indian English", "IN"),
    US("en-US", "US English", "US"),
    UK("en-GB", "UK English", "UK")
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

enum class AccentTheme(val label: String, val description: String) {
    INDIGO_VIOLET("Electric Indigo", "Deep indigo & electric violet"),
    MINT_TEAL("Fresh Mint", "Indigo paired with vibrant mint"),
    CORAL_SUNSET("Warm Coral", "Expressive coral highlight"),
    ROYAL_BLUE("Classic Navy", "Calm midnight navy & sky blue")
}

enum class UiExperienceMode(val label: String, val subtitle: String) {
    PLAY("Play Mode", "XP, quests, level badges & milestone celebrations"),
    FOCUS("Focus Mode", "One clear recommended activity at a time"),
    MINIMAL("Minimal Mode", "Calm, distraction-free learning layout")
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

enum class InterviewRound(val roundNumber: Int, val title: String, val subtitle: String) {
    INTRODUCTION(1, "Round 1: Introduction", "Warm-up & self-introduction"),
    BASIC_HR(2, "Round 2: Basic HR", "Strengths, goals & motivation"),
    COMMUNICATION(3, "Round 3: Communication", "Clarity & structured explanation"),
    SITUATIONAL(4, "Round 4: Situational", "Problem solving & teamwork"),
    PROFESSIONAL(5, "Round 5: Professional", "Leadership, salary & client handling")
}

enum class SpeakingMode(val id: String, val title: String, val description: String) {
    REPEAT_AFTER_ME("repeat", "Repeat After Me", "Shadow curated lessons word by word"),
    DAILY_CONVERSATION("daily", "Daily Conversations", "Real-life greetings, shops & calls"),
    FREE_SPEAKING("free", "Free Speaking", "Speak freely & review grammar clarity"),
    PRONUNCIATION_DRILL("pronunciation", "Clarity & Sound Drills", "Focus on commonly confused sounds"),
    INTERVIEW_ANSWERS("interview", "Interview Answers", "Practise crisp interview statements"),
    WORKPLACE_ENGLISH("workplace", "Workplace English", "Team standups, client updates & requests"),
    LISTENING_SPEAKING("listen_speak", "Listen & Speak", "Hear at adjustable speed then repeat"),
    TIMED_CHALLENGE("timed", "Timed Speaking", "Deliver a clear sentence within 30 seconds")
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
    CHALLENGE,
    BOSS_CHALLENGE,
    AI_COMPANION
}

enum class AvatarStyle(val id: String, val label: String, val requiredXp: Int) {
    EXPLORER("explorer", "Curious Explorer", 0),
    SCHOLAR("scholar", "Scholar Owl", 150),
    BOT("bot", "SpeakBot Companion", 350),
    MENTOR("mentor", "Career Mentor", 750)
}

enum class AvatarAccessory(val id: String, val label: String, val requiredAchievements: Int) {
    NONE("none", "Classic Clean", 0),
    GLASSES("glasses", "Focus Glasses", 1),
    HEADSET("headset", "Coach Headset", 3),
    CROWN("crown", "Milestone Crest", 6)
}

enum class AvatarBackground(val id: String, val label: String, val requiredStreakDays: Int) {
    INDIGO("indigo", "Midnight Indigo", 0),
    MINT("mint", "Fresh Mint", 2),
    VIOLET("violet", "Electric Aura", 5),
    GOLD("gold", "Sunrise Gold", 7)
}

data class AvatarConfig(
    val style: AvatarStyle = AvatarStyle.EXPLORER,
    val accessory: AvatarAccessory = AvatarAccessory.NONE,
    val background: AvatarBackground = AvatarBackground.INDIGO
)

enum class AiPersona(val id: String, val label: String, val instructionHint: String) {
    FRIENDLY("friendly", "Friendly Conversation", "Warm, patient peer encouraging natural everyday speech."),
    PROFESSIONAL("professional", "Professional Coaching", "Crisp workplace mentor refining clarity and politeness."),
    INTERVIEW("interview", "Interview Practice", "Supportive hiring coach guiding STAR structure."),
    BEGINNER("beginner", "Beginner Teaching", "Very simple English words with encouraging Hindi/Gujarati support."),
    ADVANCED("advanced", "Advanced Conversation", "Refines nuance, idiomatic phrasing, and executive tone.")
}

enum class AiScenario(val id: String, val label: String, val starterPrompt: String) {
    EVERYDAY("everyday", "Everyday Conversation", "Hi! How has your day been going so far? Tell me one thing you did today."),
    PROFESSIONAL("professional", "Professional English", "Good morning! Could you give me a quick update on what you are working on this week?"),
    INTERVIEW("interview", "Interview Scenario", "Welcome! Please introduce yourself in 3-4 clear sentences as if we just started an interview."),
    WORKPLACE("workplace", "Workplace Communication", "Hi teammate, we need to reschedule tomorrow's client call. How would you explain this politely?"),
    TRAVEL("travel", "Travel & Commute", "Excuse me, welcome to the hotel desk. How can I help you with your check-in today?"),
    CUSTOMER("customer", "Customer Interaction", "Hello! A customer is worried about a delayed delivery. How would you reassure them?")
}

@Serializable
data class AiTurnFeedback(
    val userSaid: String,
    val correctedSentence: String,
    val whyBetter: String,
    val hindiExplanation: String,
    val gujaratiExplanation: String,
    val alternatives: List<String>,
    val followUpQuestion: String
)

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
    val extraWords: List<String> = emptyList(),
    val grammarTip: String = "",
    val naturalAlternative: String = "",
    val suggestions: List<String> = emptyList()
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

data class XpLevelInfo(
    val totalXp: Int,
    val levelIndex: Int,
    val levelTitle: String,
    val currentLevelMinXp: Int,
    val nextLevelXp: Int,
    val progressFraction: Float
)

data class DailyQuest(
    val id: String,
    val title: String,
    val subtitle: String,
    val currentCount: Int,
    val targetCount: Int,
    val xpReward: Int,
    val actionRouteKey: String
) {
    val isCompleted: Boolean get() = currentCount >= targetCount
}

data class WeeklyChallenge(
    val id: String,
    val title: String,
    val subtitle: String,
    val currentCount: Int,
    val targetCount: Int,
    val xpReward: Int
) {
    val isCompleted: Boolean get() = currentCount >= targetCount
}

data class LearningRecommendation(
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val difficultyLabel: String,
    val targetType: String,
    val targetId: String = ""
)

data class SkillMasteryBreakdown(
    val speakingMatchPercent: Int,
    val grammarQuizPercent: Int,
    val vocabularyMasteryPercent: Int,
    val interviewReadinessPercent: Int,
    val lessonCompletionPercent: Int
)

data class BossQuestion(
    val id: String,
    val prompt: String,
    val type: String, // "quiz" or "speak"
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val expectedSentence: String = "",
    val explanation: String = ""
)

data class BossChallengeSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val trackId: String,
    val xpReward: Int,
    val passingPercent: Int,
    val questions: List<BossQuestion>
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
    val accentTheme: AccentTheme = AccentTheme.INDIGO_VIOLET,
    val uiExperienceMode: UiExperienceMode = UiExperienceMode.PLAY,
    val reducedMotion: Boolean = false,
    val textSize: TextSizePreference = TextSizePreference.STANDARD,
    val speechSpeed: Float = 0.95f,
    val soundEffectsEnabled: Boolean = true,
    val restDayRecoveryEnabled: Boolean = true,
    val avatarConfig: AvatarConfig = AvatarConfig(),
    val aiCoachConsentGranted: Boolean = false,
    val aiCoachDailyQuotaUsed: Int = 0,
    val aiCoachQuotaDate: String = "",
    val englishVariant: EnglishVariant = EnglishVariant.INDIA,
    val useDynamicColor: Boolean = false
)

data class ProgressSummary(
    val totalLessonsCompleted: Int = 0,
    val totalPracticeSessions: Int = 0,
    val totalVocabularyLearned: Int = 0,
    val dueSpacedRepetitionCount: Int = 0,
    val favoriteVocabularyCount: Int = 0,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val weeklyStreakDays: Int = 0,
    val restDayShieldUsed: Boolean = false,
    val restDayShieldAvailable: Boolean = true,
    val weekDayCompletion: List<Pair<String, Boolean>> = emptyList(),
    val todayMinutes: Int = 0,
    val dailyGoalMinutes: Int = 10,
    val weeklyMinutes: List<Pair<String, Int>> = emptyList(),
    val monthlyActiveDays: Int = 0,
    val averageQuizScore: Int = 0,
    val interviewSessionsCount: Int = 0,
    val speakingSessionsCount: Int = 0
)
