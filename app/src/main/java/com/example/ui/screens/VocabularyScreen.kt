package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.ads.SpeakReadyBannerAd
import com.example.database.VocabularyEntity
import com.example.domain.GlobalEnglishHelper
import com.example.domain.LearningIntelligence
import com.example.models.CefrLevel
import com.example.models.EnglishVariant
import com.example.models.VocabCategory
import com.example.ui.MainDashboardState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlobalEnglishComparisonCard
import com.example.ui.components.SpeakReadyCard
import com.example.ui.theme.FreshMint
import com.example.ui.theme.SpeakReadyMotion
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabularyScreen(
    state: MainDashboardState,
    onBack: () -> Unit,
    onSpeakWord: (String) -> Unit,
    onToggleFavorite: (VocabularyEntity) -> Unit,
    onRecordRevision: (VocabularyEntity, Boolean) -> Unit,
    onSetEnglishVariant: (EnglishVariant) -> Unit = {}
) {
    val activity = LocalActivity.current
    var selectedFilter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var revisionMode by remember { mutableStateOf(false) }
    var revisionIdx by remember { mutableIntStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }
    var revisionBoostUnlocked by remember { mutableStateOf(false) }
    var adFeedback by remember { mutableStateOf<String?>(null) }
    val reducedMotion = state.settings.reducedMotion

    BackHandler {
        if (revisionMode) {
            revisionMode = false
        } else {
            onBack()
        }
    }

    val posCounts = remember(state.vocabulary) {
        LearningIntelligence.partOfSpeechCounts(state.vocabulary)
    }
    val cefrBreakdown = remember(state.vocabulary) {
        LearningIntelligence.cefrTierBreakdown(state.vocabulary)
    }

    val words = remember(state.vocabulary, selectedFilter, searchQuery) {
        val now = System.currentTimeMillis()
        val base = when {
            selectedFilter == "favorites" -> state.vocabulary.filter { it.isFavorite }
            selectedFilter == "due" -> state.vocabulary.filter { LearningIntelligence.isDueNow(it, now) }
            selectedFilter == "new" -> state.vocabulary.filter { LearningIntelligence.isNewUnreviewed(it) }
            selectedFilter == "difficult" -> state.vocabulary
                .filter { LearningIntelligence.isDifficultPending(it) }
                .sortedByDescending { it.difficultyScore }
            selectedFilter.startsWith("cefr:") -> {
                val cefrCode = selectedFilter.removePrefix("cefr:")
                state.vocabulary.filter { it.cefrLevel.equals(cefrCode, ignoreCase = true) }
            }
            selectedFilter == "all" -> state.vocabulary
            else -> state.vocabulary.filter { it.categoryId == selectedFilter }
        }
        if (searchQuery.isBlank()) base
        else base.filter {
            it.word.contains(searchQuery, ignoreCase = true) ||
                it.meaning.contains(searchQuery, ignoreCase = true) ||
                it.hindiTranslation.contains(searchQuery, ignoreCase = true) ||
                it.gujaratiTranslation.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vocabulary Builder (${state.vocabulary.size})") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (revisionMode) revisionMode = false else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilterChip(
                        selected = revisionMode,
                        onClick = {
                            revisionMode = !revisionMode
                            revisionIdx = 0
                            showAnswer = false
                        },
                        label = { Text(if (revisionMode) "Browse" else "Revise") },
                        leadingIcon = { Icon(Icons.Filled.Replay, contentDescription = null) },
                        modifier = Modifier.padding(end = SpeakReadySpacing.sm)
                    )
                }
            )
        }
    ) { padding ->
        if (revisionMode) {
            val baseQueue = state.revisionVocabulary.ifEmpty { state.vocabulary }
            val queue = if (revisionBoostUnlocked) baseQueue.take(30) else baseQueue.take(15)
            val safeIdx = revisionIdx % queue.size.coerceAtLeast(1)
            val currentWord = queue.getOrNull(safeIdx)
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(SpeakReadySpacing.xl),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sectionGap)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (revisionBoostUnlocked) "Boosted Spaced Review" else "SM-2-Inspired Smart Revision",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Card ${safeIdx + 1} / ${queue.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { (safeIdx + 1) / queue.size.coerceAtLeast(1).toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                if (currentWord == null) {
                    EmptyStateCard(
                        title = "Revision deck is empty",
                        message = "Switch back to Browse mode to review vocabulary words.",
                        actionLabel = "Browse Words",
                        onAction = { revisionMode = false }
                    )
                } else {
                    val revVariantNote = remember(currentWord.id) {
                        GlobalEnglishHelper.findForText("${currentWord.word} ${currentWord.exampleSentence}")
                    }
                    SpeakReadyCard(reducedMotion = reducedMotion, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.xl),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${currentWord.word} (${currentWord.partOfSpeech})",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Row {
                                    IconButton(onClick = { onSpeakWord(currentWord.word) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen")
                                    }
                                    IconButton(onClick = { onToggleFavorite(currentWord) }) {
                                        Icon(
                                            imageVector = if (currentWord.isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = "Toggle favourite",
                                            tint = if (currentWord.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${currentWord.phonetic} • Reps: ${currentWord.repetitionCount} • Interval: ${currentWord.intervalDays}d",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (!showAnswer) {
                                OutlinedButton(
                                    onClick = { showAnswer = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Reveal Meaning & Translations")
                                }
                            }

                            AnimatedVisibility(
                                visible = showAnswer,
                                enter = fadeIn(SpeakReadyMotion.fastSpec(reducedMotion)),
                                exit = fadeOut(SpeakReadyMotion.fastSpec(reducedMotion))
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                                    Text(currentWord.meaning, style = MaterialTheme.typography.bodyLarge)
                                    Text("HI: ${currentWord.hindiTranslation}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                                    Text("GU: ${currentWord.gujaratiTranslation}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                                    Text("\"${currentWord.exampleSentence}\"", style = MaterialTheme.typography.bodySmall)
                                    Text("Synonyms: ${currentWord.synonyms}", style = MaterialTheme.typography.labelMedium)
                                    revVariantNote?.let { note ->
                                        GlobalEnglishComparisonCard(
                                            note = note,
                                            selectedVariant = state.settings.englishVariant,
                                            onSelectVariant = onSetEnglishVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onRecordRevision(currentWord, false)
                                revisionIdx += 1
                                showAnswer = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Practise Again")
                        }
                        Button(
                            onClick = {
                                onRecordRevision(currentWord, true)
                                revisionIdx += 1
                                showAnswer = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("I Know This (+10 XP)")
                        }
                    }
                }

                if (!revisionBoostUnlocked) {
                    Spacer(modifier = Modifier.height(SpeakReadySpacing.xxs))
                    OutlinedButton(
                        onClick = {
                            AdManager.showOptionalRewardedAd(
                                activity = activity,
                                onRewardEarned = {
                                    revisionBoostUnlocked = true
                                    adFeedback = "Expanded revision deck to 30 words!"
                                },
                                onUnavailable = { msg -> adFeedback = msg }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.PlayCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(SpeakReadySpacing.xs))
                        Text("Optional: Watch Ad for 30-Word Revision Boost")
                    }
                }
                adFeedback?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
                verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
            ) {
                // SM-2 Vocabulary Mastery & CEFR Overview Card
                item {
                    SpeakReadyCard(reducedMotion = reducedMotion) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${state.progress.totalVocabularyRecalled} recalled • ${state.progress.totalVocabularyFamiliar} known (of ${state.vocabulary.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${state.progress.dueSpacedRepetitionCount} due now (${state.progress.overdueSpacedRepetitionCount} overdue) • SM-2-inspired schedule",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Button(onClick = {
                                    revisionMode = true
                                    revisionIdx = 0
                                    showAnswer = false
                                }) {
                                    Text("Revise")
                                }
                            }

                            if (cefrBreakdown.isNotEmpty()) {
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)
                                ) {
                                    items(cefrBreakdown, key = { it.tier }) { tier ->
                                        Surface(
                                            onClick = { selectedFilter = "cefr:${tier.tier}" },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selectedFilter == "cefr:${tier.tier}") {
                                                MaterialTheme.colorScheme.secondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                            }
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(tier.tier, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = FreshMint)
                                                Text("${tier.recalledCount}/${tier.count}", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }

                            if (posCounts.isNotEmpty()) {
                                val maxPos = posCounts.maxOf { it.second }.coerceAtLeast(1)
                                Column(verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xxs)) {
                                    posCounts.take(4).forEach { (pos, count) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)
                                        ) {
                                            Text(pos, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(74.dp))
                                            LinearProgressIndicator(
                                                progress = { count.toFloat() / maxPos.toFloat() },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = FreshMint
                                            )
                                            Text("$count", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search English, Hindi, or Gujarati...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = SpeakReadyRadii.buttonShape
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(SpeakReadySpacing.sm)) {
                        item {
                            FilterChip(
                                selected = selectedFilter == "all",
                                onClick = { selectedFilter = "all" },
                                label = { Text("All (${state.vocabulary.size})") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedFilter == "due",
                                onClick = { selectedFilter = "due" },
                                label = { Text("Due Now (${state.progress.dueSpacedRepetitionCount})") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedFilter == "new",
                                onClick = { selectedFilter = "new" },
                                label = { Text("New") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedFilter == "favorites",
                                onClick = { selectedFilter = "favorites" },
                                label = { Text("Favourites (${state.favoriteVocabulary.size})") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedFilter == "difficult",
                                onClick = { selectedFilter = "difficult" },
                                label = { Text("Tricky (${state.progress.difficultVocabularyCount})") }
                            )
                        }
                        items(VocabCategory.entries, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedFilter == cat.id,
                                onClick = { selectedFilter = cat.id },
                                label = { Text(cat.label) }
                            )
                        }
                        items(CefrLevel.entries, key = { it.code }) { level ->
                            val key = "cefr:${level.code}"
                            FilterChip(
                                selected = selectedFilter == key,
                                onClick = { selectedFilter = key },
                                label = { Text(level.code) }
                            )
                        }
                    }
                }

                item {
                    SpeakReadyBannerAd(uiMode = state.settings.uiExperienceMode)
                }

                if (words.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No words match this filter",
                            message = if (selectedFilter == "favorites") {
                                "Tap the bookmark icon on any word card to save favourites here."
                            } else {
                                "Try clearing your search or switching back to All words."
                            },
                            actionLabel = "Reset Filters",
                            onAction = {
                                selectedFilter = "all"
                                searchQuery = ""
                            }
                        )
                    }
                } else {
                    items(words, key = { it.id }) { word ->
                        val note = remember(word.id) {
                            GlobalEnglishHelper.findForText("${word.word} ${word.exampleSentence}")
                        }
                        SpeakReadyCard(
                            reducedMotion = reducedMotion,
                            modifier = Modifier.fillMaxWidth().testTag("vocab_card_${word.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.xs)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${word.word}  ${word.phonetic}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        val intervalTag = if (word.lastReviewedAt != null) {
                                            " • Next in ${word.intervalDays}d"
                                        } else {
                                            ""
                                        }
                                        Text(
                                            text = "${word.cefrLevel} • ${word.partOfSpeech} • ${word.categoryId.replaceFirstChar { it.uppercase() }}$intervalTag",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onSpeakWord("${word.word}. ${word.exampleSentence}") }) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen")
                                        }
                                        IconButton(
                                            onClick = { onToggleFavorite(word) },
                                            modifier = Modifier.testTag("fav_btn_${word.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (word.isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                contentDescription = "Toggle favourite",
                                                tint = if (word.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Text(word.meaning, style = MaterialTheme.typography.bodyMedium)
                                Text("HI: ${word.hindiTranslation}  •  GU: ${word.gujaratiTranslation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                Text("\"${word.exampleSentence}\"", style = MaterialTheme.typography.bodySmall)
                                Surface(shape = RoundedCornerShape(SpeakReadySpacing.sm), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
                                    Text(
                                        text = "Synonyms: ${word.synonyms}  |  Related: ${word.relatedWords}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = SpeakReadySpacing.sm, vertical = SpeakReadySpacing.xxs)
                                    )
                                }
                                note?.let {
                                    GlobalEnglishComparisonCard(
                                        note = it,
                                        selectedVariant = state.settings.englishVariant,
                                        onSelectVariant = onSetEnglishVariant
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
