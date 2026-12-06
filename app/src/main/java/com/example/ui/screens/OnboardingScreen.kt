package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.LearningIntelligence
import com.example.models.AppLanguage
import com.example.models.CurriculumCoverageLevel
import com.example.models.LanguageCatalog
import com.example.models.LearnerExperienceMode
import com.example.models.LearningObjective
import com.example.models.ProficiencyLevel
import com.example.models.UiExperienceMode
import com.example.ui.components.SpeakReadyBrandLogo
import com.example.ui.components.SpeakReadyCard
import com.example.ui.theme.SpeakReadyIconSizes
import com.example.ui.theme.SpeakReadyMotion
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing

/**
 * Beginner-first 4-step onboarding:
 * 1. Welcome, optional name & explanation language
 * 2. Target language to learn (with honest curriculum coverage disclosure)
 * 3. Comfort level + optional 4-question placement check
 * 4. Daily minute goal, focus goal & Start Learning
 *
 * Daily reminders stay strictly optional inside Settings so beginners are never
 * interrupted by notification permission dialogs before experiencing value.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onSubmitPlacementCheck: (Int) -> ProficiencyLevel = { LearningIntelligence.evaluatePlacementLevel(it) },
    onSelectTargetLanguage: (String) -> Unit = {},
    onSelectLearnerExperienceMode: (LearnerExperienceMode) -> Unit = {},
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
    var uiMode by remember { mutableStateOf(UiExperienceMode.PLAY) }
    var learnerMode by remember { mutableStateOf(LearnerExperienceMode.BEGINNER) }

    val totalSteps = 4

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
                                contentDescription = "SpeakReady language practice illustration",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(168.dp)
                                    .clip(SpeakReadyRadii.heroShape),
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                text = "Welcome to SpeakReady",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Start with calm, bite-sized practice in 5–10 minutes a day. Reading, writing, listening, and speaking tools work offline right on your phone.",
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
                            Text(
                                text = "Choose your explanation & menu language:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppLanguage.entries.forEach { lang ->
                                    FilterChip(
                                        selected = language == lang,
                                        onClick = { language = lang },
                                        label = { Text("${lang.displayName} (${lang.nativeName})") },
                                        modifier = Modifier.testTag("lang_${lang.code}")
                                    )
                                }
                            }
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
                                    text = "No sign-in required. Mic permission is only requested when you tap Mic.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        1 -> {
                            val chosenLang = remember(targetLanguageId) { LanguageCatalog.byId(targetLanguageId) }
                            Text(
                                text = "Which language do you want to practise?",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "You can switch target languages anytime from the top of Home.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                        label = { Text("${target.displayName} (${target.nativeName})") },
                                        modifier = Modifier.testTag("target_lang_${target.id}")
                                    )
                                }
                            }
                            SpeakReadyCard(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_language_coverage_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                                    verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (chosenLang.curriculumCoverage == CurriculumCoverageLevel.FULL_A0_C2) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.secondary
                                        }
                                    ) {
                                        Text(
                                            text = chosenLang.curriculumCoverage.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = chosenLang.curriculumCoverageNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Sample phrase: \"${chosenLang.samplePhrase}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        2 -> {
                            Text(
                                text = "Pick your comfort level",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Beginners get a calm, clutter-free Home screen. You can unlock all advanced tools anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val descriptions = mapOf(
                                ProficiencyLevel.ZERO_START to "Letters, sounds, everyday greetings & slow audio (Pre-A1).",
                                ProficiencyLevel.BEGINNER to "Daily sentences, core vocabulary & gentle practice (A1–A2).",
                                ProficiencyLevel.INTERMEDIATE to "Workplace updates, grammar review & interviews (B1).",
                                ProficiencyLevel.ADVANCED to "Presentations, nuance & all advanced tools expanded (B2–C2)."
                            )
                            ProficiencyLevel.entries.forEach { level ->
                                SelectionOptionCard(
                                    title = level.label,
                                    subtitle = descriptions[level].orEmpty(),
                                    selected = proficiency == level,
                                    onClick = {
                                        proficiency = level
                                        learnerMode = when (level) {
                                            ProficiencyLevel.ZERO_START, ProficiencyLevel.BEGINNER -> LearnerExperienceMode.BEGINNER
                                            ProficiencyLevel.INTERMEDIATE -> LearnerExperienceMode.REGULAR
                                            ProficiencyLevel.ADVANCED -> LearnerExperienceMode.ADVANCED
                                        }
                                    },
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
                                                text = "Selected above—you can adjust this anytime in Settings.",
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
                                text = "Set your daily pace",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "A realistic daily target keeps learning enjoyable. Daily reminders remain off until you turn them on in Settings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("Daily target:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(5 to "5 min warm-up", 10 to "10 min steady", 15 to "15 min focused", 20 to "20 min deep").forEach { (mins, lbl) ->
                                    FilterChip(
                                        selected = dailyMinutes == mins,
                                        onClick = { dailyMinutes = mins },
                                        label = { Text(lbl) },
                                        modifier = Modifier.testTag("target_${mins}m")
                                    )
                                }
                            }

                            Text("Main focus (optional):", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LearningObjective.entries.forEach { obj ->
                                    FilterChip(
                                        selected = objective == obj,
                                        onClick = { objective = obj },
                                        label = { Text(obj.label) },
                                        modifier = Modifier.testTag("goal_${obj.id}")
                                    )
                                }
                            }

                            Text("Interface & Guidance Style:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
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
                    }
                }
            }

            Spacer(modifier = Modifier.height(SpeakReadySpacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
            ) {
                if (step < totalSteps - 1) {
                    OutlinedButton(
                        onClick = {
                            onSelectLearnerExperienceMode(learnerMode)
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
                            onSelectLearnerExperienceMode(learnerMode)
                            onFinishOnboarding(
                                name,
                                language,
                                proficiency,
                                objective,
                                dailyMinutes,
                                false,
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
