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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.models.LanguageCatalog
import com.example.models.ModelDownloadState
import com.example.models.SpeechProviderStatus
import com.example.models.TtsProviderState
import com.example.ui.MainDashboardState
import com.example.ui.components.SpeakReadyCard
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SpeakReadyRadii
import com.example.ui.theme.SpeakReadySpacing
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LanguagePacksScreen(
    state: MainDashboardState,
    ttsProviderState: TtsProviderState,
    speechProviderStatus: SpeechProviderStatus,
    packInventory: List<ModelDownloadState>,
    modelStatusMessage: String?,
    onBack: () -> Unit,
    onSelectTargetLanguage: (String) -> Unit,
    onSelectTtsEngine: (String) -> Unit,
    onSelectTtsVoice: (voiceName: String, localeTag: String) -> Unit,
    onInstallTtsData: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onDownloadPack: (ModelDownloadState) -> Unit,
    onDeletePack: (ModelDownloadState) -> Unit,
    onRefreshPacks: () -> Unit
) {
    BackHandler(onBack = onBack)

    val activeDesc = state.activeLanguageDescriptor
    val activeProfile = state.languageProfiles.firstOrNull { it.targetLanguageId == activeDesc.id }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Languages & Offline Packs") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("packs_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onRefreshPacks, modifier = Modifier.testTag("packs_refresh_button")) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh model availability")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .testTag("packs_lazy_column"),
            contentPadding = PaddingValues(SpeakReadySpacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(SpeakReadySpacing.md)
        ) {
            if (!modelStatusMessage.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = modelStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )
                    }
                }
            }

            // Target Language Picker + Per-Language Profile Summary
            item {
                SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                    Column(
                        modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Target Learning Language",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Active: ${activeDesc.displayName} (${activeDesc.nativeName}) · ${activeDesc.curriculumCoverage.badge} · ${activeProfile?.totalXp ?: 0} XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.testTag("packs_coverage_note")
                        ) {
                            Text(
                                text = activeDesc.curriculumCoverageNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LanguageCatalog.languages.forEach { lang ->
                                FilterChip(
                                    selected = lang.id == activeDesc.id,
                                    onClick = { onSelectTargetLanguage(lang.id) },
                                    label = { Text("${lang.nativeName} (${lang.id})") },
                                    modifier = Modifier.testTag("pack_lang_${lang.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Voice & Speech Provider Inspector
            item {
                SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                    Column(
                        modifier = Modifier.padding(SpeakReadySpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Speech & Voice Providers (${activeDesc.bcp47Tag})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "TTS Status: ${ttsProviderState.statusMessage}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "STT Status: ${speechProviderStatus.capabilityMessage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (ttsProviderState.availableEngines.isNotEmpty()) {
                            Text("TTS Engine", style = MaterialTheme.typography.labelLarge, color = ElectricViolet)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ttsProviderState.availableEngines.forEach { engine ->
                                    FilterChip(
                                        selected = ttsProviderState.activeEnginePackage == engine.packageName,
                                        onClick = { onSelectTtsEngine(engine.packageName) },
                                        label = { Text(engine.label) }
                                    )
                                }
                            }
                        }

                        if (ttsProviderState.matchingVoices.isNotEmpty()) {
                            Text("Available Voices for ${activeDesc.baseLanguageCode}", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ttsProviderState.matchingVoices.take(8).forEach { voice ->
                                    FilterChip(
                                        selected = ttsProviderState.activeVoiceName == voice.name,
                                        onClick = { onSelectTtsVoice(voice.name, voice.localeTag) },
                                        label = { Text(voice.displayLabel) }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onInstallTtsData,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("install_tts_data_button"),
                                shape = SpeakReadyRadii.buttonShape
                            ) {
                                Text("Install Voice Data")
                            }
                            OutlinedButton(
                                onClick = onOpenTtsSettings,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_tts_settings_button"),
                                shape = SpeakReadyRadii.buttonShape
                            ) {
                                Text("System TTS Settings")
                            }
                        }
                    }
                }
            }

            // Wi-Fi Download Preference
            item {
                SpeakReadyCard(reducedMotion = state.settings.reducedMotion) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(SpeakReadySpacing.cardPadding),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Download Offline Models on Wi-Fi Only", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Applies to ML Kit On-Device Translation (~30 MB) & Digital Ink (~20 MB) packs.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = state.settings.wifiOnlyDownloads,
                            onCheckedChange = onToggleWifiOnly,
                            modifier = Modifier.testTag("packs_wifi_only_switch")
                        )
                    }
                }
            }

            item {
                Text(
                    text = "ML Kit On-Device Language Packs (${packInventory.count { it.isDownloaded }}/${packInventory.size} installed)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(packInventory, key = { it.modelKey }) { pack ->
                SpeakReadyCard(
                    reducedMotion = state.settings.reducedMotion,
                    modifier = Modifier.testTag("pack_item_${pack.modelKey}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(pack.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${pack.modelType.replace("_", " ")} · Tag: ${pack.bcp47Tag} · ~${pack.sizeMbHint} MB",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            pack.errorMessage?.let { err ->
                                Text(err, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (pack.isDownloading) {
                            CircularProgressIndicator(modifier = Modifier.width(24.dp).height(24.dp), strokeWidth = 2.5.dp)
                        } else if (pack.isDownloaded) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Downloaded", tint = SuccessGreen)
                                IconButton(
                                    onClick = { onDeletePack(pack) },
                                    modifier = Modifier.testTag("pack_delete_${pack.modelKey}")
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove model")
                                }
                            }
                        } else {
                            Button(
                                onClick = { onDownloadPack(pack) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("pack_download_${pack.modelKey}"),
                                shape = SpeakReadyRadii.buttonShape
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Get")
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
