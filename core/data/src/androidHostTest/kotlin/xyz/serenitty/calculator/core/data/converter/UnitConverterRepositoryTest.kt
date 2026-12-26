/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.trimZeros
import xyz.serenitty.calculator.core.evaluator.ExpressionException
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.UnitsListSorting

class UnitConverterRepositoryTest {
  private val unitsRepository = UnitsRepository(UnitsDaoInMemory())
  private val unitConverterRepo = UnitConverterRepository(unitsRepository)

  private suspend fun convert(
    from: String,
    to: String,
    value1: String,
    value2: String = "",
    formatTime: Boolean = false,
  ) = unitConverterRepo.convert(from, to, value1, value2, formatTime)

  private fun assertValue(expected: String, actual: KBigDecimal) =
    assertEquals(KBigDecimal(expected).trimZeros(), actual.trimZeros())

  @Test
  fun convert_timeFormatted() = runTest {
    val minus = Token.Minus.symbol
    listOf(
        Triple(UnitID.attosecond, "${minus}28", "-28 attosecond"),
        Triple(UnitID.attosecond, "0", ""),
        Triple(UnitID.attosecond, "${minus}0", ""),
        Triple(UnitID.attosecond, "0.05", "0.05 attosecond"),
        Triple(UnitID.attosecond, "0.5", "0.5 attosecond"),
        Triple(UnitID.attosecond, "90.005", "90.005 attosecond"),
        Triple(UnitID.nanosecond, "0.5", "500000000 attosecond"),
        Triple(UnitID.nanosecond, "1÷3×3", "1 nanosecond"),
        Triple(UnitID.nanosecond, "90.005", "90 nanosecond, 5000000 attosecond"),
        Triple(UnitID.microsecond, "0.5", "500 nanosecond"),
        Triple(UnitID.microsecond, "90.005", "90 microsecond, 5 nanosecond"),
        Triple(UnitID.millisecond, "0.5", "500 microsecond"),
        Triple(UnitID.millisecond, "90.005", "90 millisecond, 5 microsecond"),
        Triple(UnitID.second, "0.5", "500 millisecond"),
        Triple(UnitID.second, "90.005", "1 minute, 30 second, 5 millisecond"),
        Triple(UnitID.minute, "0.5", "30 second"),
        Triple(UnitID.minute, "90.005", "1 hour, 30 minute, 300 millisecond"),
        Triple(UnitID.hour, "0.5", "30 minute"),
        Triple(UnitID.hour, "90.005", "3 day, 18 hour, 18 second"),
        Triple(UnitID.day, "0.5", "12 hour"),
        Triple(UnitID.day, "1÷3×3", "1 day"),
        Triple(UnitID.day, "90.005", "90 day, 7 minute, 12 second"),
      )
      .forEach { (unitId, value, expected) ->
        val result = convert(unitId, UnitID.day, value, formatTime = true) as ConverterResult.Time
        val parts =
          result.parts.joinToString { (unit, count) ->
            "${count.trimZeros().toPlainString()} ${unit.id}"
          }

        assertEquals("$unitId $value", expected, if (result.negative) "-$parts" else parts)
      }
  }

  /** Feet with inches and pounds with ounces, as input, output or both. */
  @Test
  fun convert_splitUnits() = runTest {
    val feet = convert(UnitID.inch, UnitID.foot, "72") as ConverterResult.Split
    assertValue("6", feet.whole)
    assertValue("0", feet.rest)

    val pounds = convert(UnitID.ounce, UnitID.pound, "72") as ConverterResult.Split
    assertValue("4", pounds.whole)
    assertValue("8", pounds.rest)

    val inches = convert(UnitID.foot, UnitID.inch, "72", "6") as ConverterResult.Default
    assertValue("870", inches.value)
    assertValue("72.5", inches.calculation)

    val ounces = convert(UnitID.pound, UnitID.ounce, "2", "8") as ConverterResult.Default
    assertValue("40", ounces.value)
    assertValue("2.5", ounces.calculation)

    val sameFeet = convert(UnitID.foot, UnitID.foot, "72", "6") as ConverterResult.Split
    assertValue("72", sameFeet.whole)
    assertValue("6", sameFeet.rest)
    assertEquals(UnitID.foot to UnitID.inch, sameFeet.wholeUnit.id to sameFeet.restUnit.id)

    val samePounds = convert(UnitID.pound, UnitID.pound, "2", "8") as ConverterResult.Split
    assertValue("2", samePounds.whole)
    assertValue("8", samePounds.rest)
    assertEquals(UnitID.pound to UnitID.ounce, samePounds.wholeUnit.id to samePounds.restUnit.id)
  }

  @Test
  fun convert_default() = runTest {
    val result = convert(UnitID.kilometer, UnitID.meter, "72") as ConverterResult.Default
    assertValue("72000", result.value)
    assertValue("72", result.calculation)
    assertEquals(ConverterResult.NumberBase("10"), convert(UnitID.decimal, UnitID.binary, "2"))
  }

  @Test
  fun convert_brokenInput() {
    assertThrows(NumberFormatException::class.java) {
      runBlocking { convert(UnitID.binary, UnitID.decimal, "7") }
    }
    assertThrows(ExpressionException.BadExpression::class.java) {
      runBlocking { convert(UnitID.kilometer, UnitID.meter, "!") }
    }
  }

  @Test
  fun filterUnitsAndBatchConvert() = runTest {
    unitsRepository.favorite(UnitID.inch)
    listOf(
        Triple(UnitID.yard, "10" to "", "360"),
        Triple(UnitID.foot, "10" to "6", "126"),
        Triple(UnitID.yard, "!!!" to "", null),
      )
      .forEach { (unitFromId, inputs, expected) ->
        val result =
          unitConverterRepo.filterUnitsAndBatchConvert(
            query = "",
            unitGroup = UnitGroup.LENGTH,
            favoritesOnly = true,
            sorting = UnitsListSorting.USAGE,
            unitFromId = unitFromId,
            input1 = inputs.first,
            input2 = inputs.second,
          )

        val item = result.getValue(UnitGroup.LENGTH).single()
        assertEquals(UnitID.inch, item.basicUnit.id)
        val value = (item.conversion as ConverterResult.Default?)?.value
        assertEquals("$unitFromId $inputs", expected, value?.trimZeros()?.toPlainString())
      }
  }
}
