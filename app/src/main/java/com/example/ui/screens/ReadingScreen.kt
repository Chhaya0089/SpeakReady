package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mlkit.LanguageIdOutput
import com.example.models.ReadingGlossaryEntry
import com.example.models.TtsProviderState
import com.example.models.WritingDirection
import com.example.ui.MainDashboardState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReadingScreen(
    state: MainDashboardState,
    ttsProviderState: TtsProviderState,
    translationResult: String?,
    translationError: String?,
    detectedLanguage: LanguageIdOutput?,
    onBack: () -> Unit,
    onSpeakText: (String) -> Unit,
    onTranslatePassage: (text: String, sourceCode: String, targetCode: String) -> Unit,
    onDetectLanguage: (String) -> Unit,
    onClearTranslation: () -> Unit,
    onOpenLanguagePacks: () -> Unit,
    onRecordReadingScore: (itemId: String, title: String, scorePercent: Int, feedback: String) -> Unit,
    onSaveWordToSentences: (word: String, sourceLabel: String, note: String) -> Unit = { _, _, _ -> }
) {
    BackHandler(onBack = onBack)

    val langDesc = state.activeLanguageDescriptor
    val passages = state.readingPassages
    var selectedIdx by remember(langDesc.id) { mutableIntStateOf(0) }
    var textScaleFactor by remember { mutableFloatStateOf(1.0f) }
    var selectedGlossary by remember(langDesc.id) { mutableStateOf<ReadingGlossaryEntry?>(null) }
    var savedGlossaryWord by remember(langDesc.id, selectedIdx) { mutableStateOf<String?>(null) }
    var showHint by remember(langDesc.id) { mutableStateOf(false) }
    val selectedAnswers = remember(langDesc.id, selectedIdx) { mutableStateMapOf<String, Int>() }
    var submittedScore by remember(langDesc.id, selectedIdx) { mutableStateOf<Int?>(null) }

    val safeIndex = selectedIdx.coerceIn(0, (passages.size - 1).coerceAtLeast(0))
    val passage = passages.getOrNull(safeIndex)
    val contentDirection = if (langDesc.writingDirection == WritingDirection.RTL) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reading Studio · ${langDesc.displayName}") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reading_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenLanguagePacks,
                        modifier = Modifier.testTag("reading_packs_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = "Manage offline language packs")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .testTag("reading_lazy_column"),
            contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
        ) {
            if (passages.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No reading passages for ${langDesc.displayName} yet",
                        message = "Switch target language or open Language Packs to explore available content."
                    )
                }
                return@LazyColumn
            }

            if (passages.size > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(passages) { idx, item ->
                            FilterChip(
                                selected = safeIndex == idx,
                                onClick = {
                                    selectedIdx = idx
                                    selectedGlossary = null
                                    savedGlossaryWord = null
                                    showHint = false
                                    onClearTranslation()
                                },
                                label = { Text("${item.cefrLevel.code} · ${item.title.take(22)}") },
                                modifier = Modifier.testTag("reading_passage_chip_$idx")
                            )
                        }
                    }
                }
            }

            item {
                val activeStep = when {
                    submittedScore != null -> 5
                    !translationResult.isNullOrBlank() || showHint -> 4
                    selectedGlossary != null -> 3
                    else -> 1
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth().testTag("reading_guided_steps")
                ) {
                    Text(
                        text = "Guided Flow (Step $activeStep/5): 1. See -> 2. Listen -> 3. Tap Word -> 4. Translate -> 5. Check",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            passage?.let { p ->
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
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "${p.cefrLevel.code} · ${langDesc.nativeName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onSpeakText(p.bodyOriginal) },
                                    modifier = Modifier.testTag("reading_listen_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to passage")
                                }
                            }

                            Text(
                                text = p.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            if (ttsProviderState.voiceMissingForTarget) {
                                Text(
                                    text = ttsProviderState.statusMessage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
                                Text(
                                    text = p.bodyOriginal,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = (18f * textScaleFactor).sp,
                                        lineHeight = (27f * textScaleFactor).sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (p.romanization.isNotBlank()) {
                                Text(
                                    text = p.romanization,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Font scale slider
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Reading Size", style = MaterialTheme.typography.labelSmall)
                                Spacer(modifier = Modifier.width(8.dp))
                                Slider(
                                    value = textScaleFactor,
                                    onValueChange = { textScaleFactor = it },
                                    valueRange = 0.85f..1.45f,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Interactive tap-a-word glossary
                if (p.glossary.isNotEmpty()) {
                    item {
                        SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                            Column(
                                modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Tap a Key Word for Glossary Meaning",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    p.glossary.forEach { entry ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selectedGlossary == entry) {
                                                ElectricViolet.copy(alpha = 0.16f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (selectedGlossary == entry) ElectricViolet else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable { selectedGlossary = entry }
                                        ) {
                                            Text(
                                                text = entry.word,
                                                style = MaterialTheme.typography.labelLarge,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                                selectedGlossary?.let { g ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = g.word + if (g.readingHint.isNotBlank()) " (${g.readingHint})" else "",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(g.meaning, style = MaterialTheme.typography.bodySmall)
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OutlinedButton(
                                                    onClick = { onSpeakText(g.word) },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen word")
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Listen")
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        onSaveWordToSentences(
                                                            g.word,
                                                            "Reading · ${langDesc.displayName}",
                                                            g.meaning
                                                        )
                                                        savedGlossaryWord = g.word
                                                    },
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("reading_save_glossary_word_button")
                                                ) {
                                                    Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save word")
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(if (savedGlossaryWord == g.word) "Saved!" else "Save Word")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Translation & ML Kit Offline Support
                item {
                    SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showHint = !showHint },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("reading_toggle_hint_button"),
                                    shape = SpeakReadyRadii.buttonShape
                                ) {
                                    Text(if (showHint) "Hide Summary" else "Curated Meaning")
                                }
                                val srcCode = langDesc.mlKitTranslateCode ?: "en"
                                val tgtCode = state.settings.nativeLanguage.code
                                OutlinedButton(
                                    onClick = {
                                        onTranslatePassage(p.bodyOriginal, srcCode, tgtCode)
                                        onDetectLanguage(p.bodyOriginal)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("reading_mlkit_translate_button"),
                                    shape = SpeakReadyRadii.buttonShape
                                ) {
                                    Icon(Icons.Filled.Translate, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Offline ML Kit")
                                }
                            }

                            if (showHint) {
                                Text(
                                    text = p.nativeTranslationHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            detectedLanguage?.let { det ->
                                Text(
                                    text = "ML Kit Language ID: ${det.displayName} (${det.languageTag})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            if (!translationResult.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SuccessGreen.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = "On-Device Translation: $translationResult",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            if (!translationError.isNullOrBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = translationError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    OutlinedButton(onClick = onOpenLanguagePacks) {
                                        Text("Open Offline Language Packs")
                                    }
                                }
                            }
                        }
                    }
                }

                // Comprehension Check
                if (p.questions.isNotEmpty()) {
                    item {
                        Text(
                            text = "Comprehension Check",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    itemsIndexed(p.questions, key = { _, q -> q.id }) { qIdx, q ->
                        val picked = selectedAnswers[q.id]
                        SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                            Column(
                                modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("${qIdx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                q.options.forEachIndexed { optIdx, optText ->
                                    val isSelected = picked == optIdx
                                    OutlinedButton(
                                        onClick = { selectedAnswers[q.id] = optIdx },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("reading_option_${q.id}_$optIdx"),
                                        shape = SpeakReadyRadii.buttonShape,
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) ElectricViolet else MaterialTheme.colorScheme.outlineVariant
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(optText, modifier = Modifier.weight(1f))
                                            if (isSelected) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = ElectricViolet)
                                            }
                                        }
                                    }
                                }
                                if (submittedScore != null) {
                                    val isCorrect = picked == q.correctIndex
                                    Text(
                                        text = (if (isCorrect) "✓ Correct: " else "Note: ") + q.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isCorrect) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                val correct = p.questions.count { selectedAnswers[it.id] == it.correctIndex }
                                val pct = ((correct.toFloat() / p.questions.size.toFloat()) * 100f).toInt().coerceIn(0, 100)
                                submittedScore = pct
                                onRecordReadingScore(
                                    p.id,
                                    p.title,
                                    pct,
                                    "$correct/${p.questions.size} reading comprehension questions"
                                )
                            },
                            enabled = selectedAnswers.size == p.questions.size,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("reading_submit_button"),
                            shape = SpeakReadyRadii.buttonShape
                        ) {
                            Text(
                                if (submittedScore != null) "Score Saved: $submittedScore% · Re-Check"
                                else "Check Reading Comprehension (+20 XP)"
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
