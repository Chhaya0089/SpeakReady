package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SettingsVoice
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.EvaluationEngine
import com.example.models.ListeningExerciseType
import com.example.models.TtsProviderState
import com.example.ui.MainDashboardState
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListeningScreen(
    state: MainDashboardState,
    isTtsSpeaking: Boolean,
    ttsProviderState: TtsProviderState,
    onBack: () -> Unit,
    onSpeakText: (String, Float) -> Unit,
    onStopAudio: () -> Unit,
    onInstallVoiceData: () -> Unit,
    onOpenLanguagePacks: () -> Unit,
    onRecordListeningAttempt: (itemId: String, title: String, scorePercent: Int, response: String, feedback: String) -> Unit
) {
    BackHandler(onBack = onBack)

    val langDesc = state.activeLanguageDescriptor
    val exercises = state.listeningExercises
    var selectedIdx by remember(langDesc.id) { mutableIntStateOf(0) }
    val safeIndex = selectedIdx.coerceIn(0, (exercises.size - 1).coerceAtLeast(0))
    val current = exercises.getOrNull(safeIndex)

    var selectedOption by remember(langDesc.id, current?.id) { mutableStateOf("") }
    var dictationText by remember(langDesc.id, current?.id) { mutableStateOf("") }
    val arrangedTokens = remember(langDesc.id, current?.id) { mutableStateListOf<String>() }
    var showTranscript by remember(langDesc.id, current?.id) { mutableStateOf(false) }
    var resultFeedback by remember(langDesc.id, current?.id) { mutableStateOf<Pair<Int, String>?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Listening Studio · ${langDesc.displayName}") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("listening_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenLanguagePacks) {
                        Icon(Icons.Filled.SettingsVoice, contentDescription = "Voice & Language Packs")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .testTag("listening_lazy_column"),
            contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
        ) {
            // Transparent synthetic audio disclosure banner
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Synthetic Device Voice (TTS)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = ttsProviderState.statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (ttsProviderState.voiceMissingForTarget) {
                item {
                    OutlinedButton(
                        onClick = onInstallVoiceData,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("listening_install_voice_button")
                    ) {
                        Text("Install System Voice Data (${langDesc.bcp47Tag})")
                    }
                }
            }

            if (exercises.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No listening exercises for ${langDesc.displayName}",
                        message = "Choose another language or inspect Language Packs."
                    )
                }
                return@LazyColumn
            }

            if (exercises.size > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(exercises) { idx, item ->
                            FilterChip(
                                selected = safeIndex == idx,
                                onClick = { selectedIdx = idx },
                                label = { Text("${idx + 1}. ${item.type.label}") }
                            )
                        }
                    }
                }
            }

            current?.let { ex ->
                item {
                    SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${ex.cefrLevel.code} · ${ex.type.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricViolet,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = ElectricViolet)
                            }
                            Text(ex.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            AudioPlaybackBar(
                                textToSpeak = ex.audioPromptText,
                                defaultRate = state.settings.speechSpeed,
                                isSpeaking = isTtsSpeaking,
                                onSpeak = onSpeakText,
                                onStop = onStopAudio
                            )

                            OutlinedButton(
                                onClick = { showTranscript = !showTranscript },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(if (showTranscript) "Hide Transcript" else "Reveal Transcript & Meaning")
                            }

                            if (showTranscript) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(ex.audioPromptText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(ex.meaningHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(ex.questionPrompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

                            when (ex.type) {
                                ListeningExerciseType.LISTEN_AND_SELECT,
                                ListeningExerciseType.FILL_MISSING_WORD -> {
                                    ex.options.forEachIndexed { optIdx, opt ->
                                        val isPicked = selectedOption == opt
                                        OutlinedButton(
                                            onClick = { selectedOption = opt },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("listening_option_$optIdx"),
                                            shape = SpeakReadyRadii.buttonShape,
                                            border = BorderStroke(
                                                if (isPicked) 2.dp else 1.dp,
                                                if (isPicked) ElectricViolet else MaterialTheme.colorScheme.outlineVariant
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(opt, modifier = Modifier.weight(1f))
                                                if (isPicked) Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = ElectricViolet)
                                            }
                                        }
                                    }
                                }

                                ListeningExerciseType.ARRANGE_WORDS -> {
                                    Text(
                                        text = if (arrangedTokens.isEmpty()) "Tap tokens below in the order you heard:" else arrangedTokens.joinToString(" "),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ex.scrambledTokens.forEach { tok ->
                                            val used = tok in arrangedTokens
                                            FilterChip(
                                                selected = used,
                                                onClick = {
                                                    if (used) arrangedTokens.remove(tok) else arrangedTokens.add(tok)
                                                },
                                                label = { Text(tok) }
                                            )
                                        }
                                    }
                                }

                                ListeningExerciseType.DICTATION,
                                ListeningExerciseType.LISTEN_AND_REPEAT -> {
                                    OutlinedTextField(
                                        value = dictationText,
                                        onValueChange = { dictationText = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("listening_dictation_input"),
                                        label = { Text("Type what you heard in ${langDesc.displayName}") },
                                        minLines = 2,
                                        shape = SpeakReadyRadii.buttonShape
                                    )
                                }
                            }

                            val answerText = when (ex.type) {
                                ListeningExerciseType.LISTEN_AND_SELECT,
                                ListeningExerciseType.FILL_MISSING_WORD -> selectedOption
                                ListeningExerciseType.ARRANGE_WORDS -> arrangedTokens.joinToString(" ")
                                ListeningExerciseType.DICTATION,
                                ListeningExerciseType.LISTEN_AND_REPEAT -> dictationText
                            }

                            Button(
                                onClick = {
                                    val score = when (ex.type) {
                                        ListeningExerciseType.LISTEN_AND_SELECT,
                                        ListeningExerciseType.FILL_MISSING_WORD -> {
                                            if (answerText == ex.correctAnswer) 100 else 35
                                        }
                                        else -> {
                                            EvaluationEngine.compareSpokenSentence(
                                                expected = ex.correctAnswer,
                                                spoken = answerText,
                                                bcp47Tag = langDesc.bcp47Tag
                                            ).orderedCoveragePercent
                                        }
                                    }
                                    val msg = if (score >= 85) {
                                        "Great ear! Matched target answer closely ($score%)."
                                    } else {
                                        "Expected: '${ex.correctAnswer}'. Listen again at 0.75x speed."
                                    }
                                    resultFeedback = score to msg
                                    onRecordListeningAttempt(ex.id, ex.title, score, answerText, msg)
                                },
                                enabled = answerText.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("listening_check_button"),
                                shape = SpeakReadyRadii.buttonShape
                            ) {
                                Text("Check Listening (+20 XP)")
                            }

                            resultFeedback?.let { (pct, msg) ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SuccessGreen.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "$pct% · $msg",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
