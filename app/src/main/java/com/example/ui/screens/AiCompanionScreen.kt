package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiCompanionService
import com.example.models.AiPersona
import com.example.models.AiScenario
import com.example.speech.SpeechRecognitionState
import com.example.ui.AiChatUiState
import com.example.ui.MainDashboardState
import com.example.ui.components.BilingualMeaningCard
import com.example.ui.components.SpeechInputPanel
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCompanionScreen(
    state: MainDashboardState,
    aiUiState: AiChatUiState,
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    rmsLevel: Float,
    onBack: () -> Unit,
    onSpeakText: (String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onSetAiConsent: (Boolean) -> Unit,
    onSendTurn: (String, AiPersona, AiScenario) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedPersona by remember { mutableStateOf(AiPersona.FRIENDLY) }
    var selectedScenario by remember { mutableStateOf(AiScenario.EVERYDAY) }
    var messageInput by remember { mutableStateOf("") }

    if (speechState is SpeechRecognitionState.Result && messageInput != speechState.transcript) {
        messageInput = speechState.transcript
    }

    val consentGranted = state.settings.aiCoachConsentGranted
    val quotaUsed = state.settings.aiCoachDailyQuotaUsed

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Conversation Companion") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Text(
                            text = "$quotaUsed/${AiCompanionService.MAX_DAILY_TURNS} today",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .testTag("ai_companion_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Explicit Opt-In Consent & Privacy Banner
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (consentGranted) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PrivacyTip,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (consentGranted) "Optional AI Coach Enabled" else "Consent Required for AI Coaching",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Sends only your typed or spoken text transcript to Gemini via Firebase AI Logic when you tap Send. Raw voice audio is never uploaded.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = consentGranted,
                            onCheckedChange = onSetAiConsent,
                            modifier = Modifier.testTag("ai_consent_switch")
                        )
                    }
                }
            }

            // Persona chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Coach Mode", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AiPersona.entries, key = { it.id }) { persona ->
                            FilterChip(
                                selected = selectedPersona == persona,
                                onClick = { selectedPersona = persona },
                                label = { Text(persona.label) }
                            )
                        }
                    }
                }
            }

            // Scenario chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Conversation Scenario", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AiScenario.entries, key = { it.id }) { scenario ->
                            FilterChip(
                                selected = selectedScenario == scenario,
                                onClick = { selectedScenario = scenario },
                                label = { Text(scenario.label) }
                            )
                        }
                    }
                }
            }

            // Starter prompt bubble
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricViolet)
                                Text(selectedScenario.label, style = MaterialTheme.typography.labelLarge, color = ElectricViolet)
                            }
                            IconButton(onClick = { onSpeakText(selectedScenario.starterPrompt) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to prompt")
                            }
                        }
                        Text(selectedScenario.starterPrompt, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            // Input Panel
            item {
                SpeechInputPanel(
                    speechState = speechState,
                    speechAvailable = speechAvailable,
                    typedInput = messageInput,
                    onTypedInputChange = { messageInput = it },
                    onStartListening = onStartListening,
                    onStopListening = onStopListening,
                    onSubmitAnswer = { text ->
                        onSendTurn(text, selectedPersona, selectedScenario)
                    },
                    submitLabel = if (consentGranted) "Send for AI Feedback (+15 XP)" else "Enable Consent Above to Send",
                    rmsLevel = rmsLevel,
                    reducedMotion = state.settings.reducedMotion,
                    soundFeedbackEnabled = state.settings.soundEffectsEnabled
                )
            }

            // Live AI Response Card
            item {
                when (aiUiState) {
                    AiChatUiState.Idle -> Unit
                    AiChatUiState.Loading -> {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator()
                                Text("Coach is reviewing your sentence...")
                            }
                        }
                    }
                    is AiChatUiState.Error -> {
                        Card(
                            modifier = Modifier.testTag("ai_error_card"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("AI Coach Notice", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(aiUiState.message, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    is AiChatUiState.Success -> {
                        val fb = aiUiState.feedback
                        Card(
                            modifier = Modifier.testTag("ai_feedback_card"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.1f)),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Natural Polish (+${aiUiState.xpAwarded} XP)", style = MaterialTheme.typography.labelLarge, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { onSpeakText(fb.correctedSentence) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to corrected sentence")
                                    }
                                }
                                Text("\"${fb.correctedSentence}\"", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(fb.whyBetter, style = MaterialTheme.typography.bodyMedium)

                                if (fb.hindiExplanation.isNotBlank() || fb.gujaratiExplanation.isNotBlank()) {
                                    BilingualMeaningCard(
                                        language = state.settings.nativeLanguage,
                                        hindiText = fb.hindiExplanation.ifBlank { "देखें ऊपर दिया गया सुधार।" },
                                        gujaratiText = fb.gujaratiExplanation.ifBlank { "ઉપર આપેલ સુધારો જુઓ." }
                                    )
                                }

                                if (fb.alternatives.isNotEmpty()) {
                                    Text("Natural Alternatives:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                    fb.alternatives.forEach { alt ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("• $alt", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                            IconButton(onClick = { onSpeakText(alt) }) {
                                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen alternative")
                                            }
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Coach Follow-Up:", style = MaterialTheme.typography.labelMedium, color = ElectricViolet)
                                        Text(fb.followUpQuestion, style = MaterialTheme.typography.bodyMedium)
                                        OutlinedButton(onClick = {
                                            onSpeakText(fb.followUpQuestion)
                                            messageInput = ""
                                        }) {
                                            Text("Listen & Reply Next")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (state.aiTurns.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Recent Saved AI Coaching Turns", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(state.aiTurns.take(8), key = { it.id }) { turn ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${turn.persona} • ${turn.scenario}", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                            Text("You: ${turn.userText}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Better: ${turn.correctedSentence}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(turn.whyBetter, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
