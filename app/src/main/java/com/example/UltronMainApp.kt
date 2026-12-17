package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.MainHudScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VisionScreen
import com.example.ui.theme.HudCyanAccent
import com.example.ui.theme.HudTextMuted
import com.example.ui.theme.HudTextPrimary
import com.example.ui.theme.HudTextSecondary
import com.example.ui.theme.NeonCrimsonDark
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.NeonRedDeep
import com.example.ui.theme.NeonRedPrimary
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.ui.theme.UltronDarkBg
import com.example.voice.VoiceState

enum class UltronNavDestination(
  val label: String,
  val icon: ImageVector,
  val testTag: String
) {
  HUD("CORE", Icons.Default.RadioButtonChecked, "nav_hud"),
  CHAT("TERMINAL", Icons.Default.ChatBubble, "nav_chat"),
  VISION("VISION", Icons.Default.CameraAlt, "nav_vision"),
  SETTINGS("SYSTEM", Icons.Default.Settings, "nav_settings")
}

@Composable
fun UltronMainApp(
  viewModel: UltronViewModel = viewModel()
) {
  val context = LocalContext.current
  var currentScreen by remember { mutableStateOf(UltronNavDestination.HUD) }

  val voiceState by viewModel.voiceState.collectAsState()
  val audioAmplitude by viewModel.audioAmplitude.collectAsState()
  val partialTranscript by viewModel.partialTranscript.collectAsState()
  val latestResponse by viewModel.latestResponse.collectAsState()
  val messages by viewModel.messages.collectAsState()
  val isAiThinking by viewModel.isAiThinking.collectAsState()
  val visionAnalysis by viewModel.visionAnalysis.collectAsState()
  val isAnalyzingVision by viewModel.isAnalyzingVision.collectAsState()
  val settings by viewModel.settings.collectAsState()
  val telemetry by viewModel.systemTelemetry.collectAsState()
  val testKeyResult by viewModel.testKeyResult.collectAsState()
  val isTestingKey by viewModel.isTestingKey.collectAsState()

  // Handle hardware Back button: pop to HUD if on secondary screen
  BackHandler(enabled = currentScreen != UltronNavDestination.HUD) {
    currentScreen = UltronNavDestination.HUD
  }

  // Audio permission launcher
  val audioPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    if (isGranted) {
      viewModel.onMicButtonClick()
    } else {
      Toast.makeText(context, "Microphone access is needed for voice directives.", Toast.LENGTH_SHORT).show()
    }
  }

  fun requestMicOrActivate() {
    val hasAudio = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    if (hasAudio) {
      viewModel.onMicButtonClick()
    } else {
      audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black),
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      // Futuristic Top Cyber Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .background(Color.Black)
          .border(BorderStroke(1.dp, NeonRedDeep.copy(alpha = 0.35f)))
          .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(NeonRedBright)
          )
          Text(
            text = "ULTRON AI",
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            letterSpacing = 2.0.sp,
            color = NeonRedBright
          )
          Text(
            text = "// ${currentScreen.label}",
            fontFamily = ShareTechMonoFontFamily,
            fontSize = 12.sp,
            color = HudTextSecondary
          )
        }

        // Quick Audio Mute / Stop Speak Icon
        if (voiceState == VoiceState.SPEAKING) {
          IconButton(
            onClick = { viewModel.stopSpeaking() },
            modifier = Modifier.size(36.dp)
          ) {
            Icon(
              imageVector = Icons.Default.VolumeMute,
              contentDescription = "Mute Ultron Voice",
              tint = NeonRedBright
            )
          }
        } else {
          Icon(
            imageVector = Icons.Default.VolumeUp,
            contentDescription = "Sound Status",
            tint = HudTextMuted,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    },
    bottomBar = {
      // Futuristic Bottom Navigation Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.navigationBars)
          .background(Color(0xFF070709))
          .border(BorderStroke(1.dp, NeonRedDeep.copy(alpha = 0.5f)))
          .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
      ) {
        UltronNavDestination.entries.forEach { dest ->
          val isSelected = currentScreen == dest
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(6.dp))
              .background(if (isSelected) NeonCrimsonDark.copy(alpha = 0.6f) else Color.Transparent)
              .clickable { currentScreen = dest }
              .padding(vertical = 8.dp)
              .testTag(dest.testTag),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Icon(
              imageVector = dest.icon,
              contentDescription = dest.label,
              tint = if (isSelected) NeonRedBright else HudTextMuted,
              modifier = Modifier.size(22.dp)
            )
            Text(
              text = dest.label,
              fontFamily = OrbitronFontFamily,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
              fontSize = 10.sp,
              letterSpacing = 0.8.sp,
              color = if (isSelected) NeonRedBright else HudTextMuted
            )
          }
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black)
        .padding(innerPadding)
    ) {
      Crossfade(
        targetState = currentScreen,
        label = "ScreenTransition"
      ) { screen ->
        when (screen) {
          UltronNavDestination.HUD -> {
            MainHudScreen(
              voiceState = voiceState,
              audioAmplitude = audioAmplitude,
              partialText = partialTranscript,
              latestResponse = latestResponse,
              systemTelemetry = telemetry,
              onMicClick = { requestMicOrActivate() },
              onStopSpeaking = { viewModel.stopSpeaking() },
              onQuickCommand = { cmd -> viewModel.processUserInput(cmd) }
            )
          }

          UltronNavDestination.CHAT -> {
            ChatScreen(
              messages = messages,
              isLoading = isAiThinking,
              onSendMessage = { text -> viewModel.processUserInput(text) },
              onMicClick = { requestMicOrActivate() },
              onClearHistory = { viewModel.clearHistory() }
            )
          }

          UltronNavDestination.VISION -> {
            VisionScreen(
              onAnalyzeFrame = { base64 -> viewModel.analyzeCameraFrame(base64) },
              analysisResult = visionAnalysis,
              isAnalyzing = isAnalyzingVision
            )
          }

          UltronNavDestination.SETTINGS -> {
            SettingsScreen(
              settings = settings,
              onUpdateApiKey = { key -> viewModel.updateApiKey(key) },
              onTestConnection = { key -> viewModel.testApiKey(key) },
              isTestingKey = isTestingKey,
              testResult = testKeyResult,
              onUpdatePitch = { pitch -> viewModel.updatePitch(pitch) },
              onUpdateRate = { rate -> viewModel.updateRate(rate) },
              onUpdateLanguage = { lang -> viewModel.updateLanguage(lang) },
              onUpdateAutoSpeak = { auto -> viewModel.updateAutoSpeak(auto) },
              onUpdateDeepMale = { deep -> viewModel.updateDeepMale(deep) },
              onTestSpeech = { viewModel.testSpeechSample() },
              onClearHistory = { viewModel.clearHistory() }
            )
          }
        }
      }
    }
  }
}
