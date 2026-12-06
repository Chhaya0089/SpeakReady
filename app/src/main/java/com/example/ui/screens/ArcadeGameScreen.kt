package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.models.LanguageCatalog
import com.example.models.PracticeActivityType
import com.example.ui.MainDashboardState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen

enum class ArcadeGameMode(val id: String, val label: String, val subtitle: String) {
    WORD_MATCH("match", "Word Match", "Pick the right meaning for curriculum words & phrases."),
    SENTENCE_BUILDER("builder", "Sentence Builder", "Tap scrambled words in the right natural order."),
    LISTEN_BLITZ("listen", "Listen & Pick", "Hear the target phrase via device voice and pick its meaning.")
}

private data class ArcadeRoundQuestion(
    val id: String,
    val promptText: String,
    val speakableText: String,
    val options: List<String> = emptyList(),
    val correctOption: String = "",
    val builderTokens: List<String> = emptyList(),
    val expectedSentence: String = "",
    val explanation: String = ""
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ArcadeGameScreen(
    state: MainDashboardState,
    onBack: () -> Unit,
    onSpeakText: (String) -> Unit,
    onRecordArcadeResult: (gameModeId: String, title: String, scorePercent: Int, summary: String) -> Unit
) {
    BackHandler(onBack = onBack)

    val langDesc = state.activeLanguageDescriptor
    val isEnglish = LanguageCatalog.isEnglish(langDesc.id)
    var selectedMode by remember { mutableStateOf(ArcadeGameMode.WORD_MATCH) }
    var roundSeed by remember(langDesc.id, selectedMode) { mutableIntStateOf(0) }

    val questions = remember(langDesc.id, selectedMode, roundSeed, state.vocabulary, state.lessons, state.readingPassages, state.listeningExercises, state.multilingualSpeakingPrompts) {
        buildArcadeQuestions(state, isEnglish, selectedMode, roundSeed)
    }

    var currentIndex by remember(langDesc.id, selectedMode, roundSeed) { mutableIntStateOf(0) }
    var correctCount by remember(langDesc.id, selectedMode, roundSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(langDesc.id, selectedMode, roundSeed, currentIndex) { mutableStateOf<String?>(null) }
    val pickedTokens = remember(langDesc.id, selectedMode, roundSeed, currentIndex) { mutableStateListOf<String>() }
    var answerChecked by remember(langDesc.id, selectedMode, roundSeed, currentIndex) { mutableStateOf(false) }
    var lastAnswerCorrect by remember(langDesc.id, selectedMode, roundSeed, currentIndex) { mutableStateOf(false) }
    var roundFinished by remember(langDesc.id, selectedMode, roundSeed) { mutableStateOf(false) }

    val currentQ = questions.getOrNull(currentIndex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SpeakReady Arcade · ${langDesc.nativeName}") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("arcade_back_button")) {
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
                .testTag("arcade_lazy_column"),
            contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = AmberTertiary)
                        Text(
                            text = "Curriculum Mini-Games",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Every round uses real words and phrases from your ${langDesc.displayName} lessons and studios. Earn +20 XP per finished round.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ArcadeGameMode.entries, key = { it.id }) { mode ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = { selectedMode = mode },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("arcade_mode_${mode.id}")
                            )
                        }
                    }
                    Text(
                        text = selectedMode.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            if (questions.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No round items available yet",
                        message = "Try switching mode or completing an initial lesson."
                    )
                }
                return@LazyColumn
            }

            if (roundFinished) {
                val scorePercent = ((correctCount.toFloat() / questions.size.toFloat()) * 100f).toInt().coerceIn(0, 100)
                item {
                    Card(
                        modifier = Modifier.testTag("arcade_summary_card"),
                        shape = SpeakReadyRadii.cardShape,
                        colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.14f)),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Round Complete!",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                            Text(
                                text = "Score: $correctCount / ${questions.size} ($scorePercent%) · +20 XP logged",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Tip: Play a new round or switch to Sentence Builder to build active recall.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { roundSeed += 1 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("arcade_play_again_button"),
                                shape = SpeakReadyRadii.buttonShape
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Play New Round")
                            }
                        }
                    }
                }
            } else if (currentQ != null) {
                item {
                    val progress = (currentIndex + 1).toFloat() / questions.size.toFloat()
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Question ${currentIndex + 1} of ${questions.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Correct: $correctCount",
                                style = MaterialTheme.typography.labelLarge,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }

                item {
                    SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentQ.promptText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onSpeakText(currentQ.speakableText) },
                                    modifier = Modifier.testTag("arcade_listen_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to prompt")
                                }
                            }

                            if (selectedMode == ArcadeGameMode.SENTENCE_BUILDER) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                ) {
                                    Text(
                                        text = if (pickedTokens.isEmpty()) {
                                            "Tap words below in order..."
                                        } else {
                                            pickedTokens.joinToString(" ")
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    currentQ.builderTokens.forEachIndexed { idx, tok ->
                                        val used = pickedTokens.contains(tok)
                                        FilterChip(
                                            selected = used,
                                            onClick = {
                                                if (!answerChecked) {
                                                    if (used) pickedTokens.remove(tok) else pickedTokens.add(tok)
                                                }
                                            },
                                            label = { Text(tok) },
                                            modifier = Modifier.testTag("arcade_token_$idx")
                                        )
                                    }
                                }
                                if (!answerChecked && pickedTokens.isNotEmpty()) {
                                    OutlinedButton(onClick = { pickedTokens.clear() }) {
                                        Text("Clear Words")
                                    }
                                }
                            } else {
                                currentQ.options.forEachIndexed { idx, option ->
                                    val isSelected = selectedOption == option
                                    OutlinedButton(
                                        onClick = { if (!answerChecked) selectedOption = option },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("arcade_option_$idx"),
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
                                            Text(option, modifier = Modifier.weight(1f))
                                            if (isSelected) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = ElectricViolet)
                                            }
                                        }
                                    }
                                }
                            }

                            if (answerChecked) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (lastAnswerCorrect) SuccessGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = if (lastAnswerCorrect) "Correct!" else "Expected: ${currentQ.expectedSentence.ifBlank { currentQ.correctOption }}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (lastAnswerCorrect) SuccessGreen else MaterialTheme.colorScheme.error
                                        )
                                        if (currentQ.explanation.isNotBlank()) {
                                            Text(currentQ.explanation, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }

                            val readyToCheck = if (selectedMode == ArcadeGameMode.SENTENCE_BUILDER) {
                                pickedTokens.isNotEmpty()
                            } else {
                                selectedOption != null
                            }

                            if (!answerChecked) {
                                Button(
                                    onClick = {
                                        val isRight = if (selectedMode == ArcadeGameMode.SENTENCE_BUILDER) {
                                            pickedTokens.joinToString(" ").trim()
                                                .equals(currentQ.expectedSentence.trim(), ignoreCase = true)
                                        } else {
                                            selectedOption == currentQ.correctOption
                                        }
                                        lastAnswerCorrect = isRight
                                        if (isRight) correctCount += 1
                                        answerChecked = true
                                    },
                                    enabled = readyToCheck,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("arcade_check_button"),
                                    shape = SpeakReadyRadii.buttonShape
                                ) {
                                    Text("Check Answer")
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (currentIndex + 1 >= questions.size) {
                                            roundFinished = true
                                            val pct = ((correctCount.toFloat() / questions.size.toFloat()) * 100f)
                                                .toInt().coerceIn(0, 100)
                                            onRecordArcadeResult(
                                                selectedMode.id,
                                                "${selectedMode.label} (${langDesc.displayName})",
                                                pct,
                                                "$correctCount/${questions.size} correct"
                                            )
                                        } else {
                                            currentIndex += 1
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("arcade_next_button"),
                                    shape = SpeakReadyRadii.buttonShape
                                ) {
                                    Text(if (currentIndex + 1 >= questions.size) "Finish Round (+20 XP)" else "Next Question")
                                }
                            }
                        }
                    }
                }
            }

            val recentArcade = state.skillAttempts
                .filter { it.skillType == PracticeActivityType.ARCADE_GAME.name && it.targetLanguageId == langDesc.id }
                .take(3)
            if (recentArcade.isNotEmpty()) {
                item {
                    SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Recent Arcade Rounds", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            recentArcade.forEach { entry ->
                                Text(
                                    text = "• ${entry.title}: ${entry.scorePercent}% (${entry.userResponse})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private fun buildArcadeQuestions(
    state: MainDashboardState,
    isEnglish: Boolean,
    mode: ArcadeGameMode,
    seed: Int
): List<ArcadeRoundQuestion> {
    if (isEnglish && state.vocabulary.size >= 4 && state.lessons.isNotEmpty()) {
        return when (mode) {
            ArcadeGameMode.WORD_MATCH -> {
                val pool = state.vocabulary.drop(seed * 5).ifEmpty { state.vocabulary }.take(5)
                val allMeanings = state.vocabulary.map { it.meaning }.distinct()
                pool.map { word ->
                    val distractors = allMeanings.filter { it != word.meaning }.take(2)
                    val options = (listOf(word.meaning) + distractors).sorted()
                    ArcadeRoundQuestion(
                        id = word.id,
                        promptText = "What does '${word.word}' mean?",
                        speakableText = word.word,
                        options = options,
                        correctOption = word.meaning,
                        explanation = "Example: ${word.exampleSentence}"
                    )
                }
            }
            ArcadeGameMode.SENTENCE_BUILDER -> {
                val pool = state.lessons.drop(seed * 4).ifEmpty { state.lessons }.take(5)
                pool.map { lesson ->
                    val clean = lesson.englishSentence.trim().trimEnd('.', '!', '?')
                    val tokens = clean.split(Regex("\\s+")).filter { it.isNotBlank() }.take(7)
                    val expected = tokens.joinToString(" ")
                    val scrambled = tokens.sortedBy { it.lowercase() }
                    ArcadeRoundQuestion(
                        id = lesson.id,
                        promptText = "Build the phrase (${lesson.title}):",
                        speakableText = expected,
                        builderTokens = if (scrambled == tokens && tokens.size > 1) tokens.reversed() else scrambled,
                        expectedSentence = expected,
                        explanation = lesson.hindiTranslation
                    )
                }
            }
            ArcadeGameMode.LISTEN_BLITZ -> {
                val pool = state.lessons.drop(seed * 4).ifEmpty { state.lessons }.take(5)
                val titles = state.lessons.map { it.objective }.distinct()
                pool.map { lesson ->
                    val distractors = titles.filter { it != lesson.objective }.take(2)
                    val options = (listOf(lesson.objective) + distractors).sorted()
                    ArcadeRoundQuestion(
                        id = "listen_${lesson.id}",
                        promptText = "Tap Speaker, listen, and match the topic:",
                        speakableText = lesson.englishSentence,
                        options = options,
                        correctOption = lesson.objective,
                        explanation = lesson.englishSentence
                    )
                }
            }
        }
    }

    // Non-English starter studio packs
    val glossaryItems = state.readingPassages.flatMap { it.glossary }
    val speakingItems = state.multilingualSpeakingPrompts
    val listeningItems = state.listeningExercises

    return when (mode) {
        ArcadeGameMode.WORD_MATCH -> {
            val basePairs = (glossaryItems.map { it.word to it.meaning } +
                speakingItems.map { it.promptText to it.meaningHint }).distinctBy { it.first }
            val allMeanings = basePairs.map { it.second }.distinct()
            basePairs.take(5).mapIndexed { idx, (word, meaning) ->
                val distractors = allMeanings.filter { it != meaning }.take(2)
                val opts = (listOf(meaning) + distractors).sorted()
                ArcadeRoundQuestion(
                    id = "ml_match_$idx",
                    promptText = "Match meaning: \"$word\"",
                    speakableText = word,
                    options = opts,
                    correctOption = meaning,
                    explanation = "$word -> $meaning"
                )
            }
        }
        ArcadeGameMode.SENTENCE_BUILDER -> {
            val sentences = speakingItems.map { it.promptText to it.meaningHint } +
                state.readingPassages.map { it.title to it.nativeTranslationHint }
            sentences.take(5).mapIndexed { idx, (sentence, hint) ->
                val tokens = sentence.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.take(7)
                val expected = tokens.joinToString(" ")
                val scrambled = tokens.sorted()
                ArcadeRoundQuestion(
                    id = "ml_build_$idx",
                    promptText = "Build phrase ($hint):",
                    speakableText = expected,
                    builderTokens = if (scrambled == tokens && tokens.size > 1) tokens.reversed() else scrambled,
                    expectedSentence = expected,
                    explanation = hint
                )
            }
        }
        ArcadeGameMode.LISTEN_BLITZ -> {
            val items = listeningItems.take(5)
            items.map { ex ->
                val opts = if (ex.options.isNotEmpty()) ex.options else listOf(ex.correctAnswer, ex.meaningHint).distinct()
                ArcadeRoundQuestion(
                    id = "ml_listen_${ex.id}",
                    promptText = "Tap Speaker to hear ${state.activeLanguageDescriptor.nativeName}: ${ex.questionPrompt}",
                    speakableText = ex.audioPromptText,
                    options = opts,
                    correctOption = ex.correctAnswer,
                    explanation = ex.meaningHint
                )
            }
        }
    }
}
