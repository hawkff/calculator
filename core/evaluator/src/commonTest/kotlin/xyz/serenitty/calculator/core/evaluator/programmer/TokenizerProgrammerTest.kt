/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.programmer

import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.Token

class TokenizerProgrammerTest {
  @Test
  fun tokenize() {
    listOf<Pair<String, List<Token>>>(
        "" to emptyList(),
        "101" to listOf(Token.Number("101")),
        "70" to listOf(Token.Number("70")),
        "99" to listOf(Token.Number("99")),
        "123ABC" to listOf(Token.Number("123ABC")),
        "ABC123" to listOf(Token.Number("ABC123")),
        "−ABC123" to listOf(Token.UnaryMinus, Token.Number("ABC123")),
        "123rsh(ABC123+456)or6" to
          listOf(
            Token.Number("123"),
            Token.Rsh,
            Token.LeftBracket,
            Token.Number("ABC123"),
            Token.Plus,
            Token.Number("456"),
            Token.RightBracket,
            Token.Or,
            Token.Number("6"),
          ),
        // missing right brackets are added
        "(((ABC123+456)" to
          listOf(
            Token.LeftBracket,
            Token.LeftBracket,
            Token.LeftBracket,
            Token.Number("ABC123"),
            Token.Plus,
            Token.Number("456"),
            Token.RightBracket,
            Token.RightBracket,
            Token.RightBracket,
          ),
      )
      .forEach { (input, expected) -> assertEquals(expected, input.tokenizeProgrammer(), input) }
  }
}
