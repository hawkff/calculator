/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.Token

/**
 * Expressions are formatted using 2 different APIs: regular strings and OutputTransformation. This
 * does NOT test cursor shifts.
 *
 * @see [TextFieldTransformationTest]
 */
class FormatterExpressionTest {
  @Test
  fun formatExpression_test() {
    listOf(
        FormatCase("123E+21", "123E+21", "123E+21", "123E+21"),
        FormatCase("1234E+1499", "1 234E+1499", "1,234E+1499", "1.234E+1499"),
        FormatCase("5E−12345×1000", "5E−12345×1 000", "5E−12345×1,000", "5E−12345×1.000"),
        FormatCase("5E12345", "5E12345", "5E12345", "5E12345"),
        FormatCase("123.3E+21", "123.3E+21", "123.3E+21", "123,3E+21"),
        FormatCase(
          "123E+21+(123456.789)",
          "123E+21+(123 456.789)",
          "123E+21+(123,456.789)",
          "123E+21+(123.456,789)",
        ),
        FormatCase(
          "123.3E+21+(123456.789)",
          "123.3E+21+(123 456.789)",
          "123.3E+21+(123,456.789)",
          "123,3E+21+(123.456,789)",
        ),
        FormatCase("123456.789", "123 456.789", "123,456.789", "123.456,789"),
        FormatCase("123456.", "123 456.", "123,456.", "123.456,"),
        // never format invalid numbers
        FormatCase("123456..78", "123456..78", "123456..78", "123456..78"),
        FormatCase("123456", "123 456", "123,456", "123.456"),
        FormatCase(
          "123+1234+12345+123456+1234567",
          "123+1 234+12 345+123 456+1 234 567",
          "123+1,234+12,345+123,456+1,234,567",
          "123+1.234+12.345+123.456+1.234.567",
        ),
        FormatCase(
          "50+123456÷8×0.8-12+",
          "50+123 456÷8×0.8−12+",
          "50+123,456÷8×0.8−12+",
          "50+123.456÷8×0,8−12+",
        ),
        FormatCase(
          "50+123456÷8×0.8-12+0-√9×4^9+2×(9+8×7)",
          "50+123 456÷8×0.8−12+0−√9×4^9+2×(9+8×7)",
          "50+123,456÷8×0.8−12+0−√9×4^9+2×(9+8×7)",
          "50+123.456÷8×0,8−12+0−√9×4^9+2×(9+8×7)",
        ),
        FormatCase(
          "50+123456÷89078.9×0.8-12+0-√9×4^9+2×(9+8×7)×sin(13sin123cos",
          "50+123 456÷89 078.9×0.8−12+0−√9×4^9+2×(9+8×7)×sin(13sin123cos",
          "50+123,456÷89,078.9×0.8−12+0−√9×4^9+2×(9+8×7)×sin(13sin123cos",
          "50+123.456÷89.078,9×0,8−12+0−√9×4^9+2×(9+8×7)×sin(13sin123cos",
        ),
        FormatCase("((((((((", "((((((((", "((((((((", "(((((((("),
        FormatCase("1600 1234⁄56789", "1 600 1234⁄56789", "1,600 1234⁄56789", "1.600 1234⁄56789"),
        FormatCase("−123 1⁄2", "−123 1⁄2", "−123 1⁄2", "−123 1⁄2"),
      )
      .forEach { assertFormatExpression(it) }
  }

  private data class FormatCase(
    val unformatted: String,
    val spaceAndPeriod: String,
    val commaAndPeriod: String,
    val periodAndComma: String,
  )

  private fun assertFormatExpression(case: FormatCase) {
    val unformatted = case.unformatted
    assertEquals(
      case.spaceAndPeriod,
      unformatted.formatExpression(FormatterSymbols(Token.Space, Token.Period, false)),
      unformatted,
    )
    assertEquals(
      case.commaAndPeriod,
      unformatted.formatExpression(FormatterSymbols(Token.Comma, Token.Period, false)),
      unformatted,
    )
    assertOutputTransformation(
      outputTransformation =
        ExpressionOutputTransformation(FormatterSymbols(Token.Comma, Token.Period, false)),
      expected = "[]${case.commaAndPeriod}", // set fake cursor at start as it is not tested here
      input = "[]$unformatted",
    )
    assertEquals(
      case.periodAndComma,
      unformatted.formatExpression(FormatterSymbols(Token.Period, Token.Comma, false)),
      unformatted,
    )
  }
}
