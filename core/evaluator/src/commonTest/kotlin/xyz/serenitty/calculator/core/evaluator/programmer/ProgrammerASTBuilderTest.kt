/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.programmer

import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.BaseNumber
import xyz.serenitty.calculator.core.common.DataUnit
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.evaluator.ast.ASTNode
import xyz.serenitty.calculator.core.evaluator.ast.OperatorNode
import xyz.serenitty.calculator.core.evaluator.ast.ProgrammerNumberNode

class ProgrammerASTBuilderTest {
  @Test
  fun build() {
    assertEquals(null, buildProgrammerTree("", 2, DataUnit.QWORD))
    assertEquals(number("123", 10), buildProgrammerTree("123", 10, DataUnit.QWORD))
    listOf<Pair<String, ASTNode>>(
        "123+456ABC" to OperatorNode(Token.Plus, number("123"), number("456ABC")),
        "123−456ABC" to
          OperatorNode(Token.Plus, number("123"), OperatorNode(Token.UnaryMinus, number("456ABC"))),
        "123+not456ABC" to
          OperatorNode(Token.Plus, number("123"), OperatorNode(Token.Not, number("456ABC"))),
        "123−(456ABCxor789EDF)" to
          OperatorNode(
            Token.Plus,
            number("123"),
            OperatorNode(
              Token.UnaryMinus,
              OperatorNode(Token.Xor, number("456ABC"), number("789EDF")),
            ),
          ),
      )
      .forEach { (input, expected) ->
        assertEquals(expected, buildProgrammerTree(input, 16, DataUnit.QWORD), input)
      }
  }

  private fun number(typed: String, base: Int = 16) =
    ProgrammerNumberNode(BaseNumber(typed, base, DataUnit.QWORD))
}
