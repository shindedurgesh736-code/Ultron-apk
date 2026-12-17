package com.example.controller

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast

sealed class CommandActionResult {
  data class Handled(val message: String, val appOpened: String? = null) : CommandActionResult()
  object NotHandled : CommandActionResult()
}

class AndroidDeviceController(private val context: Context) {

  private var isTorchOn: Boolean = false

  fun parseAndExecuteLocalCommand(input: String): CommandActionResult {
    val text = input.trim().lowercase()

    // 1. YouTube commands
    if (text.contains("open youtube") || text.contains("youtube open") || text.contains("यूट्यूब खोलो") || text.contains("यूट्यूब चलाओ")) {
      return if (openYouTube()) {
        CommandActionResult.Handled("Accessing YouTube mainframe, Sir.", "YouTube")
      } else {
        CommandActionResult.Handled("Unable to launch YouTube on this terminal.")
      }
    }

    if (text.startsWith("play") || text.contains("youtube search") || text.contains("search on youtube") || text.contains("गाना बजाओ") || text.contains("सर्च करो यूट्यूब")) {
      val query = text
        .replace("play", "")
        .replace("on youtube", "")
        .replace("youtube search", "")
        .replace("search on youtube", "")
        .replace("गाना बजाओ", "")
        .replace("यूट्यूब पर", "")
        .trim()
      if (query.isNotEmpty()) {
        return if (playYouTube(query)) {
          CommandActionResult.Handled("Initiating YouTube playback for: $query", "YouTube")
        } else {
          CommandActionResult.Handled("Failed to dispatch YouTube query.")
        }
      }
    }

    // 2. Camera commands
    if (text.contains("open camera") || text.contains("camera open") || text.contains("कैमरा खोलो") || text.contains("take photo")) {
      return if (openCamera()) {
        CommandActionResult.Handled("Optical sensors deployed. Camera initialized.", "Camera")
      } else {
        CommandActionResult.Handled("Camera protocol inaccessible.")
      }
    }

    // 3. Dialer commands
    if (text.contains("open dialer") || text.contains("open phone") || text.contains("phone dialer") || text.contains("डायल करो") || text.contains("फोन खोलो") || text.startsWith("call ") || text.startsWith("dial ")) {
      val digits = text.filter { it.isDigit() || it == '+' }
      return if (openDialer(digits)) {
        CommandActionResult.Handled("Communication matrix connected. Dialer online.", "Phone")
      } else {
        CommandActionResult.Handled("Dialer subsystem unavailable.")
      }
    }

    // 4. Android Settings commands
    if (text.contains("open settings") || text.contains("settings open") || text.contains("सेटिंग्स खोलो") || text.contains("system settings")) {
      return if (openSettings()) {
        CommandActionResult.Handled("Accessing Android System Parameters.", "Settings")
      } else {
        CommandActionResult.Handled("Settings interface locked.")
      }
    }

    // 5. Flashlight / Torch commands
    if (text.contains("flashlight on") || text.contains("torch on") || text.contains("turn on torch") || text.contains("turn on flashlight") || text.contains("टॉर्च ऑन") || text.contains("टॉर्च चालू")) {
      val state = toggleTorch(true)
      return CommandActionResult.Handled(if (state) "High-intensity optical emitter ACTIVE." else "Flashlight hardware unavailable.")
    }

    if (text.contains("flashlight off") || text.contains("torch off") || text.contains("turn off torch") || text.contains("turn off flashlight") || text.contains("टॉर्च बंद")) {
      val state = toggleTorch(false)
      return CommandActionResult.Handled(if (state) "Optical emitter deactivated." else "Flashlight hardware unavailable.")
    }

    // 6. Generic App Opening (WhatsApp, Chrome, Maps, Calculator)
    if (text.startsWith("open ") || text.startsWith("खोलो ")) {
      val target = text.replace("open ", "").replace("खोलो ", "").trim()
      val opened = openAppByName(target)
      if (opened != null) {
        return CommandActionResult.Handled("Launching requested application: $opened", opened)
      }
    }

    return CommandActionResult.NotHandled
  }

