package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Quiz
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.database.ChallengeDayEntity
import com.example.database.GrammarLessonEntity
import com.example.ui.MainDashboardState
import com.example.ui.components.BilingualMeaningCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarScreen(
    state: MainDashboardState,
    onBack: () -> Unit,
    onSpeakText: (String) -> Unit,
    onCompleteLesson: (GrammarLessonEntity) -> Unit,
    onRecordQuizResult: (String, Int, Int) -> Unit
) {
    var quizMode by remember { mutableStateOf(false) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var quizFinished by remember { mutableStateOf(false) }

    val dailyQuizzes = remember(state.grammarQuizzes) { state.grammarQuizzes.take(10) }

    BackHandler(enabled = quizMode) {
        quizMode = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (quizMode) "Daily Grammar Quiz" else "Grammar & Quiz Engine") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (quizMode) {
                            quizMode = false
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilterChip(
                        selected = quizMode,
                        onClick = {
                            quizMode = !quizMode
                            quizIndex = 0
                            selectedAnswer = null
                            correctCount = 0
                            quizFinished = false
                        },
                        label = { Text(if (quizMode) "Lessons" else "Take Quiz") },
                        leadingIcon = { Icon(Icons.Filled.Quiz, contentDescription = null) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )
        }
    ) { padding ->
        if (quizMode && dailyQuizzes.isNotEmpty()) {
            if (quizFinished) {
                val pct = (correctCount * 100) / dailyQuizzes.size
                Column(
                    modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.14f)),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Quiz Completed!", style = MaterialTheme.typography.headlineSmall)
                            Text("Score: $correctCount / ${dailyQuizzes.size} ($pct%)", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Text("Your quiz score has been saved to your Progress analytics.")
                        }
                    }
                    Button(
                        onClick = {
                            quizIndex = 0
                            selectedAnswer = null
                            correctCount = 0
                            quizFinished = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Retake Quiz")
                    }
                }
            } else {
                val q = dailyQuizzes[quizIndex]
                val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Question ${quizIndex + 1} / ${dailyQuizzes.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        Text(q.format.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LinearProgressIndicator(
                        progress = { (quizIndex + 1) / dailyQuizzes.size.toFloat() },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Text(q.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                    options.forEach { option ->
                        val isPicked = selectedAnswer == option
                        val isCorrect = option == q.correctAnswer
                        val border = when {
                            selectedAnswer != null && isCorrect -> SuccessGreen
                            selectedAnswer != null && isPicked && !isCorrect -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = selectedAnswer == null) {
                                    selectedAnswer = option
                                    if (option == q.correctAnswer) correctCount += 1
                                },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, border),
                            color = if (isPicked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                        ) {
                            Text(option, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                        }
                    }

                    if (selectedAnswer != null) {
                        val right = selectedAnswer == q.correctAnswer
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (right) SuccessGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(1.dp, if (right) SuccessGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (right) "Correct!" else "Correct answer: ${q.correctAnswer}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Button(
                            onClick = {
                                if (quizIndex < dailyQuizzes.lastIndex) {
                                    quizIndex += 1
                                    selectedAnswer = null
                                } else {
                                    onRecordQuizResult("Daily Grammar Quiz", dailyQuizzes.size, correctCount)
                                    quizFinished = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("grammar_next_button")
                        ) {
                            Text(if (quizIndex < dailyQuizzes.lastIndex) "Next Question" else "Finish Quiz")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.grammarLessons, key = { it.id }) { lesson ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(lesson.topicTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                if (lesson.isCompleted) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = SuccessGreen)
                                }
                            }
                            Text(lesson.summaryEnglish, style = MaterialTheme.typography.bodyMedium)
                            BilingualMeaningCard(
                                language = state.settings.nativeLanguage,
                                hindiText = lesson.summaryHindi,
                                gujaratiText = lesson.summaryGujarati
                            )
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
                                Text(
                                    text = "Rule: ${lesson.keyRule}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Text("Example: ${lesson.correctExample}", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                            Text(lesson.commonMistake, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onSpeakText(lesson.correctExample) }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Listen")
                                }
                                Button(onClick = { onCompleteLesson(lesson) }) {
                                    Text(if (lesson.isCompleted) "Reviewed" else "Mark Learned")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Challenge30DayScreen(
    state: MainDashboardState,
    onBack: () -> Unit,
    onSpeakText: (String) -> Unit,
    onCompleteDay: (ChallengeDayEntity) -> Unit
) {
    val completedDaysCount = state.challengeDays.count { it.isCompleted }
    val highestCompletedDay = state.challengeDays.filter { it.isCompleted }.maxOfOrNull { it.dayNumber } ?: 0
    val unlockedUpTo = (highestCompletedDay + 1).coerceAtMost(30)

    var activeDay by remember { mutableStateOf<ChallengeDayEntity?>(null) }
    var selectedQuiz by remember { mutableIntStateOf(-1) }
    var quizChecked by remember { mutableStateOf(false) }

    BackHandler(enabled = activeDay != null) {
        activeDay = null
        selectedQuiz = -1
        quizChecked = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(activeDay?.lessonTopic ?: "30-Day English Challenge") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (activeDay != null) {
                            activeDay = null
                            selectedQuiz = -1
                            quizChecked = false
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val day = activeDay
        if (day == null) {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberTertiary)
                                Text("$completedDaysCount / 30 Days Completed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { completedDaysCount / 30f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = "Free daily progression—no paywalls or forced ads. Complete each day to unlock the next badge.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                items(state.challengeDays, key = { it.dayNumber }) { item ->
                    val unlocked = item.dayNumber <= unlockedUpTo || item.isCompleted
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = unlocked) {
                                activeDay = item
                                selectedQuiz = -1
                                quizChecked = false
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    item.isCompleted -> SuccessGreen.copy(alpha = 0.16f)
                                    unlocked -> AmberContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Text(
                                    text = "Day ${item.dayNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = when {
                                        item.isCompleted -> SuccessGreen
                                        unlocked -> OnAmberContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Word: ${item.vocabWord} • Badge: ${item.rewardBadge}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(
                                imageVector = when {
                                    item.isCompleted -> Icons.Filled.CheckCircle
                                    unlocked -> Icons.Filled.EmojiEvents
                                    else -> Icons.Filled.Lock
                                },
                                contentDescription = null,
                                tint = when {
                                    item.isCompleted -> SuccessGreen
                                    unlocked -> AmberTertiary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Daily Sentence & Speaking Prompt", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                            Text("\"${day.lessonSentence}\"", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            OutlinedButton(onClick = { onSpeakText(day.lessonSentence) }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Listen & Repeat Aloud")
                            }
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Vocabulary Spotlight: ${day.vocabWord}", style = MaterialTheme.typography.titleMedium)
                            Text(day.vocabMeaning, style = MaterialTheme.typography.bodyMedium)
                            Text("Grammar Tip: ${day.grammarTip}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Daily Mini Quiz", style = MaterialTheme.typography.titleMedium)
                            Text(day.quizQuestion, style = MaterialTheme.typography.bodyMedium)
                            listOf(day.quizOptionA, day.quizOptionB, day.quizOptionC).forEachIndexed { idx, opt ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !quizChecked) { selectedQuiz = idx },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (selectedQuiz == idx) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Text(opt, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            if (!quizChecked) {
                                Button(
                                    onClick = { quizChecked = true },
                                    enabled = selectedQuiz >= 0,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Check Mini Quiz")
                                }
                            } else {
                                Text(day.quizExplanation, style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                            }
                        }
                    }
                }
                item {
                    Button(
                        onClick = {
                            onCompleteDay(day)
                            activeDay = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Claim \"${day.rewardBadge}\" & Complete Day ${day.dayNumber}")
                    }
                }
            }
        }
    }
}
