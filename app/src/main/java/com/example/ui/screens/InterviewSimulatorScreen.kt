package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.database.InterviewQuestionEntity
import com.example.models.InterviewCategory
import com.example.models.InterviewEvaluation
import com.example.speech.SpeechRecognitionState
import com.example.ui.MainDashboardState
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.BilingualMeaningCard
import com.example.ui.components.SpeechInputPanel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterviewSimulatorScreen(
    state: MainDashboardState,
    isTtsSpeaking: Boolean,
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    lastEvaluation: InterviewEvaluation?,
    onBack: () -> Unit,
    onSpeakText: (String, Float) -> Unit,
    onStopAudio: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onResetSpeech: () -> Unit,
    onEvaluateAnswer: (InterviewQuestionEntity, String) -> Unit,
    onClearEvaluation: () -> Unit,
    onUnlockBonusRound: () -> Unit
) {
    val activity = LocalContext.current as? Activity
    var selectedCategory by remember { mutableStateOf(InterviewCategory.HR.id) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var typedAnswer by remember { mutableStateOf("") }
    var showSampleAnswer by remember { mutableStateOf(false) }
    var adMessage by remember { mutableStateOf<String?>(null) }

    if (speechState is SpeechRecognitionState.Result && typedAnswer != speechState.transcript) {
        typedAnswer = speechState.transcript
    }

    val categoryQuestions = remember(state.interviewQuestions, selectedCategory) {
        state.interviewQuestions.filter { it.categoryId == selectedCategory }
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
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                                onResetSpeech()
                                onClearEvaluation()
                            },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            if (currentQuestion != null) {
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
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(currentQuestion.exampleAnswer, style = MaterialTheme.typography.bodyMedium)
                                        OutlinedButton(onClick = {
                                            onSpeakText(currentQuestion.exampleAnswer, state.settings.speechSpeed)
                                        }) {
                                            Text("Listen to Model Answer")
                                        }
                                    }
                                }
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
                            onEvaluateAnswer(currentQuestion, answer)
                        },
                        submitLabel = "Evaluate Interview Answer"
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
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Practice Feedback Summary (${lastEvaluation.overallScore}%)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            RubricBar("Relevance", lastEvaluation.relevanceScore)
                            RubricBar("Completeness", lastEvaluation.completenessScore)
                            RubricBar("Grammar", lastEvaluation.grammarScore)
                            RubricBar("Vocabulary", lastEvaluation.vocabularyScore)
                            RubricBar("Clarity", lastEvaluation.clarityScore)
                            RubricBar("Professional Tone", lastEvaluation.professionalToneScore)

                            lastEvaluation.strengths.forEach {
                                Text("+ $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            lastEvaluation.improvements.forEach {
                                Text("• $it", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = "Scoring Criteria: Evaluates word relevance, answer depth (25+ words), basic sentence structure, key terms, and formal tone. Practice scores are guidance only and never guarantee real interview outcomes.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        AdManager.showOptionalRewardedAd(
                            activity = activity,
                            onRewardEarned = {
                                onUnlockBonusRound()
                                adMessage = "Bonus timed mock round unlocked!"
                            },
                            onUnavailable = { msg -> adMessage = msg }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.PlayCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Optional: Watch Ad for Extra Mock Round")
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
private fun RubricBar(label: String, score: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("$score%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}
