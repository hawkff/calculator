/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.Token

fun String.formatExpression(formatterSymbols: FormatterSymbols): String {
  if (isEmpty()) return this

  return if (Token.Fraction.symbol in this) {
    formatFraction(formatterSymbols)
  } else {
    formatExpressionNoFraction(formatterSymbols)
  }
}

/** Only the whole number of 1234 3⁄4 gets separators. */
private fun String.formatFraction(formatterSymbols: FormatterSymbols): String {
  val parts = this.split(" ")
  if (parts.size != 2) return this
  return "${parts[0].formatExpressionNoFraction(formatterSymbols)} ${parts[1]}"
}

private fun String.formatExpressionNoFraction(formatterSymbols: FormatterSymbols): String {
  val input = this
  var output = buildString {
    var end = 0
    input.findNumbers { start, number ->
      append(input, end, start)
      append(number.formatNumber(formatterSymbols))
      end = start + number.length
    }
    append(input, end, input.length)
  }

  // Replace ugly symbols
  Token.sexyToUgly.forEach { (token, uglySymbols) ->
    uglySymbols.forEach { uglySymbol -> output = output.replace(uglySymbol, token) }
  }

  return output
}

/** The number at [start] follows E, E+ or E−. */
private fun CharSequence.isExponent(start: Int): Boolean {
  val signed = start > 0 && this[start - 1] in "+-−"
  return getOrNull(if (signed) start - 2 else start - 1)?.toString() == Token.EngineeringE.symbol
}

/** Inserts grouping symbols into a single number of digits and dots. */
internal fun String.formatNumber(formatterSymbols: FormatterSymbols): String {
  val whole = this.substringBefore('.')
  val fraction = this.removePrefix(whole).replace(".", formatterSymbols.fractional.symbol)
  if (whole.length <= GROUP_SIZE) return whole + fraction

  val separator = formatterSymbols.grouping.symbol
  val groups =
    whole
      .dropLast(GROUP_SIZE) // 12345678 -> 12345
      .reversed() // 54321
      .chunked(if (formatterSymbols.indian) INDIAN_GROUP_SIZE else GROUP_SIZE) // 543 21
      .joinToString(separator) // 543,21
      .reversed() // 12,345
  return groups + separator + whole.takeLast(GROUP_SIZE) + fraction
}

/** Every number but exponents, which have no thousands separators. */
internal fun CharSequence.findNumbers(onFind: (startIndex: Int, number: String) -> Unit) {
  var index = 0
  while (index < length) {
    if (!this[index].isDigitOrDot()) {
      // no number
      index++
      continue
    }
    var end = index
    while (end < length && this[end].isDigitOrDot()) end++
    val number = substring(index, end)
    val isValidNumber = number.count { it == '.' } <= 1
    if (isValidNumber && !isExponent(index)) onFind(index, number)
    // even if number was invalid, move index past it
    index = end
  }
}

private fun Char.isDigitOrDot() = this in '0'..'9' || this == '.'

private const val GROUP_SIZE = 3
// lakh and crore: only the last group has three digits
private const val INDIAN_GROUP_SIZE = 2
