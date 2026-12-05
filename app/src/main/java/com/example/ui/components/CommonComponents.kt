package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.EnglishVariantNote
import com.example.models.AppLanguage
import com.example.models.EnglishVariant
import com.example.models.SpeechInputMode
import com.example.speech.SpeechRecognitionState
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.FreshMint
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.SpeakReadyBorders
import com.example.ui.theme.SpeakReadyElevation
import com.example.ui.theme.SpeakReadyIconSizes
import com.example.ui.theme.SpeakReadyMotion
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing

@Composable
fun SpeakReadyBrandLogo(
    compact: Boolean = false,
    darkSurface: Boolean = false,
    showTagline: Boolean = false,
    markSize: Dp = if (compact) 34.dp else 42.dp,
    modifier: Modifier = Modifier
) {
    val logoDesc = stringResource(R.string.cd_brand_logo)
    Row(
        modifier = modifier.semantics { contentDescription = logoDesc },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_speakready_mark),
            contentDescription = null,
            modifier = Modifier
                .size(markSize)
                .clip(RoundedCornerShape(10.dp))
        )
        if (!compact) {
            Column {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = if (darkSurface) Color.White else MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append("Speak")
                        }
                        withStyle(
                            SpanStyle(
                                color = if (darkSurface) FreshMint else ElectricViolet,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append("Ready")
                        }
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                if (showTagline) {
                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (darkSurface) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SpeakReadyCard(
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    reducedMotion: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && !reducedMotion) 0.985f else 1f,
        animationSpec = SpeakReadyMotion.fastSpec(reducedMotion),
        label = "card_press_scale"
    )
    Card(
        modifier = modifier
            .scale(scale)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        shape = SpeakReadyRadii.cardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isPressed && onClick != null) SpeakReadyElevation.pressed else SpeakReadyElevation.subtle
        ),
        border = BorderStroke(
            width = if (selected) SpeakReadyBorders.selected else SpeakReadyBorders.hairline,
            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        ),
        content = content
    )
}

@Composable
fun LoadingStateCard(
    title: String,
    subtitle: String = "",
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = SpeakReadyRadii.cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(SpeakReadyBorders.hairline, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpeakReadySpacing.lg),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(26.dp),
                    color = ElectricViolet,
                    strokeWidth = 3.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    if (subtitle.isNotBlank()) {
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                OutlinedButton(
                    onClick = onAction,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("loading_cancel_button"),
                    shape = SpeakReadyRadii.buttonShape
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = SpeakReadyRadii.lg.let { RoundedCornerShape(it) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        border = BorderStroke(SpeakReadyBorders.hairline, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpeakReadySpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_empty_state),
                contentDescription = title,
                modifier = Modifier.size(104.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                OutlinedButton(
                    onClick = onAction,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    shape = SpeakReadyRadii.buttonShape
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ErrorStateCard(
    title: String,
    message: String,
    retryLabel: String = "Retry",
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = SpeakReadyRadii.cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)),
        border = BorderStroke(SpeakReadyBorders.hairline, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpeakReadySpacing.lg),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(SpeakReadyIconSizes.md)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (onRetry != null) {
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    shape = SpeakReadyRadii.buttonShape
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(SpeakReadyIconSizes.sm))
                    Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                    Text(retryLabel)
                }
            }
        }
    }
}

@Composable
fun SpeakReadyConfirmationDialog(
    title: String,
    body: String,
    confirmLabel: String,
    dismissLabel: String = "Cancel",
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel)
            }
        }
    )
}

