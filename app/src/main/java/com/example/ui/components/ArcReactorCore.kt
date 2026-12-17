package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonCrimsonDark
import com.example.ui.theme.NeonRedBright
import com.example.ui.theme.NeonRedDeep
import com.example.ui.theme.NeonRedGlow
import com.example.ui.theme.NeonRedPrimary
import com.example.voice.VoiceState
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcReactorCore(
  modifier: Modifier = Modifier,
  sizeDp: Dp = 260.dp,
  voiceState: VoiceState = VoiceState.STANDBY,
  audioAmplitude: Float = 0f
) {
  val infiniteTransition = rememberInfiniteTransition(label = "ArcReactorRotation")

  // Outer ring clockwise rotation
  val outerRotation by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 18000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "outerRotation"
  )

  // Middle ring counter-clockwise rotation
  val innerRotation by infiniteTransition.animateFloat(
    initialValue = 360f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 12000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "innerRotation"
  )

  // Core breathing pulse
  val corePulse by infiniteTransition.animateFloat(
    initialValue = 0.88f,
    targetValue = 1.08f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1800, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "corePulse"
  )

  // Fast flicker pulse for speaking/listening
  val activeFlicker by infiniteTransition.animateFloat(
    initialValue = 0.95f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 400, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "activeFlicker"
  )

  val dynamicScale = when (voiceState) {
    VoiceState.SPEAKING, VoiceState.LISTENING -> (activeFlicker + audioAmplitude * 0.35f).coerceIn(0.9f, 1.45f)
    VoiceState.PROCESSING -> activeFlicker
    else -> corePulse
  }

  Box(
    modifier = modifier.size(sizeDp),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val radius = size.minDimension / 2f - 12.dp.toPx()

      // 1. Outermost Glowing Ambient Aura
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            NeonRedBright.copy(alpha = if (voiceState == VoiceState.SPEAKING || voiceState == VoiceState.LISTENING) 0.38f else 0.18f),
            NeonCrimsonDark.copy(alpha = 0.10f),
            Color.Transparent
          ),
          center = center,
          radius = radius * 1.15f
        ),
        radius = radius * 1.15f,
        center = center
      )

      // 2. Layer 1: Outermost HUD Degree Markings Ring (Rotating)
      rotate(outerRotation, pivot = center) {
        drawOuterHudRing(center, radius)
      }

      // 3. Layer 2: Counter-Rotating Mechanical Ring with Nodes
      rotate(innerRotation, pivot = center) {
        drawMiddleGearRing(center, radius * 0.78f)
      }

      // 4. Layer 3: Cybernetic Radial Conduits
      rotate(outerRotation * 0.5f, pivot = center) {
        drawRadialConduits(center, radius * 0.55f, radius * 0.72f)
      }

      // 5. Layer 4: Inner Core Rings & Reactive Wave Spikes
      drawInnerCoreRings(center, radius * 0.50f, dynamicScale, voiceState)

      // 6. Central Molten Reactor Core (Pulsing Energy Orb)
      drawCentralReactorOrb(center, radius * 0.36f * dynamicScale, voiceState)
    }
  }
}

private fun DrawScope.drawOuterHudRing(center: Offset, radius: Float) {
  // Dashed segmented ring
  drawCircle(
    color = NeonRedDeep.copy(alpha = 0.6f),
    radius = radius,
    center = center,
    style = Stroke(
      width = 2.dp.toPx(),
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f, 32f, 12f), 0f)
    )
  )

  // 12 Outer perimeter tick nodes
  for (i in 0 until 12) {
    val angle = Math.toRadians((i * 30.0))
    val startX = center.x + (radius - 8.dp.toPx()) * cos(angle).toFloat()
    val startY = center.y + (radius - 8.dp.toPx()) * sin(angle).toFloat()
    val endX = center.x + radius * cos(angle).toFloat()
    val endY = center.y + radius * sin(angle).toFloat()

    val tickColor = if (i % 3 == 0) NeonRedBright else NeonRedDeep
    val tickWidth = if (i % 3 == 0) 3.dp.toPx() else 1.5.dp.toPx()

    drawLine(
      color = tickColor,
      start = Offset(startX, startY),
      end = Offset(endX, endY),
      strokeWidth = tickWidth,
      cap = StrokeCap.Round
    )
  }

  // 4 Primary Cardinal Triangles / Chevrons
  for (i in 0 until 4) {
    val angle = Math.toRadians((i * 90.0))
    val nodeX = center.x + radius * cos(angle).toFloat()
    val nodeY = center.y + radius * sin(angle).toFloat()
    drawCircle(
      color = NeonRedBright,
      radius = 3.5.dp.toPx(),
      center = Offset(nodeX, nodeY)
    )
  }
}

