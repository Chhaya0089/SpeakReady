package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.GTranslate
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.SpeakReadyBannerAd
import com.example.database.VocabularyEntity
import com.example.domain.GlobalEnglishHelper
import com.example.localization.AppLocalizations
import com.example.localization.LocalizationUtils
import com.example.models.AppLanguage
import com.example.models.CefrLevel
import com.example.models.LanguageCatalog
import com.example.models.LearnerExperienceMode
import com.example.models.LearningObjective
import com.example.models.ProficiencyLevel
import com.example.models.UiExperienceMode
import com.example.ui.CelebrationBanner
import com.example.ui.MainDashboardState
import com.example.ui.components.AvatarBadgeView
import com.example.ui.components.CelebrationToastCard
import com.example.ui.components.GlobalEnglishComparisonCard
import com.example.ui.components.GoalRingIndicator
import com.example.ui.components.SpeakReadyBrandLogo
import com.example.ui.components.SpeakReadyCard
import com.example.ui.components.StreakBadgePill
import com.example.ui.components.WeeklyStreakStrip
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.FreshMint
import com.example.ui.theme.SpeakReadyBorders
import com.example.ui.theme.SpeakReadyBrandPalette
import com.example.ui.theme.SpeakReadyIconSizes
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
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
    onOpenReading: () -> Unit = {},
    onOpenWriting: () -> Unit = {},
    onOpenListening: () -> Unit = {},
    onOpenLanguagePacks: () -> Unit = {},
    onOpenTranslator: () -> Unit = {},
    onOpenArcade: () -> Unit = {},
    onSelectTargetLanguage: (String) -> Unit = {},
    onSpeakText: (String) -> Unit,
    onToggleFavoriteWord: (VocabularyEntity) -> Unit
) {
    val strings = AppLocalizations.forLanguage(state.settings.interfaceLanguage)
    val activeLang = state.activeLanguageDescriptor
    val isEnglishTarget = LanguageCatalog.isEnglish(activeLang.id)
    val activeLangProfile = remember(state.languageProfiles, activeLang.id) {
        state.languageProfiles.firstOrNull { it.targetLanguageId == activeLang.id }
    }
    val uiMode = state.settings.uiExperienceMode
    val learnerMode = state.settings.learnerExperienceMode
    val reducedMotion = state.settings.reducedMotion
    val lang = state.settings.nativeLanguage

    var showLanguageSwitcher by remember { mutableStateOf(false) }
    var showMoreTools by remember(learnerMode) {
        mutableStateOf(learnerMode == LearnerExperienceMode.ADVANCED)
    }

    val greeting = remember(strings) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> strings.greetingMorning
            hour < 17 -> strings.greetingAfternoon
            else -> strings.greetingEvening
        }
    }

    val nextLesson = remember(state.lessons, state.settings.learningObjective, state.settings.proficiencyLevel) {
        if (state.settings.proficiencyLevel == ProficiencyLevel.ZERO_START) {
            state.lessons.firstOrNull {
                !it.isCompleted && it.cefrLevel.equals(CefrLevel.PRE_A1.code, ignoreCase = true)
            } ?: state.lessons.firstOrNull { !it.isCompleted } ?: state.lessons.firstOrNull()
        } else {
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
    }

    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyWord = remember(state.vocabulary, dayOfYear) {
        if (state.vocabulary.isEmpty()) null else state.vocabulary[dayOfYear % state.vocabulary.size]
    }
    val dailyChallenge = remember(state.challengeDays) {
        state.challengeDays.firstOrNull { !it.isCompleted } ?: state.challengeDays.firstOrNull()
    }

    val goalMinutes = state.progress.dailyGoalMinutes.coerceAtLeast(5)
    val todayMinutes = state.progress.todayMinutes
    val goalProgress = (todayMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("home_lazy_column"),
        contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
        verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sectionGap)
    ) {
        // 1. Clean Brand Strip + Active Language Pill (expandable switcher keeps top fold calm)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpeakReadyBrandLogo(
                        compact = false,
                        showTagline = false,
                        markSize = 34.dp
                    )
                    Surface(
                        onClick = { showLanguageSwitcher = !showLanguageSwitcher },
                        shape = RoundedCornerShape(SpeakReadyRadii.pill),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
                        border = BorderStroke(SpeakReadyBorders.hairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_target_lang_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = SpeakReadySpacing.md, vertical = SpeakReadySpacing.xs)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Translate,
                                contentDescription = "Switch learning language",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = activeLang.nativeName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = if (showLanguageSwitcher) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showLanguageSwitcher) {
                    SpeakReadyCard(
                        reducedMotion = reducedMotion,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_language_switcher_panel")
                    ) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
                        ) {
                            Text(
                                text = "Switch Practice Language (${activeLang.curriculumCoverage.badge})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = activeLang.curriculumCoverageNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.testTag("home_target_lang_row")
                            ) {
                                LanguageCatalog.languages.forEach { target ->
                                    FilterChip(
                                        selected = target.id == activeLang.id,
                                        onClick = {
                                            onSelectTargetLanguage(target.id)
                                            showLanguageSwitcher = false
                                        },
                                        label = { Text(target.nativeName) },
                                        modifier = Modifier.testTag("home_lang_chip_${target.id}")
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenLanguagePacks,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Manage Offline Voices & Language Packs")
                            }
                        }
                    }
                }
            }
        }

        // Reward toast banner
        if (celebrationBanner != null && uiMode == UiExperienceMode.PLAY) {
            item {
                CelebrationToastCard(
                    banner = celebrationBanner,
                    reducedMotion = reducedMotion,
                    onDismiss = onDismissCelebration
                )
            }
        }

        // 2. Greeting + Compact Daily Streak & XP
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md),
                    modifier = Modifier.weight(1f)
                ) {
                    AvatarBadgeView(
                        avatarConfig = state.settings.avatarConfig,
                        size = SpeakReadyIconSizes.avatarSmall,
                        onClick = onOpenAvatarStudio
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OfflinePin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(SpeakReadyIconSizes.xs)
                            )
                            Text(
                                text = if (uiMode == UiExperienceMode.PLAY) {
                                    "Lvl ${LocalizationUtils.formatNumber(state.xpLevel.levelIndex, lang)} • ${LocalizationUtils.formatNumber(state.xpLevel.totalXp, lang)} XP"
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

        // 3. Primary "Continue Learning" Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(SpeakReadyRadii.heroShape)
                    .background(SpeakReadyBrandPalette.HeroGradient)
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
                    modifier = Modifier.padding(SpeakReadySpacing.xl),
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
                            Spacer(modifier = Modifier.height(SpeakReadySpacing.xxs))
                            Text(
                                text = if (isEnglishTarget) {
                                    "${LocalizationUtils.formatNumber(todayMinutes, lang)} / ${LocalizationUtils.formatNumber(goalMinutes, lang)} mins today • ${LocalizationUtils.formatNumber(state.progress.totalLessonsCompleted, lang)}/${LocalizationUtils.formatNumber(state.lessons.size, lang)} lessons"
                                } else {
                                    "${activeLang.displayName} (${activeLang.curriculumCoverage.badge}) • ${activeLangProfile?.totalXp ?: 0} XP"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            if (isEnglishTarget && nextLesson != null) {
                                Spacer(modifier = Modifier.height(SpeakReadySpacing.sm))
                                Text(
                                    text = "Up next (${nextLesson.cefrLevel} • ~${nextLesson.estimatedMinutes} min): ${nextLesson.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFA7F3D0),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else if (!isEnglishTarget) {
                                Spacer(modifier = Modifier.height(SpeakReadySpacing.sm))
                                Text(
                                    text = "Starter Pack: Reading (${state.readingPassages.size}) · Writing (${state.writingExercises.size}) · Listening (${state.listeningExercises.size})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFA7F3D0),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(SpeakReadySpacing.md))
                        GoalRingIndicator(
                            progress = goalProgress,
                            centerText = "${todayMinutes}m",
                            subText = "of ${goalMinutes}m",
                            reducedMotion = reducedMotion
                        )
                    }

                    Button(
                        onClick = {
                            if (isEnglishTarget) {
                                nextLesson?.let { onContinueLesson(it.id) }
                            } else {
                                onOpenReading()
                            }
                        },
                        enabled = !isEnglishTarget || nextLesson != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("home_continue_learning_button"),
                        shape = SpeakReadyRadii.buttonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FreshMint,
                            contentColor = Color(0xFF022C22)
                        )
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                        Text(strings.continueLearning, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Gentle welcome-back note when returning after missed days (never shames user)
        if (uiMode != UiExperienceMode.MINIMAL && state.practiceLogs.isNotEmpty() && state.progress.currentStreakDays == 0) {
            item {
                SpeakReadyCard(
                    reducedMotion = reducedMotion,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Welcome back! Ready for a calm 5-minute restart today? Your previous progress and saved words stay right where you left them.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // 4. Today's Learning Plan (max 3 clear actionable steps + adaptive smart card)
        state.recommendation?.let { rec ->
            item {
                SpeakReadyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_next_best_card"),
                    reducedMotion = reducedMotion,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Today's Learning Plan • ${strings.nextBestActivityTitle}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(SpeakReadySpacing.sm),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "${rec.targetSkill.label} • ${rec.difficultyLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = SpeakReadySpacing.sm, vertical = 3.dp)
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

                        // Concise 3-step today checklist
                        val step1Done = state.progress.todayMinutes > 0
                        val step2Done = state.dailyQuests.firstOrNull { it.id == "quest_vocab_3" }?.isCompleted == true
                        val step3Done = state.dailyQuests.firstOrNull { it.id == "quest_speak_2" }?.isCompleted == true
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.testTag("home_todays_plan_steps")
                        ) {
                            TodayPlanMiniStep(
                                label = if (isEnglishTarget) "1. Complete 1 micro-lesson or reading" else "1. Read or listen to 1 starter item",
                                done = step1Done
                            )
                            TodayPlanMiniStep(
                                label = "2. Review 3 due words (or try Arcade match)",
                                done = step2Done
                            )
                            TodayPlanMiniStep(
                                label = "3. Speak 2 short phrases aloud",
                                done = step3Done
                            )
                        }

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
                            shape = SpeakReadyRadii.buttonShape
                        ) {
                            Text(rec.ctaLabel)
                            Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(SpeakReadyIconSizes.sm))
                        }
                    }
                }
            }
        }

        // 5. Quick Practice: 4 Core Skills Bar (Read / Write / Listen / Speak)
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.testTag("home_core_skills_grid")
            ) {
                Text(
                    text = "Quick Practice (4 Core Skills)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolTile(
                        title = "Reading",
                        subtitle = "${state.readingPassages.size} ${activeLang.displayName} texts",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        reducedMotion = reducedMotion,
                        onClick = onOpenReading,
                        modifier = Modifier.weight(1f).testTag("home_tool_reading")
                    )
                    QuickToolTile(
                        title = "Writing",
                        subtitle = "${state.writingExercises.size} tracing & drafts",
                        icon = Icons.Filled.Brush,
                        reducedMotion = reducedMotion,
                        onClick = onOpenWriting,
                        modifier = Modifier.weight(1f).testTag("home_tool_writing")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolTile(
                        title = "Listening",
                        subtitle = "${state.listeningExercises.size} audio drills",
                        icon = Icons.Filled.GraphicEq,
                        reducedMotion = reducedMotion,
                        onClick = onOpenListening,
                        modifier = Modifier.weight(1f).testTag("home_tool_listening")
                    )
                    QuickToolTile(
                        title = "Speaking",
                        subtitle = "Mic & transcript check",
                        icon = Icons.Filled.Mic,
                        reducedMotion = reducedMotion,
                        onClick = onOpenSpeakTab,
                        modifier = Modifier.weight(1f).testTag("home_tool_speak")
                    )
                }
            }
        }

        // 6. Compact Progress Summary + Weekly Streak Strip
        if (uiMode != UiExperienceMode.MINIMAL) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                    if (state.progress.weekDayCompletion.isNotEmpty()) {
                        WeeklyStreakStrip(
                            weekDayCompletion = state.progress.weekDayCompletion,
                            restDayShieldAvailable = state.progress.restDayShieldAvailable,
                            restDayShieldUsed = state.progress.restDayShieldUsed
                        )
                    }
                    SpeakReadyCard(
                        reducedMotion = reducedMotion,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_progress_summary_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${state.progress.totalLessonsCompleted}/${state.lessons.size} lessons • ${state.progress.totalVocabularyLearned} words",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${state.progress.totalPracticeSessions} practice sessions logged offline",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${state.xpLevel.totalXp} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Phrase or Word Card (1 clean card below core fold)
        if (!isEnglishTarget && uiMode != UiExperienceMode.MINIMAL) {
            item {
                SpeakReadyCard(
                    modifier = Modifier.fillMaxWidth(),
                    reducedMotion = reducedMotion
                ) {
                    Column(
                        modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(SpeakReadySpacing.sm),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "${activeLang.displayName} Starter Phrase",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = SpeakReadySpacing.sm, vertical = SpeakReadySpacing.xxs)
                                )
                            }
                            IconButton(onClick = { onSpeakText(activeLang.samplePhrase) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to phrase")
                            }
                        }
                        Text(
                            text = activeLang.samplePhrase,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (activeLang.romanizationHint.isNotBlank()) {
                            Text(
                                text = activeLang.romanizationHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        } else if (isEnglishTarget && dailyWord != null && uiMode != UiExperienceMode.MINIMAL) {
            item {
                val variantNote = remember(dailyWord.word, dailyWord.exampleSentence) {
                    GlobalEnglishHelper.findForText("${dailyWord.word} ${dailyWord.exampleSentence}")
                }
                SpeakReadyCard(
                    modifier = Modifier.fillMaxWidth(),
                    reducedMotion = reducedMotion
                ) {
                    Column(
                        modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(SpeakReadySpacing.sm),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = strings.dailyWordTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = SpeakReadySpacing.sm, vertical = SpeakReadySpacing.xxs)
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
                        variantNote?.let { note ->
                            GlobalEnglishComparisonCard(
                                note = note,
                                selectedVariant = state.settings.englishVariant
                            )
                        }
                    }
                }
            }
        }

        // 7. Progressive Disclosure: Expandable "More Tools & Advanced Practice"
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showMoreTools = !showMoreTools },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("home_more_tools_toggle"),
                    shape = SpeakReadyRadii.buttonShape
                ) {
                    Icon(
                        imageVector = if (showMoreTools) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (showMoreTools) "Hide More Tools & Advanced Practice"
                        else "More Tools, Games, Translator & Career Practice",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                AnimatedVisibility(visible = showMoreTools) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickToolTile(
                                title = "SpeakReady Arcade",
                                subtitle = "Word & sentence games",
                                icon = Icons.Filled.Games,
                                reducedMotion = reducedMotion,
                                onClick = onOpenArcade,
                                modifier = Modifier.weight(1f).testTag("home_tool_arcade")
                            )
                            QuickToolTile(
                                title = "Live Translator",
                                subtitle = "Speech & offline ML Kit",
                                icon = Icons.Filled.GTranslate,
                                reducedMotion = reducedMotion,
                                onClick = onOpenTranslator,
                                modifier = Modifier.weight(1f).testTag("home_tool_translator")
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
                                    "${state.progress.totalVocabularyRecalled} recalled • ${state.vocabulary.size} words"
                                },
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                reducedMotion = reducedMotion,
                                onClick = onOpenVocabulary,
                                modifier = Modifier.weight(1f).testTag("home_tool_vocab")
                            )
                            QuickToolTile(
                                title = "Grammar & Quiz",
                                subtitle = "${state.grammarLessons.size} core topics",
                                icon = Icons.Filled.Spellcheck,
                                reducedMotion = reducedMotion,
                                onClick = onOpenGrammar,
                                modifier = Modifier.weight(1f).testTag("home_tool_grammar")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickToolTile(
                                title = "Career Interview",
                                subtitle = "${state.interviewQuestions.size} Q&A rounds",
                                icon = Icons.Filled.WorkOutline,
                                reducedMotion = reducedMotion,
                                onClick = onOpenInterview,
                                modifier = Modifier.weight(1f).testTag("home_tool_interview")
                            )
                            QuickToolTile(
                                title = "Office Roleplay",
                                subtitle = "${state.roleplayScenarios.size} real dialogues",
                                icon = Icons.Filled.BusinessCenter,
                                reducedMotion = reducedMotion,
                                onClick = onOpenRoleplay,
                                modifier = Modifier.weight(1f).testTag("home_tool_roleplay")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickToolTile(
                                title = "30-Day Plan",
                                subtitle = "${state.challengeDays.count { it.isCompleted }}/30 days done",
                                icon = Icons.Filled.CalendarMonth,
                                reducedMotion = reducedMotion,
                                onClick = onOpenChallenge,
                                modifier = Modifier.weight(1f).testTag("home_tool_challenge")
                            )
                            QuickToolTile(
                                title = "Language Packs",
                                subtitle = "${state.downloadedModels.size} offline models",
                                icon = Icons.Filled.Download,
                                reducedMotion = reducedMotion,
                                onClick = onOpenLanguagePacks,
                                modifier = Modifier.weight(1f).testTag("home_tool_packs")
                            )
                        }
                        if (uiMode != UiExperienceMode.MINIMAL) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                QuickToolTile(
                                    title = "AI Teacher Chat",
                                    subtitle = "10 modes · Gemini feedback",
                                    icon = Icons.Filled.AutoAwesome,
                                    reducedMotion = reducedMotion,
                                    onClick = onOpenAiCompanion,
                                    modifier = Modifier.weight(1f).testTag("home_tool_ai")
                                )
                                QuickToolTile(
                                    title = "Boss Challenges",
                                    subtitle = "${state.bossResults.count { it.passed }}/${state.bossChallenges.size} passed",
                                    icon = Icons.Filled.EmojiEvents,
                                    reducedMotion = reducedMotion,
                                    onClick = onOpenBossChallenge,
                                    modifier = Modifier.weight(1f).testTag("home_tool_boss")
                                )
                            }
                        }

                        if (uiMode == UiExperienceMode.PLAY && state.dailyQuests.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                                Text(
                                    text = strings.dailyQuestsTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(state.dailyQuests, key = { it.id }) { quest ->
                                        SpeakReadyCard(
                                            onClick = {
                                                when (quest.actionRouteKey) {
                                                    "speak" -> onOpenSpeakTab()
                                                    "vocabulary" -> onOpenVocabulary()
                                                    "interview" -> onOpenInterview()
                                                    else -> onOpenLearnTab()
                                                }
                                            },
                                            selected = quest.isCompleted,
                                            reducedMotion = reducedMotion,
                                            containerColor = if (quest.isCompleted) SuccessGreen.copy(alpha = 0.13f) else MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.width(210.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                                        modifier = Modifier.size(SpeakReadyIconSizes.sm)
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
                                                Text(
                                                    text = "${quest.currentCount}/${quest.targetCount}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (uiMode == UiExperienceMode.PLAY && dailyChallenge != null) {
                            SpeakReadyCard(
                                onClick = onOpenChallenge,
                                reducedMotion = reducedMotion,
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${strings.dailyChallengeTitle} • Day ${dailyChallenge.dayNumber}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = dailyChallenge.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open challenge")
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
private fun TodayPlanMiniStep(label: String, done: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    reducedMotion: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SpeakReadyCard(
        onClick = onClick,
        reducedMotion = reducedMotion,
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
        ) {
            Surface(
                shape = SpeakReadyRadii.chipShape,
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
