package com.example

import com.example.data.ChatMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UltronUnitTest {

  @Test
  fun testCodeSnippetExtraction() {
    val markdown = """
      Here is the Python algorithm you requested:
      ```python
      def binary_search(arr, target):
          left, right = 0, len(arr) - 1
          while left <= right:
              mid = (left + right) // 2
              if arr[mid] == target:
                  return mid
              elif arr[mid] < target:
                  left = mid + 1
              else:
                  right = mid - 1
          return -1
      ```
      All systems optimal.
    """.trimIndent()

    val snippets = ChatMessage.parseCodeSnippets(markdown)
    assertEquals(1, snippets.size)
    assertEquals("python", snippets[0].language)
    assertTrue(snippets[0].code.contains("def binary_search"))
  }

  @Test
  fun testMultipleCodeSnippets() {
    val markdown = """
      ```kotlin
      val ultron = "Sentient"
      ```
      And here is C++:
      ```cpp
      #include <iostream>
      ```
    """.trimIndent()

    val snippets = ChatMessage.parseCodeSnippets(markdown)
    assertEquals(2, snippets.size)
    assertEquals("kotlin", snippets[0].language)
    assertEquals("cpp", snippets[1].language)
  }
}
