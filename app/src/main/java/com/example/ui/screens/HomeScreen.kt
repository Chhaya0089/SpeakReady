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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.models.PracticeActivityType
import com.example.ui.MainDashboardState
import com.example.ui.components.GoalRingIndicator
import com.example.ui.components.StreakBadgePill
import com.example.ui.theme.SuccessGreen
import com.example.utilities.DateUtils
import java.util.Calendar

@Composable
fun HomeScreen(
    state: MainDashboardState,
    onContinueLesson: (String) -> Unit,
    onOpenSpeakTab: () -> Unit,
    onOpenInterview: () -> Unit,
    onOpenRoleplay: () -> Unit,
    onOpenChallenge: () -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenGrammar: () -> Unit = {},
    onSpeakText: (String) -> Unit,
    onToggleFavoriteWord: (VocabularyEntity) -> Unit
) {
    val strings = AppLocalizations.forLanguage(state.settings.nativeLanguage)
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
    val dailyInterviewQ = remember(state.interviewQuestions, dayOfYear) {
        if (state.interviewQuestions.isEmpty()) null else state.interviewQuestions[dayOfYear % state.interviewQuestions.size]
    }
    val recommendedLessons = remember(state.lessons) {
        state.lessons.filter { !it.isCompleted }.take(6)
    }
    val recentCompleted = remember(state.lessons) {
        state.lessons.filter { it.isCompleted }.sortedByDescending { it.completedAt ?: 0L }.take(4)
    }

    val goalMinutes = state.progress.dailyGoalMinutes.coerceAtLeast(5)
    val todayMinutes = state.progress.todayMinutes
    val goalProgress = (todayMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)

    val todayKey = remember { DateUtils.todayKey() }
    val todayLogs = remember(state.practiceLogs, todayKey) {
        state.practiceLogs.filter { it.dateKey == todayKey }
    }
    val didLessonToday = todayLogs.any { it.activityType == PracticeActivityType.LESSON.name }
    val didSpeakingToday = todayLogs.any {
        it.activityType == PracticeActivityType.SPEAKING.name ||
            it.activityType == PracticeActivityType.INTERVIEW.name ||
            it.activityType == PracticeActivityType.ROLEPLAY.name
    }
    val learnedWords = state.progress.totalVocabularyLearned > 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("home_lazy_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Filled.OfflinePin,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.offlineReadyBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = "$greeting, ${state.settings.userName}!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StreakBadgePill(
                    streakDays = state.progress.currentStreakDays,
                    label = strings.streakLabel
                )
            }
        }

        // Daily Goal Hero Card with subtle luminous radial accent
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0F2942), Color(0xFF144260), Color(0xFF0D6B68))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        color = Color(0xFF2DD4BF).copy(alpha = 0.14f),
                        radius = size.minDimension * 0.55f,
                        center = Offset(size.width * 0.88f, size.height * 0.22f)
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
                                color = Color.White.copy(alpha = 0.86f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (nextLesson != null) {
                                Text(
                                    text = "Up next: ${nextLesson.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF99F6E4),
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
                            subText = "of ${goalMinutes}m"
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
                            containerColor = Color(0xFF14B8A6),
                            contentColor = Color(0xFF042F2E)
                        )
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.continueLearning, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Daily Micro-Routine Checklist
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HabitStepChip(
                    label = "1 Lesson",
                    done = didLessonToday,
                    modifier = Modifier.weight(1f),
                    onClick = { nextLesson?.let { onContinueLesson(it.id) } }
                )
                HabitStepChip(
                    label = "Speak Aloud",
                    done = didSpeakingToday,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSpeakTab
                )
                HabitStepChip(
                    label = "Vocab Boost",
                    done = learnedWords,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenVocabulary
                )
            }
        }

        // Quick Tools Grid (2x2 + Vocab & Grammar shortcuts)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Quick Practice Tools",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolTile(
                        title = "Speak Aloud",
                        subtitle = "Mic + typing practice",
                        icon = Icons.Filled.Mic,
                        onClick = onOpenSpeakTab,
                        modifier = Modifier.weight(1f).testTag("home_tool_speak")
                    )
                    QuickToolTile(
                        title = "Job Interview",
                        subtitle = "${state.interviewQuestions.size} Q&A simulator",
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
                        subtitle = "Real dialogues",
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
                        subtitle = "${state.vocabulary.size} daily words",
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
            }
        }

        // Daily Word Card
        if (dailyWord != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "Browse ${state.vocabulary.size} words →",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .clickable(onClick = onOpenVocabulary)
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Daily Speaking Challenge & Interview Question of the Day
        if (dailyChallenge != null) {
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
                            modifier = Modifier.size(32.dp)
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
                            Text(
                                text = "\"${dailyChallenge.speakingPrompt}\"",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open challenge")
                    }
                }
            }
        }

        if (dailyInterviewQ != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenInterview),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.interviewOfDayTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = dailyInterviewQ.question,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Practise interview")
                    }
                }
            }
        }

        // Recommended Learning Modules
        if (recommendedLessons.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.recommendedTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recommendedLessons, key = { it.id }) { lesson ->
                            RecommendedLessonCard(lesson = lesson, onClick = { onContinueLesson(lesson.id) })
                        }
                    }
                }
            }
        }

        // Recently Completed Lessons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.recentlyCompletedTitle,
                    style = MaterialTheme.typography.titleMedium
                )
                if (recentCompleted.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "Tap Continue Learning above to complete your first micro-lesson and start your daily streak!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    recentCompleted.forEach { lesson ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onContinueLesson(lesson.id) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = SuccessGreen
                                )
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

        // Banner Ad cleanly placed at bottom of scroll feed
        item {
            SpeakReadyBannerAd()
        }
    }
}

@Composable
private fun HabitStepChip(
    label: String,
    done: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (done) SuccessGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (done) SuccessGreen.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (done) "$label completed" else "$label pending",
                tint = if (done) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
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
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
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
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Text(
                    text = "${lesson.estimatedMinutes} min",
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
