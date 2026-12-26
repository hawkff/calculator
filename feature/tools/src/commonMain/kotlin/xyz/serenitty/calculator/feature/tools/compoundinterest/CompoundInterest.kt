/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.tools.compoundinterest

import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.isEqualTo

/**
 * How often the same amount is deposited. Interest compounds at the same rate: monthly deposits
 * compound monthly, a single or yearly deposit compounds yearly.
 */
internal enum class DepositFrequency(val periodsPerYear: Int) {
  ONCE(1),
  MONTHLY(12),
  YEARLY(1),
}

internal data class CompoundInterestResult(
  val balance: KBigDecimal,
  val deposited: KBigDecimal,
  val interest: KBigDecimal,
  /** Interest relative to deposited money, null when nothing was deposited */
  val gainPercent: KBigDecimal?,
)

/**
 * Deposits go in at the start of a period and earn interest for that whole period. [ONCE] deposits
 * only at the start of the first period.
 */
internal fun compoundInterest(
  deposit: KBigDecimal,
  annualRatePercent: KBigDecimal,
  years: Int,
  frequency: DepositFrequency,
): CompoundInterestResult {
  val ratePerPeriod =
    annualRatePercent.divide(
      HUNDRED.multiply(KBigDecimal.valueOf(frequency.periodsPerYear.toLong())),
      SCALE,
      KRoundingMode.HALF_EVEN,
    )
  val growth = KBigDecimal.ONE.plus(ratePerPeriod)
  var balance = KBigDecimal.ZERO
  var deposited = KBigDecimal.ZERO
  repeat(years * frequency.periodsPerYear) { period ->
    if (frequency != DepositFrequency.ONCE || period == 0) {
      balance = balance.plus(deposit)
      deposited = deposited.plus(deposit)
    }
    balance = balance.multiply(growth).setScale(SCALE, KRoundingMode.HALF_EVEN)
  }
  val interest = balance.minus(deposited)
  val gainPercent =
    if (deposited.isEqualTo(KBigDecimal.ZERO)) null
    else interest.divide(deposited, SCALE, KRoundingMode.HALF_EVEN).multiply(HUNDRED)
  return CompoundInterestResult(balance, deposited, interest, gainPercent)
}

private const val SCALE = 20
private val HUNDRED = KBigDecimal("100")
