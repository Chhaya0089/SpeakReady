package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.LearningIntelligence
import com.example.models.AppLanguage
import com.example.models.LearningObjective
import com.example.models.ProficiencyLevel
import com.example.models.UiExperienceMode
import com.example.ui.components.SpeakReadyBrandLogo
import com.example.ui.components.SpeakReadyCard
import com.example.ui.theme.SpeakReadyIconSizes
import com.example.ui.theme.SpeakReadyMotion
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import com.example.models.LanguageCatalog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onSubmitPlacementCheck: (Int) -> ProficiencyLevel = { LearningIntelligence.evaluatePlacementLevel(it) },
    onSelectTargetLanguage: (String) -> Unit = {},
    onFinishOnboarding: (
        name: String,
        language: AppLanguage,
        proficiency: ProficiencyLevel,
        objective: LearningObjective,
        dailyGoalMinutes: Int,
        reminderEnabled: Boolean,
        uiExperienceMode: UiExperienceMode
    ) -> Unit
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var targetLanguageId by remember { mutableStateOf("en-IN") }
    var proficiency by remember { mutableStateOf(ProficiencyLevel.BEGINNER) }
    var showPlacementCheck by remember { mutableStateOf(false) }
    var placementIndex by remember { mutableIntStateOf(0) }
    var placementCorrect by remember { mutableIntStateOf(0) }
    var placementDone by remember { mutableStateOf(false) }
    var objective by remember { mutableStateOf(LearningObjective.EVERYDAY) }
    var dailyMinutes by remember { mutableIntStateOf(10) }
    var reminderEnabled by remember { mutableStateOf(false) }
    var uiMode by remember { mutableStateOf(UiExperienceMode.PLAY) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        reminderEnabled = granted
    }

    val totalSteps = 6

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(horizontal = SpeakReadySpacing.xl, vertical = SpeakReadySpacing.lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    IconButton(onClick = { step -= 1 }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous step")
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
                LinearProgressIndicator(
                    progress = { (step + 1) / totalSteps.toFloat() },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.width(SpeakReadySpacing.md))
                Text(
                    text = "${step + 1}/$totalSteps",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(SpeakReadySpacing.lg))

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    fadeIn(SpeakReadyMotion.fastSpec(false)) togetherWith fadeOut(SpeakReadyMotion.fastSpec(false))
                },
                label = "onboarding_step",
                modifier = Modifier.weight(1f)
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (currentStep) {
                        0 -> {
                            SpeakReadyBrandLogo(
                                compact = false,
                                showTagline = true,
                                markSize = 44.dp
                            )
                            Image(
                                painter = painterResource(id = R.drawable.img_onboarding_hero),
                                contentDescription = "SpeakReady English speaking illustration",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(SpeakReadyRadii.heroShape),
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                text = "Welcome to SpeakReady",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Learn, Speak, Play & Improve in 10 practical minutes a day—built for everyday English, workplace confidence, and job interviews.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Your first name (optional)") },
                                placeholder = { Text("e.g., Aarav or Priya") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_name_input"),
                                shape = SpeakReadyRadii.cardShape
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(SpeakReadyIconSizes.sm)
                                )
                                Text(
                                    text = "No login needed. Core lessons & speech tools work offline on your device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        1 -> {
                            Text(
                                text = "Choose your languages",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "1. Language you want to practise (switch anytime in Home or Settings):",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LanguageCatalog.languages.forEach { target ->
                                    FilterChip(
                                        selected = targetLanguageId == target.id,
                                        onClick = {
                                            targetLanguageId = target.id
                                            onSelectTargetLanguage(target.id)
                                        },
                                        label = { Text(target.nativeName) },
                                        modifier = Modifier.testTag("target_lang_${target.id}")
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(SpeakReadySpacing.xs))
                            Text(
                                text = "2. Select your native / explanation language:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            AppLanguage.entries.forEach { lang ->
                                SelectionOptionCard(
                                    title = lang.displayName,
                                    subtitle = lang.nativeName,
                                    selected = language == lang,
                                    onClick = { language = lang },
                                    testTag = "lang_${lang.code}"
                                )
                            }
                        }

                        2 -> {
                            Text(
                                text = "Select your English level",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "We tailor recommendations and difficulty smoothly to your comfort level.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val descriptions = mapOf(
                                ProficiencyLevel.ZERO_START to "Starting from sounds, letters, numbers, and basic everyday words (Pre-A1).",
                                ProficiencyLevel.BEGINNER to "Starting with greetings, daily sentences, and basic grammar (A1–A2).",
                                ProficiencyLevel.INTERMEDIATE to "Comfortable with basics; ready for workplace & interviews (B1).",
                                ProficiencyLevel.ADVANCED to "Focused on presentations, negotiations, and executive clarity (B2–C2)."
                            )
                            ProficiencyLevel.entries.forEach { level ->
                                SelectionOptionCard(
                                    title = level.label,
                                    subtitle = descriptions[level].orEmpty(),
                                    selected = proficiency == level,
                                    onClick = { proficiency = level },
                                    testTag = "level_${level.name}"
                                )
                            }

                            val placementQuestions = remember { LearningIntelligence.placementQuestions() }
                            OutlinedButton(
                                onClick = {
                                    showPlacementCheck = !showPlacementCheck
                                    placementIndex = 0
                                    placementCorrect = 0
                                    placementDone = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("placement_check_toggle"),
                                shape = SpeakReadyRadii.buttonShape
                            ) {
                                Text(
                                    if (showPlacementCheck) "Hide Quick 4-Question Check"
                                    else "Unsure? Try 4-Question Level Check (Optional)"
                                )
                            }

                            if (showPlacementCheck) {
                                Card(
                                    shape = SpeakReadyRadii.cardShape,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.testTag("placement_check_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                                        verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
                                    ) {
                                        if (placementDone) {
                                            Text(
                                                text = "Suggested level: ${proficiency.label} ($placementCorrect/${placementQuestions.size})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "We selected this level above, and you can switch anytime in Settings.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            val q = placementQuestions[placementIndex]
                                            Text(
                                                text = "Check ${placementIndex + 1} of ${placementQuestions.size} (${q.targetCefr.code})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            Text(q.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            q.options.forEachIndexed { idx, opt ->
                                                OutlinedButton(
                                                    onClick = {
                                                        val updatedCorrect = placementCorrect + if (idx == q.correctIndex) 1 else 0
                                                        placementCorrect = updatedCorrect
                                                        if (placementIndex < placementQuestions.lastIndex) {
                                                            placementIndex += 1
                                                        } else {
                                                            proficiency = onSubmitPlacementCheck(updatedCorrect)
                                                            placementDone = true
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .minimumInteractiveComponentSize(),
                                                    shape = SpeakReadyRadii.buttonShape
                                                ) {
                                                    Text(opt)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            Text(
                                text = "What is your main goal?",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Every track remains free and unlocked anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LearningObjective.entries.forEach { obj ->
                                SelectionOptionCard(
                                    title = obj.label,
                                    subtitle = "",
                                    selected = objective == obj,
                                    onClick = { objective = obj },
                                    testTag = "goal_${obj.id}"
                                )
                            }
                        }

                        4 -> {
                            Text(
                                text = "Choose daily target & style",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Pick how many minutes per day feels realistic, plus the style you enjoy most.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            listOf(5, 10, 15, 20).forEach { mins ->
                                val label = when (mins) {
                                    5 -> "Quick warm-up (1 micro-lesson)"
                                    10 -> "Recommended daily habit"
                                    15 -> "Steady career booster"
                                    else -> "Intensive interview prep"
                                }
                                SelectionOptionCard(
                                    title = "$mins minutes / day",
                                    subtitle = label,
                                    selected = dailyMinutes == mins,
                                    onClick = { dailyMinutes = mins },
                                    testTag = "target_${mins}m"
                                )
                            }

                            Spacer(modifier = Modifier.height(SpeakReadySpacing.xs))
                            Text(
                                text = "Choose your interface style (switchable anytime)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            UiExperienceMode.entries.forEach { mode ->
                                SelectionOptionCard(
                                    title = mode.label,
                                    subtitle = mode.subtitle,
                                    selected = uiMode == mode,
                                    onClick = { uiMode = mode },
                                    testTag = "uimode_${mode.name}"
                                )
                            }
                        }

                        5 -> {
                            Text(
                                text = "Optional daily reminder",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Get one gentle evening reminder around 8:00 PM (delivery varies slightly with Android battery settings). Includes 1 weekly Rest-Day Shield so missing one busy day never breaks your momentum.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Card(
                                shape = SpeakReadyRadii.cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.NotificationsActive,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(SpeakReadyIconSizes.lg)
                                        )
                                        Spacer(modifier = Modifier.width(SpeakReadySpacing.md))
                                        Column {
                                            Text(
                                                text = "Daily Reminder (around 8:00 PM)",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "Offline speech tools never capture audio unless you tap Mic.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = reminderEnabled,
                                        onCheckedChange = { checked ->
                                            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                val permGranted = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.POST_NOTIFICATIONS
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (permGranted) {
                                                    reminderEnabled = true
                                                } else {
                                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                }
                                            } else {
                                                reminderEnabled = checked
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(SpeakReadySpacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
            ) {
                if (step == 0) {
                    OutlinedButton(
                        onClick = {
                            onFinishOnboarding(
                                name,
                                language,
                                proficiency,
                                objective,
                                dailyMinutes,
                                false,
                                uiMode
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_skip_button"),
                        shape = SpeakReadyRadii.buttonShape
                    ) {
                        Text("Quick Start")
                    }
                }
                Button(
                    onClick = {
                        if (step < totalSteps - 1) {
                            step += 1
                        } else {
                            onFinishOnboarding(
                                name,
                                language,
                                proficiency,
                                objective,
                                dailyMinutes,
                                reminderEnabled,
                                uiMode
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .minimumInteractiveComponentSize()
                        .testTag("onboarding_next_button"),
                    shape = SpeakReadyRadii.buttonShape
                ) {
                    Text(if (step < totalSteps - 1) "Continue" else "Start Learning")
                    Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(SpeakReadyIconSizes.sm))
                }
            }
        }
    }
}

@Composable
private fun SelectionOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    SpeakReadyCard(
        onClick = onClick,
        selected = selected,
        containerColor = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpeakReadySpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
