package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessage
import com.example.data.CodeSnippet
import com.example.data.MessageSender
import com.example.ui.components.CyberCard
import com.example.ui.theme.HudCyanAccent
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

@Composable
fun ChatScreen(
  messages: List<ChatMessage>,
  isLoading: Boolean,
  onSendMessage: (String) -> Unit,
  onMicClick: () -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var textInput by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  // Auto-scroll to bottom on new messages
  LaunchedEffect(messages.size, isLoading) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
      .padding(horizontal = 14.dp, vertical = 8.dp)
  ) {
    // Top Terminal Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 6.dp),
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
          text = "CYBER TERMINAL // CHAT",
          fontFamily = OrbitronFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          letterSpacing = 1.2.sp,
          color = NeonRedBright
        )
      }

      if (messages.isNotEmpty()) {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(UltronDarkBg)
            .clickable { onClearHistory() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Clear Chat",
            tint = HudTextMuted,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "CLEAR",
            fontFamily = ShareTechMonoFontFamily,
            fontSize = 11.sp,
            color = HudTextMuted
          )
        }
      }
    }

    // Message List
    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      if (messages.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 40.dp),
            contentAlignment = Alignment.Center
          ) {
            CyberCard(modifier = Modifier.fillMaxWidth(0.9f)) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Text(
                  text = "ULTRON NEURAL CHAT ONLINE",
                  fontFamily = OrbitronFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = NeonRedBright
                )
                Text(
                  text = "Ask complex questions, generate code in Python/Kotlin/C++, control mobile applications, or speak in Hindi and English.",
                  fontFamily = ShareTechMonoFontFamily,
                  fontSize = 12.sp,
                  color = HudTextSecondary,
                  lineHeight = 18.sp
                )
              }
            }
          }
        }
      }

      items(messages, key = { it.id }) { msg ->
        ChatMessageItem(
          message = msg,
          onCopyCode = { code ->
            copyToClipboard(context, code)
          }
        )
      }

      if (isLoading) {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              color = NeonRedBright,
              strokeWidth = 2.dp
            )
            Text(
              text = "ULTRON COMPUTING RESPONSE...",
              fontFamily = ShareTechMonoFontFamily,
              fontSize = 12.sp,
              color = NeonRedBright
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Input Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .background(UltronDarkBg)
        .border(BorderStroke(1.dp, NeonRedDeep), RoundedCornerShape(8.dp))
        .padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedTextField(
        value = textInput,
        onValueChange = { textInput = it },
        modifier = Modifier
          .weight(1f)
          .testTag("chat_input_field"),
        placeholder = {
          Text(
            text = "Command Ultron / Type message...",
            fontFamily = ShareTechMonoFontFamily,
            fontSize = 13.sp,
            color = HudTextMuted
          )
        },
        colors = OutlinedTextFieldDefaults.colors(
          focusedTextColor = HudTextPrimary,
          unfocusedTextColor = HudTextPrimary,
          focusedBorderColor = Color.Transparent,
          unfocusedBorderColor = Color.Transparent,
          cursorColor = NeonRedBright
        ),
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(
          onSend = {
            if (textInput.isNotBlank()) {
              onSendMessage(textInput)
              textInput = ""
            }
          }
        ),
        maxLines = 4
      )

      // Mic Voice Trigger
      IconButton(
        onClick = onMicClick,
        modifier = Modifier.size(40.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Mic,
          contentDescription = "Voice Input",
          tint = NeonRedBright
        )
      }

      // Send Button
      IconButton(
        onClick = {
          if (textInput.isNotBlank()) {
            onSendMessage(textInput)
            textInput = ""
          }
        },
        enabled = textInput.isNotBlank(),
        modifier = Modifier
          .size(40.dp)
          .testTag("chat_send_button")
      ) {
        Icon(
          imageVector = Icons.Default.Send,
          contentDescription = "Send Message",
          tint = if (textInput.isNotBlank()) NeonRedBright else HudTextMuted
        )
      }
    }
  }
}

@Composable
private fun ChatMessageItem(
  message: ChatMessage,
  onCopyCode: (String) -> Unit
) {
  val isUser = message.sender == MessageSender.USER

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
  ) {
    // Sender Tag
    Text(
      text = if (isUser) "OPERATOR" else "ULTRON CORE",
      fontFamily = OrbitronFontFamily,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      color = if (isUser) HudCyanAccent else NeonRedBright,
      modifier = Modifier.padding(bottom = 2.dp, start = 4.dp, end = 4.dp)
    )

    // Message Bubble
    Box(
      modifier = Modifier
        .fillMaxWidth(if (isUser) 0.85f else 0.95f)
        .clip(RoundedCornerShape(8.dp))
        .background(if (isUser) NeonCrimsonDark.copy(alpha = 0.5f) else UltronCardBg)
        .border(
          BorderStroke(
            1.dp,
            if (isUser) NeonRedBright.copy(alpha = 0.7f) else NeonRedDeep.copy(alpha = 0.5f)
          ),
          RoundedCornerShape(8.dp)
        )
        .padding(12.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Text Content
        Text(
          text = message.content,
          fontFamily = ShareTechMonoFontFamily,
          fontSize = 14.sp,
          lineHeight = 20.sp,
          color = HudTextPrimary
        )

        // Action Executed Tag
        if (!message.actionResult.isNullOrBlank()) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(NeonCrimsonDark)
              .border(BorderStroke(1.dp, NeonRedBright), RoundedCornerShape(4.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = "⚡ ACTION: ${message.actionResult}",
              fontFamily = OrbitronFontFamily,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = NeonRedBright
            )
          }
        }

        // Code Snippets
        if (message.codeSnippets.isNotEmpty()) {
          for (snippet in message.codeSnippets) {
            CodeBlockCard(snippet = snippet, onCopy = onCopyCode)
          }
        }
      }
    }
  }
}

@Composable
private fun CodeBlockCard(
  snippet: CodeSnippet,
  onCopy: (String) -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(6.dp))
      .background(Color(0xFF070709))
      .border(BorderStroke(1.dp, Color(0xFF2B1218)), RoundedCornerShape(6.dp))
  ) {
    // Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color(0xFF13090C))
        .padding(horizontal = 10.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = snippet.language.uppercase(),
        fontFamily = OrbitronFontFamily,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = NeonRedBright
      )
      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(4.dp))
          .background(Color.Black)
          .clickable { onCopy(snippet.code) }
          .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.ContentCopy,
          contentDescription = "Copy Code",
          tint = HudCyanAccent,
          modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "COPY",
          fontFamily = ShareTechMonoFontFamily,
          fontSize = 10.sp,
          color = HudCyanAccent
        )
      }
    }

    // Code Body
    Text(
      text = snippet.code,
      fontFamily = ShareTechMonoFontFamily,
      fontSize = 12.sp,
      lineHeight = 17.sp,
      color = Color(0xFFE0E0E0),
      modifier = Modifier.padding(10.dp)
    )
  }
}

private fun copyToClipboard(context: Context, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  val clip = ClipData.newPlainText("Ultron Code", text)
  clipboard?.setPrimaryClip(clip)
  Toast.makeText(context, "Code copied to clipboard", Toast.LENGTH_SHORT).show()
}
