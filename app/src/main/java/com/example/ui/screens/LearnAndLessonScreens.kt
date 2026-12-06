package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.ads.SpeakReadyBannerAd
import com.example.ads.SpeakReadyNativeAdCard
import com.example.database.LessonEntity
import com.example.domain.EvaluationEngine
import com.example.domain.GlobalEnglishHelper
import com.example.models.EnglishVariant
import com.example.models.LanguageCatalog
import com.example.models.LearningTrack
import com.example.models.SkillFocus
import com.example.models.SpeakingComparisonResult
import com.example.models.UiExperienceMode
import com.example.speech.SpeechRecognitionState
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GTranslate
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.GraphicEq
import java.util.UUID
import com.example.ui.MainDashboardState
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.BilingualMeaningCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlobalEnglishComparisonCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.components.SpeechInputPanel
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.SpeakReadyMotion
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen

@Composable
fun LearnScreen(
    state: MainDashboardState,
    onOpenLesson: (String) -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenGrammar: () -> Unit,
    onOpenInterview: () -> Unit,
    onOpenRoleplay: () -> Unit,
    onOpenChallenge: () -> Unit,
    onOpenBossChallenge: (String) -> Unit = {},
    onOpenReading: () -> Unit = {},
    onOpenWriting: () -> Unit = {},
    onOpenListening: () -> Unit = {},
    onOpenLanguagePacks: () -> Unit = {},
    onOpenTranslator: () -> Unit = {},
    onOpenArcade: () -> Unit = {},
    onSelectTargetLanguage: (String) -> Unit = {}
) {
    var selectedTrackId by remember { mutableStateOf(LearningTrack.BASICS.id) }
    var searchQuery by remember { mutableStateOf("") }
    val uiMode = state.settings.uiExperienceMode
    val reducedMotion = state.settings.reducedMotion

    val filteredLessons = remember(state.lessons, selectedTrackId, searchQuery) {
        if (searchQuery.isNotBlank()) {
            state.lessons.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                    it.objective.contains(searchQuery, ignoreCase = true) ||
                    it.englishSentence.contains(searchQuery, ignoreCase = true)
            }
        } else {
            state.lessons.filter { it.trackId == selectedTrackId }
        }
    }

    val currentStageId = remember(filteredLessons) {
        filteredLessons.firstOrNull { !it.isCompleted }?.id
    }
    val trackBoss = remember(state.bossChallenges, selectedTrackId) {
        state.bossChallenges.firstOrNull { it.trackId == selectedTrackId } ?: state.bossChallenges.firstOrNull()
    }
    val grammarDone = state.grammarLessons.count { it.isCompleted }
    val challengeDone = state.challengeDays.count { it.isCompleted }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Learning Journey Map",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${state.progress.totalLessonsCompleted}/${state.lessons.size} stages • ${state.progress.totalVocabularyLearned}/${state.vocabulary.size} words • $grammarDone/${state.grammarLessons.size} grammar",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LanguageCatalog.languages, key = { it.id }) { lang ->
                    FilterChip(
                        selected = state.activeLanguageDescriptor.id == lang.id,
                        onClick = { onSelectTargetLanguage(lang.id) },
                        label = { Text(lang.nativeName) },
                        modifier = Modifier.testTag("learn_lang_chip_${lang.id}")
                    )
                }
            }
        }

        if (!LanguageCatalog.isEnglish(state.activeLanguageDescriptor.id)) {
            item {
                SpeakReadyCard(
                    reducedMotion = reducedMotion,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${state.activeLanguageDescriptor.displayName}: ${state.activeLanguageDescriptor.curriculumCoverage.badge}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Use Reading Studio, Writing & Ink, Listening Lab, Speaking Studio, Live Translator & Arcade above for ${state.activeLanguageDescriptor.displayName}. The 65-stage path below is the full English curriculum.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Hub Cards for Studios, Vocabulary, Grammar, Interview, Roleplay, 30-Day Challenge, Bosses
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    ModulePillCard(
                        title = "Reading Studio",
                        subtitle = "${state.readingPassages.size} ${state.activeLanguageDescriptor.displayName}",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        reducedMotion = reducedMotion,
                        onClick = onOpenReading,
                        tag = "learn_reading_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Writing & Ink",
                        subtitle = "${state.writingExercises.size} script drills",
                        icon = Icons.Filled.Brush,
                        reducedMotion = reducedMotion,
                        onClick = onOpenWriting,
                        tag = "learn_writing_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Listening Lab",
                        subtitle = "${state.listeningExercises.size} audio drills",
                        icon = Icons.Filled.GraphicEq,
                        reducedMotion = reducedMotion,
                        onClick = onOpenListening,
                        tag = "learn_listening_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Language Packs",
                        subtitle = "${state.downloadedModels.size} offline models",
                        icon = Icons.Filled.Download,
                        reducedMotion = reducedMotion,
                        onClick = onOpenLanguagePacks,
                        tag = "learn_packs_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Live Translator",
                        subtitle = "Speech & offline ML Kit",
                        icon = Icons.Filled.GTranslate,
                        reducedMotion = reducedMotion,
                        onClick = onOpenTranslator,
                        tag = "learn_translator_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "SpeakReady Arcade",
                        subtitle = "Word & sentence games",
                        icon = Icons.Filled.Games,
                        reducedMotion = reducedMotion,
                        onClick = onOpenArcade,
                        tag = "learn_arcade_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Vocabulary",
                        subtitle = "${state.progress.totalVocabularyLearned}/${state.vocabulary.size} learned",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        reducedMotion = reducedMotion,
                        onClick = onOpenVocabulary,
                        tag = "learn_vocab_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Grammar & Quiz",
                        subtitle = "$grammarDone/${state.grammarLessons.size} topics",
                        icon = Icons.Filled.Spellcheck,
                        reducedMotion = reducedMotion,
                        onClick = onOpenGrammar,
                        tag = "learn_grammar_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Boss Checkpoints",
                        subtitle = "${state.bossChallenges.size} mastery tests",
                        icon = Icons.Filled.EmojiEvents,
                        reducedMotion = reducedMotion,
                        onClick = { onOpenBossChallenge(trackBoss?.id.orEmpty()) },
                        tag = "learn_boss_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Interview Prep",
                        subtitle = "${state.interviewQuestions.size} questions",
                        icon = Icons.Filled.WorkOutline,
                        reducedMotion = reducedMotion,
                        onClick = onOpenInterview,
                        tag = "learn_interview_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Roleplay",
                        subtitle = "${state.roleplayScenarios.size} scenarios",
                        icon = Icons.Filled.AutoAwesome,
                        reducedMotion = reducedMotion,
                        onClick = onOpenRoleplay,
                        tag = "learn_roleplay_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "30-Day Plan",
                        subtitle = "$challengeDone/30 days",
                        icon = Icons.Filled.CalendarToday,
                        reducedMotion = reducedMotion,
                        onClick = onOpenChallenge,
                        tag = "learn_challenge_hub"
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search ${state.lessons.size} lessons by topic or phrase...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = SpeakReadyRadii.buttonShape
            )
        }

        // Track selector chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                items(LearningTrack.entries, key = { it.id }) { track ->
                    val trackLessons = state.lessons.filter { it.trackId == track.id }
                    val doneCount = trackLessons.count { it.isCompleted }
                    FilterChip(
                        selected = selectedTrackId == track.id && searchQuery.isBlank(),
                        onClick = {
                            selectedTrackId = track.id
                            searchQuery = ""
                        },
                        label = { Text("${track.title} ($doneCount/${trackLessons.size})") }
                    )
                }
            }
        }

        // Track Chapter Progress Banner
        if (searchQuery.isBlank()) {
            val currentTrack = LearningTrack.entries.first { it.id == selectedTrackId }
            val trackLessons = state.lessons.filter { it.trackId == selectedTrackId }
            val completedCount = trackLessons.count { it.isCompleted }
            item {
                SpeakReadyCard(
                    reducedMotion = reducedMotion,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Chapter: ${currentTrack.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(currentTrack.level, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text(currentTrack.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LinearProgressIndicator(
                            progress = {
                                if (trackLessons.isEmpty()) 0f else completedCount.toFloat() / trackLessons.size
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }

        if (filteredLessons.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No matching lessons found",
                    message = "Try searching another topic like greetings, interview, salary, or email.",
                    actionLabel = "Show All Track Lessons",
                    onAction = { searchQuery = "" }
                )
            }
        } else {
            val firstBatch = filteredLessons.take(4)
            itemsIndexed(firstBatch, key = { _, item -> item.id }) { idx, lesson ->
                JourneySteppingNodeCard(
                    lesson = lesson,
                    isCurrentStage = lesson.id == currentStageId,
                    showConnectorBelow = idx < filteredLessons.lastIndex,
                    isPlayMap = uiMode == UiExperienceMode.PLAY,
                    reducedMotion = reducedMotion,
                    onClick = { onOpenLesson(lesson.id) }
                )
            }

            if (uiMode == UiExperienceMode.PLAY) {
                item {
                    SpeakReadyNativeAdCard(uiMode = uiMode)
                }
            }

            val remainingBatch = filteredLessons.drop(4)
            itemsIndexed(remainingBatch, key = { _, item -> item.id }) { idx, lesson ->
                JourneySteppingNodeCard(
                    lesson = lesson,
                    isCurrentStage = lesson.id == currentStageId,
                    showConnectorBelow = idx < remainingBatch.lastIndex,
                    isPlayMap = uiMode == UiExperienceMode.PLAY,
                    reducedMotion = reducedMotion,
                    onClick = { onOpenLesson(lesson.id) }
                )
            }

            // Chapter Boss Checkpoint Node at end of track
            if (searchQuery.isBlank() && trackBoss != null) {
                val bossPassed = state.bossResults.any { it.bossId == trackBoss.id && it.passed }
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBossChallenge(trackBoss.id) }
                            .testTag("journey_boss_node"),
                        shape = SpeakReadyRadii.lg.let { RoundedCornerShape(it) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (bossPassed) SuccessGreen.copy(alpha = 0.14f) else AmberContainer.copy(alpha = 0.7f)
                        ),
                        border = BorderStroke(
                            1.5.dp,
                            if (bossPassed) SuccessGreen else AmberTertiary
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (bossPassed) SuccessGreen else AmberTertiary,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = "Boss Checkpoint",
                                        tint = Color.White
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (bossPassed) "Boss Defeated!" else "Chapter Boss Checkpoint (+${trackBoss.xpReward} XP)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (bossPassed) SuccessGreen else OnAmberContainer
                                )
                                Text(trackBoss.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(trackBoss.subtitle, style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Start boss challenge")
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
private fun JourneySteppingNodeCard(
    lesson: LessonEntity,
    isCurrentStage: Boolean,
    showConnectorBelow: Boolean,
    isPlayMap: Boolean,
    reducedMotion: Boolean = false,
    onClick: () -> Unit
) {
    Column {
        SpeakReadyCard(
            onClick = onClick,
            selected = isCurrentStage,
            reducedMotion = reducedMotion,
            containerColor = if (isCurrentStage) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
            } else {
                MaterialTheme.colorScheme.surface
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lesson_card_${lesson.id}")
        ) {
            Row(
                modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        lesson.isCompleted -> SuccessGreen
                        isCurrentStage -> ElectricViolet
                        else -> MaterialTheme.colorScheme.primaryContainer
                    },
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            lesson.isCompleted -> Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = Color.White)
                            isCurrentStage -> Icon(Icons.Filled.PlayArrow, contentDescription = "Current Stage", tint = Color.White)
                            else -> Text(
                                text = "${lesson.orderInTrack}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(SpeakReadySpacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
                    ) {
                        Text(lesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f, fill = false))
                        if (isCurrentStage && isPlayMap) {
                            Surface(shape = RoundedCornerShape(SpeakReadySpacing.xs), color = ElectricViolet) {
                                Text(
                                    text = "CURRENT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = SpeakReadySpacing.xs, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${lesson.cefrLevel} • ${SkillFocus.fromId(lesson.skillFocus).label} • ~${lesson.estimatedMinutes} min • +15 XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = lesson.objective,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open lesson")
            }
        }
        if (showConnectorBelow && isPlayMap) {
            Box(
                modifier = Modifier
                    .padding(start = 35.dp)
                    .width(3.dp)
                    .height(10.dp)
                    .background(if (lesson.isCompleted) SuccessGreen.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant)
            )
        }
    }
}

@Composable
private fun ModulePillCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    reducedMotion: Boolean = false,
    onClick: () -> Unit,
    tag: String
) {
    SpeakReadyCard(
        onClick = onClick,
        reducedMotion = reducedMotion,
        modifier = Modifier
            .width(156.dp)
            .testTag(tag)
    ) {
        Column(modifier = Modifier.padding(SpeakReadySpacing.md), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xxs)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LessonDetailScreen(
    lesson: LessonEntity?,
    state: MainDashboardState,
    isTtsSpeaking: Boolean,
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    rmsLevel: Float = 0f,
    onBack: () -> Unit,
    onSpeakText: (String, Float) -> Unit,
    onStopAudio: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onSaveSentence: (String, String, String, String) -> Unit,
    onRecordQuizResult: (String, Int, Int, String?) -> Unit = { _, _, _, _ -> },
    onMarkCompleted: (LessonEntity, String?) -> Unit,
    onSetEnglishVariant: (EnglishVariant) -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val reducedMotion = state.settings.reducedMotion

    BackHandler(onBack = onBack)

    if (lesson == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Lesson") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).padding(SpeakReadySpacing.xl)) {
                EmptyStateCard(
                    title = "Lesson not found",
                    message = "This lesson could not be loaded. Return to the Journey Map to pick another topic.",
                    actionLabel = "Back to Journey",
                    onAction = onBack
                )
            }
        }
        return
    }

    var selectedQuizOption by remember(lesson.id) { mutableIntStateOf(-1) }
    var quizSubmitted by remember(lesson.id) { mutableStateOf(false) }
    var quizAttemptNonce by remember(lesson.id) { mutableIntStateOf(0) }
    var typedPractice by remember(lesson.id) { mutableStateOf("") }
    var practiceResult by remember(lesson.id) { mutableStateOf<SpeakingComparisonResult?>(null) }
    var savedBanner by remember(lesson.id) { mutableStateOf(false) }

    val variantNote = remember(lesson.id) {
        GlobalEnglishHelper.findForText("${lesson.englishSentence} ${lesson.practicePrompt} ${lesson.explanation}")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lesson.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        onSaveSentence(lesson.englishSentence, lesson.title, lesson.hindiTranslation, lesson.gujaratiTranslation)
                        savedBanner = true
                    }) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save sentence")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(SpeakReadySpacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sectionGap)
        ) {
            if (savedBanner) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SuccessGreen.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Sentence saved to your Profile -> Saved Sentences!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Objective + Key Sentence
            SpeakReadyCard(reducedMotion = reducedMotion) {
                Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${lesson.cefrLevel} • ${SkillFocus.fromId(lesson.skillFocus).label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "~${lesson.estimatedMinutes} min offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Objective: ${lesson.objective}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "\"${lesson.englishSentence}\"",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    AudioPlaybackBar(
                        textToSpeak = lesson.englishSentence,
                        defaultRate = state.settings.speechSpeed,
                        isSpeaking = isTtsSpeaking,
                        onSpeak = onSpeakText,
                        onStop = onStopAudio
                    )
                    BilingualMeaningCard(
                        language = state.settings.nativeLanguage,
                        hindiText = lesson.hindiTranslation,
                        gujaratiText = lesson.gujaratiTranslation
                    )
                    Text(
                        text = lesson.explanation,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    variantNote?.let { note ->
                        GlobalEnglishComparisonCard(
                            note = note,
                            selectedVariant = state.settings.englishVariant,
                            onSelectVariant = onSetEnglishVariant
                        )
                    }
                }
            }

            // Example Conversation
            SpeakReadyCard(
                reducedMotion = reducedMotion,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                    Text("Example Conversation", style = MaterialTheme.typography.titleMedium)
                    Text(lesson.conversationSpeakerA, style = MaterialTheme.typography.bodyMedium)
                    Text(lesson.conversationSpeakerB, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    OutlinedButton(
                        onClick = {
                            onSpeakText("${lesson.conversationSpeakerA}. ${lesson.conversationSpeakerB}", state.settings.speechSpeed)
                        }
                    ) {
                        Text("Listen to Dialogue")
                    }
                }
            }

            // Practice Exercise
            SpeakReadyCard(reducedMotion = reducedMotion) {
                Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Speaking Practice Exercise", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Say aloud or type: \"${lesson.practicePrompt}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    SpeechInputPanel(
                        speechState = speechState,
                        speechAvailable = speechAvailable,
                        typedInput = typedPractice,
                        onTypedInputChange = { typedPractice = it },
                        onStartListening = onStartListening,
                        onStopListening = onStopListening,
                        onSubmitAnswer = { answer ->
                            practiceResult = EvaluationEngine.compareSpokenSentence(lesson.practicePrompt, answer)
                        },
                        submitLabel = "Check Practice Sentence",
                        rmsLevel = rmsLevel,
                        reducedMotion = reducedMotion,
                        soundFeedbackEnabled = state.settings.soundEffectsEnabled
                    )
                    practiceResult?.let { res ->
                        val expectedTokens = remember(res) {
                            EvaluationEngine.normalizeWords(res.expected).distinct()
                        }
                        val missingSet = remember(res) { res.missingWords.map { it.lowercase() }.toSet() }
                        val matchedWords = remember(expectedTokens, missingSet) {
                            expectedTokens.filter { it !in missingSet }
                        }
                        Surface(
                            shape = SpeakReadyRadii.sm.let { RoundedCornerShape(it) },
                            color = SuccessGreen.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(SpeakReadySpacing.md), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                                Text(
                                    text = "Ordered Word Coverage: ${res.matchedWordsCount}/${res.totalExpectedWords} (${res.orderedCoveragePercent}%)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!res.orderPreserved) {
                                    Text(
                                        text = "Word order shifted compared to the prompt—try keeping the phrase sequence.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberTertiary
                                    )
                                }
                                if (matchedWords.isNotEmpty() || res.missingWords.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs),
                                        verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
                                    ) {
                                        matchedWords.forEach { w ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = SuccessGreen.copy(alpha = 0.18f)
                                            ) {
                                                Text(
                                                    text = "✓ $w",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        res.missingWords.forEach { w ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = AmberTertiary.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    text = "○ $w",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                res.suggestions.firstOrNull()?.let { tip ->
                                    Text(tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = res.measurementNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Mini Quiz
            SpeakReadyCard(reducedMotion = reducedMotion) {
                Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("Quick Lesson Check", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(lesson.quizQuestion, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)

                    val options = listOf(lesson.quizOptionA, lesson.quizOptionB, lesson.quizOptionC, lesson.quizOptionD)
                    options.forEachIndexed { idx, opt ->
                        val isSelected = selectedQuizOption == idx
                        val isCorrect = idx == lesson.quizCorrectIndex
                        val targetBorderColor = when {
                            quizSubmitted && isCorrect -> SuccessGreen
                            quizSubmitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                            isSelected -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        val animatedBorder by animateColorAsState(
                            targetValue = targetBorderColor,
                            animationSpec = SpeakReadyMotion.fastSpec(reducedMotion),
                            label = "lesson_quiz_border_$idx"
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !quizSubmitted) { selectedQuizOption = idx },
                            shape = SpeakReadyRadii.chipShape,
                            border = BorderStroke(1.5.dp, animatedBorder),
                            color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(SpeakReadySpacing.md)
                            )
                        }
                    }

                    if (!quizSubmitted) {
                        Button(
                            onClick = {
                                quizSubmitted = true
                                val gotCorrect = selectedQuizOption == lesson.quizCorrectIndex
                                onRecordQuizResult(
                                    "${lesson.title} Check",
                                    1,
                                    if (gotCorrect) 1 else 0,
                                    "${lesson.id}_check_$quizAttemptNonce"
                                )
                            },
                            enabled = selectedQuizOption >= 0,
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text("Check Quiz Answer")
                        }
                    } else {
                        val gotCorrect = selectedQuizOption == lesson.quizCorrectIndex
                        Text(
                            text = (if (gotCorrect) "Correct! " else "Review: ") + lesson.quizExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (gotCorrect) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = {
                                quizSubmitted = false
                                selectedQuizOption = -1
                                quizAttemptNonce += 1
                            },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text("Try Check Again")
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val replayKey = if (lesson.isCompleted) UUID.randomUUID().toString() else null
                    onMarkCompleted(lesson, replayKey)
                    AdManager.onLessonCompletedNaturalTransition(activity, state.settings.uiExperienceMode)
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("complete_lesson_button"),
                shape = SpeakReadyRadii.buttonShape
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(SpeakReadySpacing.sm))
                Text(if (lesson.isCompleted) "Replay Lesson (Save Review)" else "Mark Lesson Completed (+15 XP)")
            }

            Spacer(modifier = Modifier.height(SpeakReadySpacing.lg))
        }
    }
}
