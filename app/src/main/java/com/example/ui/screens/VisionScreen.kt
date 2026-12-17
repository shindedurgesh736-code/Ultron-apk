package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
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
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.util.concurrent.Executors

@Composable
fun VisionScreen(
  onAnalyzeFrame: (base64Image: String) -> Unit,
  analysisResult: String,
  isAnalyzing: Boolean,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current

  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    )
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    hasCameraPermission = isGranted
  }

  val imageCapture = remember { ImageCapture.Builder().build() }
  val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
  val scrollState = rememberScrollState()

  // Scanning Sweep line animation
  val transition = rememberInfiniteTransition(label = "ScanSweep")
  val scanProgress by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(2400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "scanProgress"
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
      .verticalScroll(scrollState)
      .padding(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(NeonRedBright)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "OPTICAL MATRIX // VISION HUD",
          fontFamily = OrbitronFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          letterSpacing = 1.2.sp,
          color = NeonRedBright
        )
      }

      Text(
        text = if (hasCameraPermission) "OPTICAL: LIVE" else "OPTICAL: OFFLINE",
        fontFamily = ShareTechMonoFontFamily,
        fontSize = 11.sp,
        color = if (hasCameraPermission) HudCyanAccent else HudTextMuted
      )
    }

    if (!hasCameraPermission) {
      // Permission request card
      CyberCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.padding(16.dp)
        ) {
          Icon(
            imageVector = Icons.Default.CameraAlt,
            contentDescription = "Camera",
            tint = NeonRedBright,
            modifier = Modifier.size(48.dp)
          )
          Text(
            text = "OPTICAL SENSORS OFFLINE",
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = NeonRedBright
          )
          Text(
            text = "Ultron requires camera telemetry to scan real-world objects, inspect documents, decipher code on screens, and provide multimodal AI analysis.",
            fontFamily = ShareTechMonoFontFamily,
            fontSize = 12.sp,
            color = HudTextSecondary,
            lineHeight = 18.sp
          )
          CyberButton(
            text = "AUTHORIZE OPTICAL SENSORS",
            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("grant_camera_permission_button")
          )
        }
      }
    } else {
      // Camera Viewfinder Box
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(360.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color.Black)
          .border(BorderStroke(2.dp, NeonRedDeep), RoundedCornerShape(8.dp))
      ) {
        // CameraX Preview
        AndroidView(
          modifier = Modifier.fillMaxSize(),
          factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
              val cameraProvider = cameraProviderFuture.get()
              val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
              }
              val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
              try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                  lifecycleOwner,
                  cameraSelector,
                  preview,
                  imageCapture
                )
              } catch (_: Exception) {}
            }, ContextCompat.getMainExecutor(ctx))
            previewView
          }
        )

        // HUD Scanner Overlay Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          // Viewfinder Corner Brackets
          val bracketLen = 28.dp.toPx()
          val strokeW = 3.dp.toPx()
          val c = NeonRedBright

          // Top Left
          drawLine(c, Offset(16f, 16f + bracketLen), Offset(16f, 16f), strokeW, StrokeCap.Square)
          drawLine(c, Offset(16f, 16f), Offset(16f + bracketLen, 16f), strokeW, StrokeCap.Square)

          // Top Right
          drawLine(c, Offset(w - 16f - bracketLen, 16f), Offset(w - 16f, 16f), strokeW, StrokeCap.Square)
          drawLine(c, Offset(w - 16f, 16f), Offset(w - 16f, 16f + bracketLen), strokeW, StrokeCap.Square)

          // Bottom Left
          drawLine(c, Offset(16f, h - 16f - bracketLen), Offset(16f, h - 16f), strokeW, StrokeCap.Square)
          drawLine(c, Offset(16f, h - 16f), Offset(16f + bracketLen, h - 16f), strokeW, StrokeCap.Square)

          // Bottom Right
          drawLine(c, Offset(w - 16f - bracketLen, h - 16f), Offset(w - 16f, h - 16f), strokeW, StrokeCap.Square)
          drawLine(c, Offset(w - 16f, h - 16f - bracketLen), Offset(w - 16f, h - 16f), strokeW, StrokeCap.Square)

          // Center Reticle
          val cx = w / 2f
          val cy = h / 2f
          val reticleR = 30.dp.toPx()
          drawCircle(color = NeonRedDeep.copy(alpha = 0.5f), radius = reticleR, center = Offset(cx, cy))
          drawLine(NeonRedBright, Offset(cx - 12.dp.toPx(), cy), Offset(cx + 12.dp.toPx(), cy), 2.dp.toPx())
          drawLine(NeonRedBright, Offset(cx, cy - 12.dp.toPx()), Offset(cx, cy + 12.dp.toPx()), 2.dp.toPx())

          // Animated Sweep Line
          val scanY = h * scanProgress
          drawLine(
            color = NeonRedBright.copy(alpha = 0.85f),
            start = Offset(0f, scanY),
            end = Offset(w, scanY),
            strokeWidth = 2.dp.toPx()
          )
        }

        // HUD Viewfinder Telemetry
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .padding(10.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "TARGET ACQUISITION: ACTIVE",
            fontFamily = OrbitronFontFamily,
            fontSize = 9.sp,
            color = NeonRedBright
          )
          Text(
            text = "ZOOM 1.0X // 60 FPS",
            fontFamily = ShareTechMonoFontFamily,
            fontSize = 9.sp,
            color = HudCyanAccent
          )
        }
      }

      // Analyze Trigger Button
      CyberButton(
        text = if (isAnalyzing) "SCANNING AND DECODING..." else "⚡ INITIATE ULTRON VISUAL SCAN",
        enabled = !isAnalyzing,
        onClick = {
          captureAndAnalyze(context, imageCapture, cameraExecutor) { base64 ->
            onAnalyzeFrame(base64)
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("capture_analyze_button")
      )

      if (isAnalyzing) {
        Row(
          modifier = Modifier.padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            color = NeonRedBright,
            strokeWidth = 2.dp
          )
          Text(
            text = "TRANSMITTING TO GEMINI MULTIMODAL BRAIN...",
            fontFamily = ShareTechMonoFontFamily,
            fontSize = 11.sp,
            color = NeonRedBright
          )
        }
      }

      // Analysis Result Card
      if (analysisResult.isNotBlank()) {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "ULTRON OPTICAL INTELLIGENCE",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = NeonRedBright
              )
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Success",
                tint = HudCyanAccent,
                modifier = Modifier.size(16.dp)
              )
            }
            Text(
              text = analysisResult,
              fontFamily = ShareTechMonoFontFamily,
              fontSize = 13.sp,
              lineHeight = 19.sp,
              color = HudTextPrimary
            )
          }
        }
      }
    }
  }
}

