package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.database.AchievementEntity
import com.example.domain.LearningIntelligence
import com.example.localization.LocalizationUtils
import com.example.models.LanguageCatalog
import com.example.models.UiExperienceMode
import com.example.ui.MainDashboardState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SkillRadarChart
import com.example.ui.components.SpeakReadyCard
import com.example.ui.components.WeeklyStreakStrip
import com.example.ui.components.XpLevelBanner
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen

@Composable
fun ProgressScreen(
    state: MainDashboardState
) {
    val p = state.progress
    val weekly = p.weeklyMinutes
    val maxBarMinutes = (weekly.maxOfOrNull { it.second } ?: 10).coerceAtLeast(p.dailyGoalMinutes.coerceAtLeast(10))
    val uiMode = state.settings.uiExperienceMode

    val cefrBreakdown = remember(state.vocabulary) {
        LearningIntelligence.cefrTierBreakdown(state.vocabulary)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("progress_lazy_column"),
        contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
        verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
    ) {
        item {
            Text(
                text = "Your Progress & Indicators",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "XP & streaks track consistency separately from practice skill indicators.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Section 1: Practice Skill Indicators Radar + Core Metrics
        item {
            SpeakReadyCard(
                reducedMotion = state.settings.reducedMotion,
                modifier = Modifier.testTag("skill_mastery_card")
            ) {
                Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                    Text(
                        text = "Skill Practice Breakdown (${state.activeLanguageDescriptor.displayName})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    SkillRadarChart(breakdown = state.skillProgress)
                }
            }
        }

        // Multilingual Studios & Isolated Language Profiles
        item {
            SpeakReadyCard(
                reducedMotion = state.settings.reducedMotion,
                modifier = Modifier.testTag("progress_multilingual_card")
            ) {
                Column(
                    modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
                ) {
                    Text(
                        text = "4-Skill & Language Profiles",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    listOf(
                        "Reading Comprehension" to state.skillProgress.readingPercent,
                        "Writing & Handwriting" to state.skillProgress.writingPercent,
                        "Listening Practice" to state.skillProgress.listeningPercent
                    ).forEach { (label, pct) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                                Text("$pct%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { (pct / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }

                    if (state.languageProfiles.isNotEmpty()) {
                        val sortedProfiles = state.languageProfiles
                            .sortedWith(
                                compareByDescending<com.example.database.LanguageProfileEntity> {
                                    it.targetLanguageId == state.activeLanguageDescriptor.id
                                }.thenByDescending { it.totalXp }
                            )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(sortedProfiles, key = { it.targetLanguageId }) { profile ->
                                val desc = LanguageCatalog.byId(profile.targetLanguageId)
                                val isActive = desc.id == state.activeLanguageDescriptor.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isActive) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${desc.displayName}${if (isActive) " (Active)" else ""}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${profile.totalXp} XP • ${profile.practiceCount} sessions",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                        Text(
                                            text = "Level: ${profile.targetProficiency}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatCard(
                    title = "Current Streak",
                    value = "${p.currentStreakDays} days",
                    sub = "Longest: ${p.longestStreakDays} days",
                    icon = Icons.Filled.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    title = "Lessons Done",
                    value = "${p.totalLessonsCompleted}/${state.lessons.size}",
                    sub = "Sessions: ${p.totalPracticeSessions}",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatCard(
                    title = "Vocab Recall",
                    value = "${p.totalVocabularyRecalled} recalled",
                    sub = "Known: ${p.totalVocabularyFamiliar} • Due: ${p.dueSpacedRepetitionCount}",
                    icon = Icons.Filled.EmojiEvents,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    title = "Quiz Average",
                    value = if (state.quizResults.isEmpty()) "—" else "${p.averageQuizScore}%",
                    sub = "Interviews: ${p.interviewSessionsCount}",
                    icon = Icons.Filled.Quiz,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (cefrBreakdown.isNotEmpty()) {
            item {
                SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                    Column(
                        modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
                    ) {
                        Text(
                            text = "Vocabulary Coverage by CEFR Band (Pre-A1 – C2)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                            items(cefrBreakdown, key = { it.tier }) { tier ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(tier.tier, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                        Text("${tier.recalledCount}/${tier.count} rec", style = MaterialTheme.typography.labelSmall)
                                        Text("${tier.familiarCount} known", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Weekly Minutes Chart
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Weekly Activity (Minutes)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${p.monthlyActiveDays}/30 active days",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    val barColor = MaterialTheme.colorScheme.secondary
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp)
                            .padding(top = 8.dp)
                    ) {
                        if (weekly.isEmpty()) return@Canvas
                        val slotWidth = size.width / weekly.size
                        val barWidth = (slotWidth * 0.48f).coerceAtMost(44f)
                        weekly.forEachIndexed { idx, (_, mins) ->
                            val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset(x, 0f),
                                size = Size(barWidth, size.height),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            val ratio = (mins.toFloat() / maxBarMinutes.toFloat()).coerceIn(0f, 1f)
                            val fillH = size.height * ratio
                            if (fillH > 0f) {
                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset(x, size.height - fillH),
                                    size = Size(barWidth, fillH),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        weekly.forEach { (day, mins) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${mins}m", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                Text(day, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Game Progress (XP Level + Weekly Consistency + Weekly Challenges + 12 Achievements)
        if (uiMode != UiExperienceMode.MINIMAL) {
            item {
                XpLevelBanner(
                    xpLevel = state.xpLevel,
                    reducedMotion = state.settings.reducedMotion
                )
            }
            if (p.weekDayCompletion.isNotEmpty()) {
                item {
                    WeeklyStreakStrip(
                        weekDayCompletion = p.weekDayCompletion,
                        restDayShieldAvailable = p.restDayShieldAvailable,
                        restDayShieldUsed = p.restDayShieldUsed
                    )
                }
            }
            if (state.weeklyChallenges.isNotEmpty()) {
                item {
                    Text("Weekly Challenges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(state.weeklyChallenges, key = { it.id }) { wk ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (wk.isCompleted) SuccessGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(wk.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("+${wk.xpReward} XP", style = MaterialTheme.typography.labelMedium, color = ElectricViolet, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { (wk.currentCount.toFloat() / wk.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                            Text("${wk.currentCount}/${wk.targetCount} • ${wk.subtitle}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // 12 Room-persisted Achievements
        item {
            val unlocked = state.achievements.count { it.isUnlocked }
            Text(
                text = "Achievements ($unlocked/${state.achievements.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(state.achievements.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { badge ->
                    AchievementCard(badge = badge, modifier = Modifier.weight(1f))
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Quiz History
        item {
            Text("Quiz Performance History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (state.quizResults.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Quiz Scores Yet",
                    message = "Complete a lesson check or grammar quiz to see your real quiz scores here."
                )
            }
        } else {
            items(state.quizResults.take(8), key = { it.id }) { qr ->
                val formattedDate = LocalizationUtils.formatShortDate(qr.createdAt, state.settings.nativeLanguage)
                SpeakReadyCard(
                    reducedMotion = state.settings.reducedMotion,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(qr.quizTitle, style = MaterialTheme.typography.titleSmall)
                            Text("${qr.correctCount}/${qr.totalQuestions} correct • $formattedDate", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${qr.scorePercent}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Practice History
        item {
            Spacer(modifier = Modifier.height(SpeakReadySpacing.xxs))
            Text("Recent Practice & Interview History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (state.practiceLogs.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Practice Logs Yet",
                    message = "Your completed lessons, speaking sessions, and mock interviews will appear here automatically."
                )
            }
        } else {
            items(state.practiceLogs.take(15), key = { it.id }) { log ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${log.activityType.replace("_", " ")} • ${log.durationMinutes} min • ${log.dateKey}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (log.feedbackSummary.isNotBlank()) {
                                Text(log.feedbackSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                        log.scorePercent?.let { score ->
                            Text(
                                text = "$score%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementCard(
    badge: AchievementEntity,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (badge.isUnlocked) SuccessGreen.copy(alpha = 0.13f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (badge.isUnlocked) SuccessGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = if (badge.isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (badge.isUnlocked) "Unlocked" else "Locked",
                    tint = if (badge.isUnlocked) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Text(badge.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            Text(badge.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("+${badge.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = ElectricViolet, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MetricStatCard(
    title: String,
    value: String,
    sub: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = SpeakReadyRadii.cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xxs)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
