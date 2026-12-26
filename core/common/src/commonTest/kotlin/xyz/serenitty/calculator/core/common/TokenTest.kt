/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

/**
 * This tests for accidental changes. Tokens uses special characters, and sometimes it's difficult
 * notice difference manually/visually.
 */
class TokenTest {
  @Test
  fun expressionTokens_test() {
    // longest first, the one character cube root sorts after the operators
    val operator = listOf("+", "−", "×", "÷", "^", "!", "%", "#", "√", "∛").joinToString("")
    val func =
      listOf(
          "sinh⁻¹",
          "cosh⁻¹",
          "tanh⁻¹",
          "sin⁻¹",
          "cos⁻¹",
          "tan⁻¹",
          "sinh",
          "cosh",
          "tanh",
          "log₂",
          "sin",
          "cos",
          "tan",
          "log",
          "exp",
          "ln",
        )
        .joinToString("")
    val consts = listOf("π", "e").joinToString("")

    assertEquals(
      "$func$operator${consts}E()",
      Token.parseableMathTokens.joinToString("") { it.symbol },
    )
  }

  /** These are saved in the settings, a changed one can't be read back. */
  @Test
  fun formatterSymbols_test() {
    val separators = listOf(Token.Space, Token.Period, Token.Comma, Token.Apostrophe)
    assertEquals(listOf("\u00A0", ".", ",", "'"), separators.map { it.symbol })
    separators.forEach { assertEquals(it, Token.Formatter.from(it.symbol)) }
  }

  @Test
  fun sexyToUgly_test() {
    listOf("−", "÷", "×", "sin⁻¹", "cos⁻¹", "tan⁻¹").forEach {
      assertContains(Token.sexyToUgly.keys, it)
    }
  }
}
