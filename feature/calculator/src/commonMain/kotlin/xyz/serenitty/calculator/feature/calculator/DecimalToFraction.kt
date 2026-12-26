/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator

import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KBigInteger
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.Token

/**
 * This number with a fraction, or an empty string without one.
 * - 0.5 -> `1⁄2`
 * - −123.5 -> `−123 1⁄2`
 * - 123 -> `Empty string`
 */
fun KBigDecimal.toFractionalString(): String {
  val (integral, fractional) =
    abs()
      .setScale(minOf(scale(), FRACTIONAL_ACCURACY), KRoundingMode.DOWN)
      .divideAndRemainder(KBigDecimal.ONE)
  val fraction =
    if (fractional.signum() == 0) null
    else {
      // 0.375 is 375 / 1000
      val denominator = KBigInteger.TEN.pow(fractional.scale())
      approximateFraction(fractional.unscaledValue(), denominator, maxDenominator)
    }
  if (fraction == null) return ""

  val (numerator, denominator) = fraction
  val sign = if (signum() < 0) Token.Minus.symbol else ""
  val whole = if (integral.signum() == 0) "" else "${integral.toBigInteger()} "
  return sign + whole + numerator + Token.Fraction.symbol + denominator
}

/**
 * Finds a fraction numerator/denominator whose denominator does not exceed [maxDenominator], such
 * that:
 *
 *     targetNumerator / targetDenominator  <=  numerator / denominator  <  (targetNumerator + 1) / targetDenominator
 *
 * The left bound corresponds to DOWN truncation; the right bound is strict inequality because
 * (targetNumerator + 1)/targetDenominator is already the next number.
 *
 * Uses continued fraction expansion: each iteration yields increasingly accurate convergents. If
 * the next convergent falls into the interval, it is the answer. If its denominator exceeds the
 * limit, there is no answer.
 */
private fun approximateFraction(
  targetNumerator: KBigInteger,
  targetDenominator: KBigInteger,
  maxDenominator: KBigInteger,
): Pair<KBigInteger, KBigInteger>? {
  var remainder = targetNumerator
  var divisor = targetDenominator
  var prevNumerator = KBigInteger.ZERO
  var prevDenominator = KBigInteger.ONE
  var currNumerator = KBigInteger.ONE
  var currDenominator = KBigInteger.ZERO
  while (divisor != KBigInteger.ZERO) {
    val quotient = remainder / divisor
    val nextNumerator = prevNumerator + quotient.multiply(currNumerator)
    val nextDenominator = prevDenominator + quotient.multiply(currDenominator)
    if (nextDenominator > maxDenominator) break

    // Check whether nextNumerator/nextDenominator falls into the interval
    // [targetNumerator/targetDenominator, (targetNumerator+1)/targetDenominator).
    // Multiply by the denominators to avoid division.
    val intervalOffset =
      nextNumerator.multiply(targetDenominator) - targetNumerator.multiply(nextDenominator)
    if (intervalOffset >= KBigInteger.ZERO && intervalOffset < nextDenominator) {
      return nextNumerator to nextDenominator
    }

    prevNumerator = currNumerator
    prevDenominator = currDenominator
    currNumerator = nextNumerator
    currDenominator = nextDenominator
    val nextRemainder = remainder.remainder(divisor)
    remainder = divisor
    divisor = nextRemainder
  }

  return null
}

private val maxDenominator by lazy { KBigInteger("1000000000") }
private const val FRACTIONAL_ACCURACY = 30
