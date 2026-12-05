package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.models.AvatarAccessory
import com.example.models.AvatarBackground
import com.example.models.AvatarConfig
import com.example.models.AvatarStyle
import com.example.models.SkillProgressBreakdown
import com.example.models.XpLevelInfo
import com.example.ui.CelebrationBanner
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.DeepIndigoPrimary
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.FreshMint
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.SpeakReadyBorders
import com.example.ui.theme.SpeakReadyMotion
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AvatarBadgeView(
    avatarConfig: AvatarConfig,
    size: Dp = 48.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bgBrush = when (avatarConfig.background) {
        AvatarBackground.INDIGO -> Brush.linearGradient(listOf(DeepIndigoPrimary, MidnightNavy))
        AvatarBackground.MINT -> Brush.linearGradient(listOf(Color(0xFF047857), FreshMint))
        AvatarBackground.VIOLET -> Brush.linearGradient(listOf(ElectricViolet, Color(0xFF9333EA)))
        AvatarBackground.GOLD -> Brush.linearGradient(listOf(Color(0xFFB45309), Color(0xFFF59E0B)))
    }
    val styleIcon = when (avatarConfig.style) {
        AvatarStyle.EXPLORER -> Icons.Filled.Explore
        AvatarStyle.SCHOLAR -> Icons.AutoMirrored.Filled.MenuBook
        AvatarStyle.BOT -> Icons.Filled.SmartToy
        AvatarStyle.MENTOR -> Icons.Filled.WorkspacePremium
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgBrush)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics { contentDescription = "${avatarConfig.style.label} avatar" },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = styleIcon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.56f)
        )
        val accessoryIcon = when (avatarConfig.accessory) {
            AvatarAccessory.NONE -> null
            AvatarAccessory.GLASSES -> Icons.Filled.Visibility
            AvatarAccessory.HEADSET -> Icons.Filled.Headset
            AvatarAccessory.CROWN -> Icons.Filled.Star
        }
        if (accessoryIcon != null) {
            Surface(
                shape = CircleShape,
                color = AmberContainer,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(size * 0.36f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = accessoryIcon,
                        contentDescription = avatarConfig.accessory.label,
                        tint = OnAmberContainer,
                        modifier = Modifier.size(size * 0.22f)
                    )
                }
            }
        }
    }
}

