/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.runTest
import xyz.serenitty.calculator.core.evaluator.ExpressionException

class MathASTExpressionExceptionsTest {
  @Test
  fun failures() = runTest {
    listOf(
        "2÷0" to ExpressionException.DivideByZero(),
        // indeterminate 0 to the power of 0
        "0^0" to ExpressionException.BadExpression(),
        "−5!" to ExpressionException.FactorialCalculation(),
        "(−5)!" to ExpressionException.FactorialCalculation(),
        "100+cos()" to ExpressionException.BadExpression(),
        "()" to ExpressionException.BadExpression(),
        // a function without brackets used to swallow the first number: this was sin(5)
        "sin5+3" to ExpressionException.BadExpression(),
        "sin√(4)" to ExpressionException.BadExpression(),
        "..." to TokenizerException.TooManyFractionSymbols(),
        "2.5E-" to TokenizerException.BadScientificNotation(),
        "2.5E" to TokenizerException.BadScientificNotation(),
        "2.5E÷" to TokenizerException.BadScientificNotation(),
        "999999!" to ExpressionException.TooBig(),
        "450!" to ExpressionException.TooBig(),
        "5#0" to ExpressionException.DivideByZero(),
        "0^(−1)" to ExpressionException.DivideByZero(),
        // answers past 1E1000 fail before they fill the memory or run for minutes
        "9^9^9" to ExpressionException.TooBig(),
        "2^(1E9)" to ExpressionException.TooBig(),
        "1E999999999" to ExpressionException.TooBig(),
        "exp(1E12)" to ExpressionException.TooBig(),
        "sinh(100000)" to ExpressionException.TooBig(),
        "cosh(−1E10)" to ExpressionException.TooBig(),
        "sinh(2303.3)" to ExpressionException.TooBig(),
        "exp(2302.6)" to ExpressionException.TooBig(),
        // no real answer, whatever its size
        "(−0.5)^4000.5" to ExpressionException.Undefined(),
        "(−8)^0.5" to ExpressionException.Undefined(),
      )
      .forEach { (expr, expected) ->
        assertFailsWith(expected::class, expr) { calculateExpression(expr) }
      }
  }

  @Test
  fun tangentOfRightAngle() = runTest {
    listOf("tan(90)", "tan(270)", "tan(−90)").forEach { expr ->
      assertFailsWith<ExpressionException.Undefined>(expr) {
        calculateExpression(expr, radianMode = false)
      }
    }
  }
}
