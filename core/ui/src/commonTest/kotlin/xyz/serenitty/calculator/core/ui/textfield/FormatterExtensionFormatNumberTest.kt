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

class FormatterExtensionFormatNumberTest {

  @Test
  fun formatNumber_test() {
    // input, expected international, expected Indian
    listOf(
        Triple("", "", ""),
        Triple(".", ".", "."),
        Triple("1", "1", "1"),
        Triple(".123456", ".123456", ".123456"),
        Triple("123", "123", "123"),
        Triple("123.456", "123.456", "123.456"),
        Triple("123456", "123,456", "1,23,456"),
        Triple("123456.789", "123,456.789", "1,23,456.789"),
      )
      .forEach { (input, expectedInternational, expectedIndian) ->
        assertEquals(
          expectedInternational,
          input.formatNumber(FormatterSymbols(Token.Comma, Token.Period, false)),
          "Unexpected International for '$input'",
        )
        assertEquals(
          expectedIndian,
          input.formatNumber(FormatterSymbols(Token.Comma, Token.Period, true)),
          "Unexpected Indian for '$input'",
        )
      }
  }
}
