package com.example.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class VoiceTeacherController(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var recognizer: SpeechRecognizer? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError: StateFlow<String?> = _voiceError.asStateFlow()

    private var lastSpokenText: String = ""
    private var lastSpokenLang: AppLanguage = AppLanguage.EN

    init {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                        _isPaused.value = false
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        _isPaused.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        _isPaused.value = false
                    }
                })
            }
        }
    }

    fun isSpeechRecognitionAvailable(): Boolean =
        runCatching { SpeechRecognizer.isRecognitionAvailable(appContext) }.getOrDefault(false)

    fun startListening(language: AppLanguage, onResult: (String) -> Unit) {
        _voiceError.value = null
        if (!isSpeechRecognitionAvailable()) {
            _voiceError.value = if (language == AppLanguage.HI) {
                "इस डिवाइस पर वॉइस इनपुट उपलब्ध नहीं है। कृपया टाइप करके प्रश्न पूछें।"
            } else {
                "Speech recognition is unavailable on this device. Please type your question."
            }
            return
        }
        stopListening()
        runCatching {
            recognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _isListening.value = true
                    }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        _isListening.value = false
                    }
                    override fun onError(error: Int) {
                        _isListening.value = false
                        _voiceError.value = if (language == AppLanguage.HI) {
                            "आवाज़ समझ नहीं आई। कृपया पुनः प्रयास करें या टाइप करें।"
                        } else {
                            "Could not capture speech clearly. Please try again or type instead."
                        }
                    }
                    override fun onResults(results: Bundle?) {
                        _isListening.value = false
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull().orEmpty().trim()
                        if (text.isNotEmpty()) onResult(text)
                    }
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
            val localeTag = if (language == AppLanguage.HI) "hi-IN" else "en-IN"
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            }
            recognizer?.startListening(intent)
        }.onFailure {
            _isListening.value = false
            _voiceError.value = if (language == AppLanguage.HI) {
                "माइक्रोफ़ोन शुरू नहीं हो सका। टेक्स्ट विकल्प का उपयोग करें।"
            } else {
                "Could not start voice input. Please use text input."
            }
        }
    }

    fun stopListening() {
        runCatching {
            recognizer?.stopListening()
            recognizer?.destroy()
        }
        recognizer = null
        _isListening.value = false
    }

    fun speak(text: String, language: AppLanguage) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        if (!ttsReady) {
            _voiceError.value = if (language == AppLanguage.HI) {
                "टेक्स्ट-टू-स्पीच अभी तैयार नहीं है।"
            } else {
                "Text-to-speech engine is not ready on this device."
            }
            return
        }
        lastSpokenText = clean
        lastSpokenLang = language
        val locale = if (language == AppLanguage.HI) Locale.forLanguageTag("hi-IN") else Locale.forLanguageTag("en-IN")
        runCatching {
            tts?.language = locale
            tts?.speak(clean.take(2500), TextToSpeech.QUEUE_FLUSH, null, "smgyan_tts_${System.currentTimeMillis()}")
            _isSpeaking.value = true
            _isPaused.value = false
        }
    }

    fun pauseSpeech() {
        if (_isSpeaking.value) {
            runCatching { tts?.stop() }
            _isSpeaking.value = false
            _isPaused.value = true
        }
    }

    fun resumeSpeech() {
        if (_isPaused.value && lastSpokenText.isNotEmpty()) {
            speak(lastSpokenText, lastSpokenLang)
        }
    }

    fun stopSpeech() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
        _isPaused.value = false
    }

    fun clearError() {
        _voiceError.value = null
    }

    fun release() {
        stopListening()
        stopSpeech()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
