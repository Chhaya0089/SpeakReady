package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.SpeakReadyBannerAd
import com.example.database.LessonEntity
import com.example.database.VocabularyEntity
import com.example.localization.AppLocalizations
import com.example.models.AppLanguage
import com.example.models.LearningObjective
import com.example.models.UiExperienceMode
import com.example.ui.CelebrationBanner
import com.example.ui.MainDashboardState
import com.example.ui.components.AvatarBadgeView
import com.example.ui.components.CelebrationToastCard
import com.example.ui.components.GoalRingIndicator
import com.example.ui.components.StreakBadgePill
import com.example.ui.components.WeeklyStreakStrip
import com.example.ui.theme.DeepIndigoPrimary
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.FreshMint
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SuccessGreen
import java.util.Calendar

@Composable
fun HomeScreen(
    state: MainDashboardState,
    celebrationBanner: CelebrationBanner? = null,
    onDismissCelebration: () -> Unit = {},
    onContinueLesson: (String) -> Unit,
    onOpenSpeakTab: () -> Unit,
    onOpenLearnTab: () -> Unit = {},
    onOpenInterview: () -> Unit,
    onOpenRoleplay: () -> Unit,
    onOpenChallenge: () -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenGrammar: () -> Unit = {},
    onOpenAiCompanion: () -> Unit = {},
    onOpenBossChallenge: () -> Unit = {},
    onOpenAvatarStudio: () -> Unit = {},
    onSpeakText: (String) -> Unit,
    onToggleFavoriteWord: (VocabularyEntity) -> Unit
) {
    val strings = AppLocalizations.forLanguage(state.settings.nativeLanguage)
    val uiMode = state.settings.uiExperienceMode
    val greeting = remember(strings) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> strings.greetingMorning
            hour < 17 -> strings.greetingAfternoon
            else -> strings.greetingEvening
        }
    }

    val nextLesson = remember(state.lessons, state.settings.learningObjective) {
        val preferredTrack = when (state.settings.learningObjective) {
            LearningObjective.INTERVIEWS -> "interview"
            LearningObjective.WORKPLACE -> "workplace"
            LearningObjective.EVERYDAY -> "daily"
            else -> "basics"
        }
        state.lessons.firstOrNull { !it.isCompleted && it.trackId == preferredTrack }
            ?: state.lessons.firstOrNull { !it.isCompleted }
            ?: state.lessons.firstOrNull()
    }

    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyWord = remember(state.vocabulary, dayOfYear) {
        if (state.vocabulary.isEmpty()) null else state.vocabulary[dayOfYear % state.vocabulary.size]
    }
    val dailyChallenge = remember(state.challengeDays) {
        state.challengeDays.firstOrNull { !it.isCompleted } ?: state.challengeDays.firstOrNull()
    }
    val recommendedLessons = remember(state.lessons) {
        state.lessons.filter { !it.isCompleted }.take(5)
    }
    val recentCompleted = remember(state.lessons) {
        state.lessons.filter { it.isCompleted }.sortedByDescending { it.completedAt ?: 0L }.take(3)
    }

    val goalMinutes = state.progress.dailyGoalMinutes.coerceAtLeast(5)
    val todayMinutes = state.progress.todayMinutes
    val goalProgress = (todayMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("home_lazy_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Reward toast banner
        if (celebrationBanner != null && uiMode == UiExperienceMode.PLAY) {
            item {
                CelebrationToastCard(
                    banner = celebrationBanner,
                    onDismiss = onDismissCelebration
                )
            }
        }

        // Top Greeting + Avatar + Level + Streak + XP
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    AvatarBadgeView(
                        avatarConfig = state.settings.avatarConfig,
                        size = 46.dp,
                        onClick = onOpenAvatarStudio
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OfflinePin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (uiMode == UiExperienceMode.PLAY) {
                                    "Lvl ${state.xpLevel.levelIndex} • ${state.xpLevel.totalXp} XP"
                                } else {
                                    strings.offlineReadyBadge
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "$greeting, ${state.settings.userName}!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                StreakBadgePill(
                    streakDays = state.progress.currentStreakDays,
                    label = strings.streakLabel
                )
            }
        }

        // Primary Hero Card — Continue Journey + Daily Goal Ring
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DeepIndigoPrimary, MidnightNavy, Color(0xFF311B6B))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        color = ElectricViolet.copy(alpha = 0.25f),
                        radius = size.minDimension * 0.56f,
                        center = Offset(size.width * 0.9f, size.height * 0.16f)
                    )
                    drawCircle(
                        color = FreshMint.copy(alpha = 0.14f),
                        radius = size.minDimension * 0.38f,
                        center = Offset(size.width * 0.12f, size.height * 0.95f)
                    )
                }
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.dailyGoalFor(goalMinutes),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$todayMinutes / $goalMinutes mins today • ${state.progress.totalLessonsCompleted}/${state.lessons.size} lessons",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            if (nextLesson != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Up next: ${nextLesson.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFA7F3D0),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        GoalRingIndicator(
                            progress = goalProgress,
                            centerText = "${todayMinutes}m",
                            subText = "of ${goalMinutes}m",
                            reducedMotion = state.settings.reducedMotion
                        )
                    }

                    Button(
                        onClick = { nextLesson?.let { onContinueLesson(it.id) } },
                        enabled = nextLesson != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("home_continue_learning_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FreshMint,
                            contentColor = Color(0xFF022C22)
                        )
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.continueLearning, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Weekly Streak Strip (Play & Focus modes)
        if (uiMode != UiExperienceMode.MINIMAL && state.progress.weekDayCompletion.isNotEmpty()) {
            item {
                WeeklyStreakStrip(
                    weekDayCompletion = state.progress.weekDayCompletion,
                    restDayShieldAvailable = state.progress.restDayShieldAvailable,
                    restDayShieldUsed = state.progress.restDayShieldUsed
                )
            }
        }

        // Adaptive "Your Next Best Activity" Smart Recommender
        state.recommendation?.let { rec ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_next_best_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.nextBestActivityTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = rec.difficultyLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = rec.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = rec.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                when (rec.targetType) {
                                    "vocabulary" -> onOpenVocabulary()
                                    "speak" -> onOpenSpeakTab()
                                    "grammar" -> onOpenGrammar()
                                    "interview" -> onOpenInterview()
                                    "boss" -> onOpenBossChallenge()
                                    "lesson" -> if (rec.targetId.isNotBlank()) onContinueLesson(rec.targetId) else onOpenLearnTab()
                                    else -> onOpenRoleplay()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(rec.ctaLabel)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Play Mode Daily Quests
        if (uiMode == UiExperienceMode.PLAY && state.dailyQuests.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.dailyQuestsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.dailyQuests, key = { it.id }) { quest ->
                            Card(
                                modifier = Modifier
                                    .width(220.dp)
                                    .clickable {
                                        when (quest.actionRouteKey) {
                                            "speak" -> onOpenSpeakTab()
                                            "vocabulary" -> onOpenVocabulary()
                                            "interview" -> onOpenInterview()
                                            else -> onOpenLearnTab()
                                        }
                                    },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (quest.isCompleted) {
                                        SuccessGreen.copy(alpha = 0.13f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (quest.isCompleted) SuccessGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (quest.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (quest.isCompleted) SuccessGreen else MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "+${quest.xpReward} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ElectricViolet
                                        )
                                    }
                                    Text(
                                        text = quest.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    LinearProgressIndicator(
                                        progress = { (quest.currentCount.toFloat() / quest.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                    )
                                    Text(
                                        text = "${quest.currentCount}/${quest.targetCount} • ${quest.subtitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Practice Tools Grid (available in all modes cleanly)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Quick Practice Arena",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolTile(
                        title = "Speaking Arena",
                        subtitle = "8 modes & live wave",
                        icon = Icons.Filled.Mic,
                        onClick = onOpenSpeakTab,
                        modifier = Modifier.weight(1f).testTag("home_tool_speak")
                    )
                    QuickToolTile(
                        title = "Career Interview",
                        subtitle = "${state.interviewQuestions.size} Q&A rounds",
                        icon = Icons.Filled.WorkOutline,
                        onClick = onOpenInterview,
                        modifier = Modifier.weight(1f).testTag("home_tool_interview")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolTile(
                        title = "Office Roleplay",
                        subtitle = "${state.roleplayScenarios.size} real dialogues",
                        icon = Icons.Filled.BusinessCenter,
                        onClick = onOpenRoleplay,
                        modifier = Modifier.weight(1f).testTag("home_tool_roleplay")
                    )
                    QuickToolTile(
                        title = "30-Day Plan",
                        subtitle = "${state.challengeDays.count { it.isCompleted }}/30 days done",
                        icon = Icons.Filled.CalendarMonth,
                        onClick = onOpenChallenge,
                        modifier = Modifier.weight(1f).testTag("home_tool_challenge")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolTile(
                        title = "Vocabulary",
                        subtitle = if (state.progress.dueSpacedRepetitionCount > 0) {
                            "${state.progress.dueSpacedRepetitionCount} due • ${state.vocabulary.size} total"
                        } else {
                            "${state.vocabulary.size} smart words"
                        },
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        onClick = onOpenVocabulary,
                        modifier = Modifier.weight(1f).testTag("home_tool_vocab")
                    )
                    QuickToolTile(
                        title = "Grammar & Quiz",
                        subtitle = "${state.grammarLessons.size} core topics",
                        icon = Icons.Filled.Spellcheck,
                        onClick = onOpenGrammar,
                        modifier = Modifier.weight(1f).testTag("home_tool_grammar")
                    )
                }
                if (uiMode != UiExperienceMode.MINIMAL) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickToolTile(
                            title = "AI Coach Chat",
                            subtitle = "Optional Gemini feedback",
                            icon = Icons.Filled.AutoAwesome,
                            onClick = onOpenAiCompanion,
                            modifier = Modifier.weight(1f).testTag("home_tool_ai")
                        )
                        QuickToolTile(
                            title = "Boss Challenges",
                            subtitle = "${state.bossResults.count { it.passed }}/${state.bossChallenges.size} passed",
                            icon = Icons.Filled.EmojiEvents,
                            onClick = onOpenBossChallenge,
                            modifier = Modifier.weight(1f).testTag("home_tool_boss")
                        )
                    }
                }
            }
        }

        // Daily Word Card
        if (dailyWord != null && uiMode != UiExperienceMode.MINIMAL) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = strings.dailyWordTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Row {
                                IconButton(onClick = { onSpeakText("${dailyWord.word}. ${dailyWord.exampleSentence}") }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to word")
                                }
                                IconButton(onClick = { onToggleFavoriteWord(dailyWord) }) {
                                    Icon(
                                        imageVector = if (dailyWord.isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "Save favorite word",
                                        tint = if (dailyWord.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Text(
                            text = "${dailyWord.word}  ${dailyWord.phonetic}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = dailyWord.meaning,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        val translation = when (state.settings.nativeLanguage) {
                            AppLanguage.HINDI -> "HI: ${dailyWord.hindiTranslation}"
                            AppLanguage.GUJARATI -> "GU: ${dailyWord.gujaratiTranslation}"
                            AppLanguage.ENGLISH -> "HI: ${dailyWord.hindiTranslation}  •  GU: ${dailyWord.gujaratiTranslation}"
                        }
                        Text(
                            text = translation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "\"${dailyWord.exampleSentence}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Daily Challenge & Recommended Modules in Play Mode
        if (uiMode == UiExperienceMode.PLAY && dailyChallenge != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenChallenge),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.dailyChallengeTitle} • Day ${dailyChallenge.dayNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = dailyChallenge.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open challenge")
                    }
                }
            }
        }

        if (uiMode == UiExperienceMode.PLAY && recommendedLessons.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = strings.recommendedTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recommendedLessons, key = { it.id }) { lesson ->
                            RecommendedLessonCard(lesson = lesson, onClick = { onContinueLesson(lesson.id) })
                        }
                    }
                }
            }
        }

        if (recentCompleted.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = strings.recentlyCompletedTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    recentCompleted.forEach { lesson ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onContinueLesson(lesson.id) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = SuccessGreen)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lesson.title, style = MaterialTheme.typography.titleSmall)
                                    Text(lesson.objective, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SpeakReadyBannerAd(uiMode = uiMode)
        }
    }
}

@Composable
private fun QuickToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecommendedLessonCard(
    lesson: LessonEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(230.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Text(
                    text = "${lesson.estimatedMinutes} min • +15 XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = lesson.objective,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
