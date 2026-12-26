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
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.trimZeros

class CalculateExpressionMathComplexTest {
  @Test
  fun expressions() = runTest {
    listOf(
        "94×π×89×cos(0.5)−3!÷9^(2)×√8" to "23064.9104578494",
        "√(25)×2+10÷2" to "15",
        "(3+4)×(5−2)" to "21",
        "8÷4+2×3" to "8",
        "2^3+4^2−5×6" to "-6",
        "(10−2)^2÷8+3×2" to "14",
        "7!÷3!−5!÷2!" to "780",
        "(2^2+3^3)÷5−√(16)×2" to "-1.8",
        "10×log(100)+2^4−3^2" to "27",
        "sin(π÷3)×cos(π÷6)+tan(π÷4)−√3" to "0.0179491924",
        "2^6−2^5+2^4−2^3+2^−2^1+2^0" to "41.25",
        "2×(3+4)×(5−2)÷6" to "7",
        "√64÷5" to "1.6",
        "4160×3.1%" to "128.96",
        "4160×3.13%" to "130.208",
        "10−2" to "8",
        "100+500" to "600",
        "2×5" to "10",
        "1+(2+3)%" to "1.05",
        "1000×20%+30%" to "260.00",
        "1000÷20%−30%" to "3500.00",
        "123×456+1+2+3%+4+5+6" to "57788.73",
        "1+2−3%+4−5+6" to "7.91",
        // every percentage applies to the sum before it, inside its own brackets
        "100−10%+5%" to "94.5",
        "100+(50+10%)" to "155",
        "100−(50−10%)" to "55",
        // nothing before it
        "10%+5" to "5.1",
        "10%+5%" to "0.105",
        "−(10%)" to "-0.1",
        "−(10%)+5%" to "-0.105",
        "5×−(10%)" to "-0.5",
        // ! and % belong to the number they follow
        "2^3!" to "64",
        "3!^2" to "36",
        "5!#7" to "1",
        "10#3!" to "4",
        "10#50%" to "0",
        "√9#2" to "1",
        "50%^2" to "0.25",
        "√4!" to "2",
        // a minus waits for the root behind it
        "−√4" to "-2",
        "5+−√4" to "3",
        "2^−√4" to "0.25",
        "50%(8)" to "4",
        "50%8" to "4",
        // every digit of a whole power counts
        "(2^400)#10" to "6",
        "((−3)^301)#1000" to "-3",
      )
      .forEach { (input, expected) -> assertCalculateExpressionMath(input, expected) }
  }

  /** Nothing is left after subtracting the answer, also far behind the shown digits. */
  @Test
  fun exactRootsAndLogs() = runTest {
    listOf(
        "8^(1÷3)−2" to "0",
        "∛(27)−3" to "0",
        "1024^(1÷10)−2" to "0",
        "0.001^(1÷3)−0.1" to "0",
        "1E300^(1÷3)÷1E100" to "1",
        "8^(1÷−3)−0.5" to "0",
        "(−8)^(1÷3)" to "-2",
        "(−32)^(1÷5)" to "-2",
        "0^(1÷3)" to "0",
        "(ln(8)÷ln(2))−3" to "0",
        "(−ln(8)÷ln(2))+3" to "0",
        "log(1000)−3" to "0",
        // a plain division keeps what it finds behind the shown digits
        "((1÷3)÷(1÷3+1E−95)−1)×1E95+3" to "0.${"0".repeat(94)}9",
      )
      .forEach { (input, expected) -> assertCalculateExpressionMath(input, expected, scale = 150) }
  }

  /** Trimming the padding of 300 factors used to take over ten seconds. */
  @Test
  fun longProductsStayShort() = runTest {
    val result = calculateExpression("9%×".repeat(150) + "1").trimZeros()
    assertEquals(KBigDecimal("9").pow(150).scaleByPowerOfTen(-300), result)
    val inexact = calculateExpression("(1÷3)×".repeat(150) + "1")
    assertTrue(inexact.precision() <= 2_001)
  }
}
