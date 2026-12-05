package com.example.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.models.EnglishVariant
import com.example.models.LanguageCatalog
import com.example.models.PronunciationAssessmentCapability
import com.example.models.SpeechProviderStatus
import com.example.models.SupportStatus
import com.example.models.TtsEngineOption
import com.example.models.TtsProviderState
import com.example.models.TtsVoiceOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class TtsController(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var activeBcp47Tag: String = EnglishVariant.INDIA.bcp47Tag
    private var preferredEnginePackage: String = ""
    private var preferredVoiceName: String = ""

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _resolvedLocaleLabel = MutableStateFlow(EnglishVariant.INDIA.label)
    val resolvedLocaleLabel: StateFlow<String> = _resolvedLocaleLabel.asStateFlow()

    private val _providerState = MutableStateFlow(TtsProviderState())
    val providerState: StateFlow<TtsProviderState> = _providerState.asStateFlow()

    init {
        initEngine(enginePackage = null)
    }

    private fun initEngine(enginePackage: String?) {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        _isReady.value = false
        _isSpeaking.value = false
        try {
            val listener = TextToSpeech.OnInitListener { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@OnInitListener
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _isSpeaking.value = false
                        }
                    })
                    _isReady.value = true
                    applyTargetLocale(engine, activeBcp47Tag, preferredVoiceName)
                } else {
                    val message = "Text-to-speech could not initialize on this device."
                    _statusMessage.value = message
                    _providerState.value = _providerState.value.copy(
                        initialized = false,
                        localeStatus = SupportStatus.UNSUPPORTED,
                        statusMessage = message
                    )
                }
            }
            tts = if (!enginePackage.isNullOrBlank()) {
                TextToSpeech(appContext, listener, enginePackage)
            } else {
                TextToSpeech(appContext, listener)
            }
        } catch (_: Exception) {
            val message = "Text-to-speech is unavailable in this environment."
            _statusMessage.value = message
            _providerState.value = _providerState.value.copy(
                initialized = false,
                localeStatus = SupportStatus.UNSUPPORTED,
                statusMessage = message
            )
        }
    }

    private fun discoverEngines(engine: TextToSpeech): List<TtsEngineOption> {
        val defaultPkg = try {
            engine.defaultEngine.orEmpty()
        } catch (_: Exception) {
            ""
        }
        return try {
            engine.engines.orEmpty().map { info ->
                TtsEngineOption(
                    packageName = info.name,
                    label = info.label ?: info.name,
                    isDefault = info.name == defaultPkg
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun discoverVoicesForLocale(engine: TextToSpeech, targetLocale: Locale): List<TtsVoiceOption> {
        val targetLang = targetLocale.language.lowercase(Locale.US)
        return try {
            engine.voices.orEmpty()
                .filter { voice ->
                    voice.locale.language.lowercase(Locale.US) == targetLang
                }
                .sortedWith(
                    compareByDescending<Voice> { it.locale.toLanguageTag().equals(targetLocale.toLanguageTag(), true) }
                        .thenByDescending { it.quality }
                        .thenBy { it.isNetworkConnectionRequired }
                )
                .map { voice ->
                    val missing = try {
                        voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) == true
                    } catch (_: Exception) {
                        false
                    }
                    val qualityTag = when {
                        voice.quality >= Voice.QUALITY_HIGH -> "High"
                        voice.quality >= Voice.QUALITY_NORMAL -> "Normal"
                        else -> "Compact"
                    }
                    TtsVoiceOption(
                        name = voice.name,
                        localeTag = voice.locale.toLanguageTag(),
                        displayLabel = "${voice.locale.displayName} · $qualityTag" +
                            if (voice.isNetworkConnectionRequired) " (Network)" else " (Offline)",
                        quality = voice.quality,
                        requiresNetwork = voice.isNetworkConnectionRequired,
                        isMissingData = missing
                    )
                }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun applyTargetLocale(
        engine: TextToSpeech,
        bcp47Tag: String,
        requestedVoiceName: String
    ) {
        val descriptor = LanguageCatalog.byId(bcp47Tag)
        val requestedLocale = Locale.forLanguageTag(bcp47Tag)
        val engines = discoverEngines(engine)
        val currentEnginePkg = preferredEnginePackage.ifBlank {
            try {
                engine.defaultEngine.orEmpty()
            } catch (_: Exception) {
                ""
            }
        }
        val voices = discoverVoicesForLocale(engine, requestedLocale)
        val availability = try {
            engine.isLanguageAvailable(requestedLocale)
        } catch (_: Exception) {
            TextToSpeech.LANG_NOT_SUPPORTED
        }

        val setResult = try {
            engine.setLanguage(requestedLocale)
        } catch (_: Exception) {
            TextToSpeech.LANG_NOT_SUPPORTED
        }

        var activeVoiceUsed = ""
        if (requestedVoiceName.isNotBlank()) {
            val matchedVoice = try {
                engine.voices.orEmpty().firstOrNull { it.name == requestedVoiceName }
            } catch (_: Exception) {
                null
            }
            if (matchedVoice != null &&
                matchedVoice.locale.language.equals(requestedLocale.language, ignoreCase = true)
            ) {
                try {
                    engine.voice = matchedVoice
                    activeVoiceUsed = matchedVoice.name
                } catch (_: Exception) {
                }
            }
        }
        if (activeVoiceUsed.isBlank()) {
            activeVoiceUsed = try {
                engine.voice?.name.orEmpty()
            } catch (_: Exception) {
                ""
            }
        }

        val isMissing = setResult == TextToSpeech.LANG_MISSING_DATA ||
            availability == TextToSpeech.LANG_MISSING_DATA
        val isUnsupported = setResult == TextToSpeech.LANG_NOT_SUPPORTED ||
            availability == TextToSpeech.LANG_NOT_SUPPORTED

        if (isMissing || isUnsupported) {
            // Never silently substitute non-English languages with en-US.
            if (LanguageCatalog.isEnglish(bcp47Tag)) {
                val usRes = try {
                    engine.setLanguage(Locale.US)
                } catch (_: Exception) {
                    TextToSpeech.LANG_NOT_SUPPORTED
                }
                if (usRes == TextToSpeech.LANG_MISSING_DATA || usRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val msg = "English TTS voice data is unavailable on this device."
                    _resolvedLocaleLabel.value = "Voice unavailable"
                    _statusMessage.value = msg
                    _providerState.value = TtsProviderState(
                        initialized = true,
                        activeLocaleTag = bcp47Tag,
                        activeEnginePackage = currentEnginePkg,
                        activeVoiceName = activeVoiceUsed,
                        availableEngines = engines,
                        matchingVoices = voices,
                        localeStatus = SupportStatus.UNSUPPORTED,
                        statusMessage = msg,
                        voiceMissingForTarget = true
                    )
                } else {
                    val msg = "${descriptor.displayName} voice unavailable; playing US English fallback."
                    _resolvedLocaleLabel.value = "English (US fallback)"
                    _statusMessage.value = msg
                    _providerState.value = TtsProviderState(
                        initialized = true,
                        activeLocaleTag = "en-US",
                        activeEnginePackage = currentEnginePkg,
                        activeVoiceName = activeVoiceUsed,
                        availableEngines = engines,
                        matchingVoices = voices,
                        localeStatus = SupportStatus.PARTIAL,
                        statusMessage = msg,
                        voiceMissingForTarget = true
                    )
                }
            } else {
                val msg = if (isMissing) {
                    "${descriptor.displayName} ($bcp47Tag) voice pack is missing on this device. Install system TTS voice data to play audio."
                } else {
                    "Current TTS engine does not support ${descriptor.displayName} ($bcp47Tag). Switch TTS engine or install voice data."
                }
                _resolvedLocaleLabel.value = "${descriptor.displayName} voice missing"
                _statusMessage.value = msg
                _providerState.value = TtsProviderState(
                    initialized = true,
                    activeLocaleTag = bcp47Tag,
                    activeEnginePackage = currentEnginePkg,
                    activeVoiceName = "",
                    availableEngines = engines,
                    matchingVoices = voices,
                    localeStatus = if (isMissing) SupportStatus.REQUIRES_MODEL_DOWNLOAD else SupportStatus.UNSUPPORTED,
                    statusMessage = msg,
                    voiceMissingForTarget = true
                )
            }
        } else {
            val statusMsg = "Synthetic device TTS active for ${descriptor.displayName} ($bcp47Tag)"
            _resolvedLocaleLabel.value = descriptor.displayName
            _statusMessage.value = null
            _providerState.value = TtsProviderState(
                initialized = true,
                activeLocaleTag = bcp47Tag,
                activeEnginePackage = currentEnginePkg,
                activeVoiceName = activeVoiceUsed,
                availableEngines = engines,
                matchingVoices = voices,
                localeStatus = SupportStatus.VERIFIED,
                statusMessage = statusMsg,
                voiceMissingForTarget = false
            )
        }
    }

    fun setTargetLanguage(
        bcp47Tag: String,
        preferredEngine: String = preferredEnginePackage,
        preferredVoice: String = preferredVoiceName
    ) {
        val engineChanged = preferredEngine != preferredEnginePackage
        activeBcp47Tag = bcp47Tag
        preferredEnginePackage = preferredEngine
        preferredVoiceName = preferredVoice
        if (engineChanged) {
            initEngine(preferredEngine.ifBlank { null })
            return
        }
        tts?.let {
            if (_isReady.value) applyTargetLocale(it, bcp47Tag, preferredVoice)
        }
    }

    fun setEnglishVariant(variant: EnglishVariant) {
        setTargetLanguage(variant.bcp47Tag, preferredEnginePackage, preferredVoiceName)
    }

    fun speak(text: String, rate: Float = 0.95f, bcp47Tag: String? = null) {
        val engine = tts
        if (engine == null || !_isReady.value) {
            _statusMessage.value = "Audio playback is not ready on this device."
            return
        }
        val targetTag = bcp47Tag ?: activeBcp47Tag
        if (targetTag != activeBcp47Tag) {
            activeBcp47Tag = targetTag
            applyTargetLocale(engine, targetTag, preferredVoiceName)
        }
        if (_providerState.value.voiceMissingForTarget && !LanguageCatalog.isEnglish(targetTag)) {
            _statusMessage.value = _providerState.value.statusMessage
            return
        }
        engine.setSpeechRate(rate.coerceIn(0.6f, 1.4f))
        val utteranceId = UUID.randomUUID().toString()
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun speak(text: String, rate: Float = 0.95f, variant: EnglishVariant? = null) {
        speak(text = text, rate = rate, bcp47Tag = variant?.bcp47Tag)
    }

    fun installTtsDataIntent(): Intent =
        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openTtsSettingsIntent(): Intent =
        Intent("com.android.settings.TTS_SETTINGS").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        _isReady.value = false
        _isSpeaking.value = false
    }
}

sealed class SpeechRecognitionState {
    data object Idle : SpeechRecognitionState()
    data object Listening : SpeechRecognitionState()
    data class PartialTranscript(val transcript: String) : SpeechRecognitionState()
    data object Processing : SpeechRecognitionState()
    data class FinalTranscript(val transcript: String) : SpeechRecognitionState()
    data class Error(val message: String, val serviceUnavailable: Boolean = false) : SpeechRecognitionState()
}

class SpeechRecognitionController(private val context: Context) {
    private var recognizer: SpeechRecognizer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var timeoutRunnable: Runnable? = null

    private val _state = MutableStateFlow<SpeechRecognitionState>(SpeechRecognitionState.Idle)
    val state: StateFlow<SpeechRecognitionState> = _state.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _providerStatus = MutableStateFlow(SpeechProviderStatus())
    val providerStatus: StateFlow<SpeechProviderStatus> = _providerStatus.asStateFlow()

    val isAvailable: Boolean
        get() = try {
            SpeechRecognizer.isRecognitionAvailable(context)
        } catch (_: Exception) {
            false
        }

    val isOnDeviceAvailable: Boolean
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }

    init {
        refreshProviderStatus("en-IN")
    }

    fun refreshProviderStatus(bcp47Tag: String) {
        val available = isAvailable
        val onDevice = isOnDeviceAvailable
        val descriptor = LanguageCatalog.byId(bcp47Tag)
        val baseMessage = when {
            !available -> "Speech recognition service unavailable on this device. Typed input works offline."
            onDevice -> "Speech recognizer ready for ${descriptor.displayName} ($bcp47Tag) with on-device support."
            else -> "Speech recognizer ready for ${descriptor.displayName} ($bcp47Tag); network may be required by device provider."
        }
        _providerStatus.value = _providerStatus.value.copy(
            recognitionAvailable = available,
            onDeviceRecognitionAvailable = onDevice,
            activeBcp47Tag = bcp47Tag,
            capabilityMessage = baseMessage
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && onDevice) {
            try {
                val onDeviceRecognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                val checkIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, bcp47Tag)
                }
                onDeviceRecognizer.checkRecognitionSupport(
                    checkIntent,
                    context.mainExecutor,
                    object : RecognitionSupportCallback {
                        override fun onSupportResult(recognitionSupport: RecognitionSupport) {
                            val installed = recognitionSupport.installedOnDeviceLanguages.orEmpty()
                            val pending = recognitionSupport.pendingOnDeviceLanguages.orEmpty()
                            val supported = recognitionSupport.supportedOnDeviceLanguages.orEmpty()
                            val targetLangPrefix = bcp47Tag.substringBefore('-').lowercase(Locale.US)
                            val isInstalled = installed.any { it.lowercase(Locale.US).startsWith(targetLangPrefix) }
                            val msg = when {
                                isInstalled -> "On-device offline speech pack installed for ${descriptor.displayName} ($bcp47Tag)."
                                pending.any { it.lowercase(Locale.US).startsWith(targetLangPrefix) } ->
                                    "On-device speech pack download pending for ${descriptor.displayName}."
                                supported.any { it.lowercase(Locale.US).startsWith(targetLangPrefix) } ->
                                    "On-device speech supported for ${descriptor.displayName} (install system pack or use network ASR)."
                                else -> baseMessage
                            }
                            _providerStatus.value = _providerStatus.value.copy(
                                supportedOnDeviceLocales = installed,
                                capabilityMessage = msg
                            )
                            try {
                                onDeviceRecognizer.destroy()
                            } catch (_: Exception) {
                            }
                        }

                        override fun onError(error: Int) {
                            try {
                                onDeviceRecognizer.destroy()
                            } catch (_: Exception) {
                            }
                        }
                    }
                )
            } catch (_: Exception) {
            }
        }
    }

    private fun scheduleTimeout() {
        cancelTimeout()
        val task = Runnable {
            val current = _state.value
            if (current is SpeechRecognitionState.Listening ||
                current is SpeechRecognitionState.PartialTranscript ||
                current is SpeechRecognitionState.Processing
            ) {
                destroyRecognizerQuietly()
                _rmsLevel.value = 0f
                _state.value = SpeechRecognitionState.Error(
                    message = "Speech recognition timed out. Please try again or type your sentence below."
                )
            }
        }
        timeoutRunnable = task
        mainHandler.postDelayed(task, LISTEN_TIMEOUT_MS)
    }

    private fun cancelTimeout() {
        timeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        timeoutRunnable = null
    }

    private fun destroyRecognizerQuietly() {
        try {
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
    }

    fun startListening(englishVariant: EnglishVariant = EnglishVariant.INDIA) {
        startListening(englishVariant.bcp47Tag)
    }

    fun startListening(bcp47Tag: String) {
        cancelTimeout()
        destroyRecognizerQuietly()

        if (!isAvailable) {
            _rmsLevel.value = 0f
            _state.value = SpeechRecognitionState.Error(
                message = "Speech recognition service is unavailable on this device. Please type your sentence below.",
                serviceUnavailable = true
            )
            return
        }

        try {
            val sr = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = sr
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = SpeechRecognitionState.Listening
                }

                override fun onBeginningOfSpeech() {
                    if (_state.value !is SpeechRecognitionState.PartialTranscript) {
                        _state.value = SpeechRecognitionState.Listening
                    }
                }

                override fun onRmsChanged(rmsdB: Float) {
                    _rmsLevel.value = ((rmsdB + 2f) / 12f).coerceIn(0.05f, 1f)
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _rmsLevel.value = 0f
                    val cur = _state.value
                    if (cur is SpeechRecognitionState.Listening || cur is SpeechRecognitionState.PartialTranscript) {
                        _state.value = SpeechRecognitionState.Processing
                    }
                }

                override fun onError(error: Int) {
                    cancelTimeout()
                    _rmsLevel.value = 0f
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio capture failed. Check microphone or type below."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required to listen."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Speech service needs connectivity for $bcp47Tag on this device. You can type your response anytime."
                        SpeechRecognizer.ERROR_NO_MATCH -> "We didn't catch clear words. Please speak again or type below."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap mic when ready or type below."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Wait a moment and try again."
                        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                            "Speech recognition language pack for $bcp47Tag is missing on this device. Type your sentence below."
                        else -> "Speech recognition unavailable right now. Please type your response below."
                    }
                    _state.value = SpeechRecognitionState.Error(
                        message = msg,
                        serviceUnavailable = error == SpeechRecognizer.ERROR_NETWORK ||
                            error == SpeechRecognizer.ERROR_CLIENT ||
                            error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                            error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE
                    )
                    destroyRecognizerQuietly()
                }

                override fun onResults(results: Bundle?) {
                    cancelTimeout()
                    _rmsLevel.value = 0f
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty().trim()
                    if (text.isNotEmpty()) {
                        _state.value = SpeechRecognitionState.FinalTranscript(text)
                    } else {
                        _state.value = SpeechRecognitionState.Error("No words recognised. Try speaking slowly or typing.")
                    }
                    destroyRecognizerQuietly()
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                    if (!partial.isNullOrBlank()) {
                        _state.value = SpeechRecognitionState.PartialTranscript(partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, bcp47Tag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, bcp47Tag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            _state.value = SpeechRecognitionState.Listening
            scheduleTimeout()
            sr.startListening(intent)
        } catch (_: Exception) {
            cancelTimeout()
            destroyRecognizerQuietly()
            _rmsLevel.value = 0f
            _state.value = SpeechRecognitionState.Error(
                message = "Could not start speech recognizer on this device. Please use typing input.",
                serviceUnavailable = true
            )
        }
    }

    fun stopListening() {
        _rmsLevel.value = 0f
        try {
            recognizer?.stopListening()
        } catch (_: Exception) {
        }
        val cur = _state.value
        if (cur is SpeechRecognitionState.Listening || cur is SpeechRecognitionState.PartialTranscript) {
            _state.value = SpeechRecognitionState.Processing
        }
    }

    fun resetState() {
        cancelTimeout()
        destroyRecognizerQuietly()
        _rmsLevel.value = 0f
        _state.value = SpeechRecognitionState.Idle
    }

    fun release() {
        cancelTimeout()
        _rmsLevel.value = 0f
        destroyRecognizerQuietly()
    }

    companion object {
        private const val LISTEN_TIMEOUT_MS = 20_000L
    }
}

object PronunciationCapabilityRegistry {
    /**
     * Device SpeechRecognizer provides ASR text transcripts only — never phoneme-level pronunciation
     * or acoustic pitch/stress scoring. This registry enforces explicit capability honesty in UI and reports.
     */
    fun capabilityFor(bcp47Tag: String): PronunciationAssessmentCapability =
        PronunciationAssessmentCapability(
            targetBcp47Tag = bcp47Tag,
            transcriptComparisonSupported = true,
            phoneticPronunciationSupported = false,
            status = SupportStatus.UNSUPPORTED,
            disclosure = "Pronunciation scoring: Not assessed by device SpeechRecognizer. Feedback shows ordered recognised-word transcript coverage only."
        )
}
