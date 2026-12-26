/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.setMaxScale
import xyz.serenitty.calculator.core.evaluator.ast.ASTNode
import xyz.serenitty.calculator.core.evaluator.ast.MathNumberNode
import xyz.serenitty.calculator.core.evaluator.ast.OperatorNode

class MathASTBuilderTest {
  @Test
  fun build() {
    listOf<Pair<String, ASTNode?>>(
        "" to null,
        "1" to number("1"),
        "1.2" to number("1.2"),
        "." to number(".", value = "0"),
        ".2" to number(".2"),
        "−.2" to OperatorNode(Token.UnaryMinus, number(".2")),
        "1+−2" to
          OperatorNode(Token.Plus, number("1"), OperatorNode(Token.UnaryMinus, number("2"))),
        "1+(2+3)%" to
          OperatorNode(
            Token.Plus,
            number("1"),
            OperatorNode(Token.Percent, OperatorNode(Token.Plus, number("2"), number("3"))),
          ),
        // one sum and one product, with any brackets
        "1+(2+3)" to OperatorNode(Token.Plus, number("1"), number("2"), number("3")),
        "(1×2)×3" to OperatorNode(Token.Multiply, number("1"), number("2"), number("3")),
        // a percentage stays in its own sum
        "1+(2+3%)" to
          OperatorNode(
            Token.Plus,
            number("1"),
            OperatorNode(Token.Plus, number("2"), OperatorNode(Token.Percent, number("3"))),
          ),
      )
      .forEach { (input, expected) -> assertEquals(expected, buildMathTree(input), input) }
  }

  private fun number(typed: String, value: String = typed) =
    MathNumberNode(Token.Number(typed), KBigDecimal(value).setMaxScale())
}
