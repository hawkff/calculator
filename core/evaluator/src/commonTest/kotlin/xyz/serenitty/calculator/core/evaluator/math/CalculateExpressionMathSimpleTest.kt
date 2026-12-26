/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class CalculateExpressionMathSimpleTest {
  @Test
  fun radians() = runTest {
    listOf(
        "" to "0",
        "789" to "789",
        "0.1+0.2" to "0.3",
        ".1+.2" to "0.3",
        "789+200" to "989",
        "600×7.89" to "4734",
        "600÷7" to "85.7142857143",
        "(200+200)×200" to "80000",
        "99^5" to "9509900499",
        "12!" to "479001600",
        "12#5" to "2",
        "125+9%" to "136.25",
        "12×√5" to "26.83281573",
        "sin(42)" to "-0.9165215479",
        "cos(42)" to "-0.3999853150",
        "tan(42)" to "2.2913879924",
        "sin⁻¹(.69)" to "0.7614890527",
        "cos⁻¹(.69)" to "0.8093072740",
        "tan⁻¹(.69)" to "0.6039829783",
        "ln(.69)" to "-0.3710636814",
        "log(.69)" to "-0.1611509093",
        "exp(3)" to "20.0855369232",
        "π" to "3.1415926536",
        "e" to "2.7182818285",
        "0!" to "1",
        "cos(π)" to "-1.0000000000",
        "sin(2π)" to "0.0000000000",
        "tan(π)" to "0.0000000000",
        "1÷4E−2" to "25",
        "2^4E+1" to "1099511627776",
        "8:25×60" to "505",
      )
      .forEach { (input, expected) -> assertCalculateExpressionMath(input, expected) }
  }

  @Test
  fun lowPrecisionOnlyLimitsFunctions() = runTest {
    assertEquals(calculateExpression("1÷3"), calculateExpression("1÷3", precision = 30))
    assertTrue(calculateExpression("√2", precision = 30).precision() <= 30)
  }

  @Test
  fun degrees() = runTest {
    listOf(
        "sin(42)" to "0.6691306064",
        "cos(42)" to "0.7431448255",
        "tan(42)" to "0.9004040443",
        "sin⁻¹(.69)" to "43.6301088679",
        "cos⁻¹(.69)" to "46.3698911321",
        "tan⁻¹(.69)" to "34.6056755516",
      )
      .forEach { (input, expected) ->
        assertCalculateExpressionMath(input, expected, radianMode = false)
      }
  }
}
