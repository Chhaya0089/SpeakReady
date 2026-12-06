package com.example.domain

import com.example.database.AchievementEntity
import com.example.database.BossResultEntity
import com.example.database.ChallengeDayEntity
import com.example.database.GrammarLessonEntity
import com.example.database.LessonEntity
import com.example.database.PracticeLogEntity
import com.example.database.VocabularyEntity
import com.example.database.XpEventEntity
import com.example.models.AvatarAccessory
import com.example.models.AvatarBackground
import com.example.models.AvatarStyle
import com.example.models.DailyQuest
import com.example.models.PracticeActivityType
import com.example.models.ProgressSummary
import com.example.models.SpeechInputMode
import com.example.models.WeeklyChallenge
import com.example.models.XpLevelInfo

object GamificationEngine {

    const val XP_VOCAB_REVIEW = 10
    const val XP_LESSON = 15
    const val XP_GRAMMAR = 20
    const val XP_SPEAKING = 25
    const val XP_INTERVIEW = 35
    const val XP_BOSS = 60
    const val XP_QUEST_BONUS = 20
    const val XP_AI_TURN = 15
    const val XP_READING = 20
    const val XP_WRITING = 25
    const val XP_LISTENING = 20
    const val XP_ARCADE_GAME = 20

    fun dailyCapFor(activityType: PracticeActivityType): Int = when (activityType) {
        PracticeActivityType.VOCAB_REVISION -> 12
        PracticeActivityType.SPEAKING -> 10
        PracticeActivityType.INTERVIEW -> 8
        PracticeActivityType.LESSON -> 15
        PracticeActivityType.GRAMMAR_QUIZ -> 10
        PracticeActivityType.ROLEPLAY -> 6
        PracticeActivityType.CHALLENGE -> 5
        PracticeActivityType.BOSS_CHALLENGE -> 5
        PracticeActivityType.AI_COMPANION -> 15
        PracticeActivityType.READING -> 10
        PracticeActivityType.WRITING -> 10
        PracticeActivityType.LISTENING -> 10
        PracticeActivityType.ARCADE_GAME -> 8
    }

    private data class LevelTier(val minXp: Int, val title: String)

    private val levelTiers = listOf(
        LevelTier(0, "Starter Explorer"),
        LevelTier(100, "Daily Learner"),
        LevelTier(250, "Sentence Builder"),
        LevelTier(450, "Active Speaker"),
        LevelTier(750, "Workplace Communicator"),
        LevelTier(1150, "Interview Challenger"),
        LevelTier(1650, "Confident Speaker"),
        LevelTier(2300, "Global Communicator")
    )

