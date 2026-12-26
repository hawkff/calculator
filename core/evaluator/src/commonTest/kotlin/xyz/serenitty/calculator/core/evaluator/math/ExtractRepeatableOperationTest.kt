/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.Token

class ExtractRepeatableOperationTest {
  @Test
  fun lastOperation() {
    for (token in listOf(Token.Plus, Token.Minus, Token.Multiply, Token.Divide)) {
      val expected = Operation(token, "2")
      val symbol = token.symbol
      listOf("1${symbol}2", "(1)${symbol}2", "1${symbol}(2)", "(1)${symbol}(2)").forEach {
        assertExtractedOperation(it, expected)
      }
      assertExtractedOperation("1${symbol}2${symbol}3", null)
    }
    assertExtractedOperation("1+−2", Operation(Token.Minus, "2"))
    assertExtractedOperation("1×−2", Operation(Token.Multiply, "−2"))
  }

  @Test
  fun generateExpression() {
    assertEquals("1+2", Operation(Token.Plus, "2").generateExpression("1"))
    assertEquals("1÷−2", Operation(Token.Divide, "−2").generateExpression("1"))
  }

  private fun assertExtractedOperation(input: String, expected: Operation?) {
    val tree = buildMathTree(input) ?: error("No tree")
    assertEquals(expected, extractRepeatableOperation(tree), input)
  }
}
