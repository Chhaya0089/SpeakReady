package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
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
import com.example.models.LearningTrack
import com.example.models.SpeakingComparisonResult
import com.example.models.UiExperienceMode
import com.example.speech.SpeechRecognitionState
import com.example.ui.MainDashboardState
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.BilingualMeaningCard
import com.example.ui.components.SpeechInputPanel
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.FreshMint
import com.example.ui.theme.OnAmberContainer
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
    onOpenBossChallenge: (String) -> Unit = {}
) {
    var selectedTrackId by remember { mutableStateOf(LearningTrack.BASICS.id) }
    var searchQuery by remember { mutableStateOf("") }
    val uiMode = state.settings.uiExperienceMode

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
        contentPadding = PaddingValues(16.dp),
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

        // Hub Cards for Vocabulary, Grammar, Interview, Roleplay, 30-Day Challenge, Bosses
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    ModulePillCard(
                        title = "Vocabulary",
                        subtitle = "${state.progress.totalVocabularyLearned}/${state.vocabulary.size} learned",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        onClick = onOpenVocabulary,
                        tag = "learn_vocab_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Grammar & Quiz",
                        subtitle = "$grammarDone/${state.grammarLessons.size} topics",
                        icon = Icons.Filled.Spellcheck,
                        onClick = onOpenGrammar,
                        tag = "learn_grammar_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Boss Checkpoints",
                        subtitle = "${state.bossChallenges.size} mastery tests",
                        icon = Icons.Filled.EmojiEvents,
                        onClick = { onOpenBossChallenge(trackBoss?.id.orEmpty()) },
                        tag = "learn_boss_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Interview Prep",
                        subtitle = "${state.interviewQuestions.size} questions",
                        icon = Icons.Filled.WorkOutline,
                        onClick = onOpenInterview,
                        tag = "learn_interview_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "Roleplay",
                        subtitle = "${state.roleplayScenarios.size} scenarios",
                        icon = Icons.Filled.AutoAwesome,
                        onClick = onOpenRoleplay,
                        tag = "learn_roleplay_hub"
                    )
                }
                item {
                    ModulePillCard(
                        title = "30-Day Plan",
                        subtitle = "$challengeDone/30 days",
                        icon = Icons.Filled.CalendarToday,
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
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Track selector chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No matching lessons found", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Try searching another topic like greetings, interview, salary, or email.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = { searchQuery = "" }) {
                            Text("Show All Track Lessons")
                        }
                    }
                }
            }
        } else {
            val firstBatch = filteredLessons.take(4)
            itemsIndexed(firstBatch, key = { _, item -> item.id }) { idx, lesson ->
                JourneySteppingNodeCard(
                    lesson = lesson,
                    isCurrentStage = lesson.id == currentStageId,
                    showConnectorBelow = idx < filteredLessons.lastIndex,
                    isPlayMap = uiMode == UiExperienceMode.PLAY,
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
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (bossPassed) SuccessGreen.copy(alpha = 0.14f) else AmberContainer.copy(alpha = 0.7f)
                        ),
                        border = BorderStroke(
                            1.5.dp,
                            if (bossPassed) SuccessGreen else AmberTertiary
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
    onClick: () -> Unit
) {
    Column {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .testTag("lesson_card_${lesson.id}"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isCurrentStage) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            border = BorderStroke(
                width = if (isCurrentStage) 2.dp else 1.dp,
                color = when {
                    isCurrentStage -> ElectricViolet
                    lesson.isCompleted -> SuccessGreen.copy(alpha = 0.5f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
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
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(lesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f, fill = false))
                        if (isCurrentStage && isPlayMap) {
                            Surface(shape = RoundedCornerShape(6.dp), color = ElectricViolet) {
                                Text(
                                    text = "CURRENT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${lesson.objective} • ${lesson.estimatedMinutes}m • +15 XP",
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
    onClick: () -> Unit,
    tag: String
) {
    Card(
        modifier = Modifier
            .width(156.dp)
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
    onRecordQuizResult: (String, Int, Int) -> Unit = { _, _, _ -> },
    onMarkCompleted: (LessonEntity) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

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
            Column(modifier = Modifier.padding(padding).padding(20.dp)) {
                Text("Lesson not found.")
            }
        }
        return
    }

    var selectedQuizOption by remember(lesson.id) { mutableIntStateOf(-1) }
    var quizSubmitted by remember(lesson.id) { mutableStateOf(false) }
    var typedPractice by remember(lesson.id) { mutableStateOf("") }
    var practiceResult by remember(lesson.id) { mutableStateOf<SpeakingComparisonResult?>(null) }
    var savedBanner by remember(lesson.id) { mutableStateOf(false) }

    if (speechState is SpeechRecognitionState.Result && typedPractice != speechState.transcript) {
        typedPractice = speechState.transcript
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                }
            }

            // Example Conversation
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        reducedMotion = state.settings.reducedMotion,
                        soundFeedbackEnabled = state.settings.soundEffectsEnabled
                    )
                    practiceResult?.let { res ->
                        val expectedTokens = remember(res) {
                            res.expected
                                .lowercase()
                                .replace(Regex("[^a-z0-9'\\s]"), " ")
                                .split(Regex("\\s+"))
                                .filter { it.isNotBlank() }
                                .distinct()
                        }
                        val missingSet = remember(res) { res.missingWords.map { it.lowercase() }.toSet() }
                        val matchedWords = remember(expectedTokens, missingSet) {
                            expectedTokens.filter { it !in missingSet }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SuccessGreen.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Matched ${res.matchedWordsCount}/${res.totalExpectedWords} key words (${res.wordOverlapPercent}%)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (matchedWords.isNotEmpty() || res.missingWords.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            }
                        }
                    }
                }
            }

            // Mini Quiz
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("Quick Lesson Check", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(lesson.quizQuestion, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)

                    val options = listOf(lesson.quizOptionA, lesson.quizOptionB, lesson.quizOptionC, lesson.quizOptionD)
                    options.forEachIndexed { idx, opt ->
                        val isSelected = selectedQuizOption == idx
                        val isCorrect = idx == lesson.quizCorrectIndex
                        val borderColor = when {
                            quizSubmitted && isCorrect -> SuccessGreen
                            quizSubmitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                            isSelected -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !quizSubmitted) { selectedQuizOption = idx },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, borderColor),
                            color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (!quizSubmitted) {
                        Button(
                            onClick = {
                                quizSubmitted = true
                                val gotCorrect = selectedQuizOption == lesson.quizCorrectIndex
                                onRecordQuizResult("${lesson.title} Check", 1, if (gotCorrect) 1 else 0)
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
                    }
                }
            }

            Button(
                onClick = {
                    onMarkCompleted(lesson)
                    AdManager.onLessonCompletedNaturalTransition(activity, state.settings.uiExperienceMode)
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("complete_lesson_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (lesson.isCompleted) "Completed (Practice Again)" else "Mark Lesson Completed (+15 XP)")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