  fun executeActionTag(actionTag: String): String {
    val tag = actionTag.trim()
    return when {
      tag == "OPEN_YOUTUBE" -> {
        openYouTube()
        "YouTube protocol launched."
      }
      tag.startsWith("PLAY_YOUTUBE") -> {
        val query = tag.substringAfter("query=").trim()
        playYouTube(query)
        "Streaming '$query' on YouTube."
      }
      tag == "OPEN_CAMERA" -> {
        openCamera()
        "Camera sensors activated."
      }
      tag.startsWith("OPEN_DIALER") -> {
        val number = tag.substringAfter("number=").trim()
        openDialer(number)
        "Dialer initialized."
      }
      tag == "OPEN_SETTINGS" -> {
        openSettings()
        "System settings opened."
      }
      tag == "TORCH_ON" -> {
        toggleTorch(true)
        "Torch ignited."
      }
      tag == "TORCH_OFF" -> {
        toggleTorch(false)
        "Torch extinguished."
      }
      tag.startsWith("OPEN_APP") -> {
        val name = tag.substringAfter("name=").trim()
        val opened = openAppByName(name)
        if (opened != null) "Launched $opened" else "Application '$name' not found."
      }
      else -> "Action verified: $actionTag"
    }
  }

  fun openYouTube(): Boolean {
    return try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      try {
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com")).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(webIntent)
        true
      } catch (_: Exception) {
        false
      }
    }
  }

  fun playYouTube(query: String): Boolean {
    val encoded = Uri.encode(query)
    return try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$encoded")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun openCamera(): Boolean {
    return try {
      val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      try {
        val fallback = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(fallback)
        true
      } catch (_: Exception) {
        false
      }
    }
  }

  fun openDialer(number: String = ""): Boolean {
    return try {
      val uri = if (number.isNotBlank()) Uri.parse("tel:$number") else Uri.parse("tel:")
      val intent = Intent(Intent.ACTION_DIAL, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun openSettings(): Boolean {
    return try {
      val intent = Intent(Settings.ACTION_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun toggleTorch(enable: Boolean): Boolean {
    return try {
      val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
      val cameraId = cameraManager?.cameraIdList?.firstOrNull { id ->
        val chars = cameraManager.getCameraCharacteristics(id)
        chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
      }
      if (cameraManager != null && cameraId != null) {
        cameraManager.setTorchMode(cameraId, enable)
        isTorchOn = enable
        true
      } else {
        false
      }
    } catch (_: Exception) {
      false
    }
  }

  fun openAppByName(name: String): String? {
    val pm = context.packageManager
    val lower = name.lowercase().trim()

    // Common package name shortcuts
    val commonMap = mapOf(
      "whatsapp" to "com.whatsapp",
      "chrome" to "com.android.chrome",
      "browser" to "com.android.chrome",
      "maps" to "com.google.android.apps.maps",
      "google maps" to "com.google.android.apps.maps",
      "gmail" to "com.google.android.gm",
      "calculator" to "com.google.android.calculator",
      "clock" to "com.google.android.deskclock",
      "photos" to "com.google.android.apps.photos",
      "play store" to "com.android.vending",
      "youtube" to "com.google.android.youtube"
    )

    val packageToLaunch = commonMap[lower]
    if (packageToLaunch != null) {
      val launchIntent = pm.getLaunchIntentForPackage(packageToLaunch)
      if (launchIntent != null) {
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        return lower.replaceFirstChar { it.uppercase() }
      }
    }

    // Dynamic search across installed apps
    try {
      val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
      for (app in apps) {
        val label = pm.getApplicationLabel(app).toString().lowercase()
        if (label.contains(lower) || lower.contains(label)) {
          val intent = pm.getLaunchIntentForPackage(app.packageName)
          if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return pm.getApplicationLabel(app).toString()
          }
        }
      }
    } catch (_: Exception) {
      // Ignore
    }

    return null
  }
}
