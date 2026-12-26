/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.tools.dice

import kotlin.math.max
import kotlin.math.min
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KMathContext

/**
 * Probability of every sum when rolling [dice] fair dice with [sides] sides. Index is the sum, from
 * 0 to dice × sides.
 */
internal fun diceSumDistribution(dice: Int, sides: Int): DoubleArray {
  require(dice >= 0 && sides >= 1) { "Need at least one side" }
  var distribution = doubleArrayOf(1.0)
  for (count in 1..dice) {
    // prefix sums turn each step into O(sum) instead of O(sum × sides)
    val prefix = DoubleArray(distribution.size + 1)
    for (index in distribution.indices) prefix[index + 1] = prefix[index] + distribution[index]
    val next = DoubleArray(distribution.size + sides)
    // sums are symmetric around the middle. Near the top the prefix difference cancels tiny
    // chances to zero, so only the lower half is computed and the upper half mirrors it
    val mirror = count * (sides + 1)
    for (sum in 1 until next.size) {
      if (sum * 2 > mirror) {
        next[sum] = next[mirror - sum]
        continue
      }
      val from = max(0, sum - sides)
      val to = min(distribution.lastIndex, sum - 1)
      if (from <= to) next[sum] = (prefix[to + 1] - prefix[from]) / sides
    }
    distribution = next
  }
  return distribution
}

internal data class DiceProbability(val exactly: Double, val atLeast: Double, val atMost: Double)

/** Chances of [target] in a [distribution] from [diceSumDistribution]. */
internal fun diceProbability(distribution: DoubleArray, target: Int): DiceProbability {
  val exactly = distribution.getOrElse(target) { 0.0 }
  var atMost = 0.0
  for (sum in 0..min(target, distribution.lastIndex)) atMost += distribution[sum]
  // sum separately instead of 1 - atMost, small tails keep their precision
  var atLeast = 0.0
  for (sum in max(target, 0)..distribution.lastIndex) atLeast += distribution[sum]
  return DiceProbability(exactly = exactly, atLeast = atLeast, atMost = atMost)
}

/** A chance in percent, without the last digits: six sixths add up to 0.9999999999999999. */
internal fun percentOf(chance: Double): KBigDecimal =
  KBigDecimal(chance * PERCENT, KMathContext(RELIABLE_DIGITS))

private const val PERCENT = 100
private const val RELIABLE_DIGITS = 12
