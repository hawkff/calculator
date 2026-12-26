/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import kotlin.test.Test
import kotlinx.coroutines.test.runTest

class CalculateExpressionMathScientificTest {
  @Test
  fun functions() = runTest {
    listOf(
        "sinh(1)" to "1.1752011936",
        "cosh(1)" to "1.5430806348",
        "tanh(1)" to "0.761594156",
        "sinh⁻¹(1)" to "0.881373587",
        "cosh⁻¹(2)" to "1.3169578969",
        "tanh⁻¹(0.5)" to "0.5493061443",
        "log₂(1024)" to "10",
        "∛(27)" to "3",
        "∛(−8)" to "-2",
        "2∛(8)" to "4",
        "2E5" to "200000",
        "1+2E3" to "2001",
        // smaller than the kept decimals, or ±1 to all of them
        "2^(−1E9)" to "0",
        "exp(−1E12)" to "0",
        "tanh(1E10)" to "1",
        "tanh(−1E10)" to "-1",
        "0^5" to "0",
        "1E−999999999" to "0",
        "2.5E−3" to "0.0025",
        // factorials of fractions are Γ(x + 1), like on iOS
        "2.5!" to "3.3233509704",
        "3.2!" to "7.7566895358",
        "0.5!" to "0.8862269255",
        "(−0.5)!" to "1.7724538509",
        "(−1.5)!" to "-3.5449077018",
        "π!" to "7.188082729",
        "(−1000.5)!" to "0",
        "449.5!÷448.5!" to "449.5",
        // just inside the limits: small parts still count, results up to 1E1000 are kept
        "10^(−1001)×10^999" to "0.01",
        "exp(−2303)×exp(2300)" to "0.0497870684",
        "10^(−1500)×10^1000×10^501" to "10",
        "exp(−5000)×exp(2300)×exp(2300)×exp(400)" to "1",
        "exp(2302.58505)÷10^999" to "9.9995700688",
        "sinh(2303)÷10^999" to "7.5711495989",
        "cosh(2303)÷10^999" to "7.5711495989",
      )
      .forEach { (input, expected) -> assertCalculateExpressionMath(input, expected) }
  }

  // hyperbolic functions ignore the angle unit
  @Test
  fun sinhInDegrees() = runTest {
    assertCalculateExpressionMath("sinh(1)", "1.1752011936", radianMode = false)
  }

  @Test
  fun tangentInDegrees() = runTest {
    listOf("tan(45)" to "1", "tan(135)" to "-1", "tan(180)" to "0").forEach { (input, expected) ->
      assertCalculateExpressionMath(input, expected, radianMode = false)
    }
  }
}
