package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.models.LearningTrack
import com.example.models.SpeakingComparisonResult
import com.example.speech.SpeechRecognitionState
import com.example.ui.MainDashboardState
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.BilingualMeaningCard
import com.example.ui.components.SpeechInputPanel
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.SuccessGreen

private data class SpeakingPromptItem(
    val title: String,
    val english: String,
    val hindi: String,
    val gujarati: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeakingPracticeScreen(
    state: MainDashboardState,
    isTtsSpeaking: Boolean,
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    lastComparison: SpeakingComparisonResult?,
    onSpeakText: (String, Float) -> Unit,
    onStopAudio: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onResetSpeech: () -> Unit,
    onEvaluateSpeaking: (String, String) -> Unit,
    onClearEvaluation: () -> Unit,
    onSaveSentence: (String, String, String, String) -> Unit,
    onOpenInterview: () -> Unit,
    onOpenRoleplay: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("all") }

    val prompts = remember(state.lessons, state.savedSentences, selectedFilter) {
        when (selectedFilter) {
            "saved" -> state.savedSentences.map {
                SpeakingPromptItem(
                    title = it.sourceLabel.ifBlank { "Saved" },
                    english = it.englishText,
                    hindi = it.hindiNote.ifBlank { "सहेजा गया वाक्य" },
                    gujarati = it.gujaratiNote.ifBlank { "સાચવેલું વાક્ય" }
                )
            }
            "all" -> state.lessons.map {
                SpeakingPromptItem(it.title, it.englishSentence, it.hindiTranslation, it.gujaratiTranslation)
            }
            else -> state.lessons.filter { it.trackId == selectedFilter }.map {
                SpeakingPromptItem(it.title, it.englishSentence, it.hindiTranslation, it.gujaratiTranslation)
            }
        }
    }

    var selectedIndex by remember(selectedFilter) { mutableIntStateOf(0) }
    var typedInput by remember { mutableStateOf("") }
    var savedNote by remember { mutableStateOf(false) }

    if (speechState is SpeechRecognitionState.Result && typedInput != speechState.transcript) {
        typedInput = speechState.transcript
    }

    val safeIndex = selectedIndex.coerceIn(0, (prompts.size - 1).coerceAtLeast(0))
    val currentPrompt = prompts.getOrNull(safeIndex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("speaking_lazy_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Speaking Studio",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Listen, speak aloud, see word-by-word matches, and build natural rhythm.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Quick navigation into Interview Simulator & Workplace Roleplay
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenInterview,
                    modifier = Modifier.weight(1f).testTag("speak_open_interview"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.WorkOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Interview Sim")
                }
                OutlinedButton(
                    onClick = onOpenRoleplay,
                    modifier = Modifier.weight(1f).testTag("speak_open_roleplay"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.BusinessCenter, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Roleplay")
                }
            }
        }

        // Track filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedFilter == "all",
                        onClick = {
                            selectedFilter = "all"
                            typedInput = ""
                            savedNote = false
                            onResetSpeech()
                            onClearEvaluation()
                        },
                        label = { Text("All (${state.lessons.size})") }
                    )
                }
                if (state.savedSentences.isNotEmpty()) {
                    item {
                        FilterChip(
                            selected = selectedFilter == "saved",
                            onClick = {
                                selectedFilter = "saved"
                                typedInput = ""
                                savedNote = false
                                onResetSpeech()
                                onClearEvaluation()
                            },
                            label = { Text("Saved (${state.savedSentences.size})") }
                        )
                    }
                }
                items(LearningTrack.entries, key = { it.id }) { track ->
                    FilterChip(
                        selected = selectedFilter == track.id,
                        onClick = {
                            selectedFilter = track.id
                            typedInput = ""
                            savedNote = false
                            onResetSpeech()
                            onClearEvaluation()
                        },
                        label = { Text(track.title) }
                    )
                }
            }
        }

        // Sentence selector chips
        if (prompts.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(prompts) { idx, item ->
                        FilterChip(
                            selected = safeIndex == idx,
                            onClick = {
                                selectedIndex = idx
                                typedInput = ""
                                savedNote = false
                                onResetSpeech()
                                onClearEvaluation()
                            },
                            label = { Text("${idx + 1}. ${item.title.take(18)}") }
                        )
                    }
                }
            }
        }

        if (currentPrompt != null) {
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
                                text = currentPrompt.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            IconButton(onClick = {
                                onSaveSentence(
                                    currentPrompt.english,
                                    "Speaking Studio",
                                    currentPrompt.hindi,
                                    currentPrompt.gujarati
                                )
                                savedNote = true
                            }) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save sentence")
                            }
                        }

                        Text(
                            text = "\"${currentPrompt.english}\"",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (savedNote) {
                            Text(
                                text = "Saved to your practice sentences!",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen
                            )
                        }

                        AudioPlaybackBar(
                            textToSpeak = currentPrompt.english,
                            defaultRate = state.settings.speechSpeed,
                            isSpeaking = isTtsSpeaking,
                            onSpeak = onSpeakText,
                            onStop = onStopAudio
                        )

                        BilingualMeaningCard(
                            language = state.settings.nativeLanguage,
                            hindiText = currentPrompt.hindi,
                            gujaratiText = currentPrompt.gujarati
                        )
                    }
                }
            }

            item {
                SpeechInputPanel(
                    speechState = speechState,
                    speechAvailable = speechAvailable,
                    typedInput = typedInput,
                    onTypedInputChange = { typedInput = it },
                    onStartListening = onStartListening,
                    onStopListening = onStopListening,
                    onSubmitAnswer = { spoken ->
                        onEvaluateSpeaking(currentPrompt.english, spoken)
                    },
                    submitLabel = "Compare & Save Practice"
                )
            }
        }

        if (lastComparison != null) {
            item {
                Card(
                    modifier = Modifier.testTag("speaking_comparison_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                Text(
                                    text = "Word Match: ${lastComparison.wordOverlapPercent}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            OutlinedButton(onClick = {
                                typedInput = ""
                                onResetSpeech()
                                onClearEvaluation()
                            }) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Repeat")
                            }
                        }
                        Text(
                            text = "Matched ${lastComparison.matchedWordsCount} of ${lastComparison.totalExpectedWords} words from the target sentence.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (lastComparison != null) {
                            val expectedTokens = remember(lastComparison) {
                                lastComparison.expected
                                    .lowercase()
                                    .replace(Regex("[^a-z0-9'\\s]"), " ")
                                    .split(Regex("\\s+"))
                                    .filter { it.isNotBlank() }
                                    .distinct()
                            }
                            val missingSet = remember(lastComparison) {
                                lastComparison.missingWords.map { it.lowercase() }.toSet()
                            }
                            val matchedWords = remember(expectedTokens, missingSet) {
                                expectedTokens.filter { it !in missingSet }
                            }
                            if (matchedWords.isNotEmpty() || lastComparison.missingWords.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    matchedWords.forEach { w ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = SuccessGreen.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = "✓ $w",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    lastComparison.missingWords.forEach { w ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = AmberTertiary.copy(alpha = 0.22f)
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
                        }
                        lastComparison.suggestions.forEach { tip ->
                            Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text(
                            text = "Note: Comparison checks recognized words only and does not grade regional accent.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Transparent Privacy Disclosure
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Speech Privacy: Microphone activates only when you tap it. Raw voice recordings are never stored on your device or sent to third-party AI without explicit consent.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
