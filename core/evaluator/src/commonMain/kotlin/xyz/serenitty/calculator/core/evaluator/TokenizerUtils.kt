/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator

import xyz.serenitty.calculator.core.common.Token

/**
 * Splits this text into [symbols] and numbers, anything else is skipped. [readNumber] gets the
 * position of a character that [isNumberPart] and returns the number there with its length.
 */
internal fun String.tokenize(
  symbols: List<Token>,
  isNumberPart: (Char) -> Boolean,
  readNumber: (cursor: Int) -> Pair<Token.Number, Int>,
): MutableList<Token> {
  val tokens = mutableListOf<Token>()
  var cursor = 0
  while (cursor < length) {
    val symbol = symbols.firstOrNull { startsWith(it.symbol, cursor) }
    if (symbol != null) {
      tokens.add(symbol)
      cursor += symbol.symbol.length
    } else if (isNumberPart(this[cursor])) {
      val (number, numberLength) = readNumber(cursor)
      tokens.add(number)
      cursor += numberLength
    } else {
      cursor++
    }
  }
  return tokens
}

internal fun MutableList<Token>.missingClosingBrackets(): MutableList<Token> {
  val neededBrackets = count { it == Token.LeftBracket } - count { it == Token.RightBracket }
  // negative with too many right brackets
  repeat(neededBrackets) { add(Token.RightBracket) }
  return this
}

internal fun MutableList<Token>.fixupUnary(): MutableList<Token> {
  for (index in indices) {
    // unary at the start, first in brackets and after another operator
    if (this[index] == Token.Minus && (index == 0 || this[index - 1].allowsUnaryAfter())) {
      this[index] = Token.UnaryMinus
    }
  }
  return this
}

/** A minus after this token is unary, except after ! and %, which close their number. */
private fun Token.allowsUnaryAfter(): Boolean =
  this == Token.LeftBracket || this is Token.Operator && !(isUnary && !isRightAssociative)
