/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.bodymass

import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode

// Valid input is compared after rounding, rejected input must return the exact ZERO.
class BodyMassUtilsTest {
  private data class ImperialBmi(
    val heightFt: String,
    val heightIn: String,
    val weightLbs: String,
    val expected: String,
  )

  private data class ImperialNormalWeight(
    val heightFt: String,
    val heightIn: String,
    val lowest: String,
    val highest: String,
  )

  @Test
  fun calculateMetric_validAndRejectedInput() {
    assertEquals(
      KBigDecimal("22.161").scaleDown(),
      calculateMetric(KBigDecimal("190"), KBigDecimal("80")).scaleDown(),
    )
    listOf("-190" to "80", "0" to "0").forEach { (heightCm, weightKg) ->
      assertEquals(
        KBigDecimal.ZERO,
        calculateMetric(KBigDecimal(heightCm), KBigDecimal(weightKg)),
        "$heightCm cm, $weightKg kg",
      )
    }
  }

  @Test
  fun calculateImperial_validAndRejectedInput() {
    listOf(
        ImperialBmi("6", "5", "150", "17.785"),
        ImperialBmi("0", "12", "150", "732.292"),
        ImperialBmi("1", "0", "150", "732.292"),
      )
      .forEach {
        val actual =
          calculateImperial(
            KBigDecimal(it.heightFt),
            KBigDecimal(it.heightIn),
            KBigDecimal(it.weightLbs),
          )
        assertEquals(KBigDecimal(it.expected), actual.scaleDown(), "$it")
      }
    listOf(Triple("-6", "5", "0"), Triple("0", "0", "0"), Triple("1", "12", "0")).forEach {
      (heightFt, heightIn, weightLbs) ->
      assertEquals(
        KBigDecimal.ZERO,
        calculateImperial(KBigDecimal(heightFt), KBigDecimal(heightIn), KBigDecimal(weightLbs)),
        "$heightFt ft $heightIn in, $weightLbs lbs",
      )
    }
  }

  @Test
  fun calculateNormalWeightMetric_validAndRejectedInput() {
    val (lowest, highest) = calculateNormalWeightMetric(KBigDecimal("190"))
    assertEquals(KBigDecimal("66.785"), lowest.scaleDown())
    assertEquals(KBigDecimal("90.250"), highest.scaleDown())
    listOf("-190", "0").forEach { heightCm ->
      val (rejectedLowest, rejectedHighest) = calculateNormalWeightMetric(KBigDecimal(heightCm))
      assertEquals(KBigDecimal.ZERO, rejectedLowest, heightCm)
      assertEquals(KBigDecimal.ZERO, rejectedHighest, heightCm)
    }
  }

  @Test
  fun calculateNormalWeightImperial_validAndRejectedInput() {
    listOf(
        ImperialNormalWeight("6", "5", "156.026", "210.846"),
        ImperialNormalWeight("0", "12", "3.789", "5.121"),
        ImperialNormalWeight("1", "0", "3.789", "5.121"),
      )
      .forEach {
        val (lowest, highest) =
          calculateNormalWeightImperial(KBigDecimal(it.heightFt), KBigDecimal(it.heightIn))
        assertEquals(KBigDecimal(it.lowest), lowest.scaleDown(), "$it")
        assertEquals(KBigDecimal(it.highest), highest.scaleDown(), "$it")
      }
    listOf("-6" to "5", "0" to "0").forEach { (heightFt, heightIn) ->
      val (lowest, highest) =
        calculateNormalWeightImperial(KBigDecimal(heightFt), KBigDecimal(heightIn))
      assertEquals(KBigDecimal.ZERO, lowest, "$heightFt ft $heightIn in")
      assertEquals(KBigDecimal.ZERO, highest, "$heightFt ft $heightIn in")
    }
  }

  private fun KBigDecimal.scaleDown(): KBigDecimal = setScale(3, KRoundingMode.HALF_EVEN)
}
