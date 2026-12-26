/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter

import calculator.core.common.generated.resources.*
import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.data.converter.ConverterResult
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.unit.NormalUnit

class ConverterResultFormatTest {
  private val symbols = FormatterSymbols(Token.Period, Token.Comma, false)

  private class Case(
    val whole: String,
    val rest: String,
    val footInch: String,
    val poundOunce: String,
  )

  private val cases =
    listOf(
      Case("-1", "-2", "−1ft −2in", "−1lbs −2oz"),
      Case("0", "0", "0", "0"),
      Case("0", "123", "0ft 123in", "0lbs 123oz"),
      Case("123", "0", "123", "123"),
      Case("123", "456", "123ft 456in", "123lbs 456oz"),
      // a rest that rounds up to a whole one is carried over
      Case("5", "11.99999", "6", "5lbs 12oz"),
      Case("5", "15.99999", "5ft 16in", "6"),
      Case("-5", "-11.99999", "−6", "−5lbs −12oz"),
    )

  // only the ratio of the factors matters here, not the group or the names
  private fun unit(id: String, factor: String) =
    NormalUnit(
      id,
      KBigDecimal(factor),
      UnitGroup.LENGTH,
      Res.string.unit_foot,
      Res.string.unit_foot_short,
    )

  /** Feet and inches, pounds and ounces: the whole part, then the rest. */
  @Test
  fun split() =
    cases.forEach {
      val whole = KBigDecimal(it.whole)
      val rest = KBigDecimal(it.rest)
      val foot = unit(UnitID.foot, "12")
      val inch = unit(UnitID.inch, "1")
      val pound = unit(UnitID.pound, "16")
      val ounce = unit(UnitID.ounce, "1")

      val footInch = ConverterResult.Split(whole, rest, foot, inch)
      assertEquals(it.footInch, footInch.format("ft", "in", 3, symbols))
      val poundOunce = ConverterResult.Split(whole, rest, pound, ounce)
      assertEquals(it.poundOunce, poundOunce.format("lbs", "oz", 3, symbols))
    }

  @Test
  fun time() {
    fun format(negative: Boolean, vararg parts: Pair<String, String>) =
      ConverterResult.Time(
          negative,
          parts.map { (id, value) -> unit(id, "1") to KBigDecimal(value) },
        )
        .format(parts.map { (id, _) -> id.take(1) }, 3, symbols)

    assertEquals("0", format(false))
    assertEquals("1.234d 5m", format(false, UnitID.day to "1234", UnitID.minute to "5"))
    assertEquals("−5h", format(true, UnitID.hour to "5"))
    // the zeros of the calculation are not shown
    assertEquals("0,5a", format(false, UnitID.attosecond to "0.5000000000"))
  }
}
