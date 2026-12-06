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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.mlkit.LanguageIdOutput
import com.example.models.LanguageCatalog
import com.example.models.WritingDirection
import com.example.speech.SpeechRecognitionState
import com.example.ui.MainDashboardState
import com.example.ui.components.SpeakReadyCard
import com.example.ui.components.SpeechInputPanel
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LiveTranslatorScreen(
    state: MainDashboardState,
    speechState: SpeechRecognitionState,
    speechAvailable: Boolean,
    rmsLevel: Float,
    translationResult: String?,
    translationError: String?,
    detectedLanguage: LanguageIdOutput?,
    onBack: () -> Unit,
    onSpeakInLocale: (text: String, bcp47Tag: String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onTranslate: (text: String, sourceCode: String, targetCode: String) -> Unit,
    onDetectLanguage: (text: String) -> Unit,
    onClearTranslation: () -> Unit,
    onSavePhrase: (text: String, sourceLabel: String, note: String) -> Unit,
    onOpenLanguagePacks: () -> Unit
) {
    BackHandler(onBack = onBack)

    val uniqueLangs = remember {
        listOf(
            LanguageCatalog.byId("en-IN"),
            LanguageCatalog.byId("es-ES"),
            LanguageCatalog.byId("ja-JP"),
            LanguageCatalog.byId("fr-FR"),
            LanguageCatalog.byId("de-DE"),
            LanguageCatalog.byId("hi-IN"),
            LanguageCatalog.byId("gu-IN"),
            LanguageCatalog.byId("ar-SA")
        )
    }

    val initialSource = state.activeLanguageDescriptor
    val initialTarget = remember(state.settings.nativeLanguage, initialSource.id) {
        val nativeDesc = LanguageCatalog.byBaseCode(state.settings.nativeLanguage.code)
        if (nativeDesc.baseLanguageCode == initialSource.baseLanguageCode) {
            if (initialSource.baseLanguageCode == "en") LanguageCatalog.byId("hi-IN") else LanguageCatalog.byId("en-IN")
        } else {
            nativeDesc
        }
    }

    var sourceLang by remember(initialSource.id) { mutableStateOf(initialSource) }
    var targetLang by remember(initialTarget.id) { mutableStateOf(initialTarget) }
    var inputText by remember { mutableStateOf("") }
    var savedBanner by remember { mutableStateOf(false) }

    val quickPhrases = remember(sourceLang.id) {
        listOf(
            sourceLang.samplePhrase,
            if (sourceLang.baseLanguageCode == "en") "Could you please repeat that slowly?" else sourceLang.samplePhrase
        ).distinct()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Phrase Translator") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("translator_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenLanguagePacks,
                        modifier = Modifier.testTag("translator_packs_action")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = "Offline language packs")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .testTag("translator_lazy_column"),
            contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
        ) {
            // Language pair selector + swap
            item {
                SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                    Column(
                        modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("From", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "${sourceLang.displayName} (${sourceLang.nativeName})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = {
                                    val prevSrc = sourceLang
                                    sourceLang = targetLang
                                    targetLang = prevSrc
                                    savedBanner = false
                                    onClearTranslation()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("translator_swap_button")
                            ) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = "Swap source and target languages", tint = ElectricViolet)
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text("To", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "${targetLang.displayName} (${targetLang.nativeName})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text("Source Language", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            uniqueLangs.forEach { lang ->
                                FilterChip(
                                    selected = sourceLang.baseLanguageCode == lang.baseLanguageCode,
                                    onClick = {
                                        sourceLang = lang
                                        savedBanner = false
                                        onClearTranslation()
                                    },
                                    label = { Text(lang.nativeName) },
                                    modifier = Modifier.testTag("translator_src_${lang.baseLanguageCode}")
                                )
                            }
                        }

                        Text("Translate To", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            uniqueLangs.forEach { lang ->
                                FilterChip(
                                    selected = targetLang.baseLanguageCode == lang.baseLanguageCode,
                                    onClick = {
                                        targetLang = lang
                                        savedBanner = false
                                        onClearTranslation()
                                    },
                                    label = { Text(lang.nativeName) },
                                    modifier = Modifier.testTag("translator_tgt_${lang.baseLanguageCode}")
                                )
                            }
                        }
                    }
                }
            }

            // Starter quick phrases
            item {
                SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tap a starter phrase or speak/type below:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            quickPhrases.forEachIndexed { idx, phrase ->
                                FilterChip(
                                    selected = inputText == phrase,
                                    onClick = {
                                        inputText = phrase
                                        savedBanner = false
                                    },
                                    label = { Text(phrase.take(40) + if (phrase.length > 40) "…" else "") },
                                    modifier = Modifier.testTag("translator_quick_$idx")
                                )
                            }
                        }
                    }
                }
            }

            // Voice & text input + translate button
            item {
                SpeechInputPanel(
                    speechState = speechState,
                    speechAvailable = speechAvailable,
                    typedInput = inputText,
                    onTypedInputChange = {
                        inputText = it
                        savedBanner = false
                    },
                    onStartListening = onStartListening,
                    onStopListening = onStopListening,
                    onSubmitAnswer = { text ->
                        val srcCode = sourceLang.mlKitTranslateCode ?: sourceLang.baseLanguageCode
                        val tgtCode = targetLang.mlKitTranslateCode ?: targetLang.baseLanguageCode
                        onDetectLanguage(text)
                        onTranslate(text, srcCode, tgtCode)
                    },
                    submitLabel = "Translate On-Device (ML Kit)",
                    rmsLevel = rmsLevel,
                    reducedMotion = state.settings.reducedMotion,
                    soundFeedbackEnabled = state.settings.soundEffectsEnabled
                )
            }

            // Direct Translate action tag mirror
            item {
                Button(
                    onClick = {
                        val srcCode = sourceLang.mlKitTranslateCode ?: sourceLang.baseLanguageCode
                        val tgtCode = targetLang.mlKitTranslateCode ?: targetLang.baseLanguageCode
                        onDetectLanguage(inputText)
                        onTranslate(inputText, srcCode, tgtCode)
                    },
                    enabled = inputText.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("translator_translate_button"),
                    shape = SpeakReadyRadii.buttonShape
                ) {
                    Icon(Icons.Filled.Translate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Translate ${sourceLang.nativeName} -> ${targetLang.nativeName}")
                }
            }

            if (detectedLanguage != null) {
                item {
                    Text(
                        text = "Detected language: ${detectedLanguage.displayName} (${detectedLanguage.languageTag})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.testTag("translator_detected_label")
                    )
                }
            }

            if (!translationResult.isNullOrBlank()) {
                item {
                    val outDir = if (targetLang.writingDirection == WritingDirection.RTL) LayoutDirection.Rtl else LayoutDirection.Ltr
                    Card(
                        modifier = Modifier.testTag("translator_result_card"),
                        shape = SpeakReadyRadii.cardShape,
                        colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.12f)),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${targetLang.displayName} (${targetLang.nativeName})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { onSpeakInLocale(translationResult, targetLang.bcp47Tag) },
                                    modifier = Modifier.testTag("translator_speak_output_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to translation")
                                }
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides outDir) {
                                Text(
                                    text = translationResult,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        onSavePhrase(
                                            inputText.ifBlank { translationResult },
                                            "Translator · ${sourceLang.nativeName} -> ${targetLang.nativeName}",
                                            translationResult
                                        )
                                        savedBanner = true
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("translator_save_phrase_button")
                                ) {
                                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (savedBanner) "Saved!" else "Save Phrase")
                                }
                            }
                        }
                    }
                }
            }

            if (!translationError.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                        modifier = Modifier.testTag("translator_error_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = translationError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedButton(
                                onClick = onOpenLanguagePacks,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("translator_open_packs_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Download Offline Language Pack")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Powered 100% on-device by ML Kit Translation (~30 MB per offline language pack), ML Kit Language ID, and Android Speech/TTS. Zero cloud translation charges.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
