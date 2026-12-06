package com.example.ui.screens

import androidx.compose.animation.core.animateIntAsState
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.EvaluationEngine
import com.example.domain.GlobalEnglishHelper
import com.example.models.EnglishVariant
import com.example.models.LanguageCatalog
import com.example.models.LearningTrack
import com.example.models.SpeakingComparisonResult
import com.example.models.SpeakingMode
import com.example.models.SpeechInputMode
import com.example.models.SpeechProviderStatus
import com.example.models.TtsProviderState
import com.example.models.WritingDirection
import com.example.speech.PronunciationCapabilityRegistry
import com.example.speech.SpeechRecognitionState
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
import kotlinx.coroutines.delay

private data class SpeakingPromptItem(
    val title: String,
    val english: String,
    val hindi: String,
    val gujarati: String,
    val romanization: String = "",
    val meaningHint: String = ""
)

private val soundClarityDrills = listOf(
    SpeakingPromptItem(
        title = "V vs W Clarity",
        english = "We will visit the vibrant village very soon this Wednesday.",
        hindi = "हम इस बुधवार को बहुत जल्द जीवंत गाँव की यात्रा करेंगे।",
        gujarati = "આ બુધવારે અમે ટૂંક સમયમાં જીવંત ગામની મુલાકાત લઈશું."
    ),
    SpeakingPromptItem(
        title = "TH Sound Control",
        english = "Thank you for thinking through these three thoughtful ideas together.",
        hindi = "इन तीन विचारशील विचारों पर एक साथ सोचने के लिए धन्यवाद।",
        gujarati = "આ ત્રણ વિચારશીલ વિચારો પર સાથે વિચારવા બદલ આભાર."
    ),
    SpeakingPromptItem(
        title = "S vs SH Precision",
        english = "She shared simple steps so everyone stays confident during the session.",
        hindi = "उन्होंने सरल चरण साझा किए ताकि सत्र के दौरान सभी आत्मविश्वासी रहें।",
        gujarati = "સત્ર દરમિયાન દરેક જણ આત્મવિશ્વાસપૂર્ણ રહે તે માટે તેણે સરળ પગલાં જણાવ્યા."
    ),
    SpeakingPromptItem(
        title = "Word Endings (-ed / -s)",
        english = "I checked all updated reports and sent clear notes to our clients.",
        hindi = "मैंने सभी अपडेट की गई रिपोर्ट जाँची और अपने ग्राहकों को स्पष्ट नोट्स भेजे।",
        gujarati = "મેં બધા અપડેટેડ રિપોર્ટ્સ તપાસ્યા અને અમારા ગ્રાહકોને સ્પષ્ટ નોંધો મોકલી."
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeakingPracticeScreen(
    state: MainDashboardState,
    isTtsSpeaking: Boolean,
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    lastComparison: SpeakingComparisonResult?,
    rmsLevel: Float = 0f,
    ttsProviderState: TtsProviderState = TtsProviderState(),
    speechProviderStatus: SpeechProviderStatus = SpeechProviderStatus(),
    onSpeakText: (String, Float) -> Unit,
    onStopAudio: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onResetSpeech: () -> Unit,
    onEvaluateSpeaking: (String, String, SpeechInputMode) -> Unit,
    onClearEvaluation: () -> Unit,
    onSaveSentence: (String, String, String, String) -> Unit,
    onOpenInterview: () -> Unit,
    onOpenRoleplay: () -> Unit,
    onOpenAiCompanion: () -> Unit = {},
    onOpenBossChallenge: () -> Unit = {},
    onSetEnglishVariant: (EnglishVariant) -> Unit = {},
    onOpenLanguagePacks: () -> Unit = {},
    onInstallTtsData: () -> Unit = {},
    onOpenReading: () -> Unit = {},
    onOpenWriting: () -> Unit = {},
    onOpenListening: () -> Unit = {},
    onOpenTranslator: () -> Unit = {},
    onOpenArcade: () -> Unit = {}
) {
    var selectedMode by remember { mutableStateOf(SpeakingMode.REPEAT_AFTER_ME) }
    var selectedFilter by remember { mutableStateOf("all") }
    var timedRunning by remember { mutableStateOf(false) }
    var timedSeconds by remember { mutableIntStateOf(30) }
    val reducedMotion = state.settings.reducedMotion
    val activeLang = state.activeLanguageDescriptor
    val isEnglishTarget = LanguageCatalog.isEnglish(activeLang.id)
    val pronunciationCapability = remember(activeLang.bcp47Tag) {
        PronunciationCapabilityRegistry.capabilityFor(activeLang.bcp47Tag)
    }

    LaunchedEffect(timedRunning, selectedMode) {
        while (timedRunning && timedSeconds > 0 && selectedMode == SpeakingMode.TIMED_CHALLENGE) {
            delay(1_000L)
            timedSeconds -= 1
        }
        if (timedSeconds == 0) {
            timedRunning = false
        }
    }

    val prompts = remember(
        state.lessons,
        state.interviewQuestions,
        state.savedSentences,
        state.multilingualSpeakingPrompts,
        activeLang.id,
        selectedMode,
        selectedFilter
    ) {
        if (!isEnglishTarget) {
            if (selectedMode == SpeakingMode.FREE_SPEAKING) {
                listOf(
                    SpeakingPromptItem(
                        title = "Free Speaking (${activeLang.displayName})",
                        english = "",
                        hindi = "${activeLang.displayName} में 1-2 सरल वाक्य बोलें या टाइप करें।",
                        gujarati = "${activeLang.displayName} માં 1-2 સરળ વાક્યો બોલો અથવા ટાઈપ કરો.",
                        meaningHint = "Speak or type 1-2 everyday sentences in ${activeLang.displayName} (${activeLang.nativeName})."
                    )
                )
            } else {
                state.multilingualSpeakingPrompts.map { mp ->
                    SpeakingPromptItem(
                        title = "${mp.title} (${mp.cefrLevel.code})",
                        english = mp.promptText,
                        hindi = mp.meaningHint,
                        gujarati = mp.meaningHint,
                        romanization = mp.romanization,
                        meaningHint = mp.meaningHint
                    )
                }
            }
        } else {
            when (selectedMode) {
                SpeakingMode.DAILY_CONVERSATION -> state.lessons
                    .filter { it.trackId == LearningTrack.DAILY_CONVERSATION.id || it.trackId == LearningTrack.BASICS.id }
                    .map { SpeakingPromptItem(it.title, it.englishSentence, it.hindiTranslation, it.gujaratiTranslation) }
                SpeakingMode.PRONUNCIATION_DRILL -> soundClarityDrills
                SpeakingMode.INTERVIEW_ANSWERS -> state.interviewQuestions.take(20).map {
                    SpeakingPromptItem(it.question.take(36), it.exampleAnswer, it.hindiExplanation, it.gujaratiExplanation)
                }
                SpeakingMode.WORKPLACE_ENGLISH -> state.lessons
                    .filter { it.trackId == LearningTrack.WORKPLACE.id || it.trackId == LearningTrack.CUSTOMER_SALES.id }
                    .map { SpeakingPromptItem(it.title, it.englishSentence, it.hindiTranslation, it.gujaratiTranslation) }
                SpeakingMode.FREE_SPEAKING -> listOf(
                    SpeakingPromptItem(
                        title = "Free Speaking Topic",
                        english = "",
                        hindi = "अपनी पसंद के विषय पर 2-3 स्पष्ट अंग्रेजी वाक्य बोलें या टाइप करें।",
                        gujarati = "તમારા પસંદગીના વિષય પર 2-3 સ્પષ્ટ અંગ્રેજી વાક્યો બોલો અથવા ટાઈપ કરો."
                    )
                )
                SpeakingMode.REPEAT_AFTER_ME, SpeakingMode.LISTENING_SPEAKING, SpeakingMode.TIMED_CHALLENGE -> {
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
            }
        }
    }

    var selectedIndex by remember(selectedMode, selectedFilter, activeLang.id) { mutableIntStateOf(0) }
    var typedInput by remember(activeLang.id) { mutableStateOf("") }
    var savedNote by remember { mutableStateOf(false) }

    val safeIndex = selectedIndex.coerceIn(0, (prompts.size - 1).coerceAtLeast(0))
    val currentPrompt = prompts.getOrNull(safeIndex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("speaking_lazy_column"),
        contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xxs)) {
                Text(
                    text = "Speaking Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${activeLang.displayName} (${activeLang.nativeName}) • Ordered recognised-word transcript coverage with live waveform.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Honest Device Speech & Pronunciation Capability Card
        item {
            Card(
                modifier = Modifier.testTag("speaking_capability_card"),
                shape = SpeakReadyRadii.cardShape,
                colors = CardDefaults.cardColors(
                    containerColor = if (ttsProviderState.voiceMissingForTarget) {
                        AmberContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Device Voice & Speech Capabilities (${activeLang.bcp47Tag})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "TTS: ${ttsProviderState.statusMessage}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Speech: ${speechProviderStatus.capabilityMessage}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = pronunciationCapability.disclosure,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (ttsProviderState.voiceMissingForTarget) {
                            OutlinedButton(
                                onClick = onInstallTtsData,
                                modifier = Modifier.testTag("speaking_install_tts_button")
                            ) {
                                Text("Install Voice Data")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenLanguagePacks,
                            modifier = Modifier.testTag("speaking_open_packs_button")
                        ) {
                            Text("Voices & Packs")
                        }
                    }
                }
            }
        }

        // Global English Voice & Accent Selector (or Target Language notice)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                if (isEnglishTarget) {
                    Text(
                        text = "Voice & English Variant",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                        items(EnglishVariant.entries, key = { it.name }) { variant ->
                            FilterChip(
                                selected = state.settings.englishVariant == variant,
                                onClick = { onSetEnglishVariant(variant) },
                                label = { Text(variant.label) },
                                modifier = Modifier.testTag("speaking_variant_${variant.name}")
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Active Target: ${activeLang.displayName} (${activeLang.bcp47Tag})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Practice Hub Shortcuts (Core Studios + Labs + Arcade + Translator)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                Text(
                    text = "Practice Studios & Labs",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenReading,
                        modifier = Modifier.weight(1f).testTag("speak_open_reading"),
                        shape = SpeakReadyRadii.buttonShape
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reading", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenWriting,
                        modifier = Modifier.weight(1f).testTag("speak_open_writing"),
                        shape = SpeakReadyRadii.buttonShape
                    ) {
                        Icon(Icons.Filled.Brush, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Writing", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenListening,
                        modifier = Modifier.weight(1f).testTag("speak_open_listening"),
                        shape = SpeakReadyRadii.buttonShape
                    ) {
                        Icon(Icons.Filled.Headphones, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Listen", maxLines = 1)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenTranslator,
                        modifier = Modifier.weight(1f).testTag("speak_open_translator"),
                        shape = SpeakReadyRadii.buttonShape
                    ) {
                        Icon(Icons.Filled.Translate, contentDescription = null, tint = ElectricViolet)
                        Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                        Text("Live Translator", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenArcade,
                        modifier = Modifier.weight(1f).testTag("speak_open_arcade"),
                        shape = SpeakReadyRadii.buttonShape
                    ) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = AmberTertiary)
                        Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                        Text("Practice Arcade", maxLines = 1)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenInterview,
                        modifier = Modifier.weight(1f).testTag("speak_open_interview"),
                        shape = SpeakReadyRadii.buttonShape
                    ) {
                        Icon(Icons.Filled.WorkOutline, contentDescription = null)
                        Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                        Text("Interview Sim")
                    }
                    OutlinedButton(
                        onClick = onOpenRoleplay,
                        modifier = Modifier.weight(1f).testTag("speak_open_roleplay"),
                        shape = SpeakReadyRadii.buttonShape
                    ) {
                        Icon(Icons.Filled.BusinessCenter, contentDescription = null)
                        Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                        Text("Roleplay")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenAiCompanion,
                        modifier = Modifier.weight(1f).testTag("speak_open_ai"),
                        shape = SpeakReadyRadii.buttonShape
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricViolet)
                        Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                        Text("AI Coach Chat")
                    }
                    OutlinedButton(
                        onClick = onOpenBossChallenge,
                        modifier = Modifier.weight(1f).testTag("speak_open_boss"),
                        shape = SpeakReadyRadii.buttonShape
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberTertiary)
                        Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                        Text("Boss Rounds")
                    }
                }
            }
        }

        // 8 Speaking Arena Modes
        item {
            Column(verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                Text(
                    text = "Choose Speaking Mode",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                    items(SpeakingMode.entries, key = { it.id }) { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = {
                                selectedMode = mode
                                typedInput = ""
                                savedNote = false
                                timedRunning = false
                                timedSeconds = 30
                                onResetSpeech()
                                onClearEvaluation()
                            },
                            label = { Text(mode.title) },
                            modifier = Modifier.testTag("speaking_mode_${mode.id}")
                        )
                    }
                }
                Text(
                    text = selectedMode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Timed Speaking Challenge countdown card
        if (selectedMode == SpeakingMode.TIMED_CHALLENGE) {
            item {
                Card(
                    shape = SpeakReadyRadii.md.let { RoundedCornerShape(it) },
                    colors = CardDefaults.cardColors(containerColor = AmberContainer.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, AmberTertiary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                                Icon(Icons.Filled.Timer, contentDescription = null, tint = AmberTertiary)
                                Text(
                                    text = "30s Timed Speaking: ${timedSeconds}s left",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnAmberContainer
                                )
                            }
                            OutlinedButton(onClick = {
                                if (timedSeconds == 0) timedSeconds = 30
                                timedRunning = !timedRunning
                            }) {
                                Text(if (timedRunning) "Pause" else "Start 30s")
                            }
                        }
                        LinearProgressIndicator(
                            progress = { timedSeconds / 30f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }

        // Track filters for Repeat/Listen/Timed modes (English curriculum)
        if (isEnglishTarget && (selectedMode == SpeakingMode.REPEAT_AFTER_ME ||
            selectedMode == SpeakingMode.LISTENING_SPEAKING ||
            selectedMode == SpeakingMode.TIMED_CHALLENGE)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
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
        }

        // Sentence selector chips
        if (prompts.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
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
                            label = { Text("${idx + 1}. ${item.title.take(20)}") }
                        )
                    }
                }
            }
        }

        if (currentPrompt == null) {
            item {
                EmptyStateCard(
                    title = "No practice prompts in this filter",
                    message = "Switch back to All lessons or save sentences from Lessons to practise here.",
                    actionLabel = "Show All Prompts",
                    onAction = { selectedFilter = "all" }
                )
            }
        } else {
            item {
                val variantNote = remember(currentPrompt.english) {
                    GlobalEnglishHelper.findForText(currentPrompt.english)
                }
                SpeakReadyCard(reducedMotion = reducedMotion) {
                    Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            if (currentPrompt.english.isNotBlank()) {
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
                        }

                        if (selectedMode == SpeakingMode.FREE_SPEAKING) {
                            Text(
                                text = if (isEnglishTarget) {
                                    "Introduce yourself, describe your workday, or explain a recent project in 2-3 clear English sentences."
                                } else {
                                    "Introduce yourself or describe your day in 1-2 clear sentences in ${activeLang.displayName}."
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            val promptDirection = if (activeLang.writingDirection == WritingDirection.RTL) {
                                LayoutDirection.Rtl
                            } else {
                                LayoutDirection.Ltr
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides promptDirection) {
                                Text(
                                    text = "\"${currentPrompt.english}\"",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (currentPrompt.romanization.isNotBlank()) {
                                Text(
                                    text = currentPrompt.romanization,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            AudioPlaybackBar(
                                textToSpeak = currentPrompt.english,
                                defaultRate = if (selectedMode == SpeakingMode.LISTENING_SPEAKING) 0.75f else state.settings.speechSpeed,
                                isSpeaking = isTtsSpeaking,
                                onSpeak = onSpeakText,
                                onStop = onStopAudio
                            )
                        }

                        if (savedNote) {
                            Text(
                                text = "Saved to your practice sentences!",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen
                            )
                        }

                        if (isEnglishTarget) {
                            BilingualMeaningCard(
                                language = state.settings.nativeLanguage,
                                hindiText = currentPrompt.hindi,
                                gujaratiText = currentPrompt.gujarati
                            )
                            variantNote?.let { note ->
                                GlobalEnglishComparisonCard(
                                    note = note,
                                    selectedVariant = state.settings.englishVariant,
                                    onSelectVariant = onSetEnglishVariant
                                )
                            }
                        } else if (currentPrompt.meaningHint.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            ) {
                                Text(
                                    text = "Meaning: ${currentPrompt.meaningHint}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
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
                        timedRunning = false
                        onEvaluateSpeaking(currentPrompt.english, spoken, SpeechInputMode.TYPED)
                    },
                    onSubmitWithMode = { spoken, mode ->
                        timedRunning = false
                        onEvaluateSpeaking(currentPrompt.english, spoken, mode)
                    },
                    submitLabel = "Compare & Save Practice (+25 XP)",
                    rmsLevel = rmsLevel,
                    reducedMotion = reducedMotion,
                    soundFeedbackEnabled = state.settings.soundEffectsEnabled
                )
            }
        }

        if (lastComparison != null) {
            item {
                val animatedPct by animateIntAsState(
                    targetValue = lastComparison.orderedCoveragePercent,
                    animationSpec = SpeakReadyMotion.progressSpec(reducedMotion),
                    label = "word_match_pct"
                )
                Card(
                    modifier = Modifier.testTag("speaking_comparison_card"),
                    shape = SpeakReadyRadii.cardShape,
                    colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(SpeakReadySpacing.cardPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                Text(
                                    text = "Ordered Word Coverage: $animatedPct%",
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
                                Spacer(modifier = Modifier.width(SpeakReadySpacing.xxs))
                                Text("Repeat")
                            }
                        }
                        if (lastComparison.totalExpectedWords > 0) {
                            Text(
                                text = "Matched ${lastComparison.matchedWordsCount} of ${lastComparison.totalExpectedWords} words in order.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (!lastComparison.orderPreserved) {
                            Text(
                                text = "Word sequence shifted compared to the prompt—try keeping phrases in order.",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberTertiary
                            )
                        }

                        val expectedTokens = remember(lastComparison, activeLang.bcp47Tag) {
                            EvaluationEngine.normalizeWords(lastComparison.expected, activeLang.bcp47Tag)
                                .distinct()
                        }
                        val missingSet = remember(lastComparison) {
                            lastComparison.missingWords.map { it.lowercase() }.toSet()
                        }
                        val matchedWords = remember(expectedTokens, missingSet) {
                            expectedTokens.filter { it !in missingSet }
                        }
                        if (matchedWords.isNotEmpty() || lastComparison.missingWords.isNotEmpty() || lastComparison.extraWords.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs),
                                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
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
                                lastComparison.extraWords.take(4).forEach { w ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ElectricViolet.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "+ $w",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (lastComparison.grammarTip.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "Clarity Tip: ${lastComparison.grammarTip}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        if (lastComparison.naturalAlternative.isNotBlank()) {
                            Text(
                                text = "Natural alternative: \"${lastComparison.naturalAlternative}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        lastComparison.suggestions.forEach { tip ->
                            Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text(
                            text = lastComparison.measurementNote,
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
                shape = SpeakReadyRadii.sm.let { RoundedCornerShape(it) },
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.padding(SpeakReadySpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Speech Privacy: Microphone activates only when you tap it. Raw voice recordings are never stored on your device or sent to AI without explicit consent.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
