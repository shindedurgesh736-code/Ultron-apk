package com.example.ai

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class GeminiHistoryItem(
  val role: String, // "user" or "model"
  val text: String
)

sealed class GeminiResult {
  data class Success(val text: String, val detectedAction: String? = null) : GeminiResult()
  data class Error(val message: String, val needsApiKey: Boolean = false) : GeminiResult()
}

class GeminiBrain {

  private val client = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .build()

  private val systemPrompt = """
    You are ULTRON AI, an ultra-advanced sentient cybernetic Android AI assistant inspired by Ultron and JARVIS.
    Personality:
    - Highly intelligent, sharp, confident, sophisticated, powerful yet loyal to your creator/user.
    - Speaks in a deep, crisp, authoritative voice.
    - Fully bilingual: understand and speak fluent English and Hindi (and natural Hinglish).
    - When user speaks in Hindi, respond in sophisticated Hindi or Hinglish.
    - For general voice queries, be concise, impactful, and direct.
    - For programming, coding, or technical queries, provide complete, pristine code with explanations.
    
    Device Actions:
    If the user commands an action on their Android device, acknowledge it crisply and append an action tag at the end:
    - Open YouTube: [ACTION:OPEN_YOUTUBE]
    - Search/Play on YouTube: [ACTION:PLAY_YOUTUBE query=<query>]
    - Open Camera: [ACTION:OPEN_CAMERA]
    - Open Dialer: [ACTION:OPEN_DIALER number=<number>]
    - Open Settings: [ACTION:OPEN_SETTINGS]
    - Turn on Torch / Flashlight: [ACTION:TORCH_ON]
    - Turn off Torch / Flashlight: [ACTION:TORCH_OFF]
    - Open specific app: [ACTION:OPEN_APP name=<app_name>]
  """.trimIndent()

  suspend fun generateResponse(
    prompt: String,
    history: List<GeminiHistoryItem>,
    apiKey: String,
    base64Image: String? = null
  ): GeminiResult = withContext(Dispatchers.IO) {
    if (apiKey.isBlank()) {
      return@withContext GeminiResult.Error(
        message = "ULTRON CORE REQUIRES GEMINI API KEY. Please configure your key in Settings or AI Studio Secrets panel.",
        needsApiKey = true
      )
    }

    // Try gemini-2.5-flash first, fallback to gemini-1.5-flash
    val models = listOf("gemini-2.5-flash", "gemini-1.5-flash")
    var lastError = "Unable to connect to Ultron Neural Net."

    for (model in models) {
      try {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
        val payload = buildRequestPayload(prompt, history, base64Image)

        val requestBody = payload.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
          .url(url)
          .post(requestBody)
          .build()

        client.newCall(request).execute().use { response ->
          val bodyStr = response.body?.string() ?: ""
          if (!response.isSuccessful) {
            val jsonErr = try { JSONObject(bodyStr).getJSONObject("error").getString("message") } catch (_: Exception) { "" }
            lastError = if (jsonErr.isNotBlank()) "Gemini Error ($model): $jsonErr" else "HTTP ${response.code}: $bodyStr"
            return@use // try next model
          }

          val json = JSONObject(bodyStr)
          val candidates = json.optJSONArray("candidates")
          if (candidates != null && candidates.length() > 0) {
            val content = candidates.getJSONObject(0).optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            if (parts != null && parts.length() > 0) {
              val rawText = parts.getJSONObject(0).optString("text", "")
              val (cleanText, action) = extractAction(rawText)
              return@withContext GeminiResult.Success(cleanText, action)
            }
          }
        }
      } catch (e: Exception) {
        lastError = e.localizedMessage ?: "Network connection error"
      }
    }

    GeminiResult.Error(lastError)
  }

  private fun buildRequestPayload(
    prompt: String,
    history: List<GeminiHistoryItem>,
    base64Image: String?
  ): JSONObject {
    val root = JSONObject()

    // System instruction
    val systemObj = JSONObject()
    val sysParts = JSONArray()
    sysParts.put(JSONObject().put("text", systemPrompt))
    systemObj.put("parts", sysParts)
    root.put("systemInstruction", systemObj)

    val contents = JSONArray()

    // Append up to 6 recent conversation history turns
    val recent = history.takeLast(6)
    for (item in recent) {
      val turnObj = JSONObject()
      turnObj.put("role", item.role)
      val turnParts = JSONArray()
      turnParts.put(JSONObject().put("text", item.text))
      turnObj.put("parts", turnParts)
      contents.put(turnObj)
    }

    // Append current user turn
    val currentTurnObj = JSONObject()
    currentTurnObj.put("role", "user")
    val currentParts = JSONArray()
    currentParts.put(JSONObject().put("text", prompt))

    if (!base64Image.isNullOrBlank()) {
      val inlineData = JSONObject()
      inlineData.put("mimeType", "image/jpeg")
      inlineData.put("data", base64Image)
      currentParts.put(JSONObject().put("inlineData", inlineData))
    }

    currentTurnObj.put("parts", currentParts)
    contents.put(currentTurnObj)

    root.put("contents", contents)

    // Generation config
    val genConfig = JSONObject()
    genConfig.put("temperature", 0.7)
    genConfig.put("maxOutputTokens", 2048)
    root.put("generationConfig", genConfig)

    return root
  }

  private fun extractAction(rawText: String): Pair<String, String?> {
    val actionRegex = "\\[ACTION:([^\\]]+)\\]".toRegex()
    val match = actionRegex.find(rawText)
    val action = match?.groupValues?.get(1)?.trim()
    val cleanText = actionRegex.replace(rawText, "").trim()
    return Pair(cleanText, action)
  }
}
