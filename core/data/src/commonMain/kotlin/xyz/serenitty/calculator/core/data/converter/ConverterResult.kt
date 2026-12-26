/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter

import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit

sealed interface ConverterResult {
  data class Default(val value: KBigDecimal, val calculation: KBigDecimal) : ConverterResult

  data class NumberBase(val value: String) : ConverterResult

  /** Units with their amounts from days to attoseconds, without the ones that are zero. */
  data class Time(val negative: Boolean, val parts: List<Pair<BasicUnit, KBigDecimal>>) :
    ConverterResult

  /** Feet with inches or pounds with ounces. */
  data class Split(
    val whole: KBigDecimal,
    val rest: KBigDecimal,
    val wholeUnit: BasicUnit.Default,
    val restUnit: BasicUnit.Default,
  ) : ConverterResult

  data object DivideByZeroError : ConverterResult

  data object Loading : ConverterResult
}
