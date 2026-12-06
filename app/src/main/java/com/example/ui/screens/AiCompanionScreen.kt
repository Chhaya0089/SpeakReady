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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.models.LanguageCatalog
import com.example.models.LearnerExperienceMode
import com.example.models.TeacherMode
import com.example.models.WritingDirection
import com.example.speech.SpeechRecognitionState
import com.example.ui.AiChatUiState
import com.example.ui.MainDashboardState
import com.example.ui.components.BilingualMeaningCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.components.SpeakReadyConfirmationDialog
import com.example.ui.components.SpeechInputPanel
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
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
    onSetAiConsent: (Boolean, Boolean) -> Unit,
    onClearAiHistory: () -> Unit = {},
    onCancelAiRequest: () -> Unit = {},
    onSendTurn: (String, AiPersona, AiScenario) -> Unit,
    onSendTeacherTurn: ((String, AiPersona, AiScenario, TeacherMode) -> Unit)? = null,
    onOpenLanguagePacks: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    var selectedPersona by remember { mutableStateOf(AiPersona.FRIENDLY) }
    var selectedScenario by remember { mutableStateOf(AiScenario.EVERYDAY) }
    var selectedTeacherMode by remember { mutableStateOf(TeacherMode.CONVERSATION_PARTNER) }
    var modesExpanded by remember(state.settings.learnerExperienceMode) {
        mutableStateOf(state.settings.learnerExperienceMode != LearnerExperienceMode.BEGINNER)
    }
    var messageInput by remember { mutableStateOf("") }
    var showDeleteHistoryDialog by remember { mutableStateOf(false) }
    var showRevokeConsentDialog by remember { mutableStateOf(false) }

    val consentGranted = state.settings.aiCoachConsentGranted
    val quotaUsed = state.settings.aiCoachDailyQuotaUsed

    if (showDeleteHistoryDialog) {
        SpeakReadyConfirmationDialog(
            title = "Delete AI coaching history?",
            body = "This permanently deletes all ${state.aiTurns.size} saved AI coaching turns from device-local private storage.",
            confirmLabel = "Delete History",
            destructive = true,
            onConfirm = {
                onClearAiHistory()
                showDeleteHistoryDialog = false
            },
            onDismiss = { showDeleteHistoryDialog = false }
        )
    }

    if (showRevokeConsentDialog) {
        SpeakReadyConfirmationDialog(
            title = "Turn off AI Coach?",
            body = "AI requests will stop immediately. Would you also like to delete your ${state.aiTurns.size} saved AI conversation turns from this device?",
            confirmLabel = "Delete History & Turn Off",
            dismissLabel = "Keep History & Turn Off",
            destructive = true,
            onConfirm = {
                onSetAiConsent(false, true)
                showRevokeConsentDialog = false
            },
            onDismiss = {
                onSetAiConsent(false, false)
                showRevokeConsentDialog = false
            }
        )
    }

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
                    if (state.aiTurns.isNotEmpty()) {
                        IconButton(
                            onClick = { showDeleteHistoryDialog = true },
                            modifier = Modifier.testTag("ai_delete_history_button")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete AI conversation history")
                        }
                    }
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
            contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
        ) {
            // Explicit Opt-In Consent & Privacy Banner
            item {
                SpeakReadyCard(
                    reducedMotion = state.settings.reducedMotion,
                    containerColor = if (consentGranted) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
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
                                    text = "Sends your message plus up to 3 recent scenario turns as text to Gemini via Firebase AI Logic when you tap Send. Raw voice audio is never uploaded, and AI history stays excluded from OS cloud auto-backup.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = consentGranted,
                            onCheckedChange = { checked ->
                                if (!checked && state.aiTurns.isNotEmpty()) {
                                    showRevokeConsentDialog = true
                                } else {
                                    onSetAiConsent(checked, false)
                                }
                            },
                            modifier = Modifier.testTag("ai_consent_switch")
                        )
                    }
                }
            }

            // Active Teaching & Explanation Language Context
            item {
                val activeLang = state.activeLanguageDescriptor
                SpeakReadyCard(
                    reducedMotion = state.settings.reducedMotion,
                    modifier = Modifier.testTag("ai_language_context_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Teaching: ${activeLang.displayName} (${activeLang.nativeName})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Explaining in: ${state.settings.nativeLanguage.displayName} • Level: ${state.settings.proficiencyLevel.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = onOpenLanguagePacks) {
                            Text("Languages")
                        }
                    }
                }
            }

            // Progressive Disclosure: Teacher Modes, Coach Persona & Scenario
            item {
                SpeakReadyCard(
                    onClick = { modesExpanded = !modesExpanded },
                    reducedMotion = state.settings.reducedMotion,
                    modifier = Modifier.testTag("ai_mode_selector_toggle")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Teacher Modes, Persona & Scenario",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${selectedTeacherMode.label} · ${selectedPersona.label} · ${selectedScenario.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Icon(
                                imageVector = if (modesExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (modesExpanded) "Collapse modes" else "Expand modes"
                            )
                        }

                        if (modesExpanded) {
                            Text("Teacher Mode", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(TeacherMode.entries, key = { it.id }) { mode ->
                                    FilterChip(
                                        selected = selectedTeacherMode == mode,
                                        onClick = { selectedTeacherMode = mode },
                                        label = { Text(mode.label) },
                                        modifier = Modifier.testTag("ai_teacher_mode_${mode.id}")
                                    )
                                }
                            }
                            Text(
                                text = selectedTeacherMode.hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text("Coach Persona", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(AiPersona.entries, key = { it.id }) { persona ->
                                    FilterChip(
                                        selected = selectedPersona == persona,
                                        onClick = { selectedPersona = persona },
                                        label = { Text(persona.label) }
                                    )
                                }
                            }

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
                }
            }

            // Beginner-friendly Starter Prompt Bubble + One-Tap Reply Chips
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    val activeLang = state.activeLanguageDescriptor
                    val starterText = if (LanguageCatalog.isEnglish(activeLang.id)) {
                        selectedScenario.starterPrompt
                    } else {
                        activeLang.samplePhrase
                    }
                    val quickPrompts = if (LanguageCatalog.isEnglish(activeLang.id)) {
                        listOf(
                            "Hi! I am a beginner. Let's practice introducing myself.",
                            "Can you check this sentence: Yesterday I go to work early.",
                            "Ask me 1 simple daily conversation question."
                        )
                    } else {
                        listOf(
                            activeLang.samplePhrase,
                            "Teach me a polite greeting in ${activeLang.displayName}.",
                            "Explain the words in '${activeLang.samplePhrase}'."
                        )
                    }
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
                            IconButton(onClick = { onSpeakText(starterText) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to prompt")
                            }
                        }
                        Text(starterText, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "One-tap starter prompts:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickPrompts.indices.toList()) { idx ->
                                val chipText = quickPrompts[idx]
                                FilterChip(
                                    selected = messageInput == chipText,
                                    onClick = { messageInput = chipText },
                                    label = { Text(chipText.take(36) + if (chipText.length > 36) "…" else "") },
                                    modifier = Modifier.testTag("ai_starter_chip_$idx")
                                )
                            }
                        }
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
                        onSendTeacherTurn?.invoke(text, selectedPersona, selectedScenario, selectedTeacherMode)
                            ?: onSendTurn(text, selectedPersona, selectedScenario)
                    },
                    submitLabel = if (consentGranted) "Send to AI Teacher (+15 XP)" else "Enable Consent Above to Send",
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
                        LoadingStateCard(
                            title = "Coach is reviewing your sentence...",
                            subtitle = "Buffered response via Firebase AI Logic + App Check",
                            actionLabel = "Cancel Request",
                            onAction = onCancelAiRequest
                        )
                    }
                    is AiChatUiState.Error -> {
                        ErrorStateCard(
                            title = "AI Coach Notice",
                            message = aiUiState.message,
                            retryLabel = "Retry Turn",
                            onRetry = if (messageInput.isNotBlank()) {
                                {
                                    onSendTeacherTurn?.invoke(messageInput, selectedPersona, selectedScenario, selectedTeacherMode)
                                        ?: onSendTurn(messageInput, selectedPersona, selectedScenario)
                                }
                            } else null,
                            modifier = Modifier.testTag("ai_error_card")
                        )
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
                                    Text(
                                        text = "${fb.teacherModeLabel} (+${aiUiState.xpAwarded} XP)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = { onSpeakText(fb.correctedSentence) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to corrected sentence")
                                    }
                                }
                                Text("\"${fb.correctedSentence}\"", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(fb.whyBetter, style = MaterialTheme.typography.bodyMedium)

                                if (fb.grammarErrors.isNotEmpty()) {
                                    Text("Grammar & Usage Notes:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                    fb.grammarErrors.forEach { note ->
                                        Text("• $note", style = MaterialTheme.typography.bodySmall)
                                    }
                                }

                                if (fb.vocabularySuggestions.isNotEmpty()) {
                                    Text("Vocabulary Upgrades:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                    fb.vocabularySuggestions.forEach { vocab ->
                                        Text("• $vocab", style = MaterialTheme.typography.bodySmall)
                                    }
                                }

                                if (fb.pronunciationGuidance.isNotBlank()) {
                                    Text(
                                        text = "Speaking Tip (text guidance): ${fb.pronunciationGuidance}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }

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
                    SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                        Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xxs)) {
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
