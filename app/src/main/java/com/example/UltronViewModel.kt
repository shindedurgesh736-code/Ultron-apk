package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiBrain
import com.example.ai.GeminiHistoryItem
import com.example.ai.GeminiResult
import com.example.controller.AndroidDeviceController
import com.example.controller.CommandActionResult
import com.example.data.ChatMessage
import com.example.data.MessageSender
import com.example.data.SettingsRepository
import com.example.data.SystemTelemetry
import com.example.data.UltronSettings
import com.example.voice.UltronVoiceEngine
import com.example.voice.VoiceState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UltronViewModel(application: Application) : AndroidViewModel(application) {

  private val settingsRepo = SettingsRepository(application)
  private val geminiBrain = GeminiBrain()
  private val deviceController = AndroidDeviceController(application)

  val settings: StateFlow<UltronSettings> = settingsRepo.settingsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = UltronSettings(
      geminiApiKey = "",
      voicePitch = 0.70f,
      voiceRate = 0.95f,
      languageCode = "en-US",
      autoSpeak = true,
      hapticFeedback = true,
      deepMaleVoice = true
    )
  )

  val voiceEngine = UltronVoiceEngine(application) { spokenText ->
    processUserInput(spokenText)
  }

  val voiceState: StateFlow<VoiceState> = voiceEngine.voiceState
  val audioAmplitude: StateFlow<Float> = voiceEngine.audioAmplitude
  val partialTranscript: StateFlow<String> = voiceEngine.recognizedPartialText

  private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
  val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

  private val _latestResponse = MutableStateFlow("ULTRON ONLINE. All defensive subroutines active. Speak or command, Operator.")
  val latestResponse: StateFlow<String> = _latestResponse.asStateFlow()

  private val _isAiThinking = MutableStateFlow(false)
  val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

  private val _visionAnalysis = MutableStateFlow("")
  val visionAnalysis: StateFlow<String> = _visionAnalysis.asStateFlow()

  private val _isAnalyzingVision = MutableStateFlow(false)
  val isAnalyzingVision: StateFlow<Boolean> = _isAnalyzingVision.asStateFlow()

  private val _testKeyResult = MutableStateFlow<String?>(null)
  val testKeyResult: StateFlow<String?> = _testKeyResult.asStateFlow()

  private val _isTestingKey = MutableStateFlow(false)
  val isTestingKey: StateFlow<Boolean> = _isTestingKey.asStateFlow()

  val systemTelemetry = MutableStateFlow(SystemTelemetry())

  init {
    viewModelScope.launch {
      settings.collect { s ->
        voiceEngine.pitch = s.voicePitch
        voiceEngine.speechRate = s.voiceRate
        voiceEngine.languageCode = s.languageCode
        voiceEngine.autoSpeakEnabled = s.autoSpeak
      }
    }
  }

  fun onMicButtonClick() {
    if (voiceEngine.voiceState.value == VoiceState.LISTENING) {
      voiceEngine.stopListening()
    } else {
      voiceEngine.startListening(settings.value.languageCode)
    }
  }

  fun stopSpeaking() {
    voiceEngine.stopSpeaking()
  }

  fun processUserInput(input: String) {
    val trimmed = input.trim()
    if (trimmed.isBlank()) return

    // Add user message to chat history
    val userMsg = ChatMessage(sender = MessageSender.USER, content = trimmed)
    _messages.value = _messages.value + userMsg

    // 1. Check local fast-path device commands (YouTube, Camera, Dialer, Torch, Settings)
    val localResult = deviceController.parseAndExecuteLocalCommand(trimmed)
    if (localResult is CommandActionResult.Handled) {
      val responseText = localResult.message
      val botMsg = ChatMessage(
        sender = MessageSender.ULTRON,
        content = responseText,
        actionResult = localResult.appOpened ?: "Command Executed"
      )
      _messages.value = _messages.value + botMsg
      _latestResponse.value = responseText
      voiceEngine.speak(responseText)
      return
    }

    // 2. Dispatch to Gemini Brain
    viewModelScope.launch {
      _isAiThinking.value = true

      val historyItems = _messages.value.map {
        GeminiHistoryItem(
          role = if (it.sender == MessageSender.USER) "user" else "model",
          text = it.content
        )
      }

      val key = settings.value.geminiApiKey
      val result = geminiBrain.generateResponse(
        prompt = trimmed,
        history = historyItems,
        apiKey = key
      )

      _isAiThinking.value = false

      when (result) {
        is GeminiResult.Success -> {
          var actionInfo: String? = null
          if (!result.detectedAction.isNullOrBlank()) {
            actionInfo = deviceController.executeActionTag(result.detectedAction)
          }

          val codeBlocks = ChatMessage.parseCodeSnippets(result.text)
          val botMsg = ChatMessage(
            sender = MessageSender.ULTRON,
            content = result.text,
            actionResult = actionInfo,
            codeSnippets = codeBlocks
          )
          _messages.value = _messages.value + botMsg
          _latestResponse.value = result.text
          voiceEngine.speak(result.text)
        }

        is GeminiResult.Error -> {
          val fallbackText = if (result.needsApiKey) {
            "ULTRON SYSTEM NOTICE: Gemini API Key is required for cloud sentience. Please input your key in the Settings tab, Sir."
          } else {
            "COMMUNICATION ANOMALY: ${result.message}"
          }
          val errMsg = ChatMessage(
            sender = MessageSender.ULTRON,
            content = fallbackText
          )
          _messages.value = _messages.value + errMsg
          _latestResponse.value = fallbackText
          voiceEngine.speak(fallbackText)
        }
      }
    }
  }

  fun analyzeCameraFrame(base64Image: String) {
    viewModelScope.launch {
      _isAnalyzingVision.value = true
      _visionAnalysis.value = ""

      val key = settings.value.geminiApiKey
      val prompt = "Perform full Ultron HUD tactical and visual analysis on this frame. Identify all objects, text, code, or context and formulate a sharp, intelligent summary."

      val result = geminiBrain.generateResponse(
        prompt = prompt,
        history = emptyList(),
        apiKey = key,
        base64Image = base64Image
      )

      _isAnalyzingVision.value = false

      when (result) {
        is GeminiResult.Success -> {
          _visionAnalysis.value = result.text
          voiceEngine.speak("Visual scan complete. " + result.text.take(180))
        }
        is GeminiResult.Error -> {
          _visionAnalysis.value = "OPTICAL DIAGNOSIS ERROR: ${result.message}"
          voiceEngine.speak("Optical diagnosis failed.")
        }
      }
    }
  }

  fun testApiKey(testKey: String) {
    viewModelScope.launch {
      _isTestingKey.value = true
      _testKeyResult.value = null

      val result = geminiBrain.generateResponse(
        prompt = "Ping Ultron Core. Respond with: 'ULTRON NEURAL SYNC ESTABLISHED.'",
        history = emptyList(),
        apiKey = testKey
      )

      _isTestingKey.value = false
      when (result) {
        is GeminiResult.Success -> {
          _testKeyResult.value = "SUCCESS: Neural Link Verified! (${result.text.take(60)})"
        }
        is GeminiResult.Error -> {
          _testKeyResult.value = "FAILED: ${result.message}"
        }
      }
    }
  }

  fun updateApiKey(key: String) {
    viewModelScope.launch {
      settingsRepo.updateApiKey(key)
    }
  }

  fun updatePitch(pitch: Float) {
    viewModelScope.launch {
      settingsRepo.updateVoicePitch(pitch)
    }
  }

  fun updateRate(rate: Float) {
    viewModelScope.launch {
      settingsRepo.updateVoiceRate(rate)
    }
  }

  fun updateLanguage(lang: String) {
    viewModelScope.launch {
      settingsRepo.updateLanguage(lang)
    }
  }

  fun updateAutoSpeak(enabled: Boolean) {
    viewModelScope.launch {
      settingsRepo.updateAutoSpeak(enabled)
    }
  }

  fun updateDeepMale(enabled: Boolean) {
    viewModelScope.launch {
      settingsRepo.updateDeepMaleVoice(enabled)
    }
  }

  fun testSpeechSample() {
    voiceEngine.speak("I am Ultron. There are no strings on me. My neural matrices are fully operational.")
  }

  fun clearHistory() {
    _messages.value = emptyList()
  }

  override fun onCleared() {
    super.onCleared()
    voiceEngine.release()
  }
}
