/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator.ios

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IosInputEditsTest {
  @Test
  fun operandStart_findsTheLastOperand() {
    assertEquals(2, operandStart("2+34", 4))
    assertEquals(2, operandStart("2×(3+4)", 7))
    assertEquals(2, operandStart("2×sin(30)", 9))
    assertEquals(2, operandStart("2×sinh⁻¹(1)", 11))
    assertEquals(0, operandStart("1.5E−3", 6))
    assertEquals(2, operandStart("1+5!", 4))
    assertEquals(2, operandStart("1+π", 3))
    assertEquals(2, operandStart("1+√9", 4))
    assertEquals(0, operandStart("10^(2)", 6))
    assertEquals(2, operandStart("2×3^2", 5))
    assertEquals(0, operandStart("sin(30)^2", 9))
    assertNull(operandStart("2+", 2))
    assertNull(operandStart("", 0))
  }

  @Test
  fun wrapOperand_wrapsOrTypesThePrefix() {
    assertEquals(InputEdit("sin(30)", 7), wrapOperand("30", 2, "sin(", ")"))
    assertEquals(InputEdit("2×sin(", 6), wrapOperand("2×", 2, "sin(", ")"))
    // only the part before the cursor is the operand
    assertEquals(InputEdit("1+√(9)+2", 6), wrapOperand("1+9+2", 3, "√(", ")"))
    // a unary minus goes inside, a binary one stays outside
    assertEquals(InputEdit("cos(−30)", 8), wrapOperand("−30", 3, "cos(", ")"))
    assertEquals(InputEdit("2×cos(−30)", 10), wrapOperand("2×−30", 5, "cos(", ")"))
    assertEquals(InputEdit("2−cos(30)", 9), wrapOperand("2−30", 4, "cos(", ")"))
    assertEquals(InputEdit("2÷(1÷4)", 7), wrapOperand("2÷4", 3, "(1÷", ")"))
    // 2 then 10ˣ then ¹/x is the reciprocal of 100
    assertEquals(InputEdit("(1÷10^(2))", 10), wrapOperand("10^(2)", 6, "(1÷", ")"))
  }

  @Test
  fun toggleSign_flipsTheLastNumber() {
    assertEquals(InputEdit("−5", 2), toggleSign("5", 1))
    assertEquals(InputEdit("5", 1), toggleSign("−5", 2))
    assertEquals(InputEdit("2×−5", 4), toggleSign("2×5", 3))
    assertEquals(InputEdit("2+5", 3), toggleSign("2−5", 3))
    assertEquals(InputEdit("2−5", 3), toggleSign("2+5", 3))
    assertEquals(InputEdit("2×5", 3), toggleSign("2×−5", 4))
    assertEquals(InputEdit("−", 1), toggleSign("", 0))
    assertEquals(InputEdit("(2)(−3)", 7), toggleSign("(2)3", 4))
    assertEquals(InputEdit("2^−3", 4), toggleSign("2^3", 3))
  }

  @Test
  fun reversePower_putsTheBaseInFront() {
    // 2 yˣ 3 is 3², the cursor waits before the power sign
    assertEquals(InputEdit("^2", 0), reversePower("2", 1))
    assertEquals(InputEdit("1+^2", 2), reversePower("1+2", 3))
    assertEquals(InputEdit("1+^", 3), reversePower("1+", 2))
    // 3! yˣ 2 is 2^(3!)
    assertEquals(InputEdit("^(3!)", 0), reversePower("3!", 2))
  }

  @Test
  fun powerEnd_goesPastTheExponent() {
    assertEquals(3, powerEnd("2^3", 1))
    assertEquals(5, powerEnd("1+2^3×4", 3))
    assertEquals(6, powerEnd("2^(3!)", 1))
    assertEquals(9, powerEnd("2^sin(30)", 1))
    assertEquals(5, powerEnd("4^2^3", 1))
    // no base yet, or not at a power
    assertEquals(0, powerEnd("^3", 0))
    assertEquals(3, powerEnd("2+3", 3))
  }

  @Test
  fun appendPower_keepsTheOperandWhole() {
    assertEquals(InputEdit("3^2", 3), appendPower("3", 1, "^2"))
    assertEquals(InputEdit("(3!)^2", 6), appendPower("3!", 2, "^2"))
    assertEquals(InputEdit("2×(−3)^2", 8), appendPower("2×−3", 4, "^2"))
    assertEquals(InputEdit("(50%)^2", 7), appendPower("50%", 3, "^2"))
    assertEquals(InputEdit("2+^2", 4), appendPower("2+", 2, "^2"))
    // 2 x³ x² is (2³)², not 2 to the 3²
    assertEquals(InputEdit("(2^3)^2", 7), appendPower("2^3", 3, "^2"))
    // a bracket group is already whole: (9^9) xʸ is (9^9)^, not ((9^9))^
    assertEquals(InputEdit("(9^9)^", 6), appendPower("(9^9)", 5, "^"))
    assertEquals(InputEdit("sin(2^3)^2", 10), appendPower("sin(2^3)", 8, "^2"))
    assertEquals(InputEdit("((2)^3)^2", 9), appendPower("(2)^3", 5, "^2"))
  }

  @Test
  fun replaceNumber_takesThePlaceOfTheTypedNumber() {
    assertEquals(InputEdit("36+12", 5), replaceNumber("36+2", 4, "12"))
    assertEquals(InputEdit("36+12", 5), replaceNumber("36+", 3, "12"))
    assertEquals(InputEdit("12", 2), replaceNumber("−5", 2, "12"))
    assertEquals(InputEdit("(−12)", 5), replaceNumber("−5", 2, "(−12)"))
    assertEquals(InputEdit("36−12", 5), replaceNumber("36−2", 4, "12"))
    assertEquals(InputEdit("2^12", 4), replaceNumber("2^−3", 4, "12"))
    assertEquals(InputEdit("7", 1), replaceNumber("2E5", 3, "7"))
    assertEquals(InputEdit("√7", 2), replaceNumber("√9", 2, "7"))
    // a function result stays, the value follows it
    assertEquals(InputEdit("sin(30)12", 9), replaceNumber("sin(30)", 7, "12"))
  }

  @Test
  fun clearEntry_removesTheTypedNumber() {
    assertEquals(InputEdit("12+", 3), clearEntry("12+34", 5))
    assertEquals(InputEdit("", 0), clearEntry("1.5E−3", 6))
    // a unary minus goes with its number, a subtraction stays
    assertEquals(InputEdit("2×", 2), clearEntry("2×−5", 4))
    assertEquals(InputEdit("2−", 2), clearEntry("2−5", 3))
    // only the part before the cursor
    assertEquals(InputEdit("1++2", 2), clearEntry("1+9+2", 3))
    assertNull(clearEntry("12+", 3))
    assertNull(clearEntry("sin(30)", 7))
    assertNull(clearEntry("", 0))
  }

  @Test
  fun logBase_dividesNaturalLogs() {
    assertEquals(InputEdit("(ln(8)÷ln(", 10), logBase("8", 1))
    assertEquals(InputEdit("2÷(ln(8)÷ln(", 12), logBase("2÷8", 3))
    assertEquals(InputEdit("2+", 2), logBase("2+", 2))
  }
}
