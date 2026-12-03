package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.domain.EvaluationEngine
import com.example.models.BossChallengeSpec
import com.example.speech.SpeechRecognitionState
import com.example.ui.MainDashboardState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.components.SpeechInputPanel
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.SpeakReadyMotion
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BossChallengeScreen(
    state: MainDashboardState,
    initialBossId: String = "",
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    rmsLevel: Float,
    onBack: () -> Unit,
    onSpeakText: (String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onResetSpeech: () -> Unit,
    onCompleteBoss: (BossChallengeSpec, Int, Boolean) -> Unit
) {
    var activeBoss by remember(initialBossId) {
        mutableStateOf(
            if (initialBossId.isNotBlank()) {
                state.bossChallenges.firstOrNull { it.id == initialBossId }
            } else null
        )
    }
    var questionIndex by remember(activeBoss?.id) { mutableIntStateOf(0) }
    var selectedOption by remember(activeBoss?.id, questionIndex) { mutableIntStateOf(-1) }
    var spokenInput by remember(activeBoss?.id, questionIndex) { mutableStateOf("") }
    var stepChecked by remember(activeBoss?.id, questionIndex) { mutableStateOf(false) }
    var stepPassed by remember(activeBoss?.id, questionIndex) { mutableStateOf(false) }
    var correctTotal by remember(activeBoss?.id) { mutableIntStateOf(0) }
    var finished by remember(activeBoss?.id) { mutableStateOf(false) }

    BackHandler {
        if (activeBoss != null && initialBossId.isBlank()) {
            activeBoss = null
        } else {
            onBack()
        }
    }

    if (speechState is SpeechRecognitionState.Result && spokenInput != speechState.transcript) {
        spokenInput = speechState.transcript
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(activeBoss?.title ?: "Boss Checkpoints") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (activeBoss != null && initialBossId.isBlank()) {
                            activeBoss = null
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val boss = activeBoss
        if (boss == null) {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .testTag("boss_list"),
                contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
            ) {
                item {
                    Text(
                        text = "Defeat chapter bosses by scoring ${state.bossChallenges.firstOrNull()?.passingPercent ?: 70}%+ across quiz and live speaking checkpoints.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.bossChallenges.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Boss Checkpoints Loading",
                            message = "Chapter mastery bosses will appear here once curriculum data is initialized."
                        )
                    }
                } else {
                    items(state.bossChallenges, key = { it.id }) { spec ->
                        val best = state.bossResults.filter { it.bossId == spec.id }.maxByOrNull { it.scorePercent }
                        val passed = state.bossResults.any { it.bossId == spec.id && it.passed }
                        SpeakReadyCard(
                            onClick = { activeBoss = spec },
                            selected = passed,
                            reducedMotion = state.settings.reducedMotion,
                            containerColor = if (passed) SuccessGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("boss_card_${spec.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
                            ) {
                                Icon(
                                    imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (passed) SuccessGreen else AmberTertiary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(spec.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(spec.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    val meta = if (best != null) {
                                        "Best: ${best.scorePercent}% • ${if (passed) "Defeated" else "Retry anytime"}"
                                    } else {
                                        "${spec.questions.size} rounds • +${spec.xpReward} XP"
                                    }
                                    Text(meta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        } else if (finished) {
            val total = boss.questions.size.coerceAtLeast(1)
            val pct = (correctTotal * 100) / total
            val didPass = pct >= boss.passingPercent
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.testTag("boss_summary_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (didPass) SuccessGreen.copy(alpha = 0.14f) else AmberContainer
                    ),
                    border = BorderStroke(1.5.dp, if (didPass) SuccessGreen else AmberTertiary)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (didPass) "Boss Defeated!" else "Almost There!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (didPass) SuccessGreen else OnAmberContainer
                        )
                        Text(
                            text = "Score: $correctTotal/$total ($pct%)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (didPass) {
                                "Outstanding mastery! +${boss.xpReward} XP and boss badge recorded."
                            } else {
                                "You need ${boss.passingPercent}% to defeat this boss. Review the weak items and try again!"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Button(
                    onClick = {
                        questionIndex = 0
                        correctTotal = 0
                        finished = false
                        onResetSpeech()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Replay Boss Challenge")
                }
                OutlinedButton(
                    onClick = {
                        if (initialBossId.isBlank()) activeBoss = null else onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Done")
                }
            }
        } else {
            val q = boss.questions[questionIndex]
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Checkpoint ${questionIndex + 1} / ${boss.questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Pass: ${boss.passingPercent}%+",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { (questionIndex + 1) / boss.questions.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Text(q.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                if (q.type == "quiz") {
                    q.options.forEachIndexed { idx, opt ->
                        val picked = selectedOption == idx
                        val right = idx == q.correctOptionIndex
                        val targetBorder = when {
                            stepChecked && right -> SuccessGreen
                            stepChecked && picked && !right -> MaterialTheme.colorScheme.error
                            picked -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        val border by animateColorAsState(
                            targetValue = targetBorder,
                            animationSpec = SpeakReadyMotion.fastSpec(state.settings.reducedMotion),
                            label = "boss_option_border_$idx"
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !stepChecked) {
                                    selectedOption = idx
                                    stepPassed = idx == q.correctOptionIndex
                                    if (stepPassed) correctTotal += 1
                                    stepChecked = true
                                },
                            shape = SpeakReadyRadii.buttonShape,
                            border = BorderStroke(1.5.dp, border),
                            color = if (picked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("\"${q.expectedSentence}\"", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            OutlinedButton(onClick = { onSpeakText(q.expectedSentence) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Listen Sample")
                            }
                        }
                    }

                    SpeechInputPanel(
                        speechState = speechState,
                        speechAvailable = speechAvailable,
                        typedInput = spokenInput,
                        onTypedInputChange = { spokenInput = it },
                        onStartListening = onStartListening,
                        onStopListening = onStopListening,
                        onSubmitAnswer = { answer ->
                            val res = EvaluationEngine.compareSpokenSentence(q.expectedSentence, answer)
                            stepPassed = res.wordOverlapPercent >= 60
                            if (stepPassed && !stepChecked) {
                                correctTotal += 1
                            }
                            stepChecked = true
                        },
                        submitLabel = "Submit Speaking Checkpoint",
                        rmsLevel = rmsLevel,
                        reducedMotion = state.settings.reducedMotion,
                        soundFeedbackEnabled = state.settings.soundEffectsEnabled
                    )
                }

                if (stepChecked) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (stepPassed) SuccessGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (stepPassed) "Checkpoint Passed!" else "Needs Review",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Button(
                        onClick = {
                            if (questionIndex < boss.questions.lastIndex) {
                                questionIndex += 1
                                onResetSpeech()
                            } else {
                                val pct = (correctTotal * 100) / boss.questions.size.coerceAtLeast(1)
                                val didPass = pct >= boss.passingPercent
                                onCompleteBoss(boss, pct, didPass)
                                finished = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("boss_next_button")
                    ) {
                        Text(if (questionIndex < boss.questions.lastIndex) "Next Checkpoint" else "Finish Boss Challenge")
                    }
                }
            }
        }
    }
}
