/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.text.TextRange
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.Token

fun compareTextStates(expected: String, input: String, action: (TextFieldState) -> Unit = {}) {
  val expectedState = textState(expected)
  val actualState = textState(input).apply(action)
  assertEquals(expectedState.text, actualState.text)
  assertEquals(expectedState.selection, actualState.selection)
}

/** Use [] for selection */
internal fun textState(text: String): TextFieldState =
  TextFieldState(
    initialText = textStateInitialText(text),
    initialSelection = textStateInitialSelection(text),
  )

/** Use [] for selection */
internal fun textStateInitialText(text: String): String =
  text
    .replace("[", "")
    .replace("]", "")
    .replace("-", Token.Minus.symbol)
    .replace("/", Token.Divide.symbol)
    .replace("*", Token.Multiply.symbol)

/** Use [] for selection */
internal fun textStateInitialSelection(text: String): TextRange {
  val selectionStart = text.indexOf("[")
  val selectionEnd = text.indexOf("]") - 1
  if (selectionStart < 0) throw Exception("forgot selectionStart")
  if (selectionEnd < 0) throw Exception("forgot selectionEnd")

  return TextRange(selectionStart, selectionEnd)
}

internal fun assertOutputTransformation(
  outputTransformation: OutputTransformation,
  expected: String,
  input: String,
) =
  with(outputTransformation) {
    val expectedTextState = textState(expected)
    // Start with clean state since all states are always originally empty
    // Transformation will skip processing tokens if it doesn't notice text changes
    val actualTextState = TextFieldState()
    actualTextState.edit {
      append(textStateInitialText(input))
      selection = textStateInitialSelection(input)
      this.transformOutput()
    }

    assertEquals(expectedTextState.text, actualTextState.text)
    assertEquals(expectedTextState.selection, actualTextState.selection)
  }
