package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonCrimsonDark
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.NeonRedGlow
import com.example.ui.theme.NeonRedPrimary
import com.example.voice.VoiceState
import kotlin.math.sin

@Composable
fun SoundWaveVisualizer(
  modifier: Modifier = Modifier,
  voiceState: VoiceState = VoiceState.STANDBY,
  audioAmplitude: Float = 0f,
  heightDp: Dp = 48.dp
) {
  val transition = rememberInfiniteTransition(label = "SoundWaveAnimation")
  val wavePhase by transition.animateFloat(
    initialValue = 0f,
    targetValue = (2 * Math.PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "wavePhase"
  )

  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(heightDp)
  ) {
    val width = size.width
    val height = size.height
    val centerY = height / 2f

    val isActive = voiceState == VoiceState.SPEAKING || voiceState == VoiceState.LISTENING
    val ampMultiplier = if (isActive) {
      (0.35f + audioAmplitude * 0.65f).coerceIn(0.2f, 1.0f)
    } else {
      0.08f // idle subtle cyber hum
    }

    // 1. Draw glowing background grid lines
    drawLine(
      color = NeonCrimsonDark.copy(alpha = 0.4f),
      start = Offset(0f, centerY),
      end = Offset(width, centerY),
      strokeWidth = 1.dp.toPx()
    )

    // 2. Draw 24 Vertical Spectrum Bars
    val barCount = 28
    val barSpacing = width / barCount
    for (i in 0 until barCount) {
      val x = i * barSpacing + barSpacing / 2f
      val normPos = (i.toFloat() / barCount) * Math.PI
      // Center peaked bell curve
      val bell = sin(normPos).toFloat().coerceAtLeast(0.1f)
      val dynamicH = (sin(wavePhase + i * 0.45f).toFloat() * 0.5f + 0.5f) * height * 0.85f * ampMultiplier * bell
      val halfH = (dynamicH / 2f).coerceAtLeast(2.dp.toPx())

      val barColor = if (isActive) {
        if (i % 2 == 0) NeonRedBright else NeonRedPrimary
      } else {
        NeonRedDeep(0.4f)
      }

      drawLine(
        brush = Brush.verticalGradient(
          colors = listOf(NeonRedGlow, barColor, NeonCrimsonDark),
          startY = centerY - halfH,
          endY = centerY + halfH
        ),
        start = Offset(x, centerY - halfH),
        end = Offset(x, centerY + halfH),
        strokeWidth = 2.5.dp.toPx(),
        cap = StrokeCap.Round
      )
    }

    // 3. Draw Continuous Glowing Oscilloscope Wave Line
    val wavePath = Path()
    val step = 4f
    var px = 0f
    var first = true
    while (px <= width) {
      val norm = px / width
      val envelope = sin(norm * Math.PI).toFloat() // zero at ends, 1 in center
      val y = centerY + sin(norm * 14.0 + wavePhase).toFloat() * (height * 0.38f) * ampMultiplier * envelope

      if (first) {
        wavePath.moveTo(px, y)
        first = false
      } else {
        wavePath.lineTo(px, y)
      }
      px += step
    }

    drawPath(
      path = wavePath,
      color = if (isActive) NeonRedBright else NeonRedPrimary.copy(alpha = 0.6f),
      style = Stroke(
        width = if (isActive) 2.dp.toPx() else 1.2.dp.toPx(),
        cap = StrokeCap.Round
      )
    )
  }
}

private fun NeonRedDeep(alpha: Float): Color = NeonRedPrimary.copy(alpha = alpha)
