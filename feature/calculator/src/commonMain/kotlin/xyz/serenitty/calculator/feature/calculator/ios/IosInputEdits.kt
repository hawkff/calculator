/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator.ios

import xyz.serenitty.calculator.core.common.Token

/**
 * Start of the operand that ends at [cursor]: a number (with E notation), π, e, or a bracket group
 * with its function name, followed by any ! or %. Square roots in front belong to it. Null when the
 * text before [cursor] doesn't end with an operand.
 */
internal fun operandStart(text: String, cursor: Int, withPowerBase: Boolean = true): Int? {
  var end = cursor
  while (end > 0 && text[end - 1] in POSTFIX) end--
  var start = text.getOrNull(end - 1)?.let { last -> coreStart(text, end, last) } ?: return null
  while (start > 0 && text[start - 1] == SQRT) start--
  // a power binds tighter than anything around it: 3^2 and 10^(2) are one operand with their base
  if (withPowerBase && text.getOrNull(start - 1) == POWER_CHAR) {
    operandStart(text, start - 1)?.let { start = it }
  }
  return start
}

private fun coreStart(text: String, end: Int, last: Char): Int? =
  when {
    last == RIGHT_BRACKET -> matchingOpen(text, end - 1)?.let { functionStart(text, it) }
    last.isDigit() || last == DOT -> numberStart(text, end)
    last in CONSTANTS -> end - 1
    else -> null
  }

/**
 * Wraps the operand before [cursor], with its sign, as prefix + operand + suffix, or types [prefix]
 * without one. −30 then cos gives cos(−30).
 */
internal fun wrapOperand(text: String, cursor: Int, prefix: String, suffix: String): InputEdit {
  val start = signedOperandStart(text, cursor) ?: return insert(text, cursor, prefix)
  val wrapped = prefix + text.substring(start, cursor) + suffix
  return InputEdit(text.take(start) + wrapped + text.substring(cursor), start + wrapped.length)
}

/**
 * Flips the sign of the operand before [cursor]: a unary minus goes away, a binary minus becomes
 * plus and back, otherwise a minus goes in front.
 */
internal fun toggleSign(text: String, cursor: Int): InputEdit {
  // only the number being typed: 2^3 then ± is 2^−3, not −2^3
  val start =
    operandStart(text, cursor, withPowerBase = false)
      ?: return insert(text, cursor, MINUS.toString())
  val before = text.getOrNull(start - 1)
  return when {
    before == MINUS && isUnaryPosition(text, start - 1) -> remove(text, cursor, start - 1)
    before == MINUS -> replace(text, cursor, start - 1, PLUS)
    before == PLUS -> replace(text, cursor, start - 1, MINUS)
    isUnaryPosition(text, start) -> insert(text, cursor, MINUS.toString(), at = start)
    // right after another operand, a bare minus would subtract
    else -> wrapOperand(text, cursor, LEFT_BRACKET.toString() + MINUS, RIGHT_BRACKET.toString())
  }
}

/** mr and Rand on iOS replace the number being typed: the one before [cursor] becomes [value]. */
internal fun replaceNumber(text: String, cursor: Int, value: String): InputEdit {
  val (rest, at) = clearEntry(text, cursor) ?: InputEdit(text, cursor)
  return insert(rest, at, value)
}

/**
 * C on iOS clears the number being typed and keeps the rest: 12+34 becomes 12+. A unary minus goes
 * with its number. Null when no number ends at [cursor].
 */
internal fun clearEntry(text: String, cursor: Int): InputEdit? {
  val last = text.getOrNull(cursor - 1) ?: return null
  if (!last.isDigit() && last != DOT) return null
  var start = numberStart(text, cursor)
  if (text.getOrNull(start - 1) == MINUS && isUnaryPosition(text, start - 1)) start--
  return InputEdit(text.take(start) + text.substring(cursor), start)
}

/** yˣ: the operand before [cursor] becomes the exponent and the base is typed in front of it. */
internal fun reversePower(text: String, cursor: Int): InputEdit {
  val start = signedOperandStart(text, cursor) ?: return insert(text, cursor, POWER)
  val exponent = bracketed(text.substring(start, cursor))
  return InputEdit(text.take(start) + POWER + exponent + text.substring(cursor), start)
}

/**
 * Where an operator goes when the base of a power ends at [cursor], as yˣ leaves it: after the
 * whole power, 2^3 then + is 2^3+. Otherwise [cursor].
 */
internal fun powerEnd(text: String, cursor: Int): Int {
  if (text.getOrNull(cursor) != POWER_CHAR || operandStart(text, cursor) == null) return cursor
  val exponentStart = cursor + 1
  val end =
    (text.length downTo exponentStart + 1).firstOrNull {
      operandStart(text, it, withPowerBase = false) == exponentStart
    } ?: return cursor
  // the exponent can be the base of another power
  return powerEnd(text, end)
}

/**
 * x², x³, xʸ and ʸ√x: [suffix] goes after the operand before [cursor]. A sign, factorial or percent
 * goes in brackets first, since the power would bind tighter: −3 then x² is (−3)^2.
 */
internal fun appendPower(text: String, cursor: Int, suffix: String): InputEdit {
  val start = signedOperandStart(text, cursor) ?: return insert(text, cursor, suffix)
  val operand = bracketed(text.substring(start, cursor)) + suffix
  return InputEdit(text.take(start) + operand + text.substring(cursor), start + operand.length)
}

private fun bracketed(operand: String): String =
  if (operand.first() == MINUS || operand.last() in POSTFIX || hasOuterPower(operand)) {
    LEFT_BRACKET + operand + RIGHT_BRACKET
  } else {
    operand
  }

