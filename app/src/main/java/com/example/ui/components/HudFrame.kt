package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HudAmberAlert
import com.example.ui.theme.HudCyanAccent
import com.example.ui.theme.HudSuccessGreen
import com.example.ui.theme.HudTextPrimary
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

@Composable
fun HudStatusBadge(
  voiceState: VoiceState,
  modifier: Modifier = Modifier
) {
  val (label, dotColor, pulseSpeed) = when (voiceState) {
    VoiceState.LISTENING -> Triple("VOICE MATRIX: LISTENING", NeonRedBright, 500)
    VoiceState.PROCESSING -> Triple("NEURAL NET: PROCESSING", HudCyanAccent, 400)
    VoiceState.SPEAKING -> Triple("ULTRON: TRANSMITTING", NeonRedGlow, 300)
    VoiceState.ERROR -> Triple("STATUS: RETRYING", HudAmberAlert, 800)
    VoiceState.STANDBY -> Triple("SYSTEM: ARMED & READY", HudSuccessGreen, 1600)
  }

  val transition = rememberInfiniteTransition(label = "BadgeBlink")
  val alpha by transition.animateFloat(
    initialValue = 0.35f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(pulseSpeed, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "dotAlpha"
  )

  Row(
    modifier = modifier
      .clip(RoundedCornerShape(4.dp))
      .background(UltronDarkBg)
      .border(BorderStroke(1.dp, NeonRedDeep.copy(alpha = 0.5f)), RoundedCornerShape(4.dp))
      .padding(horizontal = 10.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(dotColor.copy(alpha = alpha))
    )
    Text(
      text = label,
      fontFamily = OrbitronFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 11.sp,
      letterSpacing = 1.2.sp,
      color = dotColor
    )
  }
}

@Composable
fun CyberCard(
  modifier: Modifier = Modifier,
  borderColor: Color = NeonRedDeep,
  backgroundColor: Color = UltronCardBg,
  bracketSize: Dp = 10.dp,
  content: @Composable BoxScope.() -> Unit
) {
  Box(
    modifier = modifier
      .background(backgroundColor, RoundedCornerShape(6.dp))
      .border(BorderStroke(1.dp, borderColor.copy(alpha = 0.45f)), RoundedCornerShape(6.dp))
      .drawBehind {
        val bSize = bracketSize.toPx()
        val strokeW = 2.dp.toPx()
        val c = NeonRedBright

        // Top-Left corner bracket
        drawLine(c, Offset(0f, bSize), Offset(0f, 0f), strokeW, StrokeCap.Square)
        drawLine(c, Offset(0f, 0f), Offset(bSize, 0f), strokeW, StrokeCap.Square)

        // Top-Right corner bracket
        drawLine(c, Offset(size.width - bSize, 0f), Offset(size.width, 0f), strokeW, StrokeCap.Square)
        drawLine(c, Offset(size.width, 0f), Offset(size.width, bSize), strokeW, StrokeCap.Square)

        // Bottom-Left corner bracket
        drawLine(c, Offset(0f, size.height - bSize), Offset(0f, size.height), strokeW, StrokeCap.Square)
        drawLine(c, Offset(0f, size.height), Offset(bSize, size.height), strokeW, StrokeCap.Square)

        // Bottom-Right corner bracket
        drawLine(c, Offset(size.width - bSize, size.height), Offset(size.width, size.height), strokeW, StrokeCap.Square)
        drawLine(c, Offset(size.width, size.height - bSize), Offset(size.width, size.height), strokeW, StrokeCap.Square)
      }
      .padding(12.dp)
  ) {
    content()
  }
}

@Composable
fun CyberButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isPrimary: Boolean = true,
  enabled: Boolean = true
) {
  val bgBrush = if (isPrimary) {
    Brush.horizontalGradient(listOf(NeonRedDeep, NeonRedPrimary))
  } else {
    Brush.horizontalGradient(listOf(NeonCrimsonDark, UltronCardBg))
  }

  val border = if (isPrimary) {
    BorderStroke(1.dp, NeonRedBright)
  } else {
    BorderStroke(1.dp, NeonRedDeep.copy(alpha = 0.6f))
  }

  Box(
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(4.dp))
      .background(if (enabled) bgBrush else Brush.linearGradient(listOf(Color.DarkGray, Color.Black)))
      .border(border, RoundedCornerShape(4.dp))
      .clickable(
        enabled = enabled,
        onClick = onClick
      )
      .padding(horizontal = 16.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text,
      fontFamily = OrbitronFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      letterSpacing = 1.0.sp,
      color = if (enabled) HudTextPrimary else Color.Gray
    )
  }
}
