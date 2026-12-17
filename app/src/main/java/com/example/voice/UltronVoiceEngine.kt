package com.example.voice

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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

enum class VoiceState {
  STANDBY,
  LISTENING,
  PROCESSING,
  SPEAKING,
  ERROR
}

class UltronVoiceEngine(
  private val context: Context,
  private val onSpeechRecognized: (String) -> Unit
) : RecognitionListener, TextToSpeech.OnInitListener {

  private val mainHandler = Handler(Looper.getMainLooper())
  private val scope = CoroutineScope(Dispatchers.Main + Job())

  private var speechRecognizer: SpeechRecognizer? = null
  private var textToSpeech: TextToSpeech? = null
  private var isTtsReady = false

  private val _voiceState = MutableStateFlow(VoiceState.STANDBY)
  val voiceState: StateFlow<VoiceState> = _voiceState.asStateFlow()

  private val _audioAmplitude = MutableStateFlow(0f)
  val audioAmplitude: StateFlow<Float> = _audioAmplitude.asStateFlow()

  private val _recognizedPartialText = MutableStateFlow("")
  val recognizedPartialText: StateFlow<String> = _recognizedPartialText.asStateFlow()

  // Voice modulation parameters
  var pitch: Float = 0.70f // Deep male pitch
  var speechRate: Float = 0.95f
  var languageCode: String = "en-US"
  var autoSpeakEnabled: Boolean = true

  private var waveSimulationJob: Job? = null

  init {
    initSpeechRecognizer()
    textToSpeech = TextToSpeech(context.applicationContext, this)
  }

  private fun initSpeechRecognizer() {
    mainHandler.post {
      try {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
          speechRecognizer?.destroy()
          speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(this@UltronVoiceEngine)
          }
        }
      } catch (_: Exception) {
        // Handle gracefully
      }
    }
  }

  fun startListening(langOverride: String? = null) {
    stopSpeaking()
    val targetLang = langOverride ?: languageCode
    mainHandler.post {
      try {
        if (speechRecognizer == null) {
          initSpeechRecognizer()
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
          putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
          putExtra(RecognizerIntent.EXTRA_LANGUAGE, targetLang)
          putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, targetLang)
          putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
          putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        _recognizedPartialText.value = ""
        _voiceState.value = VoiceState.LISTENING
        speechRecognizer?.startListening(intent)
      } catch (_: Exception) {
        _voiceState.value = VoiceState.ERROR
      }
    }
  }

  fun stopListening() {
    mainHandler.post {
      try {
        speechRecognizer?.stopListening()
      } catch (_: Exception) {}
      if (_voiceState.value == VoiceState.LISTENING) {
        _voiceState.value = VoiceState.PROCESSING
      }
    }
  }

  fun speak(text: String, onFinished: (() -> Unit)? = null) {
    if (!autoSpeakEnabled || text.isBlank() || !isTtsReady) {
      onFinished?.invoke()
      return
    }

    // Clean markdown stars, code blocks, or URLs from spoken output for crisp voice
    val cleanText = text
      .replace(Regex("```[\\s\\S]*?```"), "Code module received. Displayed on cyber terminal.")
      .replace(Regex("`[^`]*`"), "")
      .replace(Regex("[*#_>~]"), "")
      .replace(Regex("https?://\\S+"), "web link")
      .trim()

    if (cleanText.isBlank()) {
      onFinished?.invoke()
      return
    }

    mainHandler.post {
      try {
        val tts = textToSpeech ?: return@post
        tts.setPitch(pitch)
        tts.setSpeechRate(speechRate)

        val locale = if (languageCode.startsWith("hi", ignoreCase = true)) {
          Locale("hi", "IN")
        } else {
          Locale.US
        }
        tts.language = locale

        // Apply deep male voice tone
        val utteranceId = "ULTRON_${System.currentTimeMillis()}"
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
          override fun onStart(id: String?) {
            _voiceState.value = VoiceState.SPEAKING
            startSpeakingWaveSimulation()
          }

          override fun onDone(id: String?) {
            stopSpeakingWaveSimulation()
            _voiceState.value = VoiceState.STANDBY
            _audioAmplitude.value = 0f
            onFinished?.invoke()
          }

          @Deprecated("Deprecated in Java")
          override fun onError(id: String?) {
            stopSpeakingWaveSimulation()
            _voiceState.value = VoiceState.STANDBY
            _audioAmplitude.value = 0f
            onFinished?.invoke()
          }
        })

        tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
      } catch (_: Exception) {
        _voiceState.value = VoiceState.STANDBY
        onFinished?.invoke()
      }
    }
  }

  fun stopSpeaking() {
    mainHandler.post {
      try {
        textToSpeech?.stop()
      } catch (_: Exception) {}
      stopSpeakingWaveSimulation()
      if (_voiceState.value == VoiceState.SPEAKING) {
        _voiceState.value = VoiceState.STANDBY
      }
      _audioAmplitude.value = 0f
    }
  }

  private fun startSpeakingWaveSimulation() {
    stopSpeakingWaveSimulation()
    waveSimulationJob = scope.launch {
      while (isActive && _voiceState.value == VoiceState.SPEAKING) {
        _audioAmplitude.value = Random.nextFloat() * 0.8f + 0.2f
        delay(80)
      }
    }
  }

  private fun stopSpeakingWaveSimulation() {
    waveSimulationJob?.cancel()
    waveSimulationJob = null
  }

  override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
      isTtsReady = true
      textToSpeech?.let { tts ->
        tts.setPitch(pitch)
        tts.setSpeechRate(speechRate)
        tts.language = Locale.US
      }
    }
  }

  // SpeechRecognizer Callbacks
  override fun onReadyForSpeech(params: Bundle?) {
    _voiceState.value = VoiceState.LISTENING
  }

  override fun onBeginningOfSpeech() {
    _voiceState.value = VoiceState.LISTENING
  }

  override fun onRmsChanged(rmsdB: Float) {
    if (_voiceState.value == VoiceState.LISTENING) {
      // Normalize rmsdB (-2 to 10) to 0.0 - 1.0 range
      val norm = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
      _audioAmplitude.value = norm
    }
  }

  override fun onBufferReceived(buffer: ByteArray?) {}

  override fun onEndOfSpeech() {
    _voiceState.value = VoiceState.PROCESSING
    _audioAmplitude.value = 0f
  }

  override fun onError(error: Int) {
    _voiceState.value = VoiceState.STANDBY
    _audioAmplitude.value = 0f
  }

  override fun onResults(results: Bundle?) {
    _voiceState.value = VoiceState.PROCESSING
    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
    val text = matches?.firstOrNull() ?: ""
    if (text.isNotBlank()) {
      onSpeechRecognized(text)
    } else {
      _voiceState.value = VoiceState.STANDBY
    }
  }

  override fun onPartialResults(partialResults: Bundle?) {
    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
    val text = matches?.firstOrNull() ?: ""
    if (text.isNotBlank()) {
      _recognizedPartialText.value = text
    }
  }

  override fun onEvent(eventType: Int, params: Bundle?) {}

  fun release() {
    mainHandler.post {
      try {
        speechRecognizer?.destroy()
        speechRecognizer = null
      } catch (_: Exception) {}
      try {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
      } catch (_: Exception) {}
    }
  }
}
