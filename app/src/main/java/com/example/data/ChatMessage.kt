package com.example.data

import java.util.UUID

enum class MessageSender {
  USER,
  ULTRON,
  SYSTEM
}

data class CodeSnippet(
  val language: String,
  val code: String
)

data class ChatMessage(
  val id: String = UUID.randomUUID().toString(),
  val sender: MessageSender,
  val content: String,
  val timestamp: Long = System.currentTimeMillis(),
  val actionResult: String? = null,
  val codeSnippets: List<CodeSnippet> = emptyList()
) {
  companion object {
    fun parseCodeSnippets(text: String): List<CodeSnippet> {
      val regex = "```([a-zA-Z0-9_-]*)\\s*\\n?([\\s\\S]*?)```".toRegex()
      val list = mutableListOf<CodeSnippet>()
      val matches = regex.findAll(text)
      for (match in matches) {
        val lang = match.groupValues[1].ifBlank { "code" }
        val code = match.groupValues[2].trim()
        if (code.isNotEmpty()) {
          list.add(CodeSnippet(lang, code))
        }
      }
      return list
    }
  }
}
