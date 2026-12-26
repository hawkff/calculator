/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.programmer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.runTest
import xyz.serenitty.calculator.core.common.DataUnit
import xyz.serenitty.calculator.core.evaluator.ExpressionException

class CalculateExpressionProgrammerTest {
  @Test
  fun `simple number base10`() = runTest {
    assertEquals("123", programmerCalculateExpression("123", 10, DataUnit.QWORD))
    // cut to the word size like the result of any operation
    assertEquals("44", programmerCalculateExpression("300", 10, DataUnit.BYTE))
  }

  @Test
  fun `base16 expressions`() = runTest {
    listOf(
        "123+ABC+DEF" to "19CE",
        "123×ABC×DEF" to "AA04690C",
        // decimals are not allowed
        "123÷ABC" to "0",
        "8÷2" to "4",
        "−ABC" to "FFFFFFFFFFFFF544",
        "−FFFFFFFFFFFFF544" to "ABC",
        "123and3" to "3",
        "Aand1" to "0",
        "123lsh3" to "918",
        "Alsh1" to "14",
        "123mod3" to "0",
        "Amod1" to "0",
        "123nand3" to "FFFFFFFFFFFFFFFC",
        "Anand1" to "FFFFFFFFFFFFFFFF",
        "123nor3" to "FFFFFFFFFFFFFEDC",
        "Anor1" to "FFFFFFFFFFFFFFF4",
        "123or3" to "123",
        "Aor1" to "B",
        "123rsh3" to "24",
        "Arsh1" to "5",
        "123xor3" to "120",
        "Axor1" to "B",
        "not3" to "FFFFFFFFFFFFFFFC",
        "notA" to "FFFFFFFFFFFFFFF5",
        // every bit shifted out, without building the huge number first
        "1lsh3F" to "8000000000000000",
        "1lsh40" to "0",
        "1lsh7FFFFFFF" to "0",
        "8rsh40" to "0",
        "8rsh100000000" to "0",
        "−8rsh100000000" to "FFFFFFFFFFFFFFFF",
        // a negative count is a huge unsigned one
        "1rsh−7FFFFFFF" to "0",
        "1lsh−7FFFFFFF" to "0",
        "1rol100000000" to "1",
        "1rol−1" to "8000000000000000",
        "1ror100000001" to "8000000000000000",
      )
      .forEach { (input, expected) ->
        assertEquals(expected, programmerCalculateExpression(input, 16, DataUnit.QWORD), input)
      }
  }

  @Test
  fun `modulo by zero`() = runTest {
    assertFailsWith<ExpressionException.DivideByZero> {
      programmerCalculateExpression("5mod0", 16, DataUnit.QWORD)
    }
  }
}
