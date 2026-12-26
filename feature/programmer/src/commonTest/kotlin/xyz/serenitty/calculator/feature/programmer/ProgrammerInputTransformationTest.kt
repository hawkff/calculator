/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.programmer

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.text.TextRange
import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.Token

class ProgrammerInputTransformationTest {
  @Test
  fun programmerInputTransformation_test() {
    // expected, input; [] is the cursor
    listOf(
        "[]" to "[]",
        // grouping symbols go away
        "1234567[]" to "1 234 567[]",
        // ugly tokens become proper symbols
        "1−2[]" to "1-2[]",
        "1−2[]" to "1–2[]",
        "1−2[]" to "1—2[]",
        "1÷2[]" to "1/2[]",
        "1×2[]" to "1*2[]",
        "1×2[]" to "1•2[]",
        // hex digits are uppercase
        "1A2B[]" to "1a2b[]",
        "ABCDEF[]" to "abcDef[]",
        // legal input stays
        "1[]234" to "1[]234",
        "ABCDEF[]" to "ABCDEF[]",
        "1+2−3×4÷5[]" to "1+2−3×4÷5[]",
        "(1+2)[]" to "(1+2)[]",
        "not1[]" to "not1[]",
        // anything else goes away
        "123[]" to "123g[]",
        "123[]" to "123G[]",
        "123[]" to "123<>[]",
        "123E[]" to "123text[]",
        "[]" to "g[]",
      )
      .plus(operators.map { "1${it}2[]" to "1${it}2[]" })
      .forEach { (expected, input) -> assertInputTransformation(expected, input) }
  }

  private fun assertInputTransformation(expected: String, input: String) =
    with(ProgrammerInputTransformation(Token.Space)) {
      val expectedTextState = textState(expected)
      // Start with clean state since all states are always originally empty
      // Transformation will skip processing tokens if it doesn't notice text changes
      val actualTextState = TextFieldState()
      actualTextState.edit {
        append(input.replace("[]", ""))
        selection = TextRange(input.indexOf("[]"))
        this.transformInput()
      }

      assertEquals(expectedTextState.text.toString(), actualTextState.text.toString(), input)
      assertEquals(expectedTextState.selection, actualTextState.selection, input)
    }

  private fun textState(text: String) =
    TextFieldState(text.replace("[]", ""), TextRange(text.indexOf("[]")))

  private val operators =
    listOf("or", "and", "nand", "nor", "xor", "lsh", "rsh", "rol", "ror", "mod")
}
