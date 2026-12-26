/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.Token

class TokenizerMathTest {
  @Test
  fun tokenize() {
    listOf<Pair<String, List<Token>>>(
        "789" to listOf(Token.Number("789")),
        "789+200" to listOf(Token.Number("789"), Token.Plus, Token.Number("200")),
        "0.1+0.2" to listOf(Token.Number("0.1"), Token.Plus, Token.Number("0.2")),
        ".1+.2" to listOf(Token.Number(".1"), Token.Plus, Token.Number(".2")),
        "789+200+cos(456)" to
          listOf(
            Token.Number("789"),
            Token.Plus,
            Token.Number("200"),
            Token.Plus,
            Token.Cos,
            Token.LeftBracket,
            Token.Number("456"),
            Token.RightBracket,
          ),
        "" to emptyList(),
        "something" to listOf(Token.E), // Tokenizer knows "e"
        "funnyword" to emptyList(),
        "7!÷3!−5!÷2!" to
          listOf(
            Token.Number("7"),
            Token.Factorial,
            Token.Divide,
            Token.Number("3"),
            Token.Factorial,
            Token.Minus,
            Token.Number("5"),
            Token.Factorial,
            Token.Divide,
            Token.Number("2"),
            Token.Factorial,
          ),
        "−.1" to listOf(Token.UnaryMinus, Token.Number(".1")),
        "1+−2" to listOf(Token.Number("1"), Token.Plus, Token.UnaryMinus, Token.Number("2")),
        "1+(2+3)%" to
          listOf(
            Token.Number("1"),
            Token.Plus,
            Token.LeftBracket,
            Token.Number("2"),
            Token.Plus,
            Token.Number("3"),
            Token.RightBracket,
            Token.Percent,
          ),
      )
      .forEach { (input, expected) -> assertEquals(expected, input.tokenizeMath(), input) }
  }
}