@Composable
fun GlobalEnglishComparisonCard(
    note: EnglishVariantNote,
    selectedVariant: EnglishVariant,
    onSelectVariant: ((EnglishVariant) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = SpeakReadyRadii.md.let { RoundedCornerShape(it) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
        border = BorderStroke(SpeakReadyBorders.hairline, ElectricViolet.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(SpeakReadySpacing.md), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = ElectricViolet,
                        modifier = Modifier.size(SpeakReadyIconSizes.sm)
                    )
                    Text(
                        text = "Global English: US vs UK",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "Voice: ${selectedVariant.badge}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "US: ${note.usForm} ${note.usPronunciation}   •   UK: ${note.ukForm} ${note.ukPronunciation}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = note.tip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (onSelectVariant != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                    EnglishVariant.entries.forEach { variant ->
                        FilterChip(
                            selected = selectedVariant == variant,
                            onClick = { onSelectVariant(variant) },
                            label = { Text(variant.badge, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StreakBadgePill(
    streakDays: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(SpeakReadyRadii.pill),
        color = AmberContainer,
        border = BorderStroke(SpeakReadyBorders.hairline, AmberTertiary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = SpeakReadySpacing.md, vertical = SpeakReadySpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xxs)
        ) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = "Streak",
                tint = AmberTertiary,
                modifier = Modifier.size(SpeakReadyIconSizes.sm)
            )
            Text(
                text = "$streakDays $label",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OnAmberContainer
            )
        }
    }
}

@Composable
fun GoalRingIndicator(
    progress: Float,
    centerText: String,
    subText: String,
    size: Dp = 78.dp,
    trackColor: Color = Color.White.copy(alpha = 0.22f),
    progressColor: Color = FreshMint,
    textColor: Color = Color.White,
    reducedMotion: Boolean = false
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = SpeakReadyMotion.progressSpec(reducedMotion),
        label = "goal_ring"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .semantics { contentDescription = "$centerText $subText" }
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = subText,
                style = MaterialTheme.typography.labelSmall,
                color = textColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun AudioPlaybackBar(
    textToSpeak: String,
    defaultRate: Float,
    isSpeaking: Boolean,
    onSpeak: (String, Float) -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedRate by remember(defaultRate) { mutableFloatStateOf(defaultRate) }
    val speeds = listOf(0.75f to "0.75x", 0.95f to "1.0x", 1.2f to "1.2x")
    val listenDesc = stringResource(R.string.cd_tts_listen)
    val stopDesc = stringResource(R.string.cd_tts_stop)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
    ) {
        FilledTonalButton(
            onClick = {
                if (isSpeaking) onStop() else onSpeak(textToSpeak, selectedRate)
            },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("tts_play_button"),
            shape = SpeakReadyRadii.buttonShape
        ) {
            Icon(
                imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = if (isSpeaking) stopDesc else listenDesc
            )
            Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
            Text(if (isSpeaking) "Stop" else "Listen")
        }

        speeds.forEach { (rate, label) ->
            FilterChip(
                selected = kotlin.math.abs(selectedRate - rate) < 0.08f,
                onClick = { selectedRate = rate },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
}

@Composable
fun BilingualMeaningCard(
    language: AppLanguage,
    hindiText: String,
    gujaratiText: String,
    modifier: Modifier = Modifier
) {
    var showBoth by remember(language) { mutableStateOf(language == AppLanguage.ENGLISH) }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(SpeakReadyRadii.md)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (language) {
                        AppLanguage.HINDI -> "हिन्दी अर्थ (Hindi)"
                        AppLanguage.GUJARATI -> "ગુજરાતી અર્થ (Gujarati)"
                        AppLanguage.ENGLISH -> "Hindi & Gujarati Meaning"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (showBoth) "Focused view" else "Show both",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showBoth = !showBoth }
                        .padding(SpeakReadySpacing.xs)
                )
            }

            if (showBoth || language == AppLanguage.HINDI) {
                Text(
                    text = "HI: $hindiText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (showBoth || language == AppLanguage.GUJARATI) {
                Text(
                    text = "GU: $gujaratiText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun SpeechInputPanel(
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    typedInput: String,
    onTypedInputChange: (String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onSubmitAnswer: (String) -> Unit,
    submitLabel: String = "Check Answer",
    rmsLevel: Float = 0f,
    reducedMotion: Boolean = false,
    soundFeedbackEnabled: Boolean = true,
    onSubmitWithMode: ((String, SpeechInputMode) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showPermissionDeniedBanner by remember { mutableStateOf(false) }
    var activeInputMode by remember { mutableStateOf(SpeechInputMode.TYPED) }

    LaunchedEffect(speechState) {
        if (speechState is SpeechRecognitionState.FinalTranscript) {
            activeInputMode = SpeechInputMode.VOICE_FINAL
            if (typedInput != speechState.transcript) {
                onTypedInputChange(speechState.transcript)
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showPermissionDeniedBanner = false
            onStartListening()
        } else {
            showPermissionDeniedBanner = true
        }
    }

    val isListening = speechState is SpeechRecognitionState.Listening ||
        speechState is SpeechRecognitionState.PartialTranscript
    val isProcessing = speechState is SpeechRecognitionState.Processing
    val micStartDesc = stringResource(R.string.cd_mic_start)
    val micStopDesc = stringResource(R.string.cd_mic_stop)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
    ) {
        Surface(
            shape = SpeakReadyRadii.cardShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(
                width = if (isListening || isProcessing) SpeakReadyBorders.focused else SpeakReadyBorders.hairline,
                color = if (isListening || isProcessing) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                isListening -> "Listening... speak clearly"
                                isProcessing -> "Finalizing speech transcript..."
                                else -> "Voice Practice or Typing"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (speechAvailable) {
                                "Speech starts only when you tap Mic. Audio is never saved."
                            } else {
                                "Speech service unavailable on this device—typing mode is ready below."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(SpeakReadySpacing.md))

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                if (isListening) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.secondary
                            )
                            .clickable {
                                if (soundFeedbackEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                if (isListening) {
                                    onStopListening()
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        showPermissionDeniedBanner = false
                                        onStartListening()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                            .testTag("mic_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = if (isListening) micStopDesc else micStartDesc,
                            tint = Color.White,
                            modifier = Modifier.size(SpeakReadyIconSizes.lg)
                        )
                    }
                }

                AnimatedVisibility(visible = isListening) {
                    LiveAudioWaveform(
                        isListening = isListening,
                        rmsLevel = rmsLevel,
                        reducedMotion = reducedMotion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                    )
                }

                if (speechState is SpeechRecognitionState.PartialTranscript) {
                    Surface(
                        shape = RoundedCornerShape(SpeakReadyRadii.sm),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.testTag("speech_partial_banner")
                    ) {
                        Text(
                            text = "Listening (provisional — waiting for final phrase): \"${speechState.transcript}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(SpeakReadySpacing.sm)
                        )
                    }
                } else if (isProcessing) {
                    Text(
                        text = "Processing voice transcript...",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                AnimatedVisibility(visible = showPermissionDeniedBanner) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(SpeakReadyIconSizes.sm)
                        )
                        Text(
                            text = "Microphone permission was declined. You can practise fully using typing below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                if (speechState is SpeechRecognitionState.Error) {
                    Text(
                        text = speechState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedTextField(
                    value = typedInput,
                    onValueChange = { next ->
                        activeInputMode = SpeechInputMode.TYPED
                        onTypedInputChange(next)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("speech_text_fallback_input"),
                    label = {
                        Text(
                            if (activeInputMode == SpeechInputMode.VOICE_FINAL) {
                                "Final Voice Transcript (Editable)"
                            } else {
                                "Recognized / Typed English"
                            }
                        )
                    },
                    placeholder = { Text("Tap mic or type your English sentence here...") },
                    leadingIcon = { Icon(Icons.Filled.Keyboard, contentDescription = null) },
                    minLines = 2,
                    maxLines = 4,
                    shape = SpeakReadyRadii.buttonShape
                )

                Button(
                    onClick = {
                        if (soundFeedbackEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        if (onSubmitWithMode != null) {
                            onSubmitWithMode(typedInput, activeInputMode)
                        } else {
                            onSubmitAnswer(typedInput)
                        }
                    },
                    enabled = typedInput.isNotBlank() && !isListening && !isProcessing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("submit_speaking_button"),
                    shape = SpeakReadyRadii.buttonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(submitLabel)
                }
            }
        }
    }
}
