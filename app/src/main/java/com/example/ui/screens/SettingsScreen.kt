package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UltronSettings
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.theme.HudAmberAlert
import com.example.ui.theme.HudCyanAccent
import com.example.ui.theme.HudSuccessGreen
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

@Composable
fun SettingsScreen(
  settings: UltronSettings,
  onUpdateApiKey: (String) -> Unit,
  onTestConnection: (apiKey: String) -> Unit,
  isTestingKey: Boolean,
  testResult: String?,
  onUpdatePitch: (Float) -> Unit,
  onUpdateRate: (Float) -> Unit,
  onUpdateLanguage: (String) -> Unit,
  onUpdateAutoSpeak: (Boolean) -> Unit,
  onUpdateDeepMale: (Boolean) -> Unit,
  onTestSpeech: () -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val scrollState = rememberScrollState()

  var inputKey by remember(settings.geminiApiKey) { mutableStateOf(settings.geminiApiKey) }
  var isKeyVisible by remember { mutableStateOf(false) }

  var currentPitch by remember(settings.voicePitch) { mutableFloatStateOf(settings.voicePitch) }
  var currentRate by remember(settings.voiceRate) { mutableFloatStateOf(settings.voiceRate) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
      .verticalScroll(scrollState)
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(NeonRedBright)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "SYSTEM PARAMETERS // SETTINGS",
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        letterSpacing = 1.2.sp,
        color = NeonRedBright
      )
    }

    // 1. Gemini AI API Key Card
    CyberCard(modifier = Modifier.fillMaxWidth()) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(Icons.Default.Key, contentDescription = null, tint = NeonRedBright, modifier = Modifier.size(16.dp))
            Text(
              text = "GEMINI AI BRAIN KEY",
              fontFamily = OrbitronFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = NeonRedBright
            )
          }

          if (settings.geminiApiKey.isNotBlank()) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF003314))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = "CONFIGURED",
                fontFamily = ShareTechMonoFontFamily,
                fontSize = 10.sp,
                color = HudSuccessGreen
              )
            }
          }
        }

        Text(
          text = "Enter your Google Gemini API key to activate Ultron's full sentience, multi-turn conversational memory, coding engine, and visual intelligence.",
          fontFamily = ShareTechMonoFontFamily,
          fontSize = 12.sp,
          color = HudTextSecondary,
          lineHeight = 16.sp
        )

        OutlinedTextField(
          value = inputKey,
          onValueChange = { inputKey = it },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("api_key_input"),
          placeholder = {
            Text(
              text = "Paste AIzaSy... key here",
              fontFamily = ShareTechMonoFontFamily,
              fontSize = 12.sp,
              color = HudTextMuted
            )
          },
          visualTransformation = if (isKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { isKeyVisible = !isKeyVisible }) {
              Icon(
                imageVector = if (isKeyVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                contentDescription = "Toggle visibility",
                tint = NeonRedBright
              )
            }
          },
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = HudTextPrimary,
            unfocusedTextColor = HudTextPrimary,
            focusedBorderColor = NeonRedBright,
            unfocusedBorderColor = NeonRedDeep,
            cursorColor = NeonRedBright
          ),
          singleLine = true
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          CyberButton(
            text = "SAVE KEY",
            onClick = {
              onUpdateApiKey(inputKey)
              Toast.makeText(context, "API Key updated", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
              .weight(1f)
              .testTag("save_api_key_button")
          )

          CyberButton(
            text = if (isTestingKey) "TESTING..." else "TEST LINK",
            isPrimary = false,
            enabled = !isTestingKey && inputKey.isNotBlank(),
            onClick = { onTestConnection(inputKey) },
            modifier = Modifier
              .weight(1f)
              .testTag("test_api_key_button")
          )
        }

        if (testResult != null) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(4.dp))
              .background(UltronDarkBg)
              .border(BorderStroke(1.dp, if (testResult.startsWith("SUCCESS")) HudSuccessGreen else HudAmberAlert), RoundedCornerShape(4.dp))
              .padding(8.dp)
          ) {
            Text(
              text = testResult,
              fontFamily = ShareTechMonoFontFamily,
              fontSize = 11.sp,
              color = if (testResult.startsWith("SUCCESS")) HudSuccessGreen else HudAmberAlert
            )
          }
        }
      }
    }

    // 2. Voice & Deep Male Baritone Settings
    CyberCard(modifier = Modifier.fillMaxWidth()) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = NeonRedBright, modifier = Modifier.size(16.dp))
            Text(
              text = "VOICE ENGINE & SYNTHESIS",
              fontFamily = OrbitronFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = NeonRedBright
            )
          }

          CyberButton(
            text = "SAMPLE",
            isPrimary = false,
            onClick = onTestSpeech,
            modifier = Modifier.height(36.dp)
          )
        }

        // Deep Male Voice Switch
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Deep Male Voice (Ultron / JARVIS)",
              fontFamily = OrbitronFontFamily,
              fontSize = 12.sp,
              color = HudTextPrimary
            )
            Text(
              text = "Resonates low frequency baritone modulation",
              fontFamily = ShareTechMonoFontFamily,
              fontSize = 11.sp,
              color = HudTextMuted
            )
          }
          Switch(
            checked = settings.deepMaleVoice,
            onCheckedChange = { onUpdateDeepMale(it) },
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = NeonRedBright,
              uncheckedThumbColor = Color.Gray,
              uncheckedTrackColor = Color.DarkGray
            )
          )
        }

        // Pitch Slider
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "VOICE PITCH: ${String.format("%.2f", currentPitch)}x",
              fontFamily = ShareTechMonoFontFamily,
              fontSize = 11.sp,
              color = HudTextSecondary
            )
            Text(
              text = if (currentPitch < 0.75f) "ULTRA DEEP BARITONE" else "NORMAL TONE",
              fontFamily = ShareTechMonoFontFamily,
              fontSize = 10.sp,
              color = NeonRedBright
            )
          }
          Slider(
            value = currentPitch,
            onValueChange = {
              currentPitch = it
              onUpdatePitch(it)
            },
            valueRange = 0.50f..1.50f,
            colors = SliderDefaults.colors(
              thumbColor = NeonRedBright,
              activeTrackColor = NeonRedBright,
              inactiveTrackColor = NeonCrimsonDark
            )
          )
        }

        // Speech Rate Slider
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "SPEECH TEMPO: ${String.format("%.2f", currentRate)}x",
              fontFamily = ShareTechMonoFontFamily,
              fontSize = 11.sp,
              color = HudTextSecondary
            )
          }
          Slider(
            value = currentRate,
            onValueChange = {
              currentRate = it
              onUpdateRate(it)
            },
            valueRange = 0.70f..1.40f,
            colors = SliderDefaults.colors(
              thumbColor = NeonRedBright,
              activeTrackColor = NeonRedBright,
              inactiveTrackColor = NeonCrimsonDark
            )
          )
        }

        // Auto-Speak Switch
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Auto-Speak Ultron Responses",
            fontFamily = ShareTechMonoFontFamily,
            fontSize = 13.sp,
            color = HudTextPrimary
          )
          Switch(
            checked = settings.autoSpeak,
            onCheckedChange = { onUpdateAutoSpeak(it) },
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = NeonRedBright,
              uncheckedThumbColor = Color.Gray,
              uncheckedTrackColor = Color.DarkGray
            )
          )
        }
      }
    }

    // 3. Language Matrix Card
    CyberCard(modifier = Modifier.fillMaxWidth()) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "LANGUAGE PROTOCOL",
          fontFamily = OrbitronFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = NeonRedBright
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          LanguageChip("English (US)", "en-US", settings.languageCode == "en-US") { onUpdateLanguage("en-US") }
          LanguageChip("English (India)", "en-IN", settings.languageCode == "en-IN") { onUpdateLanguage("en-IN") }
          LanguageChip("हिन्दी (Hindi)", "hi-IN", settings.languageCode == "hi-IN") { onUpdateLanguage("hi-IN") }
        }
      }
    }

    // 4. Memory & History Management
    CyberCard(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "PURGE SESSION MEMORY",
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = NeonRedBright
          )
          Text(
            text = "Erase conversation history from local buffer",
            fontFamily = ShareTechMonoFontFamily,
            fontSize = 11.sp,
            color = HudTextMuted
          )
        }
        CyberButton(
          text = "PURGE",
          isPrimary = false,
          onClick = {
            onClearHistory()
            Toast.makeText(context, "Ultron session memory purged", Toast.LENGTH_SHORT).show()
          }
        )
      }
    }

    // 5. Diagnostics Readout
    CyberCard(modifier = Modifier.fillMaxWidth()) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "SYSTEM ARCHITECTURE & FIRMWARE",
          fontFamily = OrbitronFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          color = HudCyanAccent
        )
        Text(text = "• AI Engine: Gemini Multimodal & Neural Flash", fontFamily = ShareTechMonoFontFamily, fontSize = 11.sp, color = HudTextSecondary)
        Text(text = "• Voice: Dual SpeechRecognizer & Deep Pitch TTS", fontFamily = ShareTechMonoFontFamily, fontSize = 11.sp, color = HudTextSecondary)
        Text(text = "• Device Control: Android Intent Execution Matrix", fontFamily = ShareTechMonoFontFamily, fontSize = 11.sp, color = HudTextSecondary)
        Text(text = "• Build: ULTRON-SENTINEL v2.4 (Android Compose)", fontFamily = ShareTechMonoFontFamily, fontSize = 11.sp, color = HudTextSecondary)
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun LanguageChip(
  label: String,
  code: String,
  selected: Boolean,
  onSelect: () -> Unit
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(4.dp))
      .background(if (selected) NeonCrimsonDark else UltronDarkBg)
      .border(
        BorderStroke(1.dp, if (selected) NeonRedBright else NeonRedDeep.copy(alpha = 0.5f)),
        RoundedCornerShape(4.dp)
      )
      .clickable { onSelect() }
      .padding(horizontal = 10.dp, vertical = 8.dp)
  ) {
    Text(
      text = label,
      fontFamily = ShareTechMonoFontFamily,
      fontSize = 11.sp,
      color = if (selected) NeonRedBright else HudTextSecondary
    )
  }
}
