/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

import kotlin.math.absoluteValue
import kotlin.math.max

/** Current maximum scale that will be used in app. Used in various places in code. */
const val MAX_SCALE: Int = 1_000

/**
 * Formats this value for display.
 *
 * [scale] is the number of decimal places. When the value is shown with an exponent, [scale]
 * applies to the part before "E", so 123456789000 with scale 3 becomes 123.457E+9.
 * [OutputFormat.STANDARD] ignores [scale].
 */
fun KBigDecimal.toFormattedString(scale: Int, outputFormat: Int): String {
  if (outputFormat == OutputFormat.STANDARD) return toStandardString()
  val rounded = this.setMinimumRequiredScale(scale).trimZeros()
  return when (outputFormat) {
    OutputFormat.ALLOW_ENGINEERING -> {
      if (rounded.isEqualTo(KBigDecimal.ZERO)) return rounded.toPlainString()
      val exponent = rounded.exponent()
      if (exponent >= AUTO_EXPONENT_MAX || exponent < AUTO_EXPONENT_MIN) {
        this.toExponentString(scale, step = 1)
      } else {
        rounded.toPlainString()
      }
    }
    OutputFormat.FORCE_ENGINEERING -> {
      val engineering = rounded.toEngineeringString()
      if (Token.EngineeringE.symbol in engineering) this.toExponentString(scale, step = 3)
      else engineering
    }
    else -> rounded.toPlainString()
  }
}

/**
 * Like a pocket calculator with [STANDARD_DIGITS] digits: 1÷3 is 0.333333333, 1234.5678912 is
 * 1234.56789. Values that don't fit, from 1E9 up and below 1E-6, get scientific notation with as
 * many significant digits: 1234567890 is 1.23456789E+9.
 */
private fun KBigDecimal.toStandardString(): String {
  if (isEqualTo(KBigDecimal.ZERO)) return KBigDecimal.ZERO.toPlainString()
  // rounding first catches the carry: 999999999.5 needs ten digits
  val exponent = setScale(STANDARD_DIGITS - 1 - exponent(), KRoundingMode.HALF_EVEN).exponent()
  if (exponent < AUTO_EXPONENT_MIN || exponent >= STANDARD_DIGITS) {
    return toExponentString(STANDARD_DIGITS - 1, step = 1)
  }
  // whole digits take their share, below 1 every digit is a decimal
  val decimals = if (exponent >= 0) STANDARD_DIGITS - 1 - exponent else STANDARD_DIGITS
  return setScale(decimals, KRoundingMode.HALF_EVEN).trimZeros().toPlainString()
}

/** Removes all trailing zeroes. */
fun KBigDecimal.trimZeros(): KBigDecimal =
  if (this.isEqualTo(KBigDecimal.ZERO)) KBigDecimal.ZERO else this.stripTrailingZeros()

/** Ignores scale differences, unlike [equals]. */
fun KBigDecimal.isEqualTo(bd: KBigDecimal): Boolean = compareTo(bd) == 0

fun KBigDecimal.isGreaterThan(bd: KBigDecimal): Boolean = this > bd

fun KBigDecimal.isLessThan(bd: KBigDecimal): Boolean = this < bd

/** Sets scale to [MAX_SCALE] and round using [KRoundingMode.HALF_EVEN] */
fun KBigDecimal.setMaxScale(): KBigDecimal = setScale(MAX_SCALE, KRoundingMode.HALF_EVEN)

/**
 * Sets the minimum scale that is required to get first non-zero value in fractional part
 *
 * @param[prefScale] Is the preferred scale, the one which will be compared against
 */
internal fun KBigDecimal.setMinimumRequiredScale(prefScale: Int): KBigDecimal {
  // values without scale do not need rescaling. 123 => 123 (will not add trailing zeroes)
  if (this.scale() <= 0) return this
  val small = !isEqualTo(KBigDecimal.ZERO) && abs() < KBigDecimal.ONE
  // the first non-zero digit of 0.0012 is the third decimal
  val scaleToSet = if (small) max(prefScale, -exponent()) else prefScale
  return setScale(scaleToSet, KRoundingMode.HALF_EVEN)
}

/** Power of ten of the leading digit: 123.4 is 2, 0.0012 is -3. Value must not be zero. */
private fun KBigDecimal.exponent(): Int = precision() - scale() - 1

/**
 * Writes this value as mantissa and exponent. [step] 1 gives scientific notation (1.23E+4), 3 gives
 * engineering notation (12.3E+3). The mantissa is rounded to [scale] decimal places.
 */
private fun KBigDecimal.toExponentString(scale: Int, step: Int): String {
  var exponent = exponent().floorDiv(step) * step
  var mantissa = scaleByPowerOfTen(-exponent).setScale(scale, KRoundingMode.HALF_EVEN)
  // rounding can carry into the next power: 9.9996 becomes 10.000
  if (mantissa.abs() >= KBigDecimal.TEN.pow(step)) {
    exponent += step
    mantissa = scaleByPowerOfTen(-exponent).setScale(scale, KRoundingMode.HALF_EVEN)
  }
  val mantissaString = mantissa.trimZeros().toPlainString()
  if (exponent == 0) return mantissaString
  val sign = if (exponent < 0) "-" else "+"
  return "$mantissaString${Token.EngineeringE.symbol}$sign${exponent.absoluteValue}"
}

// Auto output format uses an exponent outside of [1E-6, 1E15)
private const val AUTO_EXPONENT_MIN = -6
private const val AUTO_EXPONENT_MAX = 15
private const val STANDARD_DIGITS = 9