    fun computeLevelInfo(totalXp: Int): XpLevelInfo {
        val safeXp = totalXp.coerceAtLeast(0)
        var currentIndex = 0
        for (i in levelTiers.indices) {
            if (safeXp >= levelTiers[i].minXp) {
                currentIndex = i
            } else {
                break
            }
        }
        val currentMin = levelTiers[currentIndex].minXp
        val nextXp = levelTiers.getOrNull(currentIndex + 1)?.minXp ?: (currentMin + 500)
        val span = (nextXp - currentMin).coerceAtLeast(1)
        val fraction = if (currentIndex == levelTiers.lastIndex) {
            1f
        } else {
            ((safeXp - currentMin).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
        return XpLevelInfo(
            totalXp = safeXp,
            levelIndex = currentIndex + 1,
            levelTitle = levelTiers[currentIndex].title,
            currentLevelMinXp = currentMin,
            nextLevelXp = nextXp,
            progressFraction = fraction
        )
    }

    fun seedAchievements(): List<AchievementEntity> = listOf(
        AchievementEntity("first_lesson", "First Step", "Complete your first micro-lesson", "Lessons", 25),
        AchievementEntity("streak_3", "3-Day Momentum", "Build a 3-day learning streak", "Consistency", 35),
        AchievementEntity("streak_7", "Weekly Champion", "Reach a 7-day learning streak", "Consistency", 60),
        AchievementEntity("vocab_15", "Word Collector", "Mark 15 vocabulary words as known", "Vocabulary", 30),
        AchievementEntity("vocab_50", "Lexicon Builder", "Mark 50 vocabulary words as known", "Vocabulary", 70),
        AchievementEntity("speaking_5", "Voice Rising", "Complete 5 speaking exercises", "Speaking", 40),
        AchievementEntity("interview_3", "Interview Explorer", "Complete 3 interview practice sessions", "Career", 45),
        AchievementEntity("grammar_3", "Grammar Explorer", "Complete 3 grammar modules", "Grammar", 35),
        AchievementEntity("challenge_5", "Challenge Starter", "Complete 5 days of 30-Day Plan", "Challenge", 40),
        AchievementEntity("boss_first", "Checkpoint Conqueror", "Pass your first Track Checkpoint", "Milestones", 75),
        AchievementEntity("ai_starter", "AI Conversationalist", "Practise a turn with AI Companion", "Speaking", 30),
        AchievementEntity("xp_500", "Halfway Hero", "Earn 500 total practice XP", "Growth", 50)
    )

    fun evaluateUnlockableAchievementIds(
        existingAchievements: List<AchievementEntity>,
        progress: ProgressSummary,
        grammarLessons: List<GrammarLessonEntity>,
        challengeDays: List<ChallengeDayEntity>,
        bossResults: List<BossResultEntity>,
        aiTurnCount: Int,
        totalXp: Int
    ): List<String> {
        val unlockedAlready = existingAchievements.filter { it.isUnlocked }.map { it.id }.toSet()
        val grammarDone = grammarLessons.count { it.isCompleted }
        val challengeDone = challengeDays.count { it.isCompleted }
        val passedBosses = bossResults.count { it.passed }

        val candidates = buildList {
            if (progress.totalLessonsCompleted >= 1) add("first_lesson")
            if (progress.longestStreakDays >= 3 || progress.currentStreakDays >= 3) add("streak_3")
            if (progress.longestStreakDays >= 7 || progress.currentStreakDays >= 7) add("streak_7")
            if (progress.totalVocabularyLearned >= 15) add("vocab_15")
            if (progress.totalVocabularyLearned >= 50) add("vocab_50")
            if (progress.speakingSessionsCount >= 5) add("speaking_5")
            if (progress.interviewSessionsCount >= 3) add("interview_3")
            if (grammarDone >= 3) add("grammar_3")
            if (challengeDone >= 5) add("challenge_5")
            if (passedBosses >= 1) add("boss_first")
            if (aiTurnCount >= 1) add("ai_starter")
            if (totalXp >= 500) add("xp_500")
        }
        return candidates.filter { it !in unlockedAlready }
    }

    /**
     * "Speak 2 Sentences Aloud" requires finalised voice-recognised utterances
     * (`PracticeActivityType.SPEAKING` with `inputMode == SpeechInputMode.VOICE_FINAL`).
     * Typed AI chats, partial STT transcripts, and typed speaking drills never inflate aloud progress.
     */
    fun buildDailyQuests(
        todayLogs: List<PracticeLogEntity>,
        todayKey: String
    ): List<DailyQuest> {
        val logsToday = todayLogs.filter { it.dateKey == todayKey }
        val spokenAloudCount = logsToday.count {
            it.activityType == PracticeActivityType.SPEAKING.name &&
                it.inputMode == SpeechInputMode.VOICE_FINAL.name
        }
        val vocabCount = logsToday.count { it.activityType == PracticeActivityType.VOCAB_REVISION.name }
        val lessonOrGrammarCount = logsToday.count {
            it.activityType == PracticeActivityType.LESSON.name ||
                it.activityType == PracticeActivityType.GRAMMAR_QUIZ.name
        }
        val interviewOrBossCount = logsToday.count {
            it.activityType == PracticeActivityType.INTERVIEW.name ||
                it.activityType == PracticeActivityType.BOSS_CHALLENGE.name
        }

        return listOf(
            DailyQuest(
                id = "quest_speak_2",
                title = "Speak 2 Sentences Aloud",
                subtitle = "Finalised voice turns in Speaking Practice (typing excluded)",
                currentCount = spokenAloudCount.coerceAtMost(2),
                targetCount = 2,
                xpReward = XP_QUEST_BONUS,
                actionRouteKey = "speak"
            ),
            DailyQuest(
                id = "quest_vocab_3",
                title = "Review 3 Vocabulary Words",
                subtitle = "Smart spaced-review cards",
                currentCount = vocabCount.coerceAtMost(3),
                targetCount = 3,
                xpReward = XP_QUEST_BONUS,
                actionRouteKey = "vocabulary"
            ),
            DailyQuest(
                id = "quest_lesson_1",
                title = "Complete 1 Lesson or Quiz",
                subtitle = "Keep your Journey Map moving forward",
                currentCount = lessonOrGrammarCount.coerceAtMost(1),
                targetCount = 1,
                xpReward = XP_QUEST_BONUS,
                actionRouteKey = "learn"
            ),
            DailyQuest(
                id = "quest_career_1",
                title = "1 Career Answer or Checkpoint",
                subtitle = "Build workplace & interview confidence",
                currentCount = interviewOrBossCount.coerceAtMost(1),
                targetCount = 1,
                xpReward = XP_QUEST_BONUS,
                actionRouteKey = "interview"
            )
        )
    }

    fun buildWeeklyChallenges(
        allLogs: List<PracticeLogEntity>,
        weekDayKeys: List<String>,
        lessons: List<LessonEntity>,
        vocab: List<VocabularyEntity>,
        bossResults: List<BossResultEntity>
    ): List<WeeklyChallenge> {
        val weekSet = weekDayKeys.toSet()
        val weekLogs = allLogs.filter { it.dateKey in weekSet }
        val activeDaysThisWeek = weekLogs.map { it.dateKey }.toSet().size
        val weekSpeaking = weekLogs.count {
            it.activityType == PracticeActivityType.SPEAKING.name ||
                it.activityType == PracticeActivityType.INTERVIEW.name ||
                it.activityType == PracticeActivityType.ROLEPLAY.name
        }
        val weekMinutes = weekLogs.sumOf { it.durationMinutes }
        val passedBosses = bossResults.count { it.passed }

        return listOf(
            WeeklyChallenge(
                id = "wk_active_days",
                title = "5 Active Days This Week",
                subtitle = "10 minutes a day builds steady habits",
                currentCount = activeDaysThisWeek.coerceAtMost(5),
                targetCount = 5,
                xpReward = 50
            ),
            WeeklyChallenge(
                id = "wk_speaking_7",
                title = "7 Communication Sessions",
                subtitle = "Speaking Arena, Interview, or Roleplay",
                currentCount = weekSpeaking.coerceAtMost(7),
                targetCount = 7,
                xpReward = 45
            ),
            WeeklyChallenge(
                id = "wk_minutes_45",
                title = "45 Weekly Learning Minutes",
                subtitle = "Any combination of lessons & revision",
                currentCount = weekMinutes.coerceAtMost(45),
                targetCount = 45,
                xpReward = 40
            ),
            WeeklyChallenge(
                id = "wk_boss_1",
                title = "Pass 1 Track Checkpoint",
                subtitle = "Check recall in a mixed Boss Checkpoint",
                currentCount = passedBosses.coerceAtMost(1),
                targetCount = 1,
                xpReward = 60
            )
        )
    }

    fun isStyleUnlocked(style: AvatarStyle, totalXp: Int): Boolean = totalXp >= style.requiredXp
    fun isAccessoryUnlocked(accessory: AvatarAccessory, unlockedAchievementsCount: Int): Boolean =
        unlockedAchievementsCount >= accessory.requiredAchievements

    fun isBackgroundUnlocked(background: AvatarBackground, longestStreakDays: Int): Boolean =
        longestStreakDays >= background.requiredStreakDays

    fun sumXp(events: List<XpEventEntity>): Int = events.sumOf { it.xpAmount }
}
