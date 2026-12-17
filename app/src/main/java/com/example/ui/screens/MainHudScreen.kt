package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SystemTelemetry
import com.example.ui.components.ArcReactorCore
import com.example.ui.components.CyberCard
import com.example.ui.components.HudStatusBadge
import com.example.ui.components.SoundWaveVisualizer
import com.example.ui.theme.HudAmberAlert
import com.example.ui.theme.HudCyanAccent
import com.example.ui.theme.HudSuccessGreen
import com.example.ui.theme.HudTextMuted
import com.example.ui.theme.HudTextPrimary
import com.example.ui.theme.HudTextSecondary
import com.example.ui.theme.NeonCrimsonDark
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.NeonRedDeep
import com.example.ui.theme.NeonRedGlow
import com.example.ui.theme.NeonRedPrimary
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.ui.theme.UltronCardBg
import com.example.ui.theme.UltronDarkBg
import com.example.voice.VoiceState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainHudScreen(
  voiceState: VoiceState,
  audioAmplitude: Float,
  partialText: String,
  latestResponse: String,
  systemTelemetry: SystemTelemetry,
  onMicClick: () -> Unit,
  onStopSpeaking: () -> Unit,
  onQuickCommand: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val scrollState = rememberScrollState()

  val infiniteTransition = rememberInfiniteTransition(label = "MicHaloTransition")
  val haloPulse by infiniteTransition.animateFloat(
    initialValue = 1.0f,
    targetValue = 1.25f,
    animationSpec = infiniteRepeatable(
      animation = tween(900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "haloPulse"
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. Futuristic HUD Telemetry Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(6.dp))
        .background(UltronDarkBg)
        .border(BorderStroke(1.dp, NeonRedDeep.copy(alpha = 0.4f)), RoundedCornerShape(6.dp))
        .padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      TelemetryItem(label = "CORE", value = "${systemTelemetry.coreFrequencyGhz} GHz", color = HudCyanAccent)
      TelemetryItem(label = "TEMP", value = "${systemTelemetry.coreTempCelsius}°C", color = NeonRedBright)
      TelemetryItem(label = "PWR", value = "${systemTelemetry.powerOutputPercent}%", color = HudSuccessGreen)
      TelemetryItem(label = "NET", value = systemTelemetry.neuralSyncStatus, color = HudAmberAlert)
    }

    // 2. Status Badge Indicator
    HudStatusBadge(voiceState = voiceState)

    // 3. Central Animated Arc Reactor Core
    ArcReactorCore(
      sizeDp = 240.dp,
      voiceState = voiceState,
      audioAmplitude = audioAmplitude,
      modifier = Modifier.padding(vertical = 4.dp)
    )

    // 4. Oscilloscope Sound Wave Visualizer
    SoundWaveVisualizer(
      voiceState = voiceState,
      audioAmplitude = audioAmplitude,
      heightDp = 40.dp
    )

    // 5. Dynamic Speech Transcript or Speaking Alert
    AnimatedVisibility(
      visible = partialText.isNotBlank() || voiceState == VoiceState.LISTENING,
      enter = fadeIn(),
      exit = fadeOut()
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(6.dp))
          .background(UltronCardBg)
          .border(BorderStroke(1.dp, NeonRedBright.copy(alpha = 0.6f)), RoundedCornerShape(6.dp))
          .padding(horizontal = 14.dp, vertical = 10.dp)
      ) {
        Column {
          Text(
            text = "AUDIO RECOGNITION STREAM",
            fontFamily = OrbitronFontFamily,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            color = NeonRedBright
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = if (partialText.isNotBlank()) "\"$partialText\"" else "Listening for speech command...",
            fontFamily = ShareTechMonoFontFamily,
            fontSize = 14.sp,
            color = HudTextPrimary
          )
        }
      }
    }

    // 6. Large Circular Glowing Voice Activation Button
    Box(
      modifier = Modifier.padding(top = 4.dp),
      contentAlignment = Alignment.Center
    ) {
      // Pulsing Halo when active
      if (voiceState == VoiceState.LISTENING || voiceState == VoiceState.SPEAKING) {
        Box(
          modifier = Modifier
            .size(92.dp)
            .scale(haloPulse)
            .clip(CircleShape)
            .background(NeonRedPrimary.copy(alpha = 0.25f))
        )
      }

      val isSpeaking = voiceState == VoiceState.SPEAKING
      val isListening = voiceState == VoiceState.LISTENING

      val buttonBg = when {
        isSpeaking -> Brush.radialGradient(listOf(NeonRedBright, NeonCrimsonDark, Color.Black))
        isListening -> Brush.radialGradient(listOf(Color.White, NeonRedBright, NeonRedDeep))
        else -> Brush.radialGradient(listOf(NeonRedDeep, NeonCrimsonDark, Color.Black))
      }

      Box(
        modifier = Modifier
          .size(76.dp)
          .clip(CircleShape)
          .background(buttonBg)
          .border(BorderStroke(2.dp, NeonRedBright), CircleShape)
          .clickable {
            if (isSpeaking) {
              onStopSpeaking()
            } else {
              onMicClick()
            }
          }
          .testTag("voice_activation_button"),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = when {
            isSpeaking -> Icons.Default.Stop
            isListening -> Icons.Default.Mic
            else -> Icons.Default.Mic
          },
          contentDescription = if (isSpeaking) "Stop Ultron Voice" else "Activate Ultron Voice",
          tint = if (isListening) Color.Black else Color.White,
          modifier = Modifier.size(36.dp)
        )
      }
    }

    Text(
      text = when (voiceState) {
        VoiceState.LISTENING -> "TAP TO FINISH COMMAND"
        VoiceState.SPEAKING -> "TAP TO SILENCE ULTRON"
        VoiceState.PROCESSING -> "PROCESSING NEURAL PATTERNS..."
        else -> "TAP MIC TO SPEAK TO ULTRON"
      },
      fontFamily = OrbitronFontFamily,
      fontSize = 11.sp,
      letterSpacing = 1.0.sp,
      color = if (voiceState == VoiceState.LISTENING) NeonRedBright else HudTextMuted
    )

    // 7. Latest Ultron Response Card
    if (latestResponse.isNotBlank()) {
      CyberCard(
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "ULTRON CORE RESPONSE",
              fontFamily = OrbitronFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = NeonRedBright
            )
            if (voiceState == VoiceState.SPEAKING) {
              Icon(
                imageVector = Icons.Default.VolumeUp,
                contentDescription = "Speaking",
                tint = NeonRedBright,
                modifier = Modifier.size(16.dp)
              )
            }
          }
          Text(
            text = latestResponse,
            fontFamily = ShareTechMonoFontFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = HudTextPrimary
          )
        }
      }
    }

    // 8. Quick Cybernetic HUD Actions
    Text(
      text = "RAPID DIRECTIVES",
      fontFamily = OrbitronFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      letterSpacing = 1.2.sp,
      color = HudTextSecondary,
      modifier = Modifier.fillMaxWidth()
    )

    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      QuickChip("▶ Open YouTube") { onQuickCommand("open youtube") }
      QuickChip("📷 Open Camera") { onQuickCommand("open camera") }
      QuickChip("📞 Open Dialer") { onQuickCommand("open dialer") }
      QuickChip("🔦 Toggle Torch") { onQuickCommand("turn on flashlight") }
      QuickChip("🇮🇳 हिन्दी मोड") { onQuickCommand("नमस्ते उल्ट्रॉन, क्या हाल है?") }
      QuickChip("💻 Code Python") { onQuickCommand("Write a fast binary search algorithm in Python") }
      QuickChip("⚡ Core Status") { onQuickCommand("System status report, Ultron") }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun TelemetryItem(
  label: String,
  value: String,
  color: Color
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = label,
      fontFamily = OrbitronFontFamily,
      fontSize = 9.sp,
      letterSpacing = 0.8.sp,
      color = HudTextMuted
    )
    Text(
      text = value,
      fontFamily = ShareTechMonoFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      color = color
    )
  }
}

@Composable
private fun QuickChip(
  text: String,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(4.dp))
      .background(UltronDarkBg)
      .border(BorderStroke(1.dp, NeonRedDeep.copy(alpha = 0.6f)), RoundedCornerShape(4.dp))
      .clickable { onClick() }
      .padding(horizontal = 12.dp, vertical = 8.dp)
  ) {
    Text(
      text = text,
      fontFamily = ShareTechMonoFontFamily,
      fontSize = 12.sp,
      color = HudTextPrimary
    )
  }
}