private fun captureAndAnalyze(
  context: Context,
  imageCapture: ImageCapture,
  executor: java.util.concurrent.Executor,
  onImageReady: (String) -> Unit
) {
  imageCapture.takePicture(
    executor,
    object : ImageCapture.OnImageCapturedCallback() {
      override fun onCaptureSuccess(image: ImageProxy) {
        try {
          val buffer: ByteBuffer = image.planes[0].buffer
          val bytes = ByteArray(buffer.remaining())
          buffer.get(bytes)
          val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

          // Rotate to match device orientation
          val matrix = Matrix().apply {
            postRotate(image.imageInfo.rotationDegrees.toFloat())
          }
          val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

          // Scale down to maximum 1024px for fast Gemini processing
          val scaled = if (rotated.width > 1024 || rotated.height > 1024) {
            val scale = 1024f / maxOf(rotated.width, rotated.height)
            Bitmap.createScaledBitmap(rotated, (rotated.width * scale).toInt(), (rotated.height * scale).toInt(), true)
          } else {
            rotated
          }

          val outStream = ByteArrayOutputStream()
          scaled.compress(Bitmap.CompressFormat.JPEG, 80, outStream)
          val base64 = Base64.encodeToString(outStream.toByteArray(), Base64.NO_WRAP)

          ContextCompat.getMainExecutor(context).execute {
            onImageReady(base64)
          }
        } catch (_: Exception) {
          // Graceful handling
        } finally {
          image.close()
        }
      }

      override fun onError(exception: ImageCaptureException) {
        // Handle error
      }
    }
  )
}
