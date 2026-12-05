package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.database.InterviewQuestionEntity
import com.example.domain.GlobalEnglishHelper
import com.example.models.InterviewCategory
import com.example.models.InterviewEvaluation
import com.example.models.InterviewRound
import com.example.speech.SpeechRecognitionState
import com.example.ui.MainDashboardState
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.BilingualMeaningCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlobalEnglishComparisonCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.components.SpeechInputPanel
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SpeakReadyMotion
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterviewSimulatorScreen(
    state: MainDashboardState,
    isTtsSpeaking: Boolean,
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    lastEvaluation: InterviewEvaluation?,
    rmsLevel: Float = 0f,
    onBack: () -> Unit,
    onSpeakText: (String, Float) -> Unit,
    onStopAudio: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onResetSpeech: () -> Unit,
    onEvaluateAnswer: (InterviewQuestionEntity, String) -> Unit,
    onClearEvaluation: () -> Unit,
    onUnlockBonusRound: () -> Unit,
    onOpenAiCompanion: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val activity = LocalActivity.current
    var selectedRound by remember { mutableStateOf<InterviewRound?>(null) }
    var selectedCategory by remember { mutableStateOf(InterviewCategory.HR.id) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var typedAnswer by remember { mutableStateOf("") }
    var showSampleAnswer by remember { mutableStateOf(false) }
    var showStarGuide by remember { mutableStateOf(false) }
    var timerRunning by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var adMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && secondsLeft > 0) {
            delay(1_000L)
            secondsLeft -= 1
        }
        if (secondsLeft == 0) {
            timerRunning = false
        }
    }

    val categoryQuestions = remember(state.interviewQuestions, selectedCategory, selectedRound) {
        val byCat = state.interviewQuestions.filter { it.categoryId == selectedCategory }
        when (selectedRound) {
            InterviewRound.INTRODUCTION -> byCat.take(3).ifEmpty { state.interviewQuestions.take(4) }
            InterviewRound.BASIC_HR -> state.interviewQuestions.filter { it.categoryId == InterviewCategory.HR.id || it.categoryId == InterviewCategory.FRESHER.id }
            InterviewRound.COMMUNICATION -> state.interviewQuestions.filter { it.categoryId == InterviewCategory.GENERAL.id || it.categoryId == InterviewCategory.TECHNICAL.id }
            InterviewRound.SITUATIONAL -> state.interviewQuestions.filter { it.categoryId == InterviewCategory.CUSTOMER_SERVICE.id || it.categoryId == InterviewCategory.SALES.id }
            InterviewRound.PROFESSIONAL -> state.interviewQuestions.filter { it.categoryId == InterviewCategory.MANAGEMENT.id || it.categoryId == InterviewCategory.HR.id }
            null -> byCat
        }
    }
    val currentQuestion = categoryQuestions.getOrNull(currentIndex.coerceIn(0, (categoryQuestions.size - 1).coerceAtLeast(0)))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Interview Simulator (${state.interviewQuestions.size} Qs)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .testTag("interview_lazy_column"),
            contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
        ) {
            // 5 Interview Round Progression Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Career Interview Rounds",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedRound == null,
                                onClick = {
                                    selectedRound = null
                                    currentIndex = 0
                                    typedAnswer = ""
                                    showSampleAnswer = false
                                    onResetSpeech()
                                    onClearEvaluation()
                                },
                                label = { Text("By Track") }
                            )
                        }
                        items(InterviewRound.entries, key = { it.roundNumber }) { round ->
                            FilterChip(
                                selected = selectedRound == round,
                                onClick = {
                                    selectedRound = round
                                    currentIndex = 0
                                    typedAnswer = ""
                                    showSampleAnswer = false
                                    timerRunning = false
                                    secondsLeft = 60
                                    onResetSpeech()
                                    onClearEvaluation()
                                },
                                label = { Text(round.title) }
                            )
                        }
                    }
                    selectedRound?.let { r ->
                        Text(r.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Track category filter chips
            if (selectedRound == null) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(InterviewCategory.entries, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat.id,
                                onClick = {
                                    selectedCategory = cat.id
                                    currentIndex = 0
                                    typedAnswer = ""
                                    showSampleAnswer = false
                                    timerRunning = false
                                    secondsLeft = 60
                                    onResetSpeech()
                                    onClearEvaluation()
                                },
                                label = { Text(cat.label) }
                            )
                        }
                    }
                }
            }

            // Expandable STAR Method + 60s Mock Timer Bar
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Text(
                                    text = if (state.bonusMockUnlocked) "Timed Mock (Bonus Unlocked): ${secondsLeft}s" else "Mock Answer Timer: ${secondsLeft}s",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = {
                                    if (secondsLeft == 0) secondsLeft = 60
                                    timerRunning = !timerRunning
                                }) {
                                    Text(if (timerRunning) "Pause" else "Start")
                                }
                                OutlinedButton(onClick = {
                                    timerRunning = false
                                    secondsLeft = 60
                                }) {
                                    Text("Reset")
                                }
                            }
                        }
                        val animatedTimerProgress by animateFloatAsState(
                            targetValue = (secondsLeft / 60f).coerceIn(0f, 1f),
                            animationSpec = SpeakReadyMotion.fastSpec(state.settings.reducedMotion),
                            label = "interview_timer_progress"
                        )
                        LinearProgressIndicator(
                            progress = { animatedTimerProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showStarGuide = !showStarGuide },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "STAR Answer Framework Guide",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = if (showStarGuide) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = "Toggle STAR guide"
                            )
                        }
                        AnimatedVisibility(visible = showStarGuide) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("• S (Situation): Briefly set the context or project.", style = MaterialTheme.typography.bodySmall)
                                Text("• T (Task): Explain your responsibility or challenge.", style = MaterialTheme.typography.bodySmall)
                                Text("• A (Action): Describe the concrete steps you took.", style = MaterialTheme.typography.bodySmall)
                                Text("• R (Result): Share the measurable outcome or lesson.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            if (currentQuestion == null) {
                item {
                    EmptyStateCard(
                        title = "No Questions in This Track",
                        message = "Choose another interview round or category filter above to practise.",
                        actionLabel = "Show All HR Questions",
                        onAction = {
                            selectedRound = null
                            selectedCategory = InterviewCategory.HR.id
                            currentIndex = 0
                        }
                    )
                }
            } else {
                item {
                    SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                        Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Question ${currentIndex + 1} of ${categoryQuestions.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                if (currentQuestion.practiceCount > 0) {
                                    Text(
                                        text = "Best: ${currentQuestion.bestScore}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Text(
                                text = currentQuestion.question,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            AudioPlaybackBar(
                                textToSpeak = currentQuestion.question,
                                defaultRate = state.settings.speechSpeed,
                                isSpeaking = isTtsSpeaking,
                                onSpeak = onSpeakText,
                                onStop = onStopAudio
                            )

                            BilingualMeaningCard(
                                language = state.settings.nativeLanguage,
                                hindiText = currentQuestion.hindiExplanation,
                                gujaratiText = currentQuestion.gujaratiExplanation
                            )

                            Text(
                                text = "Key Vocabulary: ${currentQuestion.keyVocabulary}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Tip: ${currentQuestion.improvementTips}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = { showSampleAnswer = !showSampleAnswer },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (showSampleAnswer) "Hide Example Answer" else "View Example Answer")
                            }

                            if (showSampleAnswer) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                                ) {
                                    Column(modifier = Modifier.padding(SpeakReadySpacing.md), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                                        Text(currentQuestion.exampleAnswer, style = MaterialTheme.typography.bodyMedium)
                                        OutlinedButton(onClick = {
                                            onSpeakText(currentQuestion.exampleAnswer, state.settings.speechSpeed)
                                        }) {
                                            Text("Listen to Model Answer")
                                        }
                                    }
                                }
                            }

                            val variantNote = remember(currentQuestion.id) {
                                GlobalEnglishHelper.findForText(
                                    "${currentQuestion.question} ${currentQuestion.exampleAnswer}"
                                )
                            }
                            if (variantNote != null) {
                                GlobalEnglishComparisonCard(
                                    note = variantNote,
                                    selectedVariant = state.settings.englishVariant
                                )
                            }
                        }
                    }
                }

                item {
                    SpeechInputPanel(
                        speechState = speechState,
                        speechAvailable = speechAvailable,
                        typedInput = typedAnswer,
                        onTypedInputChange = { typedAnswer = it },
                        onStartListening = onStartListening,
                        onStopListening = onStopListening,
                        onSubmitAnswer = { answer ->
                            timerRunning = false
                            onEvaluateAnswer(currentQuestion, answer)
                        },
                        submitLabel = "Evaluate Interview Answer (+35 XP)",
                        rmsLevel = rmsLevel,
                        reducedMotion = state.settings.reducedMotion,
                        soundFeedbackEnabled = state.settings.soundEffectsEnabled
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (currentIndex > 0) {
                                    currentIndex -= 1
                                    typedAnswer = ""
                                    showSampleAnswer = false
                                    timerRunning = false
                                    secondsLeft = 60
                                    onResetSpeech()
                                    onClearEvaluation()
                                }
                            },
                            enabled = currentIndex > 0,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Previous")
                        }
                        OutlinedButton(
                            onClick = {
                                if (currentIndex < categoryQuestions.lastIndex) {
                                    currentIndex += 1
                                    typedAnswer = ""
                                    showSampleAnswer = false
                                    timerRunning = false
                                    secondsLeft = 60
                                    onResetSpeech()
                                    onClearEvaluation()
                                }
                            },
                            enabled = currentIndex < categoryQuestions.lastIndex,
                            modifier = Modifier.weight(1f).testTag("next_interview_q_button")
                        ) {
                            Text("Next Question")
                        }
                    }
                }
            }

            if (lastEvaluation != null) {
                item {
                    Card(
                        shape = SpeakReadyRadii.cardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                    ) {
                        Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                            Text(
                                text = "Practice Feedback Indicators (${lastEvaluation.overallIndicatorPercent}%)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            RubricBar("Addresses Question", lastEvaluation.addressesQuestionScore, state.settings.reducedMotion)
                            RubricBar("Example & Evidence", lastEvaluation.exampleEvidenceScore, state.settings.reducedMotion)
                            RubricBar("Structure & Clarity", lastEvaluation.structureClarityScore, state.settings.reducedMotion)
                            RubricBar("Situational Language", lastEvaluation.situationalLanguageScore, state.settings.reducedMotion)
                            RubricBar("Grammar Slip Check", lastEvaluation.grammarSlipCheckScore, state.settings.reducedMotion)

                            if (lastEvaluation.evidenceNotes.isNotEmpty()) {
                                Text("Evidence Detected:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                lastEvaluation.evidenceNotes.forEach { note ->
                                    Text("• $note", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            lastEvaluation.strengths.forEach {
                                Text("+ $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            lastEvaluation.improvements.forEach {
                                Text("• $it", style = MaterialTheme.typography.bodySmall)
                            }
                            OutlinedButton(
                                onClick = onOpenAiCompanion,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricViolet)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Optional: Practise Live Follow-Up with AI Coach")
                            }
                            Text(
                                text = lastEvaluation.disclaimer,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                if (state.bonusMockUnlocked) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SuccessGreen.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = SuccessGreen)
                            Text(
                                text = "Bonus Timed Mock Mode unlocked! Use the 60s timer above to simulate real interview pacing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            AdManager.showOptionalRewardedAd(
                                activity = activity,
                                onRewardEarned = {
                                    onUnlockBonusRound()
                                    timerRunning = true
                                    adMessage = "Bonus timed mock round unlocked!"
                                },
                                onUnavailable = { msg -> adMessage = msg }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.PlayCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Optional: Watch Ad for Bonus Timed Mock Badge")
                    }
                }
                adMessage?.let {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun RubricBar(label: String, score: Int, reducedMotion: Boolean = false) {
    val animatedScore by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = SpeakReadyMotion.progressSpec(reducedMotion),
        label = "rubric_$label"
    )
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("$score%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { animatedScore },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}
