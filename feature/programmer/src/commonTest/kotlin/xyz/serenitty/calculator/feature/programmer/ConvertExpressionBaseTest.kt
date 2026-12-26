/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.programmer

import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.DataUnit

class ConvertExpressionBaseTest {
  private data class Conversion(
    val expression: String,
    val fromBase: Int,
    val toBase: Int,
    val expected: String,
  )

  @Test
  fun convertExpressionBase_convertsNumbersAndKeepsOperators() {
    listOf(
        Conversion("1", 2, 16, "1"),
        Conversion("A", 16, 2, "1010"),
        Conversion("101", 2, 10, "5"),
        Conversion("10", 10, 16, "A"),
        Conversion("101+11", 2, 16, "5+3"),
        Conversion("101xor11", 2, 16, "5xor3"),
        Conversion("110and101", 2, 16, "6and5"),
        // hex digits stay uppercase
        Conversion("AxorC", 16, 2, "1010xor1100"),
        Conversion("", 2, 10, ""),
        // non digit parts stay unchanged
        Conversion("101==11&&AA!=FF", 2, 16, "5==3&&AA!=FF"),
        Conversion("AandBxorCorD", 16, 10, "10and11xor12or13"),
        // lowercase operator letters are not hex digits
        Conversion("FandA", 16, 10, "15and10"),
        Conversion("AorBxorCandDnandEnorF", 16, 10, "10or11xor12and13nand14nor15"),
      )
      .forEach {
        assertEquals(
          it.expected,
          convertExpressionBase(it.expression, it.fromBase, it.toBase, DataUnit.QWORD),
          "$it",
        )
      }
  }
}
