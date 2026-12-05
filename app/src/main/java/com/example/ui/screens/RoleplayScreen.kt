package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.EvaluationEngine
import com.example.domain.GlobalEnglishHelper
import com.example.models.RoleplayScenario
import com.example.speech.SpeechRecognitionState
import com.example.ui.MainDashboardState
import com.example.ui.components.BilingualMeaningCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlobalEnglishComparisonCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.components.SpeechInputPanel
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleplayScreen(
    state: MainDashboardState,
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    onBack: () -> Unit,
    onSpeakText: (String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onResetSpeech: () -> Unit,
    onCompleteRoleplay: (String, Int) -> Unit
) {
    var activeScenario by remember { mutableStateOf<RoleplayScenario?>(null) }
    var stepIndex by remember { mutableIntStateOf(0) }
    var selectedResponse by remember { mutableStateOf("") }
    var typedCustom by remember { mutableStateOf("") }
    var showAlternative by remember { mutableStateOf(false) }
    var stepScores by remember { mutableStateOf(listOf<Int>()) }
    var finished by remember { mutableStateOf(false) }

    BackHandler(enabled = activeScenario != null) {
        activeScenario = null
        stepIndex = 0
        finished = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(activeScenario?.title ?: "Workplace Roleplay") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (activeScenario != null) {
                            activeScenario = null
                            stepIndex = 0
                            finished = false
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
        val scenario = activeScenario
        if (scenario == null) {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
            ) {
                item {
                    Text(
                        text = "Practise real office & customer dialogues step by step. Deterministic offline scenarios work anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.roleplayScenarios.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Roleplay Scenarios Loaded",
                            message = "Workplace dialogue scenarios will appear once local curriculum data finishes loading."
                        )
                    }
                } else {
                    items(state.roleplayScenarios, key = { it.id }) { item ->
                        SpeakReadyCard(
                            onClick = {
                                activeScenario = item
                                stepIndex = 0
                                selectedResponse = ""
                                typedCustom = ""
                                showAlternative = false
                                stepScores = emptyList()
                                finished = false
                            },
                            reducedMotion = state.settings.reducedMotion,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Surface(shape = RoundedCornerShape(SpeakReadySpacing.sm), color = MaterialTheme.colorScheme.secondaryContainer) {
                                        Text(
                                            text = "${item.difficulty} • ${item.steps.size} turns",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = SpeakReadySpacing.sm, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(item.roleContext, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                BilingualMeaningCard(
                                    language = state.settings.nativeLanguage,
                                    hindiText = item.hindiSummary,
                                    gujaratiText = item.gujaratiSummary
                                )
                            }
                        }
                    }
                }
            }
        } else if (finished) {
            val avg = if (stepScores.isEmpty()) 90 else stepScores.average().toInt()
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                            Text("Roleplay Completed!", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text("Completion Score: $avg%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("Great job finishing \"${scenario.title}\". Repeating workplace dialogues builds natural fluency.")
                    }
                }
                Button(
                    onClick = {
                        activeScenario = null
                        finished = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back to Scenarios")
                }
            }
        } else {
            val step = scenario.steps[stepIndex]
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Turn ${stepIndex + 1} of ${scenario.steps.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = step.speakerName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (stepIndex + 1) / scenario.steps.size.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }

                // Conversation partner chat bubble
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = step.speakerName,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(step.speakerName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    IconButton(onClick = { onSpeakText(step.promptEnglish) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen")
                                    }
                                }
                                Text(step.promptEnglish, style = MaterialTheme.typography.titleMedium)
                                BilingualMeaningCard(
                                    language = state.settings.nativeLanguage,
                                    hindiText = step.promptHindi,
                                    gujaratiText = step.promptGujarati
                                )
                            }
                        }
                    }
                }

                item {
                    Text("Choose a suggested reply or speak/type your own:", style = MaterialTheme.typography.titleSmall)
                }

                items(step.suggestedResponses) { option ->
                    val chosen = selectedResponse == option
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedResponse = option
                                typedCustom = option
                                showAlternative = true
                            },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (chosen) 2.dp else 1.dp,
                            color = if (chosen) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        color = if (chosen) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                    ) {
                        Text(option, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                    }
                }

                item {
                    SpeechInputPanel(
                        speechState = speechState,
                        speechAvailable = speechAvailable,
                        typedInput = typedCustom,
                        onTypedInputChange = { typedCustom = it },
                        onStartListening = onStartListening,
                        onStopListening = onStopListening,
                        onSubmitAnswer = {
                            showAlternative = true
                        },
                        submitLabel = "Check My Response",
                        reducedMotion = state.settings.reducedMotion,
                        soundFeedbackEnabled = state.settings.soundEffectsEnabled
                    )
                }

                if (showAlternative) {
                    item {
                        Card(
                            shape = SpeakReadyRadii.cardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                                Text("Polished Professional Alternative:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                Text(step.betterAlternative, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text("Vocabulary Tip: ${step.vocabularyTip}", style = MaterialTheme.typography.bodySmall)
                                OutlinedButton(
                                    onClick = { onSpeakText(step.betterAlternative) },
                                    shape = SpeakReadyRadii.buttonShape
                                ) {
                                    Text("Listen to Alternative")
                                }
                                val variantNote = remember(step.promptEnglish, step.betterAlternative) {
                                    GlobalEnglishHelper.findForText("${step.promptEnglish} ${step.betterAlternative}")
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
                        Button(
                            onClick = {
                                val matchedSuggested = step.suggestedResponses.any {
                                    it.equals(typedCustom.trim(), ignoreCase = true)
                                }
                                val stepScore = if (matchedSuggested) {
                                    90
                                } else {
                                    EvaluationEngine.compareSpokenSentence(
                                        step.betterAlternative,
                                        typedCustom
                                    ).orderedCoveragePercent.coerceIn(60, 95)
                                }
                                val updatedScores = stepScores + stepScore
                                stepScores = updatedScores
                                if (stepIndex < scenario.steps.lastIndex) {
                                    stepIndex += 1
                                    selectedResponse = ""
                                    typedCustom = ""
                                    showAlternative = false
                                    onResetSpeech()
                                } else {
                                    val finalScore = updatedScores.average().toInt()
                                    onCompleteRoleplay(scenario.title, finalScore)
                                    finished = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (stepIndex < scenario.steps.lastIndex) "Next Turn" else "Finish Roleplay")
                        }
                    }
                }
            }
        }
    }
}
