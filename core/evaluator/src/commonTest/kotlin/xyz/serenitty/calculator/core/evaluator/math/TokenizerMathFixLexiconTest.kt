/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import kotlin.test.Test
import kotlin.test.assertEquals

class TokenizerMathFixLexiconTest {

  @Test
  fun `missing multiply`() {
    assertLex("2×(69−420)", "2(69−420)")

    assertLex("0.×(69−420)", "0.(69−420)")

    assertLex(".0×(69−420)", ".0(69−420)")

    assertLex(".×(69−420)", ".(69−420)")

    assertLex("2×(69−420)×(23−4)×cos(9)×tan((sin⁻¹(.9)))", "2(69−420)(23−4)cos(9)tan((sin⁻¹(.9)))")

    assertLex("e×e+π", "ee+π")

    assertLex("(69)×420", "(69)420")

    assertLex("123!×456", "123!456")

    assertLex("50%×(8)", "50%(8)")

    assertLex("50%×π", "50%π")
  }

  @Test
  fun `balanced brackets`() {
    assertLex("123×(12+4)", "123(12+4")

    assertLex("12312+4", "12312+4")

    assertLex("123)))×12+4", "123)))12+4")

    assertLex("sin(cos(tan(3)))", "sin(cos(tan(3")

    assertLex("sin(cos(tan(3)))", "sin(cos(tan(3)")

    assertLex("sin(cos(tan(3)))", "sin(cos(tan(3))")
  }

  @Test
  fun `scientific notation`() {
    assertLex("(1.2×10^3)", "1.2E+3")

    assertLex("(1.2×10^(−3))", "1.2E−3")

    assertLex("(1.2×10^3)+(4.5×10^6)", "1.2E+3+4.5E+6")

    assertLex("1÷(4×10^(−2))", "1÷4E−2")
  }

  @Test
  fun sexagesimal() {
    assertLex("1.5", "1:30")

    assertLex("8.5+1.5", "8:30+1:30")

    assertLex("2.0125", "2:0:45")

    // separator without a number after it is ignored
    assertLex("8", "8:")
  }

  private fun assertLex(expected: String, actual: String) =
    assertEquals(expected, actual.tokenizeMath().joinToString("") { it.symbol })
}
