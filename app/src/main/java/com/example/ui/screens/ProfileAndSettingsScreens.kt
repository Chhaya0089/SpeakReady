package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import com.example.BuildConfig
import com.example.R
import com.example.ads.AdManager
import com.example.models.AppLanguage
import com.example.models.ProficiencyLevel
import com.example.models.ReminderFrequency
import com.example.models.TextSizePreference
import com.example.models.ThemeMode
import com.example.ui.MainDashboardState

@Composable
fun ProfileScreen(
    state: MainDashboardState,
    onOpenSettings: () -> Unit,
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
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(state.settings.userName, style = MaterialTheme.typography.headlineSmall)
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
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileStatBox("${state.progress.currentStreakDays}d", "Streak", Modifier.weight(1f))
                ProfileStatBox("${state.progress.totalLessonsCompleted}/${state.lessons.size}", "Lessons", Modifier.weight(1f))
                ProfileStatBox("${state.progress.totalVocabularyLearned}/${state.vocabulary.size}", "Words", Modifier.weight(1f))
            }
        }

        item {
            Text("Saved Sentences (${state.savedSentences.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (state.savedSentences.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Bookmark sentences from Lessons or Speaking Studio to review them offline anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
            Text("App Preferences & Legal", style = MaterialTheme.typography.titleMedium)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileLinkRow("How SpeakReady Works (Guide)", Icons.AutoMirrored.Filled.MenuBook, { onOpenInfo("guide") }, "link_guide")
                ProfileLinkRow("Settings & Notifications", Icons.Filled.Settings, onOpenSettings, "link_settings")
                ProfileLinkRow("Privacy Policy", Icons.Filled.PrivacyTip, { onOpenInfo("privacy") }, "link_privacy")
                ProfileLinkRow("Terms & Conditions", Icons.Filled.Description, { onOpenInfo("terms") }, "link_terms")
                ProfileLinkRow("About SpeakReady", Icons.Filled.Info, { onOpenInfo("about") }, "link_about")
                ProfileLinkRow("Contact Support", Icons.Filled.HelpOutline, { onOpenInfo("support") }, "link_support")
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
                .padding(vertical = 12.dp, horizontal = 8.dp),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MainDashboardState,
    onBack: () -> Unit,
    onSetUserName: (String) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetProficiency: (ProficiencyLevel) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetTextSize: (TextSizePreference) -> Unit,
    onSetSpeechSpeed: (Float) -> Unit,
    onSetSoundEffects: (Boolean) -> Unit,
    onUpdateReminder: (Boolean, Int, Int, ReminderFrequency) -> Unit,
    onSetAiConsent: (Boolean) -> Unit,
    onClearLearningData: () -> Unit,
    onOpenInfo: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val s = state.settings
    var nameDraft by remember(s.userName) { mutableStateOf(s.userName) }
    var showResetDialog by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onUpdateReminder(granted, s.reminderHour, s.reminderMinute, s.reminderFrequency)
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Clear all learning progress?") },
            text = { Text("This deletes your locally stored lesson completions, saved sentences, favourites, quiz scores, and streaks. Curriculum content remains offline.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearLearningData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Name
            OutlinedTextField(
                value = nameDraft,
                onValueChange = {
                    nameDraft = it
                    onSetUserName(it)
                },
                label = { Text("Display Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Interface Language
            Text("Interface & Explanation Language", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AppLanguage.entries) { lang ->
                    FilterChip(
                        selected = s.nativeLanguage == lang,
                        onClick = { onSetLanguage(lang) },
                        label = { Text("${lang.displayName} (${lang.nativeName})") },
                        modifier = Modifier.testTag("settings_lang_${lang.code}")
                    )
                }
            }

            // Difficulty
            Text("English Difficulty", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProficiencyLevel.entries) { level ->
                    FilterChip(
                        selected = s.proficiencyLevel == level,
                        onClick = { onSetProficiency(level) },
                        label = { Text(level.label) }
                    )
                }
            }

            // Daily Target
            Text("Daily Learning Target", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15, 20).forEach { mins ->
                    FilterChip(
                        selected = s.dailyGoalMinutes == mins,
                        onClick = { onSetDailyGoal(mins) },
                        label = { Text("${mins}m") }
                    )
                }
            }

            // Theme
            Text("Appearance (Theme)", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = s.themeMode == mode,
                        onClick = { onSetThemeMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("theme_${mode.name}")
                    )
                }
            }

            // Text Size
            Text("Text Size", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TextSizePreference.entries) { sz ->
                    FilterChip(
                        selected = s.textSize == sz,
                        onClick = { onSetTextSize(sz) },
                        label = { Text(sz.label) }
                    )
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
                        Text("UI Sound Feedback", style = MaterialTheme.typography.bodyMedium)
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

                    Text("Preferred Time", style = MaterialTheme.typography.labelMedium)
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

            // Future Optional AI Consent & Ad Privacy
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
                                text = if (BuildConfig.ENABLE_AI_COACH) {
                                    "Sends text transcripts only when you ask for coaching."
                                } else {
                                    "Currently inactive in this offline-first release."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = s.aiCoachConsentGranted, onCheckedChange = onSetAiConsent)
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
    val (title, body) = when (section) {
        "privacy" -> "Privacy Policy" to """
SpeakReady – English Speaking & Interview Practice

1. Local-First Storage
Your lessons, vocabulary favourites, quiz scores, streaks, and settings are stored locally on your device using Android Room and DataStore. No user account is required.

2. Microphone & Speech Recognition
Microphone access (RECORD_AUDIO) is requested only when you tap the microphone button in Speaking Practice, Interview Simulator, or Roleplay. SpeakReady does not permanently store raw voice recordings. When using Android SpeechRecognizer, audio processing is handled by the device's speech service, and you can use manual typing at any time.

3. Advertising (Google Mobile Ads)
This free app uses the Google Mobile Ads Next-Gen SDK (in test mode during development). When live ad units are configured, Google Mobile Ads may collect device identifiers and ad interaction metrics as disclosed in Google Play's Data Safety section and subject to User Messaging Platform consent where applicable.

4. Optional Future AI Features
Any future Gemini AI coaching features remain disabled behind a build flag and require explicit user consent before sending text transcripts.

5. Your Data Controls
You can clear all locally stored learning history anytime from Settings -> Clear Local Learning Data.
        """.trimIndent()

        "terms" -> "Terms & Conditions" to """
SpeakReady Terms of Use

1. Educational Purpose
SpeakReady provides structured English lessons, vocabulary, grammar exercises, speaking prompts, and mock interview practice for adults aged 18 and above.

2. No Placement or Fluency Guarantees
Automated speaking comparisons and interview practice rubrics are self-study guidance tools. SpeakReady does not guarantee job placement, interview selection, or certified exam scores.

3. Acceptable Use
All built-in learning modules are provided for personal educational use.
        """.trimIndent()

        "support" -> "Contact Support" to """
Need help with SpeakReady?

• Speech recognition unavailable? Ensure Google Speech Services is enabled or use the built-in typing input in Speaking & Interview screens.
• Offline mode: All 60+ lessons, 300+ vocabulary words, 52 interview questions, grammar quizzes, and 30-day challenge work without internet.

Support Contact Placeholder:
Email: support@speakready-app.example (Update with your official support email before Google Play release)
        """.trimIndent()

        "guide" -> "SpeakReady Learning Guide" to """
SpeakReady – Daily English & Career Practice Guide

1. Your 10-Minute Daily Routine
• Home Dashboard: Follow the 3-step habit strip (1 Lesson, Speak Aloud, Vocab Boost) to protect your daily streak.
• Works Offline: All 60 lessons across 6 tracks, 300+ vocabulary words, 52 interview Q&As, 9 grammar modules, 15 quizzes, 7 workplace roleplays, and the 30-day challenge run offline.

2. Bilingual Support (English • Hindi • Gujarati)
• Switch your explanation language anytime in Settings. Every lesson, vocabulary card, interview prompt, and roleplay turn includes Hindi and Gujarati translations.

3. Voice Practice & Interview Simulator
• Tap Listen (0.75x / 1.0x / 1.2x) to hear natural pronunciation via Android TextToSpeech.
• Tap the Microphone button to speak via Android SpeechRecognizer, or type directly if you are in a quiet place.
• Speaking Studio highlights matched vs. missed words; Interview Simulator scores Relevance, Completeness, Grammar, Vocabulary, Clarity, and Professional Tone with an optional 60-second mock timer and STAR guide.

4. Privacy & Data Controls
• No login required. All progress stays on your device via Room & DataStore. Raw audio is never saved.
        """.trimIndent()

        else -> "About SpeakReady" to """
SpeakReady – English Speaking & Interview Practice
Version ${BuildConfig.VERSION_NAME}

Designed for college graduates, job seekers, freshers, customer service staff, and working professionals who want a practical 10-minute daily English habit—with bilingual support in English, Hindi, and Gujarati.
        """.trimIndent()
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
