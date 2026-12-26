/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.Token

class TextFieldTransformationTest {

  @Test
  fun expressionInputTransformation_test() {
    // 123.456,789
    val fs = FormatterSymbols(Token.Period, Token.Comma, false)
    val inputTransformation = ExpressionInputTransformation(fs)

    fun transformAndCompare(expected: String, input: String) =
      assertInputTransformation(inputTransformation, expected, input)

    // do not break when empty
    transformAndCompare("[]", "[]")

    // Remove formatting symbols
    transformAndCompare("1234.567[]", "1.234,567[]")

    // replace ugly tokens
    transformAndCompare("1−2−3−4÷5×6×7[]", "1-2–3—4/5*6•7[]")
    transformAndCompare("123+345+[]sin⁻¹(678)", "123+345+[]arsin(678)")
    transformAndCompare("123+345+sin⁻¹(678)[]", "123+345+arcsin(678)[]")
    transformAndCompare("123+345+cos⁻¹(678)[]", "123+345+arccos(678)[]")
    transformAndCompare("123+345+tan⁻¹(678)[]", "123+345+arctan(678)[]")
    transformAndCompare("123+345+cos⁻¹(678)[]", "123+345+acos(678)[]")
    transformAndCompare("123+345+sinh⁻¹(678)[]", "123+345+asinh(678)[]")

    // Don't touch input if everything is ok
    transformAndCompare("1234[]", "1234[]")
    transformAndCompare("1[]234", "1[]234")

    // Fix cursor when inside function token
    transformAndCompare("123+345+[]cos(678)", "123+345+c[]os(678)")
    transformAndCompare("123+345+cos([]678)", "123+345+cos[](678)")

    // Do not allow illegal tokens
    transformAndCompare("123+345+[]", "123+345+c[]os")
    transformAndCompare("123+345+[]cos(678)", "123+345trashsymbols+c[]os(678)")
  }

  @Test
  fun expressionInputTransformation_bothSeparators() {
    listOf(
        FormatterSymbols(Token.Comma, Token.Period, false),
        FormatterSymbols(Token.Period, Token.Comma, false),
        FormatterSymbols(Token.Space, Token.Period, false),
        FormatterSymbols(Token.Space, Token.Comma, false),
      )
      .forEach { fs ->
        val inputTransformation = ExpressionInputTransformation(fs)
        fun transformAndCompare(expected: String, input: String) =
          assertInputTransformation(inputTransformation, expected, input)

        // the last separator is the decimal one
        transformAndCompare("1234.56[]", "1,234.56[]")
        transformAndCompare("1234.56[]", "1.234,56[]")
        transformAndCompare("1234567.89[]", "1,234,567.89[]")
        transformAndCompare("1234567.89[]", "1.234.567,89[]")
        transformAndCompare("1234.5+6789.1[]", "1,234.5+6.789,1[]")
      }

    // a single separator is read with the format of the app
    val fs = FormatterSymbols(Token.Comma, Token.Period, false)
    assertInputTransformation(ExpressionInputTransformation(fs), "1234[]", "1,234[]")
    assertInputTransformation(ExpressionInputTransformation(fs), "1.234[]", "1.234[]")
  }

  @Test
  fun expressionOutputTransformation_test() {
    val fs = FormatterSymbols(Token.Period, Token.Comma, false)
    val outputTransformation = ExpressionOutputTransformation(fs)
    fun transformAndCompare(expected: String, input: String) =
      assertOutputTransformation(outputTransformation, expected, input)

    transformAndCompare("[]", "[]")
    transformAndCompare("[]123", "[]123")
    transformAndCompare("12[]3", "12[]3")
    transformAndCompare("[]1,234", "[]1.234")
    transformAndCompare("1.234[]", "1234[]")
    transformAndCompare("[]cos(1)+1,234", "[]cos(1)+1.234")
    transformAndCompare("cos(1)+1,2[]34", "cos(1)+1.2[]34")
    transformAndCompare("cos(1)+123[].456,789", "cos(1)+123[]456.789")
    transformAndCompare("1[].234, ,", "1[]234. .")
    transformAndCompare("1.234 3⁄4[]", "1234 3⁄4[]")
  }

  @Test
  fun numberBaseInputTransformation_test() {
    val inputTransformation = NumberBaseInputTransformation
    fun transformAndCompare(expected: String, input: String) =
      assertInputTransformation(inputTransformation, expected, input)

    transformAndCompare("[]", "[]")
    transformAndCompare("1234567[]", "1234567[]")
    transformAndCompare("1234567[]89", "1234567.[]89")
    transformAndCompare("C123[]E", "cos(123)[]text")
  }

  @Test
  fun numberBaseOutputTransformation_test() {
    val outputTransformation = NumberBaseOutputTransformation
    fun transformAndCompare(expected: String, input: String) =
      assertOutputTransformation(outputTransformation, expected, input)

    transformAndCompare("[]", "[]")
    transformAndCompare("[]123", "[]123")
    transformAndCompare("12[]3", "12[]3")
    transformAndCompare("[]1234", "[]1234")
    transformAndCompare("1234[]", "1234[]")
    transformAndCompare("ABC[]123", "abc[]123")
  }

  @Test
  fun unexpectedDigitsInputTransformation_test() {
    val maxValue = 9999.0
    fun transformAndCompare(expected: String, input: String, allowFraction: Boolean) {
      val inputTransformation = UnexpectedDigitsInputTransformation(maxValue, allowFraction)
      assertInputTransformation(inputTransformation, expected, input)
    }

    transformAndCompare("[]", "[]", true)
    transformAndCompare("[]", "[]", false)
    transformAndCompare("123[]", "123[]", true)
    transformAndCompare("123[]", "123[]", false)
    transformAndCompare("9999[]", "1234567[]", true)
    transformAndCompare("9999[]", "1234567[]", false)
    transformAndCompare("123.4567[]", "123.4567[]", true)
    transformAndCompare("9999[]", "123.4567[]", false)
    transformAndCompare("123.4567[]", "123,4567[]", true)
    transformAndCompare("9999[]", "123,4567[]", false)
    transformAndCompare("123[]", "cos(123)[]text", true)
    transformAndCompare("123[]", "cos(123)[]text", false)
    // only the first decimal separator stays
    transformAndCompare("1.2[]", "1..2[]", true)
    transformAndCompare("1.23[]", "1.2,3[]", true)
  }

  private fun assertInputTransformation(
    inputTransformation: InputTransformation,
    expected: String,
    input: String,
  ) =
    with(inputTransformation) {
      val expectedTextState = textState(expected)
      // Start with clean state since all states are always originally empty
      // Transformation will skip processing tokens if it doesn't notice text changes
      val actualTextState = TextFieldState()
      actualTextState.edit {
        append(textStateInitialText(input))
        selection = textStateInitialSelection(input)
        this.transformInput()
      }

      assertEquals(expectedTextState.text, actualTextState.text)
      assertEquals(expectedTextState.selection, actualTextState.selection)
    }
}
