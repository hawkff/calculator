/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.tools

import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.isEqualTo
import xyz.serenitty.calculator.feature.tools.compoundinterest.DepositFrequency
import xyz.serenitty.calculator.feature.tools.compoundinterest.compoundInterest
import xyz.serenitty.calculator.feature.tools.dice.diceProbability
import xyz.serenitty.calculator.feature.tools.dice.diceSumDistribution
import xyz.serenitty.calculator.feature.tools.dice.percentOf
import xyz.serenitty.calculator.feature.tools.pricecomparison.PriceComparisonResult
import xyz.serenitty.calculator.feature.tools.pricecomparison.compareUnitPrices
import xyz.serenitty.calculator.feature.tools.pricecomparison.unitPrice

class ToolsMathTest {
  @Test
  fun unitPrice_needsPositiveQuantity() {
    assertEqualsNumber("2.5", unitPrice(KBigDecimal("10"), KBigDecimal("4")))
    assertNull(unitPrice(KBigDecimal("10"), KBigDecimal("0")))
    assertNull(unitPrice(null, KBigDecimal("4")))
  }

  @Test
  fun compareUnitPrices_percentOfPricierProduct() {
    val result =
      assertIs<PriceComparisonResult.Cheaper>(
        compareUnitPrices(KBigDecimal("2.5"), KBigDecimal("2"))
      )
    assertEquals(false, result.firstIsCheaper)
    assertEqualsNumber("20", result.savingPercent)
    assertEquals(
      PriceComparisonResult.Same,
      compareUnitPrices(KBigDecimal("2"), KBigDecimal("2.0")),
    )
  }

  @Test
  fun compoundInterest_singleDeposit() {
    val result = compoundInterest(KBigDecimal("1000"), KBigDecimal("10"), 2, DepositFrequency.ONCE)
    assertEqualsNumber("1210", result.balance)
    assertEqualsNumber("1000", result.deposited)
    assertEqualsNumber("210", result.interest)
    assertEqualsNumber("21", result.gainPercent)
  }

  @Test
  fun compoundInterest_monthlyDeposits() {
    val result =
      compoundInterest(KBigDecimal("100"), KBigDecimal("12"), 1, DepositFrequency.MONTHLY)
    // 100 × 1.01 × (1.01¹² − 1) ÷ 0.01
    assertEqualsNumber("1280.93280", result.balance, scale = 5)
    assertEqualsNumber("1200", result.deposited)
  }

  @Test
  fun dice_twoSixSided() {
    val distribution = diceSumDistribution(2, 6)
    assertEquals(13, distribution.size)
    assertEquals(1.0, distribution.sum(), 1e-12)
    val sevens = diceProbability(distribution, 7)
    assertEquals(6.0 / 36, sevens.exactly, 1e-12)
    assertEquals(21.0 / 36, sevens.atLeast, 1e-12)
    assertEquals(21.0 / 36, sevens.atMost, 1e-12)
  }

  @Test
  fun dice_highestSumKeepsItsChance() {
    // 30 sixes in a row is 6^-30, small but not zero
    val expected = 6.0.pow(-30)
    val result = diceProbability(diceSumDistribution(30, 6), 180)
    assertEquals(expected, result.exactly, expected * 1e-9)
    assertEquals(expected, result.atLeast, expected * 1e-9)
  }

  @Test
  fun dice_targetOutOfRange() {
    val result = diceProbability(diceSumDistribution(2, 6), 13)
    assertEquals(0.0, result.exactly)
    assertEquals(0.0, result.atLeast)
    assertEquals(1.0, result.atMost, 1e-12)
    assertEquals(0.05, diceProbability(diceSumDistribution(1, 20), 20).exactly, 1e-12)
  }

  @Test
  fun dice_certainSumIsExactlyHundredPercent() {
    // the chances of one die add up to 0.9999999999999999
    val certain = diceProbability(diceSumDistribution(1, 6), 6).atMost
    assertEqualsNumber("100", percentOf(certain), scale = 20)
    assertEqualsNumber("16.6666666667", percentOf(1.0 / 6), scale = 20)
  }

  private fun assertEqualsNumber(expected: String, actual: KBigDecimal?, scale: Int = 10) {
    val rounded = actual?.setScale(scale, KRoundingMode.HALF_EVEN)
    assertTrue(
      rounded != null && rounded.isEqualTo(KBigDecimal(expected)),
      "expected $expected, got $actual",
    )
  }
}