/** A power outside brackets: (2^3) and sin(2^3) are already whole, 2^3 is not. */
private fun hasOuterPower(operand: String): Boolean {
  var depth = 0
  for (char in operand) {
    when (char) {
      LEFT_BRACKET -> depth++
      RIGHT_BRACKET -> depth--
      POWER_CHAR -> if (depth == 0) return true
    }
  }
  return false
}

/**
 * logᵧ: x logᵧ y is (ln(x)÷ln(y)), y is typed next and [closeOperand] ends it. The outer bracket
 * keeps the quotient whole after a division. Nothing happens without an operand.
 */
internal fun logBase(text: String, cursor: Int): InputEdit =
  if (operandStart(text, cursor) == null) InputEdit(text, cursor)
  else wrapOperand(text, cursor, LEFT_BRACKET + LN, ")" + Token.Divide.symbol + LN)

/**
 * The second operand of ʸ√x or logᵧ while it is typed: the key turned [before] into [opened], and
 * [closing] ends the operand.
 */
internal data class OpenOperand(val before: String, val opened: String, val closing: String)

/**
 * The next operator ends the operand of [open], as on iOS: 8 ʸ√x 3 + 1 is 2 + 1. Without an operand
 * yet the operator replaces the key. A bracket typed by hand is not in [open] and stays open.
 */
internal fun closeOperand(text: String, cursor: Int, open: OpenOperand?): InputEdit =
  when {
    open == null || !text.startsWith(open.opened) || cursor < open.opened.length ->
      InputEdit(text, cursor)
    cursor == open.opened.length ->
      InputEdit(open.before + text.substring(cursor), open.before.length)
    else -> insert(text, cursor, missingBrackets(text, cursor, open))
  }

/** Empty when no operand of [open] ends at [cursor], or all brackets are typed already. */
private fun missingBrackets(text: String, cursor: Int, open: OpenOperand): String {
  val typed =
    open.closing.indices.firstOrNull { count ->
      text.substring(0, cursor).endsWith(open.closing.take(count)) &&
        signedOperandStart(text, cursor - count) == open.opened.length
    }
  val missing = if (typed == null) "" else open.closing.drop(typed)
  val unclosed = text.count { it == LEFT_BRACKET } - text.count { it == RIGHT_BRACKET }
  return if (unclosed < missing.length) "" else missing
}

/** [operandStart], moved back over a unary minus in front of the operand. */
private fun signedOperandStart(text: String, cursor: Int): Int? {
  val start = operandStart(text, cursor) ?: return null
  val signed = text.getOrNull(start - 1) == MINUS && isUnaryPosition(text, start - 1)
  return if (signed) start - 1 else start
}

private fun isUnaryPosition(text: String, index: Int): Boolean =
  index == 0 || text[index - 1] in UNARY_BEFORE

private fun insert(text: String, cursor: Int, value: String, at: Int = cursor) =
  InputEdit(text.take(at) + value + text.substring(at), cursor + value.length)

private fun remove(text: String, cursor: Int, at: Int) =
  InputEdit(text.removeRange(at, at + 1), cursor - 1)

private fun replace(text: String, cursor: Int, at: Int, value: Char) =
  InputEdit(text.substring(0, at) + value + text.substring(at + 1), cursor)

private fun matchingOpen(text: String, close: Int): Int? {
  var depth = 0
  for (index in close downTo 0) {
    when (text[index]) {
      RIGHT_BRACKET -> depth++
      LEFT_BRACKET -> if (--depth == 0) return index
    }
  }
  return null
}

private fun functionStart(text: String, open: Int): Int {
  val end = open + 1
  val name =
    Token.MathFunc.allMathSymbolsWithBracket.firstOrNull { text.startsWith(it, end - it.length) }
      ?: return open
  return end - name.length
}

private fun numberStart(text: String, end: Int): Int {
  var start = end
  while (start > 0 && (text[start - 1].isDigit() || text[start - 1] == DOT)) start--
  // 2E5, 2E+5 and 2E−5 are one number
  val signed = start >= 2 && text[start - 1] in SIGNS && text[start - 2] == ENGINEERING_E
  val exponent = if (signed) start - 2 else start - 1
  if (exponent >= 1 && text[exponent] == ENGINEERING_E && text[exponent - 1].isDigit()) {
    start = exponent
    while (start > 0 && (text[start - 1].isDigit() || text[start - 1] == DOT)) start--
  }
  return start
}

private val MINUS = Token.Minus.symbol.single()
private val PLUS = Token.Plus.symbol.single()
private val DOT = Token.Dot.symbol.single()
private val SQRT = Token.Sqrt.symbol.single()
private val LEFT_BRACKET = Token.LeftBracket.symbol.single()
private val RIGHT_BRACKET = Token.RightBracket.symbol.single()
private val ENGINEERING_E = Token.EngineeringE.symbol.single()
private val POWER = Token.Power.symbol
private val POWER_CHAR = POWER.single()
private val LN = Token.Ln.WithBracket.symbol
private val SIGNS = setOf(PLUS, MINUS)
private val POSTFIX = setOf(Token.Factorial.symbol.single(), Token.Percent.symbol.single())
private val CONSTANTS = setOf(Token.Pi.symbol.single(), Token.E.symbol.single())
private val UNARY_BEFORE =
  listOf(
      Token.Plus,
      Token.Minus,
      Token.Multiply,
      Token.Divide,
      Token.Power,
      Token.Modulo,
      Token.LeftBracket,
    )
    .map { it.symbol.single() }
    .toSet()
