/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter

import androidx.compose.foundation.text.input.TextFieldState
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.OutputFormat
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.isEqualTo
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.data.converter.ConverterResult
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.datastore.KeypadPreferences
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit
import xyz.serenitty.calculator.core.ui.textfield.formatExpression

internal data class ConverterUIState(
  val input1: TextFieldState,
  /** Inches or ounces next to feet or pounds, other units don't show it. */
  val input2: TextFieldState,
  val result: ConverterResult,
  val unitFrom: BasicUnit,
  val unitTo: BasicUnit,
  val formatterPrefs: FormatterPreferences,
  val keypadPrefs: KeypadPreferences,
)

/** [labels] are the names of the units, in the order of the parts. */
internal fun ConverterResult.Time.format(
  labels: List<String>,
  scale: Int,
  formatterSymbols: FormatterSymbols,
): String {
  if (parts.isEmpty()) return Token.Digit0.symbol
  val text =
    parts.zip(labels).joinToString(" ") { (part, label) ->
      part.second.format(scale, formatterSymbols) + label
    }
  return if (negative) Token.Minus.symbol + text else text
}

internal fun ConverterResult.Split.format(
  wholeLabel: String,
  restLabel: String,
  scale: Int,
  formatterSymbols: FormatterSymbols,
): String {
  // 11.9999in rounds to a whole foot: 6ft, not 5ft 12in
  val restInWhole = wholeUnit.convert(restUnit, KBigDecimal.ONE)
  val carry = rest.setScale(scale, KRoundingMode.HALF_EVEN).abs().isEqualTo(restInWhole)
  val shownWhole = if (carry) whole + KBigDecimal(rest.signum()) else whole
  val wholeText = shownWhole.format(scale, formatterSymbols)
  if (carry || rest.signum() == 0) return wholeText
  return "$wholeText$wholeLabel ${rest.format(scale, formatterSymbols)}$restLabel"
}

private fun KBigDecimal.format(scale: Int, formatterSymbols: FormatterSymbols) =
  toFormattedString(scale, OutputFormat.PLAIN).formatExpression(formatterSymbols)