@Composable
fun XpLevelBanner(
    xpLevel: XpLevelInfo,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animatedXp by animateIntAsState(
        targetValue = xpLevel.totalXp,
        animationSpec = SpeakReadyMotion.progressSpec(reducedMotion),
        label = "xp_counter"
    )
    val animatedFraction by animateFloatAsState(
        targetValue = xpLevel.progressFraction.coerceIn(0f, 1f),
        animationSpec = SpeakReadyMotion.progressSpec(reducedMotion),
        label = "xp_progress"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = SpeakReadyRadii.cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(SpeakReadyBorders.hairline, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "LVL ${xpLevel.levelIndex}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = SpeakReadySpacing.sm, vertical = SpeakReadySpacing.xxs)
                        )
                    }
                    Text(
                        text = xpLevel.levelTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "$animatedXp XP",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ElectricViolet
                )
            }
            LinearProgressIndicator(
                progress = { animatedFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = ElectricViolet,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text(
                text = "Next level at ${xpLevel.nextLevelXp} XP (Practice consistency — distinct from Skill Indicators)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WeeklyStreakStrip(
    weekDayCompletion: List<Pair<String, Boolean>>,
    restDayShieldAvailable: Boolean,
    restDayShieldUsed: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = SpeakReadyRadii.cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(SpeakReadyBorders.hairline, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "This Week's Consistency",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    shape = RoundedCornerShape(SpeakReadyRadii.pill),
                    color = if (restDayShieldUsed) AmberContainer else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = SpeakReadySpacing.sm, vertical = SpeakReadySpacing.xxs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = if (restDayShieldUsed) AmberTertiary else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when {
                                restDayShieldUsed -> "Rest Day Protected"
                                restDayShieldAvailable -> "1 Rest Day Shield"
                                else -> "Standard Streak"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weekDayCompletion.forEach { (label, completed) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (completed) FreshMint else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (completed) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "$label completed",
                                        tint = DeepIndigoPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveAudioWaveform(
    isListening: Boolean,
    rmsLevel: Float,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val smoothedRms by animateFloatAsState(
        targetValue = if (isListening) rmsLevel.coerceIn(0.14f, 1f) else 0.14f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 120),
        label = "rms_wave"
    )
    val activeColor = MaterialTheme.colorScheme.secondary
    val mutedColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
    ) {
        Icon(
            imageVector = Icons.Filled.GraphicEq,
            contentDescription = if (isListening) "Live voice input active" else "Audio input idle",
            tint = if (isListening) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(28.dp)
        ) {
            val barCount = 18
            val spacing = 6f
            val barWidth = ((size.width - (barCount - 1) * spacing) / barCount).coerceAtLeast(4f)
            val weights = listOf(0.35f, 0.55f, 0.85f, 0.65f, 1.0f, 0.72f, 0.92f, 0.58f, 0.88f)
            for (i in 0 until barCount) {
                val pattern = weights[i % weights.size]
                val amp = if (isListening) (smoothedRms * pattern).coerceIn(0.18f, 1f) else 0.16f
                val h = size.height * amp
                val x = i * (barWidth + spacing)
                val y = (size.height - h) / 2f
                drawRoundRect(
                    color = if (isListening) activeColor else mutedColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
    }
}

@Composable
fun SkillRadarChart(
    breakdown: SkillProgressBreakdown,
    modifier: Modifier = Modifier
) {
    val axes = listOf(
        "Coverage" to breakdown.speakingCoveragePercent,
        "Quizzes" to breakdown.grammarQuizPercent,
        "Recall" to breakdown.recalledVocabPercent,
        "Interview" to breakdown.interviewIndicatorPercent,
        "Lessons" to breakdown.lessonCompletionPercent
    )
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val fillColor = FreshMint.copy(alpha = 0.25f)
    val strokeColor = FreshMint
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
    ) {
        Canvas(
            modifier = Modifier
                .size(210.dp)
                .semantics { contentDescription = "5-axis learning practice indicator radar chart" }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.4f
            val n = axes.size

            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { ring ->
                val ringPath = Path()
                for (i in 0 until n) {
                    val angle = (-PI / 2.0) + (2.0 * PI * i / n)
                    val px = center.x + (radius * ring * cos(angle)).toFloat()
                    val py = center.y + (radius * ring * sin(angle)).toFloat()
                    if (i == 0) ringPath.moveTo(px, py) else ringPath.lineTo(px, py)
                }
                ringPath.close()
                drawPath(ringPath, color = gridColor, style = Stroke(width = 2f))
            }

            for (i in 0 until n) {
                val angle = (-PI / 2.0) + (2.0 * PI * i / n)
                val px = center.x + (radius * cos(angle)).toFloat()
                val py = center.y + (radius * sin(angle)).toFloat()
                drawLine(color = gridColor, start = center, end = Offset(px, py), strokeWidth = 2f)
            }

            val dataPath = Path()
            axes.forEachIndexed { i, (_, value) ->
                val frac = (value / 100f).coerceIn(0.12f, 1f)
                val angle = (-PI / 2.0) + (2.0 * PI * i / n)
                val px = center.x + (radius * frac * cos(angle)).toFloat()
                val py = center.y + (radius * frac * sin(angle)).toFloat()
                if (i == 0) dataPath.moveTo(px, py) else dataPath.lineTo(px, py)
            }
            dataPath.close()
            drawPath(dataPath, color = fillColor)
            drawPath(dataPath, color = strokeColor, style = Stroke(width = 4.5f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            axes.forEach { (label, pct) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(
                "Reading" to breakdown.readingPercent,
                "Writing" to breakdown.writingPercent,
                "Listening" to breakdown.listeningPercent
            ).forEach { (label, pct) ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = labelColor
                        )
                    }
                }
            }
        }

        Text(
            text = breakdown.evidenceDisclaimer,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor
        )
    }
}

@Composable
fun CelebrationToastCard(
    banner: CelebrationBanner?,
    reducedMotion: Boolean = false,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = banner != null,
        enter = fadeIn(SpeakReadyMotion.fastSpec(reducedMotion)) + expandVertically(SpeakReadyMotion.standardSpec(reducedMotion)),
        exit = fadeOut(SpeakReadyMotion.fastSpec(reducedMotion)) + shrinkVertically(SpeakReadyMotion.standardSpec(reducedMotion)),
        modifier = modifier
    ) {
        if (banner != null) {
            val isMilestone = banner.subtitle.contains("Achievement", ignoreCase = true) ||
                banner.title.contains("Boss", ignoreCase = true) ||
                banner.xpAmount >= 40
            Box(modifier = Modifier.fillMaxWidth()) {
                if (!reducedMotion && isMilestone) {
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(SpeakReadyRadii.md.let { RoundedCornerShape(it) })
                    ) {
                        val confettiColors = listOf(ElectricViolet, FreshMint, AmberTertiary)
                        listOf(0.12f to 0.25f, 0.28f to 0.8f, 0.55f to 0.2f, 0.72f to 0.75f, 0.88f to 0.3f)
                            .forEachIndexed { idx, (xf, yf) ->
                                drawCircle(
                                    color = confettiColors[idx % confettiColors.size].copy(alpha = 0.22f),
                                    radius = 5.dp.toPx(),
                                    center = Offset(size.width * xf, size.height * yf)
                                )
                            }
                    }
                }
                Card(
                    shape = SpeakReadyRadii.md.let { RoundedCornerShape(it) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(SpeakReadyBorders.hairline, ElectricViolet.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("celebration_toast_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (isMilestone) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_milestone_trophy),
                                    contentDescription = "Milestone reached",
                                    modifier = Modifier.size(34.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = ElectricViolet
                                )
                            }
                            Column {
                                Text(
                                    text = "${banner.title} (+${banner.xpAmount} XP)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = banner.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss reward",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
