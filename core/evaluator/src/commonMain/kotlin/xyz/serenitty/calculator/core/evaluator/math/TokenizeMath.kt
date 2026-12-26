/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.MAX_SCALE
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.trimZeros
import xyz.serenitty.calculator.core.evaluator.fixupUnary
import xyz.serenitty.calculator.core.evaluator.missingClosingBrackets
import xyz.serenitty.calculator.core.evaluator.tokenize

internal fun String.tokenizeMath(): List<Token> =
  tokenize(Token.parseableMathTokens, Char::isDigitOrDot) { cursor -> findNumberTokenAhead(cursor) }
    .fixupUnary()
    .missingClosingBrackets()
    .unpackNotation()
    .missingMultiply()

/** @return number token at [cursor] and how many chars it takes */
private fun String.findNumberTokenAhead(cursor: Int): Pair<Token.Number, Int> {
  val number = readNumber(cursor)
  // h:m or h:m:s, each part after the first is 60 times smaller: 1:30 is 1.5
  var end = cursor + number.length
  var value: KBigDecimal? = null
  var divisor = KBigDecimal.ONE
  while (getOrNull(end) == sexagesimalSeparator && getOrNull(end + 1)?.isDigitOrDot() == true) {
    val part = readNumber(end + 1)
    divisor = divisor.multiply(sixty)
    value =
      (value ?: number.toNumber()).plus(
        part.toNumber().divide(divisor, MAX_SCALE, KRoundingMode.HALF_EVEN)
      )
    end += 1 + part.length
  }
  val token = Token.Number(value?.trimZeros()?.toPlainString() ?: number)
  return token to end - cursor
}

private fun String.readNumber(cursor: Int): String {
  val number = substring(cursor).takeWhile(Char::isDigitOrDot)
  if (number.count { it == '.' } > 1) throw TokenizerException.TooManyFractionSymbols()
  return number
}

internal fun String.toNumber(): KBigDecimal = KBigDecimal(if (this == ".") "0" else this)

private fun Char.isDigitOrDot(): Boolean = isDigit() || this == '.'

private val sexagesimalSeparator = Token.Colon.symbol.single()
private val sixty = KBigDecimal("60")

/** Writes the multiply signs that 2(3), 2π and 5!3 leave out. */
private fun List<Token>.missingMultiply(): List<Token> = flatMapIndexed { index, token ->
  val follows = index > 0 && this[index - 1].endsValue()
  if (follows && token.startsValue()) listOf(Token.Multiply, token) else listOf(token)
}

private fun Token.endsValue(): Boolean =
  this is Token.Number ||
    this is Token.Const ||
    this == Token.RightBracket ||
    this == Token.Factorial ||
    this == Token.Percent

private fun Token.startsValue(): Boolean =
  this is Token.Number ||
    this is Token.Const ||
    this is Token.MathFunc ||
    this == Token.LeftBracket ||
    this == Token.Sqrt

private fun List<Token>.unpackNotation(): List<Token> {
  // Transform 1E+7 ==> (1×10^7)
  // Transform 1E-7 ==> (1÷10^7)
  // Brackets keep the number whole: 1÷4E-2 is 25, not 0.0025
  if (Token.EngineeringE !in this) return this
  val result = mutableListOf<Token>()
  var index = 0
  while (index < size) {
    if (this[index] == Token.EngineeringE) {
      index = unpackPowerOfTen(index, result)
    } else {
      result.add(this[index])
      index++
    }
  }
  return result
}

/** Writes the E at [index] to [result] as a power of ten. Returns the index after its exponent. */
private fun List<Token>.unpackPowerOfTen(index: Int, result: MutableList<Token>): Int {
  // 2E5 is read as 2E+5, like the EE key on a calculator
  val next = getOrNull(index + 1)
  val operator =
    when (next) {
      Token.Minus -> Token.Divide
      Token.Plus,
      is Token.Number -> Token.Multiply
      else -> throw TokenizerException.BadScientificNotation()
    }
  val powerIndex = if (next is Token.Number) index + 1 else index + 2
  val power = getOrNull(powerIndex) as? Token.Number
  val mantissa = result.lastOrNull() as? Token.Number
  if (power == null || mantissa == null) {
    // not a plain number, keep old behavior without brackets
    result.addAll(listOf(operator, ten, Token.Power))
    return powerIndex
  }
  // 2E−5 is 2×10^(−5): a power, so 1E−999999999 is 0 instead of 1 over a number too big
  val exponent =
    if (next == Token.Minus) listOf(Token.LeftBracket, Token.UnaryMinus, power, Token.RightBracket)
    else listOf(power)
  result[result.lastIndex] = Token.LeftBracket
  result.addAll(listOf(mantissa, Token.Multiply, ten, Token.Power) + exponent)
  result.add(Token.RightBracket)
  return powerIndex + 1
}

private val ten = Token.Number("10")
