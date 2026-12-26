/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

class KBigDecimalUtilsTest {
  @Test
  fun toFormattedString_test() {
    val defaultPrecision = 3
    val outputFormats =
      listOf(OutputFormat.PLAIN, OutputFormat.ALLOW_ENGINEERING, OutputFormat.FORCE_ENGINEERING)

    // input, expected in every output format
    listOf(
        "0" to "0", // zero
        "0.0000" to "0", // zero with scale
        "-123" to "-123", // negative with no scale
        "-123.0000" to "-123", // negative with some trailing zeros
        "-123.4567" to "-123.457", // negative with some scale
        "123" to "123", // positive with no scale
        "123.0000" to "123", // positive with some trailing zeros
        "123.4567" to "123.457", // positive with some scale
      )
      .forEach { (input, expected) ->
        outputFormats.forEach { outputFormat ->
          assertEquals(
            expected,
            KBigDecimal(input).toFormattedString(defaultPrecision, outputFormat),
            "$input in output format $outputFormat",
          )
        }
      }
  }

  @Test
  fun toFormattedString_exponent_test() {
    val precision = 3
    val auto = OutputFormat.ALLOW_ENGINEERING
    val force = OutputFormat.FORCE_ENGINEERING

    // integers with trailing zeros stay plain in auto mode
    assertEquals("40", KBigDecimal("40").toFormattedString(precision, auto))
    assertEquals("1000000", KBigDecimal("1000000").toFormattedString(precision, auto))
    assertEquals("-40", KBigDecimal("-40.000").toFormattedString(precision, auto))

    // auto mode switches to scientific notation for very large and very small values
    assertEquals("1.235E+17", KBigDecimal("123456789012345678").toFormattedString(precision, auto))
    assertEquals("1E+15", KBigDecimal("999999999999999.9999").toFormattedString(precision, auto))
    assertEquals("1.235E-7", KBigDecimal("0.000000123456").toFormattedString(precision, auto))
    assertEquals("0.000001", KBigDecimal("0.00000123").toFormattedString(precision, auto))
    // without writing out the million zeros first
    assertEquals("1E-999999", KBigDecimal("1E-999999").toFormattedString(precision, auto))
    assertEquals("1.97E+77", KBigDecimal("1.97E77").toFormattedString(precision, auto))

    // precision applies to the mantissa
    assertEquals("123.457E+9", KBigDecimal("123456789000").toFormattedString(precision, force))
    assertEquals("123.456E-9", KBigDecimal("0.000000123456").toFormattedString(precision, force))
    assertEquals("1E+3", KBigDecimal("1000").toFormattedString(precision, force))
    assertEquals("40", KBigDecimal("40").toFormattedString(precision, force))
    assertEquals("-12E+6", KBigDecimal("-12000000").toFormattedString(precision, force))
  }

  @Test
  fun toFormattedString_standard_test() {
    // input, expected; the precision does not matter
    listOf(
        "0" to "0",
        "0.0000" to "0",
        "0.333333333333" to "0.333333333",
        "0.666666666666" to "0.666666667",
        "1234.5678912" to "1234.56789",
        "-1234.5678912" to "-1234.56789",
        "123.4567" to "123.4567",
        "40.000" to "40",
        "123456789" to "123456789",
        "0.0123456789" to "0.012345679",
        "0.000001" to "0.000001",
        // the digits run out: scientific notation with nine significant digits
        "1234567890" to "1.23456789E+9",
        "-1234567890" to "-1.23456789E+9",
        "1000000000" to "1E+9",
        "999999999.5" to "1E+9",
        "999999999.4" to "999999999",
        "0.000000123456789123" to "1.23456789E-7",
        "0.00000099999999999" to "0.000001",
        "1E-999999" to "1E-999999",
        "1.97E77" to "1.97E+77",
      )
      .forEach { (input, expected) ->
        listOf(0, 3, MAX_SCALE).forEach { precision ->
          assertEquals(
            expected,
            KBigDecimal(input).toFormattedString(precision, OutputFormat.STANDARD),
            "$input with precision $precision",
          )
        }
      }
  }

  @Test
  fun trimZeros_test() {
    // input, expected
    listOf(
        "0" to "0", // zero
        "0.0000" to "0", // zero with scale
        "-123" to "-123", // negative with no scale
        "-123.0000" to "-123", // negative with some trailing zeros
        "-123.4567" to "-123.4567", // negative with some scale
        "123" to "123", // positive with no scale
        "123.0000" to "123", // positive with some trailing zeros
        "123.4567" to "123.4567", // positive with some scale
      )
      .forEach { (input, expected) ->
        assertEquals(KBigDecimal(expected), KBigDecimal(input).trimZeros(), input)
      }
  }

  @Test
  fun isEqualTo_test() {
    listOf(
        ComparisonCase("0", "0", isEqual = true, isGreater = false, isLess = false),
        // scale should not matter
        ComparisonCase("0.000", "0.000000", isEqual = true, isGreater = false, isLess = false),
        ComparisonCase("0.1234", "0.1234000", isEqual = true, isGreater = false, isLess = false),
        ComparisonCase("0.1234", "0.1234567", isEqual = false, isGreater = false, isLess = true),
        ComparisonCase("0.1234567", "0.1234", isEqual = false, isGreater = true, isLess = false),
      )
      .forEach {
        val leftSide = KBigDecimal(it.left)
        val rightSide = KBigDecimal(it.right)
        val message = "${it.left} vs ${it.right}"
        assertEquals(it.isEqual, leftSide.isEqualTo(rightSide), message)
        assertEquals(it.isGreater, leftSide.isGreaterThan(rightSide), message)
        assertEquals(it.isLess, leftSide.isLessThan(rightSide), message)
      }
  }

  @Test
  fun setMinimumRequiredScale_test() {
    // input, preferred scale, expected
    listOf(
        // prefer scale of 2, which is too low
        Triple(KBigDecimal("0.000000123456"), 2, "0.0000001"),
        // prefer scale of 15, which is too high
        Triple(KBigDecimal("0.000000123456"), 15, "0.000000123456000"),
        // prefer scale of 9, which will cut this value
        Triple(KBigDecimal("0.000000123456"), 9, "0.000000123"),
        // small, but has no leading zeroes in fractional part, should use preferred scale
        Triple(KBigDecimal("0.123456"), 3, "0.123"),
        // big value
        Triple(KBigDecimal("123.000000123456"), 9, "123.000000123"),
        // zero without scale
        Triple(KBigDecimal("0"), 3, "0"),
        // big value without scale
        Triple(KBigDecimal("123"), 3, "123"),
        // big value without negative scale
        Triple(KBigDecimal("0").setScale(-190, KRoundingMode.HALF_EVEN), 3, "0"),
      )
      .forEach { (bd, prefScale, expected) ->
        assertEquals(expected, bd.setMinimumRequiredScale(prefScale).toPlainString(), "$bd")
      }
  }

  private data class ComparisonCase(
    val left: String,
    val right: String,
    val isEqual: Boolean,
    val isGreater: Boolean,
    val isLess: Boolean,
  )
}
