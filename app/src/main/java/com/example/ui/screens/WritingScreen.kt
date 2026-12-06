package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.EvaluationEngine
import com.example.mlkit.InkPointSample
import com.example.models.HandwritingCandidate
import com.example.models.ModelDownloadState
import com.example.models.PracticeActivityType
import com.example.models.WritingDirection
import com.example.models.WritingExerciseType
import com.example.ui.MainDashboardState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WritingScreen(
    state: MainDashboardState,
    packInventory: List<ModelDownloadState>,
    handwritingCandidates: List<HandwritingCandidate>,
    handwritingError: String?,
    handwritingBusy: Boolean,
    onBack: () -> Unit,
    onSpeakText: (String) -> Unit,
    onRecognizeHandwriting: (strokes: List<List<InkPointSample>>, inkTag: String) -> Unit,
    onClearHandwriting: () -> Unit,
    onDownloadModel: (ModelDownloadState) -> Unit,
    onRecordWritingAttempt: (itemId: String, title: String, scorePercent: Int, response: String, feedback: String) -> Unit,
    onSaveDraft: (exerciseId: String, draftText: String) -> Unit = { _, _ -> }
) {
    BackHandler(onBack = onBack)

    val langDesc = state.activeLanguageDescriptor
    val exercises = state.writingExercises
    var selectedType by remember(langDesc.id) { mutableStateOf<WritingExerciseType?>(null) }
    val filtered = remember(exercises, selectedType) {
        if (selectedType == null) exercises else exercises.filter { it.type == selectedType }
    }
    var selectedIdx by remember(langDesc.id, selectedType) { mutableIntStateOf(0) }
    val safeIndex = selectedIdx.coerceIn(0, (filtered.size - 1).coerceAtLeast(0))
    val current = filtered.getOrNull(safeIndex)

    val completedStrokes = remember(langDesc.id, current?.id) { mutableStateListOf<List<InkPointSample>>() }
    val activeStroke = remember(langDesc.id, current?.id) { mutableStateListOf<InkPointSample>() }
    val savedDraft = current?.let { state.settings.writingDrafts[it.id].orEmpty() }.orEmpty()
    var typedResponse by remember(langDesc.id, current?.id) { mutableStateOf(savedDraft) }
    var draftSavedNotice by remember(langDesc.id, current?.id) { mutableStateOf(false) }
    var feedbackMessage by remember(langDesc.id, current?.id) { mutableStateOf<String?>(null) }
    var lastScore by remember(langDesc.id, current?.id) { mutableStateOf<Int?>(null) }

    val inkModelItem = remember(packInventory, current?.inkLanguageTag) {
        val tag = current?.inkLanguageTag ?: langDesc.mlKitInkLanguageTag
        packInventory.firstOrNull { it.modelType == "DIGITAL_INK" && it.bcp47Tag == tag }
    }

    val contentDirection = if (langDesc.writingDirection == WritingDirection.RTL) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Writing Studio · ${langDesc.displayName}") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("writing_back_button")) {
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
                .testTag("writing_lazy_column"),
            contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedType == null,
                            onClick = { selectedType = null },
                            label = { Text("All (${exercises.size})") }
                        )
                    }
                    WritingExerciseType.entries.forEach { t ->
                        item(key = t.name) {
                            FilterChip(
                                selected = selectedType == t,
                                onClick = { selectedType = t },
                                label = { Text(t.label) }
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No writing exercises in this filter",
                        message = "Switch to All exercises to practice handwriting and typed writing.",
                        actionLabel = "Show All",
                        onAction = { selectedType = null }
                    )
                }
                return@LazyColumn
            }

            if (filtered.size > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(filtered) { idx, item ->
                            FilterChip(
                                selected = safeIndex == idx,
                                onClick = {
                                    selectedIdx = idx
                                    onClearHandwriting()
                                },
                                label = { Text("${idx + 1}. ${item.title}") }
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${ex.cefrLevel.code} · ${ex.type.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onSpeakText(ex.modelText) }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to model phrase")
                                }
                            }
                            Text(ex.promptInstruction, style = MaterialTheme.typography.bodyMedium)
                            CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
                                Text(
                                    text = ex.modelText,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (ex.romanization.isNotBlank()) {
                                Text("Pronunciation guide: ${ex.romanization}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("Meaning: ${ex.meaningHint}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // ML Kit Digital Ink model status & canvas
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
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.Brush, contentDescription = null, tint = ElectricViolet)
                                    Text(
                                        text = "Handwriting Pad (ML Kit Digital Ink: ${ex.inkLanguageTag})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (inkModelItem != null && !inkModelItem.isDownloaded) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "On-device handwriting model (~${inkModelItem.sizeMbHint} MB) needed for recognition.",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = { onDownloadModel(inkModelItem) },
                                            enabled = !inkModelItem.isDownloading,
                                            modifier = Modifier.testTag("writing_download_ink_button")
                                        ) {
                                            if (inkModelItem.isDownloading) {
                                                CircularProgressIndicator(modifier = Modifier.width(16.dp).height(16.dp), strokeWidth = 2.dp)
                                            } else {
                                                Icon(Icons.Filled.Download, contentDescription = null)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Download")
                                            }
                                        }
                                    }
                                }
                            }

                            val strokeColor = MaterialTheme.colorScheme.primary
                            val guideColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .testTag("writing_ink_canvas")
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(ex.id) {
                                            detectDragGestures(
                                                onDragStart = { offset ->
                                                    activeStroke.clear()
                                                    activeStroke.add(InkPointSample(offset.x, offset.y, System.currentTimeMillis()))
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    val p = change.position
                                                    activeStroke.add(InkPointSample(p.x, p.y, System.currentTimeMillis()))
                                                },
                                                onDragEnd = {
                                                    if (activeStroke.isNotEmpty()) {
                                                        completedStrokes.add(activeStroke.toList())
                                                        activeStroke.clear()
                                                    }
                                                },
                                                onDragCancel = {
                                                    activeStroke.clear()
                                                }
                                            )
                                        }
                                ) {
                                    // Faint trace guideline
                                    drawLine(
                                        color = guideColor,
                                        start = androidx.compose.ui.geometry.Offset(0f, size.height * 0.65f),
                                        end = androidx.compose.ui.geometry.Offset(size.width, size.height * 0.65f),
                                        strokeWidth = 2f
                                    )
                                    val drawStroke: (List<InkPointSample>) -> Unit = { pts ->
                                        if (pts.isNotEmpty()) {
                                            val path = Path()
                                            path.moveTo(pts.first().x, pts.first().y)
                                            for (i in 1 until pts.size) {
                                                path.lineTo(pts[i].x, pts[i].y)
                                            }
                                            drawPath(
                                                path = path,
                                                color = strokeColor,
                                                style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                            )
                                        }
                                    }
                                    completedStrokes.forEach(drawStroke)
                                    drawStroke(activeStroke)
                                }
                                if (completedStrokes.isEmpty() && activeStroke.isEmpty()) {
                                    Text(
                                        text = "Write '${ex.modelText}' here with finger or stylus",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (completedStrokes.isNotEmpty()) {
                                            completedStrokes.removeAt(completedStrokes.lastIndex)
                                        }
                                    },
                                    enabled = completedStrokes.isNotEmpty(),
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("writing_undo_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Undo stroke")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Undo")
                                }
                                OutlinedButton(
                                    onClick = {
                                        completedStrokes.clear()
                                        activeStroke.clear()
                                        onClearHandwriting()
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("writing_clear_button")
                                ) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear pad")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Clear")
                                }
                                Button(
                                    onClick = {
                                        onRecognizeHandwriting(completedStrokes.toList(), ex.inkLanguageTag)
                                    },
                                    enabled = completedStrokes.isNotEmpty() && !handwritingBusy,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("writing_recognize_button")
                                ) {
                                    Text(if (handwritingBusy) "Reading..." else "Recognize Ink")
                                }
                            }

                            if (!handwritingError.isNullOrBlank()) {
                                Text(
                                    text = handwritingError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            if (handwritingCandidates.isNotEmpty()) {
                                Text("Recognised Candidates (tap to copy to response):", style = MaterialTheme.typography.labelMedium)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    handwritingCandidates.forEach { cand ->
                                        FilterChip(
                                            selected = typedResponse == cand.text,
                                            onClick = { typedResponse = cand.text },
                                            label = { Text(cand.text) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Typed IME Fallback + Script Checker
                item {
                    SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Keyboard Practice & Accuracy Check",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
                                OutlinedTextField(
                                    value = typedResponse,
                                    onValueChange = {
                                        typedResponse = it
                                        draftSavedNotice = false
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("writing_typed_input"),
                                    label = { Text("Type or refine your ${langDesc.displayName} text") },
                                    minLines = 2,
                                    shape = SpeakReadyRadii.buttonShape
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onSaveDraft(ex.id, typedResponse)
                                        draftSavedNotice = true
                                    },
                                    enabled = typedResponse.isNotBlank(),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("writing_save_draft_button"),
                                    shape = SpeakReadyRadii.buttonShape
                                ) {
                                    Icon(Icons.Filled.Save, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save Draft")
                                }
                                Button(
                                    onClick = {
                                        val candidate = typedResponse.ifBlank {
                                            handwritingCandidates.firstOrNull()?.text.orEmpty()
                                        }
                                        val cmp = EvaluationEngine.compareSpokenSentence(
                                            expected = ex.modelText,
                                            spoken = candidate,
                                            bcp47Tag = langDesc.bcp47Tag
                                        )
                                        val score = cmp.orderedCoveragePercent
                                        lastScore = score
                                        val summary = if (score >= 85) {
                                            "Great script match ($score%) against '${ex.modelText}'."
                                        } else {
                                            "Match $score%. Check accents, character endings, or spacing against '${ex.modelText}'."
                                        }
                                        feedbackMessage = summary
                                        onRecordWritingAttempt(ex.id, ex.title, score, candidate, summary)
                                    },
                                    enabled = typedResponse.isNotBlank() || handwritingCandidates.isNotEmpty(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("writing_check_button"),
                                    shape = SpeakReadyRadii.buttonShape
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Check & Save (+25 XP)")
                                }
                            }
                            if (draftSavedNotice) {
                                Text(
                                    text = "Draft saved locally for '${ex.title}'.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessGreen,
                                    modifier = Modifier.testTag("writing_draft_saved_label")
                                )
                            }

                            feedbackMessage?.let { msg ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SuccessGreen.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "${lastScore ?: 0}% · $msg",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val recentWriting = state.skillAttempts
                .filter { it.skillType == PracticeActivityType.WRITING.name && it.targetLanguageId == langDesc.id }
                .take(3)
            if (recentWriting.isNotEmpty()) {
                item {
                    SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Recent Writing Practice (${langDesc.displayName})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            recentWriting.forEach { attempt ->
                                Text(
                                    text = "• ${attempt.title}: ${attempt.scorePercent}% (${attempt.userResponse.take(38)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
