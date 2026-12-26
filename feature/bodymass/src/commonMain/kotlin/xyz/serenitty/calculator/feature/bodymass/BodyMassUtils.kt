/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.bodymass

import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.MAX_SCALE

// Heights and weights that are zero or negative have no index and no weight range, both are zero.

internal fun calculateMetric(heightCm: KBigDecimal, weightKg: KBigDecimal): KBigDecimal =
  bodyMassIndex(heightInMeters(heightCm), weightKg, metricFactor)

internal fun calculateImperial(
  heightFt: KBigDecimal,
  heightIn: KBigDecimal,
  weightLbs: KBigDecimal,
): KBigDecimal = bodyMassIndex(heightInInches(heightFt, heightIn), weightLbs, imperialFactor)

/** Lowest and highest normal weight in kilograms. */
internal fun calculateNormalWeightMetric(heightCm: KBigDecimal): Pair<KBigDecimal, KBigDecimal> =
  normalWeightRange(heightInMeters(heightCm), metricFactor)

/** Lowest and highest normal weight in pounds. */
internal fun calculateNormalWeightImperial(
  heightFt: KBigDecimal,
  heightIn: KBigDecimal,
): Pair<KBigDecimal, KBigDecimal> =
  normalWeightRange(heightInInches(heightFt, heightIn), imperialFactor)

private fun bodyMassIndex(
  height: KBigDecimal,
  weight: KBigDecimal,
  factor: KBigDecimal,
): KBigDecimal {
  if (height <= KBigDecimal.ZERO || weight <= KBigDecimal.ZERO) return KBigDecimal.ZERO
  return weight.divide(height.pow(2), MAX_SCALE, KRoundingMode.HALF_EVEN).multiply(factor)
}

private fun normalWeightRange(
  height: KBigDecimal,
  factor: KBigDecimal,
): Pair<KBigDecimal, KBigDecimal> {
  if (height <= KBigDecimal.ZERO) return KBigDecimal.ZERO to KBigDecimal.ZERO
  val weightPerIndex = height.pow(2).divide(factor, MAX_SCALE, KRoundingMode.HALF_EVEN)
  return lowestNormalIndex.multiply(weightPerIndex) to highestNormalIndex.multiply(weightPerIndex)
}

private fun heightInMeters(heightCm: KBigDecimal): KBigDecimal =
  heightCm.divide(cmToMFactor, MAX_SCALE, KRoundingMode.HALF_EVEN)

/** Zero when one of the parts is negative. */
private fun heightInInches(heightFt: KBigDecimal, heightIn: KBigDecimal): KBigDecimal =
  if (heightFt < KBigDecimal.ZERO || heightIn < KBigDecimal.ZERO) KBigDecimal.ZERO
  else heightFt.multiply(footToInchFactor).plus(heightIn)

private val cmToMFactor = KBigDecimal("100")
private val footToInchFactor = KBigDecimal("12")
private val metricFactor = KBigDecimal.ONE
// approximate lbs/inch^2 to kg/m^2
private val imperialFactor = KBigDecimal("703")

private val lowestNormalIndex = KBigDecimal("18.5")
private val highestNormalIndex = KBigDecimal("25")
