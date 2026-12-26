/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.programmer

import xyz.serenitty.calculator.core.common.BaseNumber
import xyz.serenitty.calculator.core.common.DataUnit

/** Writes every number of [expression] in another base, operators stay as they are. */
internal fun convertExpressionBase(
  expression: String,
  fromRadix: Int,
  toRadix: Int,
  dataUnit: DataUnit,
): String {
  val digits = HEX_DIGITS.take(fromRadix)
  return Regex("[$digits]+").replace(expression) { number ->
    BaseNumber(number.value, fromRadix, dataUnit).toString(toRadix)
  }
}

private const val HEX_DIGITS = "0123456789ABCDEF"
