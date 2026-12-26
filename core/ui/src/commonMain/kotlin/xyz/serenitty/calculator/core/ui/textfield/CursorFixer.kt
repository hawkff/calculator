/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.ui.text.TextRange

internal fun TextFieldBuffer.fixTextRange(longTokens: List<String>): TextRange {
  val text = this.asCharSequence()
  return TextRange(
    text.fixCursor(selection.min, longTokens),
    text.fixCursor(selection.max, longTokens),
  )
}

/** One of the [longTokens] that ends at [pos], or the character in front of it (can be illegal). */
internal fun String.tokenAhead(pos: Int, longTokens: List<String>): String =
  longTokens.firstOrNull { startsWith(it, pos - it.length) }
    ?: substring((pos - 1).coerceAtLeast(0), pos)

/** One of the [longTokens] that starts at [pos], or the character after it. */
internal fun String.tokenAfter(pos: Int, longTokens: List<String>): String =
  longTokens.firstOrNull { startsWith(it, pos) }
    ?: substring(pos, (pos + 1).coerceAtMost(this.length))

/** The closest position that is not inside one of the [longTokens], the right one of two. */
private fun CharSequence.fixCursor(pos: Int, longTokens: List<String>): Int {
  if (pos <= 0) return 0
  if (pos >= length) return length
  // both ends of the text are legal, so there is always one on each side
  val left = (pos downTo 0).first { !isInsideToken(it, longTokens) }
  val right = (pos..length).first { !isInsideToken(it, longTokens) }
  return if (pos - left < right - pos) left else right
}

/** `123+c|os(8)` is inside a token, `123+|cos(8)` and `123+cos(|8)` are not. */
private fun CharSequence.isInsideToken(pos: Int, longTokens: List<String>): Boolean =
  longTokens.any { token ->
    (pos - token.length + 1..<pos).any { start -> startsWith(token, start) }
  }
