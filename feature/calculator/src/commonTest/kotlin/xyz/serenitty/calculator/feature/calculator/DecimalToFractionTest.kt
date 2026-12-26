/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import xyz.serenitty.calculator.core.common.KBigDecimal

class DecimalToFractionTest {
  @Test
  fun toFractionalString() = runTest {
    listOf(
        "100" to "",
        "100.000000000" to "",
        "0.25" to "1/4",
        "100.25" to "100 1/4",
        "0.666666666" to "2/3",
        "4.666666666" to "4 2/3",
        "0.78571428571428571428" to "11/14",
        "66.78571428571428571428" to "66 11/14",
        "0.666000" to "333/500",
        "-0.25" to "−1/4",
        "-100.25" to "−100 1/4",
        "-100" to "",
      )
      .forEach { (input, expected) ->
        assertEquals(expected, KBigDecimal(input).toFractionalString().replace("⁄", "/"), input)
      }
  }
}
