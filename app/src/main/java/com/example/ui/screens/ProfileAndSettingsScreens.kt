package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.ads.AdManager
import com.example.ai.AiCompanionService
import com.example.domain.GamificationEngine
import com.example.localization.LocalizationUtils
import com.example.models.AccentTheme
import com.example.models.AppLanguage
import com.example.models.AvatarAccessory
import com.example.models.AvatarBackground
import com.example.models.AvatarConfig
import com.example.models.AvatarStyle
import com.example.models.EnglishVariant
import com.example.models.LanguageCatalog
import com.example.models.LearnerExperienceMode
import com.example.models.ProficiencyLevel
import com.example.models.ReminderFrequency
import com.example.models.TextSizePreference
import com.example.models.ThemeMode
import com.example.models.TtsProviderState
import com.example.models.UiExperienceMode
import com.example.ui.MainDashboardState
import com.example.ui.components.AvatarBadgeView
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.components.SpeakReadyConfirmationDialog
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing

@Composable
fun ProfileScreen(
    state: MainDashboardState,
    onOpenSettings: () -> Unit,
    onOpenAvatarStudio: () -> Unit = {},
    onSetUiExperienceMode: (UiExperienceMode) -> Unit = {},
    onSetLearnerExperienceMode: (LearnerExperienceMode) -> Unit = {},
    onOpenInfo: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    onDeleteSavedSentence: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            AvatarBadgeView(
                                avatarConfig = state.settings.avatarConfig,
                                size = 56.dp,
                                onClick = onOpenAvatarStudio
                            )
                            Column {
                                Text(state.settings.userName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Lvl ${state.xpLevel.levelIndex} ${state.xpLevel.levelTitle}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${state.settings.proficiencyLevel.label} • ${state.settings.nativeLanguage.displayName} • ${state.settings.dailyGoalMinutes} min/day",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("profile_settings_button")) {
                            Icon(Icons.Filled.Settings, contentDescription = "Open Settings")
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenAvatarStudio,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_avatar_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Brush, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Customize Avatar (${state.xpLevel.totalXp} XP)")
                    }
                }
            }
        }

        // Quick UI Mode & Home Density Switchers
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Experience Style", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(UiExperienceMode.entries, key = { it.name }) { mode ->
                        FilterChip(
                            selected = state.settings.uiExperienceMode == mode,
                            onClick = { onSetUiExperienceMode(mode) },
                            label = { Text(mode.label) }
                        )
                    }
                }
                Text("Home Guidance Level", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LearnerExperienceMode.entries, key = { it.name }) { lMode ->
                        FilterChip(
                            selected = state.settings.learnerExperienceMode == lMode,
                            onClick = { onSetLearnerExperienceMode(lMode) },
                            label = { Text(lMode.label) },
                            modifier = Modifier.testTag("profile_learner_mode_${lMode.name}")
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileStatBox("${state.xpLevel.totalXp}", "Total XP", Modifier.weight(1f))
                ProfileStatBox("${state.progress.currentStreakDays}d", "Streak", Modifier.weight(1f))
                ProfileStatBox("${state.progress.totalLessonsCompleted}/${state.lessons.size}", "Lessons", Modifier.weight(1f))
                ProfileStatBox("${state.progress.totalVocabularyRecalled}", "Recalled", Modifier.weight(1f))
            }
        }

        item {
            Text("Saved Sentences (${state.savedSentences.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (state.savedSentences.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Saved Sentences Yet",
                    message = "Bookmark sentences from Lessons or Speaking Studio to review them offline anytime."
                )
            }
        } else {
            items(state.savedSentences, key = { it.id }) { sentence ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sentence.englishText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(sentence.sourceLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        IconButton(onClick = { onSpeakText(sentence.englishText) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen")
                        }
                        IconButton(onClick = { onDeleteSavedSentence(sentence.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete sentence")
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("App Preferences & Legal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileLinkRow("How SpeakReady Works (Guide)", Icons.AutoMirrored.Filled.MenuBook, { onOpenInfo("guide") }, "link_guide")
                ProfileLinkRow("Settings & Notifications", Icons.Filled.Settings, onOpenSettings, "link_settings")
                ProfileLinkRow("Privacy Policy", Icons.Filled.PrivacyTip, { onOpenInfo("privacy") }, "link_privacy")
                ProfileLinkRow("Terms & Conditions", Icons.Filled.Description, { onOpenInfo("terms") }, "link_terms")
                ProfileLinkRow("About SpeakReady", Icons.Filled.Info, { onOpenInfo("about") }, "link_about")
                ProfileLinkRow("Contact Support", Icons.AutoMirrored.Filled.HelpOutline, { onOpenInfo("support") }, "link_support")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarStudioScreen(
    state: MainDashboardState,
    onBack: () -> Unit,
    onSaveAvatar: (AvatarConfig) -> Unit
) {
    BackHandler(onBack = onBack)

    var draft by remember(state.settings.avatarConfig) { mutableStateOf(state.settings.avatarConfig) }
    val unlockedAchievements = state.achievements.count { it.isUnlocked }
    val longestStreak = state.progress.longestStreakDays
    val totalXp = state.xpLevel.totalXp

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Avatar Studio") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AvatarBadgeView(avatarConfig = draft, size = 96.dp)
                    Text("${draft.style.label} • ${draft.background.label}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "$totalXp XP • $unlockedAchievements achievements • ${longestStreak}d best streak",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text("Character Style (Unlocks by XP)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AvatarStyle.entries, key = { it.id }) { style ->
                    val unlocked = GamificationEngine.isStyleUnlocked(style, totalXp)
                    FilterChip(
                        selected = draft.style == style,
                        onClick = { if (unlocked) draft = draft.copy(style = style) },
                        enabled = unlocked,
                        label = {
                            Text(if (unlocked) style.label else "${style.label} (${style.requiredXp} XP)")
                        },
                        leadingIcon = if (!unlocked) {
                            { Icon(Icons.Filled.Lock, contentDescription = "Locked") }
                        } else null
                    )
                }
            }

            Text("Accessory Badge (Unlocks by Achievements)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AvatarAccessory.entries, key = { it.id }) { acc ->
                    val unlocked = GamificationEngine.isAccessoryUnlocked(acc, unlockedAchievements)
                    FilterChip(
                        selected = draft.accessory == acc,
                        onClick = { if (unlocked) draft = draft.copy(accessory = acc) },
                        enabled = unlocked,
                        label = {
                            Text(if (unlocked) acc.label else "${acc.label} (${acc.requiredAchievements} badges)")
                        },
                        leadingIcon = if (!unlocked) {
                            { Icon(Icons.Filled.Lock, contentDescription = "Locked") }
                        } else null
                    )
                }
            }

            Text("Backdrop Gradient (Unlocks by Streak)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AvatarBackground.entries, key = { it.id }) { bg ->
                    val unlocked = GamificationEngine.isBackgroundUnlocked(bg, longestStreak)
                    FilterChip(
                        selected = draft.background == bg,
                        onClick = { if (unlocked) draft = draft.copy(background = bg) },
                        enabled = unlocked,
                        label = {
                            Text(if (unlocked) bg.label else "${bg.label} (${bg.requiredStreakDays}d)")
                        },
                        leadingIcon = if (!unlocked) {
                            { Icon(Icons.Filled.Lock, contentDescription = "Locked") }
                        } else null
                    )
                }
            }

            Button(
                onClick = {
                    onSaveAvatar(draft)
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_avatar_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Avatar")
            }
        }
    }
}

@Composable
private fun ProfileStatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileLinkRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text(title, style = MaterialTheme.typography.titleSmall)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: MainDashboardState,
    ttsProviderState: TtsProviderState = TtsProviderState(),
    onBack: () -> Unit,
    onSetUserName: (String) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetInterfaceLanguage: (AppLanguage) -> Unit = {},
    onSetTargetLanguage: (String) -> Unit = {},
    onSetEnglishVariant: (EnglishVariant) -> Unit = {},
    onSetProficiency: (ProficiencyLevel) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAccentTheme: (AccentTheme) -> Unit = {},
    onSetUseDynamicColor: (Boolean) -> Unit = {},
    onSetUiExperienceMode: (UiExperienceMode) -> Unit = {},
    onSetLearnerExperienceMode: (LearnerExperienceMode) -> Unit = {},
    onSetReducedMotion: (Boolean) -> Unit = {},
    onSetRestDayRecovery: (Boolean) -> Unit = {},
    onSetTextSize: (TextSizePreference) -> Unit,
    onSetSpeechSpeed: (Float) -> Unit,
    onSetSoundEffects: (Boolean) -> Unit,
    onUpdateReminder: (Boolean, Int, Int, ReminderFrequency) -> Unit,
    onSetAiConsent: (Boolean, Boolean) -> Unit,
    onClearAiHistory: () -> Unit = {},
    onClearLearningData: () -> Unit,
    onOpenInfo: (String) -> Unit,
    onSetWifiOnlyDownloads: (Boolean) -> Unit = {},
    onOpenLanguagePacks: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val activity = context as? Activity
    val s = state.settings
    var nameDraft by remember(s.userName) { mutableStateOf(s.userName) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showDeleteAiDialog by remember { mutableStateOf(false) }
    var showRevokeAiConsentDialog by remember { mutableStateOf(false) }
    val adConfigError by AdManager.configurationError.collectAsStateWithLifecycle()

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onUpdateReminder(granted, s.reminderHour, s.reminderMinute, s.reminderFrequency)
    }

    if (showResetDialog) {
        SpeakReadyConfirmationDialog(
            title = "Clear all learning progress?",
            body = "This deletes your locally stored lesson completions, XP, achievements, boss history, AI turns, saved sentences, favourites, quiz scores, and streaks. Curriculum content remains offline.",
            confirmLabel = "Clear Data",
            destructive = true,
            onConfirm = {
                onClearLearningData()
                showResetDialog = false
            },
            onDismiss = { showResetDialog = false }
        )
    }

    if (showDeleteAiDialog) {
        SpeakReadyConfirmationDialog(
            title = "Delete AI conversation history?",
            body = "Permanently deletes all ${state.aiTurns.size} saved AI coaching turns stored locally on this device.",
            confirmLabel = "Delete AI History",
            destructive = true,
            onConfirm = {
                onClearAiHistory()
                showDeleteAiDialog = false
            },
            onDismiss = { showDeleteAiDialog = false }
        )
    }

    if (showRevokeAiConsentDialog) {
        SpeakReadyConfirmationDialog(
            title = "Turn off AI Coach?",
            body = "AI requests will stop immediately. Would you also like to delete your ${state.aiTurns.size} saved AI conversation turns?",
            confirmLabel = "Delete History & Turn Off",
            dismissLabel = "Keep History & Turn Off",
            destructive = true,
            onConfirm = {
                onSetAiConsent(false, true)
                showRevokeAiConsentDialog = false
            },
            onDismiss = {
                onSetAiConsent(false, false)
                showRevokeAiConsentDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(SpeakReadySpacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.lg)
        ) {
            if (!adConfigError.isNullOrBlank()) {
                ErrorStateCard(
                    title = "Ad Configuration Guard Active",
                    message = adConfigError.orEmpty()
                )
            }

            // Name
            OutlinedTextField(
                value = nameDraft,
                onValueChange = {
                    nameDraft = it
                    onSetUserName(it)
                },
                label = { Text("Display Name") },
                singleLine = true,
                shape = SpeakReadyRadii.buttonShape,
                modifier = Modifier.fillMaxWidth()
            )

            // Experience Mode (Play / Focus / Minimal)
            Text("UI Experience Mode", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
            ) {
                UiExperienceMode.entries.forEach { mode ->
                    FilterChip(
                        selected = s.uiExperienceMode == mode,
                        onClick = { onSetUiExperienceMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("settings_uimode_${mode.name}")
                    )
                }
            }

            // Learner Guidance / Home Progressive Disclosure
            Text("Home Guidance & Tool Disclosure", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
            ) {
                LearnerExperienceMode.entries.forEach { mode ->
                    FilterChip(
                        selected = s.learnerExperienceMode == mode,
                        onClick = { onSetLearnerExperienceMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("settings_learner_mode_${mode.name}")
                    )
                }
            }

            // Interface Language (Menus & Chrome)
            Text("App Interface Language", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = s.interfaceLanguage == lang,
                        onClick = { onSetInterfaceLanguage(lang) },
                        label = { Text("${lang.displayName} (${lang.nativeName})") },
                        modifier = Modifier.testTag("settings_ui_lang_${lang.code}")
                    )
                }
            }

            // Native / Explanation Language
            Text("Native & Explanation Language", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = s.nativeLanguage == lang,
                        onClick = { onSetLanguage(lang) },
                        label = { Text("${lang.displayName} (${lang.nativeName})") },
                        modifier = Modifier.testTag("settings_lang_${lang.code}")
                    )
                }
            }

            // Target Learning Language (10 Languages)
            Text("Target Learning Language", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
            ) {
                LanguageCatalog.languages.forEach { desc ->
                    FilterChip(
                        selected = s.targetLanguageId.equals(desc.id, ignoreCase = true),
                        onClick = { onSetTargetLanguage(desc.id) },
                        label = { Text("${desc.displayName} (${desc.nativeName})") },
                        modifier = Modifier.testTag("settings_target_lang_${desc.id}")
                    )
                }
            }
            Text(
                text = "${state.activeLanguageDescriptor.curriculumCoverage.badge}: ${state.activeLanguageDescriptor.curriculumCoverageNote}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )

            // Offline Language Packs, TTS Voice & Wi-Fi Control
            SpeakReadyCard(reducedMotion = s.reducedMotion) {
                Column(
                    modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
                ) {
                    Text("Offline Language Packs & Speech Voices", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = ttsProviderState.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Wi-Fi-only Offline Model Downloads", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Applies to ML Kit translation & handwriting packs",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = s.wifiOnlyDownloads,
                            onCheckedChange = onSetWifiOnlyDownloads,
                            modifier = Modifier.testTag("settings_wifi_only_switch")
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenLanguagePacks,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_open_packs_button")
                    ) {
                        Text("Open Language Packs & Voice Manager")
                    }
                }
            }

            // Global English Pronunciation Variant
            Text("English Accent & Spelling Variant", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
            ) {
                EnglishVariant.entries.forEach { variant ->
                    FilterChip(
                        selected = s.englishVariant == variant,
                        onClick = { onSetEnglishVariant(variant) },
                        label = { Text(variant.label) },
                        modifier = Modifier.testTag("settings_variant_${variant.name}")
                    )
                }
            }

            // Difficulty
            Text("Practice Difficulty", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
            ) {
                ProficiencyLevel.entries.forEach { level ->
                    FilterChip(
                        selected = s.proficiencyLevel == level,
                        onClick = { onSetProficiency(level) },
                        label = { Text(level.label) }
                    )
                }
            }

            // Daily Target
            Text("Daily Learning Target", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                listOf(5, 10, 15, 20).forEach { mins ->
                    FilterChip(
                        selected = s.dailyGoalMinutes == mins,
                        onClick = { onSetDailyGoal(mins) },
                        label = { Text("${mins}m") }
                    )
                }
            }

            // Theme Mode & Accent Theme
            Text("Appearance (Theme & Accent)", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = s.themeMode == mode,
                        onClick = { onSetThemeMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("theme_${mode.name}")
                    )
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                items(AccentTheme.entries, key = { it.name }) { accent ->
                    FilterChip(
                        selected = s.accentTheme == accent,
                        onClick = { onSetAccentTheme(accent) },
                        label = { Text(accent.label) }
                    )
                }
            }
            SpeakReadyCard(reducedMotion = s.reducedMotion) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpeakReadySpacing.cardPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dynamic Wallpaper Color (Android 12+)", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Adapts accent surfaces to your device wallpaper when available",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = s.useDynamicColor,
                        onCheckedChange = onSetUseDynamicColor,
                        modifier = Modifier.testTag("settings_dynamic_color_switch")
                    )
                }
            }

            // Text Size & Accessibility
            Text("Text Size & Accessibility", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TextSizePreference.entries) { sz ->
                    FilterChip(
                        selected = s.textSize == sz,
                        onClick = { onSetTextSize(sz) },
                        label = { Text(sz.label) }
                    )
                }
            }
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reduced Motion", style = MaterialTheme.typography.bodyMedium)
                            Text("Disables animated transitions & waveform motion", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = s.reducedMotion, onCheckedChange = onSetReducedMotion)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Rest-Day Streak Shield (1/week)", style = MaterialTheme.typography.bodyMedium)
                            Text("Protects your streak if you miss 1 busy day", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = s.restDayRecoveryEnabled, onCheckedChange = onSetRestDayRecovery)
                    }
                }
            }

            // Audio & Speaking Settings
            Text("Speaking & Sound", style = MaterialTheme.typography.titleSmall)
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pronunciation Playback Speed: ${"%.2f".format(s.speechSpeed)}x", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = s.speechSpeed,
                        onValueChange = onSetSpeechSpeed,
                        valueRange = 0.65f..1.35f
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Haptic & UI Feedback", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = s.soundEffectsEnabled, onCheckedChange = onSetSoundEffects)
                    }
                }
            }

            // Notification Reminder Settings
            Text("Daily Practice Reminder", style = MaterialTheme.typography.titleSmall)
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Enable Reminder", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = s.reminderEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onUpdateReminder(true, s.reminderHour, s.reminderMinute, s.reminderFrequency)
                                    } else {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    onUpdateReminder(enabled, s.reminderHour, s.reminderMinute, s.reminderFrequency)
                                }
                            },
                            modifier = Modifier.testTag("settings_reminder_switch")
                        )
                    }

                    Text("Preferred Window (OS WorkManager scheduling)", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(8 to "8:00 AM", 13 to "1:00 PM", 20 to "8:00 PM").forEach { (hr, lbl) ->
                            FilterChip(
                                selected = s.reminderHour == hr,
                                onClick = { onUpdateReminder(s.reminderEnabled, hr, 0, s.reminderFrequency) },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    Text("Frequency", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ReminderFrequency.entries) { freq ->
                            FilterChip(
                                selected = s.reminderFrequency == freq,
                                onClick = { onUpdateReminder(s.reminderEnabled, s.reminderHour, s.reminderMinute, freq) },
                                label = { Text(freq.label) }
                            )
                        }
                    }
                }
            }

            // Optional AI Consent & Ad Privacy
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Optional AI Coach & Ad Privacy", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Consent for Optional Text AI Feedback", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Sends your prompt + up to 3 recent scenario turns via Firebase AI Logic + App Check only when you tap Send (${s.aiCoachDailyQuotaUsed}/${AiCompanionService.MAX_DAILY_TURNS} turns used today).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = s.aiCoachConsentGranted,
                            onCheckedChange = { checked ->
                                if (!checked && state.aiTurns.isNotEmpty()) {
                                    showRevokeAiConsentDialog = true
                                } else {
                                    onSetAiConsent(checked, false)
                                }
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = { showDeleteAiDialog = true },
                        enabled = state.aiTurns.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_delete_ai_history_button")
                    ) {
                        Text("Delete AI Conversation History (${state.aiTurns.size})")
                    }
                    OutlinedButton(
                        onClick = {
                            activity?.let { AdManager.showPrivacyOptionsForm(it) {} }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Manage Ad Consent Preferences")
                    }
                }
            }

            // Legal & Clear Data
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onOpenInfo("privacy") }, modifier = Modifier.weight(1f)) {
                    Text("Privacy Policy")
                }
                OutlinedButton(onClick = { onOpenInfo("terms") }, modifier = Modifier.weight(1f)) {
                    Text("Terms")
                }
            }

            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("clear_data_button"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Text("Clear Local Learning Data")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoPageScreen(
    section: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val (title, body) = when (section) {
        "privacy" -> "Privacy Policy" to """
SpeakReady – Multilingual Language Learning & Speaking Practice

1. Local-First Storage & Auto-Backup Isolation
Your lessons, per-language profiles, Reading/Writing/Listening attempts, SM-2-inspired vocabulary progress, XP, achievements, boss results, saved sentences, quiz scores, streaks, and preferences are stored locally on your device using Android Room (SQLite) and Jetpack DataStore. Personal AI coaching turns reside in a separate local store (speakready_ai_history_db) excluded from Android cloud auto-backup and device-to-device transfer rules. No user account or login is required.

2. Microphone & Speech Processing
Microphone access (RECORD_AUDIO) is requested just-in-time only when you tap the microphone button in Speaking Studio, Lesson Practice, Interview Simulator, Roleplay, Boss Checkpoints, or AI Companion. Audio streams go directly to your device's Android SpeechRecognizer service; SpeakReady never stores or uploads raw audio recordings, and manual typing is always available.

3. On-Device ML Kit Models (Translation, Language ID, Digital Ink)
When you explicitly choose to download an offline Translation or Digital Ink handwriting model in Language Packs or Writing Studio (respecting your Wi-Fi-only preference), Google ML Kit downloads and runs inference locally on your device. Handwritten ink strokes are processed on-device and are not uploaded. You can delete downloaded models anytime to reclaim device storage.

4. Optional Firebase AI Logic Teacher (Explicit Opt-In)
If you explicitly enable AI Coach consent in AI Companion or Settings, only your current text prompt, up to 3 recent coaching turns for context, selected Teacher Mode, target language, explanation language, and scenario are sent over TLS to Gemini via Firebase AI Logic (protected by Firebase App Check), capped at ${AiCompanionService.MAX_DAILY_TURNS} turns per day. You can delete saved AI history independently anytime, and offline studios remain unlimited without AI.

5. Advertising & Consent (Google Mobile Ads + UMP)
This ad-supported app uses the Google Mobile Ads Next-Gen SDK with Google User Messaging Platform (UMP) consent. Banners are hidden in Focus Mode and Minimal Mode, and ads are never displayed during onboarding, active voice capture, Boss Challenges, or AI Companion sessions.

6. Regional Privacy Rights (India DPDP Act 2023 • EU/UK GDPR • US State Privacy)
• India Digital Personal Data Protection (DPDP) Act 2023: You have the right to clear notice, explicit consent (separate toggles for AI Coaching and Ad Consent), access, erasure, and grievance redressal.
• EU/UK GDPR & US State Laws (CCPA/CPRA): You can review, modify, or withdraw ad personalization consent anytime via Settings -> Manage Ad Consent Preferences, erase AI turns separately, or erase all local learning records via Settings -> Clear Local Learning Data.
        """.trimIndent()

        "terms" -> "Terms & Conditions" to """
SpeakReady Terms of Use

1. Educational Purpose
SpeakReady provides structured English lessons (Pre-A1 to C2), multilingual Reading, Writing, Listening, and Speaking studios (10 languages / 8 language families), vocabulary, grammar exercises, Boss checkpoints, optional AI Teacher coaching, and mock interview practice for adults aged 18 and above.

2. Honest Capability Boundaries (No Accent or Pronunciation Scoring)
Automated ordered word coverage checks compare recognised SpeechRecognizer text transcripts only — device speech recognition does not score acoustic phoneme pronunciation, pitch, or accent. Practice skill indicators and interview practice rubrics are self-study guidance tools only and do not guarantee job placement or formal CEFR certification.

3. Acceptable Use
All built-in learning modules are provided for personal educational use.
        """.trimIndent()

        "support" -> "Contact Support" to """
Need help with SpeakReady?

• Missing voice for a target language? Open Profile/Settings -> Language Packs & Voice Manager to switch system TTS engines, install Google Speech/TTS voice data, or verify offline ML Kit translation and Digital Ink packs.
• Speech recognition unavailable? Manual typing works offline across Speaking, Listening, Interview, Boss, and AI screens.
• Offline mode: All 65 English lessons (Pre-A1 to C2), 312+ vocabulary cards, 52 interview questions, multilingual starter passages/exercises, grammar quizzes, Boss challenges, and the 30-day challenge work without internet (downloaded ML Kit packs work offline too).

Support Contact Placeholder:
Email: support@speakready-app.example (Update with your official support email before Google Play release)
        """.trimIndent()

        "guide" -> "SpeakReady Learning Guide" to """
SpeakReady – Multilingual & Career Practice Guide

1. Choose Your Languages Independently
• Interface Language: Menus and chrome (English, Hindi, Gujarati).
• Native / Explanation Language: Glosses and AI explanations.
• Target Language: Switch among English (IN/US/UK), Spanish, Japanese, French, German, Hindi, Gujarati, and Arabic with isolated per-language XP and progress.

2. Four Skill Studios + Career Practice
• Reading Studio: Levelled passages with glossary, comprehension checks, and optional on-device ML Kit translation.
• Writing Studio: Touch canvas with ML Kit Digital Ink handwriting recognition and guided prompts.
• Listening Studio: Synthetic device TextToSpeech playback (speed-adjustable) with listen-and-choose, fill-in-the-blank, word-order, and dictation drills.
• Speaking Studio & Interview Simulator: Live waveform and ordered recognised-word coverage (never grading regional accent), plus 65 English lessons, 312+ SM-2 vocab cards, and 52 interview Q&As.

3. 10-Mode Multilingual AI Teacher (Optional)
• Explicit opt-in with ${AiCompanionService.MAX_DAILY_TURNS} free turns/day via Firebase AI Logic + App Check across 10 specialized teacher modes.
        """.trimIndent()

        else -> {
            val roadmapLines = LocalizationUtils.globalRoadmap().joinToString("\n") {
                "• ${it.englishName} (${it.nativeName}) [${it.bcp47}${if (it.isRtl) ", RTL" else ""}]: ${it.uiStringsStatus}"
            }
            "About SpeakReady" to """
SpeakReady – Free-First Multilingual Language Learning & Speaking Practice
Version ${BuildConfig.VERSION_NAME}

Designed for learners worldwide to build daily habits across Reading, Writing, Listening, Speaking, and Career Interviews—with on-device ML Kit models, isolated per-language progress, and an optional 10-mode Multilingual AI Teacher.

Localization & Global Expansion Status:
$roadmapLines
            """.trimIndent()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (section == "about") {
                Image(
                    painter = painterResource(id = R.drawable.img_feature_graphic),
                    contentDescription = "SpeakReady graphic",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
