/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.programmer

import kotlin.reflect.KFunction1
import kotlin.reflect.KFunction2
import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.BaseNumber
import xyz.serenitty.calculator.core.common.DataUnit

class BaseNumberTest {
  @Test
  fun `unary operations`() {
    listOf<Triple<KFunction1<BaseNumber, BaseNumber>, String, String>>(
        Triple(BaseNumber::negate, "7", "FFFFFFFFFFFFFFF9"),
        Triple(BaseNumber::negate, "FFFFFFFFFFFFFFF9", "7"),
        Triple(BaseNumber::not, "ff", "ffffffffffffff00"),
        Triple(BaseNumber::not, "ffffffffffffffff", "0"),
      )
      .forEach { (op, input, expected) ->
        assertEquals(
          BaseNumber(expected, 16, DataUnit.QWORD),
          op(BaseNumber(input, 16, DataUnit.QWORD)),
          "${op.name} $input",
        )
      }
  }

  @Test
  fun `binary operations`() {
    listOf(
        BinaryCase("ABCD", BaseNumber::plus, "ABCD", "1579A"),
        BinaryCase("ABCD", BaseNumber::plus, "ABCD", "579A", DataUnit.WORD),
        BinaryCase("10", BaseNumber::times, "3", "30"),
        BinaryCase("10", BaseNumber::div, "3", "5"),
        BinaryCase("8", BaseNumber::div, "9", "0"),
        BinaryCase("ff", BaseNumber::and, "f", "f"),
        BinaryCase("fffffffffffffff0", BaseNumber::and, "ff", "f0"),
        BinaryCase("ff", BaseNumber::or, "f", "ff"),
        BinaryCase("fffffffffffffff0", BaseNumber::or, "f", "ffffffffffffffff"),
        BinaryCase("ff", BaseNumber::nand, "f", "fffffffffffffff0"),
        BinaryCase("fffffffffffffff0", BaseNumber::nand, "ff", "ffffffffffffff0f"),
        BinaryCase("ff", BaseNumber::nor, "f", "ffffffffffffff00"),
        BinaryCase("fffffffffffffff0", BaseNumber::nor, "f", "0"),
        BinaryCase("ff", BaseNumber::xor, "f", "f0"),
        BinaryCase("fffffffffffffff0", BaseNumber::xor, "ff", "ffffffffffffff0f"),
        BinaryCase("ff", BaseNumber::lsh, "4", "ff0"),
        BinaryCase("ffffffffffffffff", BaseNumber::lsh, "4", "fffffffffffffff0"),
        BinaryCase("ff", BaseNumber::rsh, "4", "f"),
        BinaryCase("ffffffffffffff00", BaseNumber::rsh, "4", "fffffffffffffff0"),
        BinaryCase("1a", BaseNumber::mod, "5", "1"),
        BinaryCase("ffffffffffffffff", BaseNumber::mod, "10", "ffffffffffffffff"),
        BinaryCase("B3", BaseNumber::rol, "2", "CE", DataUnit.BYTE),
        BinaryCase("ABCD", BaseNumber::rol, "4", "BCDA", DataUnit.WORD),
        BinaryCase("FF", BaseNumber::rol, "4", "FF0"),
        BinaryCase("ABCD", BaseNumber::rol, "10", "ABCD", DataUnit.WORD),
        BinaryCase("B3", BaseNumber::ror, "2", "EC", DataUnit.BYTE),
        BinaryCase("ABCD", BaseNumber::ror, "4", "DABC", DataUnit.WORD),
        BinaryCase("FF0", BaseNumber::ror, "4", "FF"),
        BinaryCase("ABCD", BaseNumber::ror, "10", "ABCD", DataUnit.WORD),
      )
      .forEach { case ->
        val unit = case.dataUnit
        assertEquals(
          BaseNumber(case.expected, 16, unit),
          case.op(BaseNumber(case.left, 16, unit), BaseNumber(case.right, 16, unit)),
          "${case.left} ${case.op.name} ${case.right} ($unit)",
        )
      }
  }

  private data class BinaryCase(
    val left: String,
    val op: KFunction2<BaseNumber, BaseNumber, BaseNumber>,
    val right: String,
    val expected: String,
    val dataUnit: DataUnit = DataUnit.QWORD,
  )
}
