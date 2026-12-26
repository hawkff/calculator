/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import ch.obermuhlner.math.big.BigDecimalMath
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KMathContext
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.isEqualTo
import xyz.serenitty.calculator.core.common.trimZeros
import xyz.serenitty.calculator.core.evaluator.ExpressionException

internal fun KBigDecimal.exp(mathContext: KMathContext): KBigDecimal =
  when {
    this > maxExpArgument -> throw ExpressionException.TooBig()
    this < minExpArgument -> KBigDecimal.ZERO
    else -> BigDecimalMath.exp(this, mathContext)
  }

/** sinh and cosh grow like e^x, their series would run for minutes. */
internal fun KBigDecimal.asHyperbolicArgument(): KBigDecimal =
  if (abs() > maxHyperbolicArgument) throw ExpressionException.TooBig() else this

internal fun KBigDecimal.tanh(mathContext: KMathContext): KBigDecimal =
  when {
    // ±1 to every kept digit
    this > tanhIsOne -> KBigDecimal.ONE
    this < -tanhIsOne -> KBigDecimal.ONE.negate()
    else -> BigDecimalMath.tanh(this, mathContext)
  }

/**
 * Real root of a whole [degree] from 2 on, negative for negative numbers: ∛(−8) is −2. The caller
 * rejects even roots of those. A root with few digits is exact, so ∛8 − 2 is 0 and not 1E-100.
 */
internal fun KBigDecimal.root(degree: Int, mathContext: KMathContext): KBigDecimal {
  if (isEqualTo(KBigDecimal.ZERO)) return KBigDecimal.ZERO
  val root = BigDecimalMath.root(abs(), KBigDecimal(degree), mathContext)
  val rounded = root.withoutNoise(mathContext)
  val exact =
    rounded.precision() * degree <= MAX_CHECKED_DIGITS && rounded.pow(degree).isEqualTo(abs())
  val result = if (exact) rounded else root
  return if (this < KBigDecimal.ZERO) result.negate() else result
}

internal fun KBigDecimal.factorial(mathContext: KMathContext): KBigDecimal =
  when {
    // (−3)! has no value, (−0.5)! is √π
    isWhole() && this < KBigDecimal.ZERO -> throw ExpressionException.FactorialCalculation()
    this >= factorialLimit -> throw ExpressionException.TooBig()
    isWhole() -> wholeFactorial()
    // (−1000.5)! is about 1E−2568, far below the kept decimals
    this <= -factorialLimit -> KBigDecimal.ZERO
    // 2.5! is Γ(3.5), like on iOS
    else -> BigDecimalMath.factorial(this, mathContext)
  }

private fun KBigDecimal.wholeFactorial(): KBigDecimal {
  if (isEqualTo(KBigDecimal.ZERO)) return KBigDecimal.ONE
  return (1 until toInt()).fold(this) { product, factor -> product * KBigDecimal(factor) }
}

internal fun KBigDecimal.isWhole(): Boolean = remainder(KBigDecimal.ONE).isEqualTo(KBigDecimal.ZERO)

/** Rounds away the last digits, where results of functions are not exact. */
internal fun KBigDecimal.withoutNoise(mathContext: KMathContext): KBigDecimal {
  val wholeDigits = precision() - scale()
  return setScale(mathContext.precision - GUARD_DIGITS - wholeDigits, KRoundingMode.HALF_EVEN)
    .trimZeros()
}

/** Results stay below 1E1000: bigger ones take seconds and lots of memory, then fail anyway. */
internal const val MAX_DIGITS = 1000

/**
 * Smaller values are 0. They only protect the memory: 2^(−1E9) would need a scale of 300 million
 * digits, and nothing typed multiplies such a value back into view.
 */
internal const val MIN_DIGITS = -1_000_000

/** e^x falls below 1E−1000000 at x = −ln(10^1000000). */
private val minExpArgument = KBigDecimal("-2302585.092994045684017991454684364")

/** e^x passes 1E1000 at x = ln(10^1000). */
private val maxExpArgument = KBigDecimal("2302.585092994045684017991454684364")

/** sinh x and cosh x pass 1E1000 at x = ln(2 × 10^1000). */
private val maxHyperbolicArgument = KBigDecimal("2303.278240174605629327408686802382")
private val tanhIsOne = KBigDecimal("500")

// 450! is past 1E1000
private val factorialLimit = KBigDecimal("450")
private const val GUARD_DIGITS = 10

/** Raising a root to its degree to check it stays cheap up to this many digits. */
private const val MAX_CHECKED_DIGITS = 10_000
