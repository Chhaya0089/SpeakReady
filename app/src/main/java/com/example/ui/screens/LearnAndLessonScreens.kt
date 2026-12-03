package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.ads.SpeakReadyBannerAd
import com.example.ads.SpeakReadyNativeAdCard
import com.example.database.LessonEntity
import com.example.domain.EvaluationEngine
import com.example.models.LearningTrack
import com.example.speech.SpeechRecognitionState
import com.example.ui.MainDashboardState
import com.example.ui.components.AudioPlaybackBar
import com.example.ui.components.BilingualMeaningCard
import com.example.ui.components.SpeechInputPanel
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@Composable
fun LearnScreen(
    state: MainDashboardState,
    onOpenLesson: (String) -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenGrammar: () -> Unit,
    onOpenInterview: () -> Unit,
    onOpenRoleplay: () -> Unit,
    onOpenChallenge: () -> Unit
) {
    var selectedTrackId by remember { mutableStateOf(LearningTrack.BASICS.id) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredLessons = remember(state.lessons, selectedTrackId, searchQuery) {
        if (searchQuery.isNotBlank()) {
            state.lessons.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                    it.objective.contains(searchQuery, ignoreCase = true) ||
                    it.englishSentence.contains(searchQuery, ignoreCase = true)
            }
        } else {
            state.lessons.filter { it.trackId == selectedTrackId }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Learning Library",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${state.lessons.size} structured lessons • ${state.vocabulary.size} words • 9 grammar modules",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Hub Cards for Vocabulary, Grammar, Interview, Roleplay, 30-Day Challenge
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    ModulePillCard("Vocabulary", "${state.vocabulary.size} words", Icons.Filled.MenuBook, onOpenVocabulary, "learn_vocab_hub")
                }
                item {
                    ModulePillCard("Grammar & Quiz", "${state.grammarLessons.size} topics", Icons.Filled.Spellcheck, onOpenGrammar, "learn_grammar_hub")
                }
                item {
                    ModulePillCard("Interview Prep", "${state.interviewQuestions.size} questions", Icons.Filled.WorkOutline, onOpenInterview, "learn_interview_hub")
                }
                item {
                    ModulePillCard("Roleplay", "${state.roleplayScenarios.size} scenarios", Icons.Filled.AutoAwesome, onOpenRoleplay, "learn_roleplay_hub")
                }
                item {
                    ModulePillCard("30-Day Plan", "Daily rewards", Icons.Filled.CalendarToday, onOpenChallenge, "learn_challenge_hub")
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search 60+ lessons...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Track selector chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LearningTrack.entries, key = { it.id }) { track ->
                    val trackLessons = state.lessons.filter { it.trackId == track.id }
                    val doneCount = trackLessons.count { it.isCompleted }
                    FilterChip(
                        selected = selectedTrackId == track.id && searchQuery.isBlank(),
                        onClick = {
                            selectedTrackId = track.id
                            searchQuery = ""
                        },
                        label = { Text("${track.title} ($doneCount/${trackLessons.size})") }
                    )
                }
            }
        }

        // Track Progress Banner
        if (searchQuery.isBlank()) {
            val currentTrack = LearningTrack.entries.first { it.id == selectedTrackId }
            val trackLessons = state.lessons.filter { it.trackId == selectedTrackId }
            val completedCount = trackLessons.count { it.isCompleted }
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(currentTrack.title, style = MaterialTheme.typography.titleMedium)
                            Text(currentTrack.level, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text(currentTrack.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LinearProgressIndicator(
                            progress = {
                                if (trackLessons.isEmpty()) 0f else completedCount.toFloat() / trackLessons.size
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }

        items(filteredLessons.take(4), key = { it.id }) { lesson ->
            LessonListCard(lesson = lesson, onClick = { onOpenLesson(lesson.id) })
        }

        // Clearly labeled Native Ad card placed naturally between learning cards
        item {
            SpeakReadyNativeAdCard()
        }

        items(filteredLessons.drop(4), key = { it.id }) { lesson ->
            LessonListCard(lesson = lesson, onClick = { onOpenLesson(lesson.id) })
        }

        item {
            SpeakReadyBannerAd()
        }
    }
}

@Composable
private fun ModulePillCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        modifier = Modifier
            .width(148.dp)
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LessonListCard(
    lesson: LessonEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (lesson.isCompleted) SuccessGreenContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.size(40.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (lesson.isCompleted) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = SuccessGreen)
                    } else {
                        Text(
                            text = "${lesson.orderInTrack}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(lesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = lesson.objective,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open lesson")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lesson: LessonEntity?,
    state: MainDashboardState,
    isTtsSpeaking: Boolean,
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    onBack: () -> Unit,
    onSpeakText: (String, Float) -> Unit,
    onStopAudio: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onSaveSentence: (String, String, String, String) -> Unit,
    onMarkCompleted: (LessonEntity) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    if (lesson == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Lesson") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).padding(20.dp)) {
                Text("Lesson not found.")
            }
        }
        return
    }

    var selectedQuizOption by remember(lesson.id) { mutableIntStateOf(-1) }
    var quizSubmitted by remember(lesson.id) { mutableStateOf(false) }
    var typedPractice by remember(lesson.id) { mutableStateOf("") }
    var practiceComparisonText by remember(lesson.id) { mutableStateOf<String?>(null) }
    var savedBanner by remember(lesson.id) { mutableStateOf(false) }

    if (speechState is SpeechRecognitionState.Result && typedPractice != speechState.transcript) {
        typedPractice = speechState.transcript
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lesson.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        onSaveSentence(lesson.englishSentence, lesson.title, lesson.hindiTranslation, lesson.gujaratiTranslation)
                        savedBanner = true
                    }) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save sentence")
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
            if (savedBanner) {
                Surface(shape = RoundedCornerShape(10.dp), color = SuccessGreenContainer) {
                    Text(
                        text = "Sentence saved to your Profile -> Saved Sentences!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF14532D),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Objective + Key Sentence
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Objective: ${lesson.objective}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "\"${lesson.englishSentence}\"",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    AudioPlaybackBar(
                        textToSpeak = lesson.englishSentence,
                        defaultRate = state.settings.speechSpeed,
                        isSpeaking = isTtsSpeaking,
                        onSpeak = onSpeakText,
                        onStop = onStopAudio
                    )
                    BilingualMeaningCard(
                        language = state.settings.nativeLanguage,
                        hindiText = lesson.hindiTranslation,
                        gujaratiText = lesson.gujaratiTranslation
                    )
                    Text(
                        text = lesson.explanation,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Example Conversation
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Example Conversation", style = MaterialTheme.typography.titleMedium)
                    Text(lesson.conversationSpeakerA, style = MaterialTheme.typography.bodyMedium)
                    Text(lesson.conversationSpeakerB, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    OutlinedButton(
                        onClick = {
                            onSpeakText("${lesson.conversationSpeakerA}. ${lesson.conversationSpeakerB}", state.settings.speechSpeed)
                        }
                    ) {
                        Text("Listen to Dialogue")
                    }
                }
            }

            // Practice Exercise
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Speaking Practice Exercise", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Say aloud or type: \"${lesson.practicePrompt}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    SpeechInputPanel(
                        speechState = speechState,
                        speechAvailable = speechAvailable,
                        typedInput = typedPractice,
                        onTypedInputChange = { typedPractice = it },
                        onStartListening = onStartListening,
                        onStopListening = onStopListening,
                        onSubmitAnswer = { answer ->
                            val res = EvaluationEngine.compareSpokenSentence(lesson.practicePrompt, answer)
                            practiceComparisonText = "Matched ${res.matchedWordsCount}/${res.totalExpectedWords} key words (${res.wordOverlapPercent}%). ${res.suggestions.firstOrNull().orEmpty()}"
                        },
                        submitLabel = "Check Practice Sentence"
                    )
                    practiceComparisonText?.let { summary ->
                        Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            // Mini Quiz
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("Quick Lesson Check", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(lesson.quizQuestion, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)

                    val options = listOf(lesson.quizOptionA, lesson.quizOptionB, lesson.quizOptionC, lesson.quizOptionD)
                    options.forEachIndexed { idx, opt ->
                        val isSelected = selectedQuizOption == idx
                        val isCorrect = idx == lesson.quizCorrectIndex
                        val borderColor = when {
                            quizSubmitted && isCorrect -> SuccessGreen
                            quizSubmitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                            isSelected -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !quizSubmitted) { selectedQuizOption = idx },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, borderColor),
                            color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (!quizSubmitted) {
                        Button(
                            onClick = { quizSubmitted = true },
                            enabled = selectedQuizOption >= 0,
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text("Check Quiz Answer")
                        }
                    } else {
                        val gotCorrect = selectedQuizOption == lesson.quizCorrectIndex
                        Text(
                            text = (if (gotCorrect) "Correct! " else "Review: ") + lesson.quizExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (gotCorrect) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onMarkCompleted(lesson)
                    AdManager.onLessonCompletedNaturalTransition(activity)
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("complete_lesson_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (lesson.isCompleted) "Completed (Practice Again)" else "Mark Lesson Completed")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
