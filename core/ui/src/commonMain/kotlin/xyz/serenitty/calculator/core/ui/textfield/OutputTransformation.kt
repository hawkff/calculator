/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.runtime.Stable
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.Token

/**
 * - Inserts missing grouping symbols
 * - Replaces fraction symbol to user defined one
 * - Doesn't filter output
 */
@Stable
data class ExpressionOutputTransformation(private val formatterSymbols: FormatterSymbols) :
  OutputTransformation {
  private val groupingChar = formatterSymbols.grouping.symbol.first()
  private val fractionalChar = formatterSymbols.fractional.symbol.first()

  override fun TextFieldBuffer.transformOutput() {
    val text = this.asCharSequence()
    val numbers = buildList {
      text.findNumbers { start, number -> add(start to start + number.length) }
    }
    val formatted =
      when {
        Token.Fraction.symbol !in text -> numbers
        // 1234 3⁄4: only the whole number gets separators
        text.count { it == ' ' } == 1 -> numbers.take(1)
        else -> emptyList()
      }
    var shift = 0
    formatted.forEach { (start, end) -> shift += formatNumber(start + shift, end + shift) }
  }

  /**
   * Format number at given position. [start] is inclusive, [end] is exclusive.
   *
   * if string is 12345, and you want to pass 123: start is 0, end is 3
   *
   * @return Number of inserted symbols
   */
  private fun TextFieldBuffer.formatNumber(start: Int, end: Int): Int {
    val originalNumber = this.asCharSequence().substring(start, end)
    val formattedNumber = originalNumber.formatNumber(formatterSymbols)
    formattedNumber.forEachIndexed { index, char ->
      val indexInBuffer = start + index
      when (char) {
        groupingChar -> {
          val nextSymbol = formattedNumber.getOrNull(index + 1) ?: ""
          // [1][2][3][4][5][6] -> [1][2][3][ 4][5][6]
          replace(indexInBuffer, indexInBuffer + 1, formatterSymbols.grouping.symbol + nextSymbol)
        }

        fractionalChar ->
          replace(indexInBuffer, indexInBuffer + 1, formatterSymbols.fractional.symbol)
      }
    }
    return formattedNumber.length - originalNumber.length
  }
}

/**
 * - Uppercase for all chars
 * - Doesn't filter output
 */
object NumberBaseOutputTransformation : OutputTransformation {
  override fun TextFieldBuffer.transformOutput() {
    if (length == 0) return
    for (charIndex in 0..<length) {
      replace(charIndex, charIndex + 1, charAt(charIndex).uppercase())
    }
  }
}