private fun DrawScope.drawMiddleGearRing(center: Offset, radius: Float) {
  // Segmented dual arcs
  drawArc(
    color = NeonRedPrimary,
    startAngle = 15f,
    sweepAngle = 60f,
    useCenter = false,
    topLeft = Offset(center.x - radius, center.y - radius),
    size = Size(radius * 2f, radius * 2f),
    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
  )

  drawArc(
    color = NeonRedPrimary,
    startAngle = 105f,
    sweepAngle = 60f,
    useCenter = false,
    topLeft = Offset(center.x - radius, center.y - radius),
    size = Size(radius * 2f, radius * 2f),
    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
  )

  drawArc(
    color = NeonRedPrimary,
    startAngle = 195f,
    sweepAngle = 60f,
    useCenter = false,
    topLeft = Offset(center.x - radius, center.y - radius),
    size = Size(radius * 2f, radius * 2f),
    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
  )

  drawArc(
    color = NeonRedPrimary,
    startAngle = 285f,
    sweepAngle = 60f,
    useCenter = false,
    topLeft = Offset(center.x - radius, center.y - radius),
    size = Size(radius * 2f, radius * 2f),
    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
  )

  // Mechanical Node Dots
  for (i in 0 until 8) {
    val angle = Math.toRadians((i * 45.0 + 22.5))
    val nx = center.x + radius * cos(angle).toFloat()
    val ny = center.y + radius * sin(angle).toFloat()
    drawCircle(
      color = NeonRedGlow,
      radius = 2.5.dp.toPx(),
      center = Offset(nx, ny)
    )
  }
}

private fun DrawScope.drawRadialConduits(center: Offset, innerR: Float, outerR: Float) {
  for (i in 0 until 16) {
    val angle = Math.toRadians((i * 22.5))
    val x1 = center.x + innerR * cos(angle).toFloat()
    val y1 = center.y + innerR * sin(angle).toFloat()
    val x2 = center.x + outerR * cos(angle).toFloat()
    val y2 = center.y + outerR * sin(angle).toFloat()

    val alpha = if (i % 2 == 0) 0.65f else 0.30f
    drawLine(
      color = NeonRedPrimary.copy(alpha = alpha),
      start = Offset(x1, y1),
      end = Offset(x2, y2),
      strokeWidth = 1.5.dp.toPx()
    )
  }
}

private fun DrawScope.drawInnerCoreRings(
  center: Offset,
  radius: Float,
  dynamicScale: Float,
  voiceState: VoiceState
) {
  val scaledR = radius * dynamicScale
  drawCircle(
    color = NeonRedBright.copy(alpha = 0.8f),
    radius = scaledR,
    center = center,
    style = Stroke(
      width = 2.5.dp.toPx(),
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
    )
  )

  // Fine inner accent ring
  drawCircle(
    color = NeonRedGlow.copy(alpha = 0.5f),
    radius = scaledR * 0.82f,
    center = center,
    style = Stroke(width = 1.dp.toPx())
  )
}

private fun DrawScope.drawCentralReactorOrb(
  center: Offset,
  radius: Float,
  voiceState: VoiceState
) {
  val coreColors = when (voiceState) {
    VoiceState.SPEAKING -> listOf(Color.White, NeonRedGlow, NeonRedPrimary, NeonCrimsonDark)
    VoiceState.LISTENING -> listOf(Color.White, NeonRedBright, NeonRedPrimary, Color.Black)
    VoiceState.PROCESSING -> listOf(NeonRedGlow, NeonRedBright, NeonCrimsonDark, Color.Black)
    else -> listOf(NeonRedGlow, NeonRedPrimary, NeonCrimsonDark, Color.Black)
  }

  // Radial plasma core
  drawCircle(
    brush = Brush.radialGradient(
      colors = coreColors,
      center = center,
      radius = radius
    ),
    radius = radius,
    center = center
  )

  // Inner hexagonal / triangular reactor aperture
  val triPath = Path()
  val triR = radius * 0.45f
  for (i in 0 until 3) {
    val a = Math.toRadians((i * 120.0 - 90.0))
    val px = center.x + triR * cos(a).toFloat()
    val py = center.y + triR * sin(a).toFloat()
    if (i == 0) triPath.moveTo(px, py) else triPath.lineTo(px, py)
  }
  triPath.close()

  drawPath(
    path = triPath,
    color = Color.White.copy(alpha = 0.85f),
    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
  )

  // Pinpoint bright center spark
  drawCircle(
    color = Color.White,
    radius = 3.dp.toPx(),
    center = center
  )
}
