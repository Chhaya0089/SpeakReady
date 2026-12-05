package com.example.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.models.EnglishVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class TtsController(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var activeVariant: EnglishVariant = EnglishVariant.INDIA

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _resolvedLocaleLabel = MutableStateFlow(EnglishVariant.INDIA.label)
    val resolvedLocaleLabel: StateFlow<String> = _resolvedLocaleLabel.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    applyLanguageVariant(engine, activeVariant)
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
                } else {
                    _statusMessage.value = "Text-to-speech could not initialize on this device."
                }
            }
        } catch (_: Exception) {
            _statusMessage.value = "Text-to-speech is unavailable in this environment."
        }
    }

    private fun applyLanguageVariant(engine: TextToSpeech, variant: EnglishVariant) {
        val requestedLocale = Locale.forLanguageTag(variant.bcp47Tag)
        val res = engine.setLanguage(requestedLocale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            val usRes = engine.setLanguage(Locale.US)
            if (usRes == TextToSpeech.LANG_MISSING_DATA || usRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                _resolvedLocaleLabel.value = "Device default"
                _statusMessage.value = "English voice pack unavailable on this device."
            } else {
                _resolvedLocaleLabel.value = "${EnglishVariant.US.label} (device fallback)"
                _statusMessage.value = "${variant.label} voice unavailable on this device; playing US English fallback."
            }
        } else {
            _resolvedLocaleLabel.value = variant.label
            _statusMessage.value = null
        }
    }

    fun setEnglishVariant(variant: EnglishVariant) {
        activeVariant = variant
        tts?.let { if (_isReady.value) applyLanguageVariant(it, variant) }
    }

    fun speak(text: String, rate: Float = 0.95f, variant: EnglishVariant? = null) {
        val engine = tts
        if (engine == null || !_isReady.value) {
            _statusMessage.value = "Audio playback is not ready on this device."
            return
        }
        variant?.let {
            if (it != activeVariant) {
                activeVariant = it
                applyLanguageVariant(engine, it)
            }
        }
        engine.setSpeechRate(rate.coerceIn(0.6f, 1.4f))
        val utteranceId = UUID.randomUUID().toString()
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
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

    val isAvailable: Boolean
        get() = try {
            SpeechRecognizer.isRecognitionAvailable(context)
        } catch (_: Exception) {
            false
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
                            "Speech service needs connectivity on this device. You can type your response anytime."
                        SpeechRecognizer.ERROR_NO_MATCH -> "We didn't catch clear words. Please speak again or type below."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap mic when ready or type below."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Wait a moment and try again."
                        else -> "Speech recognition unavailable right now. Please type your response below."
                    }
                    _state.value = SpeechRecognitionState.Error(
                        message = msg,
                        serviceUnavailable = error == SpeechRecognizer.ERROR_NETWORK || error == SpeechRecognizer.ERROR_CLIENT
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
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, englishVariant.bcp47Tag)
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
