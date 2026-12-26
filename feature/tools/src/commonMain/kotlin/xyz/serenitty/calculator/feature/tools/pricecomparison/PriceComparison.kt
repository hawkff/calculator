/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.tools.pricecomparison

import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.isEqualTo
import xyz.serenitty.calculator.core.common.isLessThan

/** Price of one unit, or null while price or a positive quantity is missing. */
internal fun unitPrice(price: KBigDecimal?, quantity: KBigDecimal?): KBigDecimal? {
  if (price == null || quantity == null || !KBigDecimal.ZERO.isLessThan(quantity)) return null
  return price.divide(quantity, SCALE, KRoundingMode.HALF_EVEN)
}

internal sealed interface PriceComparisonResult {
  data object Same : PriceComparisonResult

  /** [firstIsCheaper] tells which product wins, [savingPercent] is relative to the pricier one. */
  data class Cheaper(val firstIsCheaper: Boolean, val savingPercent: KBigDecimal) :
    PriceComparisonResult
}

internal fun compareUnitPrices(first: KBigDecimal, second: KBigDecimal): PriceComparisonResult {
  if (first.isEqualTo(second)) return PriceComparisonResult.Same
  val firstIsCheaper = first.isLessThan(second)
  val cheap = if (firstIsCheaper) first else second
  val expensive = if (firstIsCheaper) second else first
  val saving =
    expensive.minus(cheap).divide(expensive, SCALE, KRoundingMode.HALF_EVEN).multiply(HUNDRED)
  return PriceComparisonResult.Cheaper(firstIsCheaper, saving)
}

private const val SCALE = 20
private val HUNDRED = KBigDecimal("100")
