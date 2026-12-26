/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.Logger
import xyz.serenitty.calculator.core.evaluator.math.calculateExpression
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.UnitsListSorting
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit

@Inject
class UnitConverterRepository(private val unitsRepo: UnitsRepository) {

  suspend fun filterUnitsAndBatchConvert(
    query: String,
    unitGroup: UnitGroup,
    favoritesOnly: Boolean,
    sorting: UnitsListSorting,
    unitFromId: String,
    input1: String,
    input2: String,
  ): Map<UnitGroup, List<UnitSearchResultItem>> =
    withContext(Dispatchers.Default) {
      val unitFrom = unitsRepo.getById(unitFromId)
      val units = unitsRepo.filter(query, listOf(unitGroup), favoritesOnly, sorting).toList()
      val converted =
        try {
          convertToEach(units, unitFrom, input1, input2)
        } catch (e: Exception) {
          Logger.e(e, LOG_TAG) { "Failed to batch convert" }
          units
        }
      converted.groupBy { it.basicUnit.group }
    }

  /** [value2] are the inches or ounces typed next to feet or pounds. */
  suspend fun convert(
    unitFromId: String,
    unitToId: String,
    value1: String,
    value2: String,
    formatTime: Boolean,
  ): ConverterResult {
    val unitFrom = unitsRepo.getById(unitFromId)
    val unitTo = unitsRepo.getById(unitToId)
    return when (unitFrom) {
      is BasicUnit.NumberBase -> convertNumberBase(unitFrom, unitTo, value1)
      is BasicUnit.Default -> {
        val value = calculateInput(unitFrom, value1, value2)
        if (formatTime && unitFrom.group == UnitGroup.TIME) splitTime(unitFrom, value)
        else splitUnit(unitTo, convertDefault(unitFrom, unitTo, value))
      }
    }
  }

  /** 5.5 feet are 5 feet and 6 inches, other units keep their [result]. */
  private fun splitUnit(unitTo: BasicUnit, result: ConverterResult.Default): ConverterResult {
    val smallerUnit = smallerUnit(unitTo) ?: return result
    val (whole, rest) = result.value.divideAndRemainder(KBigDecimal.ONE)
    unitTo as BasicUnit.Default
    return ConverterResult.Split(whole, unitTo.convert(smallerUnit, rest), unitTo, smallerUnit)
  }

  private suspend fun convertToEach(
    units: List<UnitSearchResultItem>,
    unitFrom: BasicUnit,
    input1: String,
    input2: String,
  ): List<UnitSearchResultItem> =
    when (unitFrom) {
      is BasicUnit.NumberBase ->
        units.map { it.copy(conversion = convertNumberBase(unitFrom, it.basicUnit, input1)) }
      is BasicUnit.Default -> {
        val value = calculateInput(unitFrom, input1, input2)
        units.map { it.copy(conversion = convertDefault(unitFrom, it.basicUnit, value)) }
      }
    }

  private fun convertDefault(unitFrom: BasicUnit.Default, unitTo: BasicUnit, value: KBigDecimal) =
    ConverterResult.Default(unitFrom.convert(unitTo as BasicUnit.Default, value), value)

  private fun convertNumberBase(unitFrom: BasicUnit.NumberBase, unitTo: BasicUnit, value: String) =
    ConverterResult.NumberBase(unitFrom.convert(unitTo as BasicUnit.NumberBase, value))

  private fun splitTime(unitFrom: BasicUnit.Default, value: KBigDecimal): ConverterResult.Time {
    val input = value.multiply(unitFrom.factor)
    // rounded first: 1÷3×3 days is 0.999…, a remainder rounded later would show 24 hours
    val rounded = input.abs().setScale(0, KRoundingMode.HALF_EVEN)
    // only less than a nanosecond has room for decimals
    var rest = if (rounded < unitsRepo.getById(UnitID.nanosecond).factor) input.abs() else rounded
    val parts =
      timeUnitIds.map { id ->
        val unit = unitsRepo.getById(id)
        val (count, remainder) = rest.divideAndRemainder(unit.factor)
        rest = remainder
        unit to count
      }
    val attoseconds = unitsRepo.getById(UnitID.attosecond) to rest
    return ConverterResult.Time(
      negative = input.signum() < 0,
      parts = (parts + attoseconds).filter { (_, count) -> count.signum() > 0 },
    )
  }

  /** The typed amount in [unit], with the second input for feet and pounds. */
  private suspend fun calculateInput(
    unit: BasicUnit.Default,
    input1: String,
    input2: String,
  ): KBigDecimal {
    val value = calculateExpression(input1)
    val smallerUnit = smallerUnit(unit) ?: return value
    return value + smallerUnit.convert(unit, calculateExpression(input2))
  }

  private fun smallerUnit(unit: BasicUnit): BasicUnit.Default? =
    smallerUnitIds[unit.id]?.let { unitsRepo.getById(it) as BasicUnit.Default }
}

private const val LOG_TAG = "UnitConverterRepo"

/** Feet are typed and shown with inches, 5 ft 11 in, and pounds with ounces, 3 lb 4 oz. */
private val smallerUnitIds = mapOf(UnitID.foot to UnitID.inch, UnitID.pound to UnitID.ounce)

/** Parts of a formatted time, attoseconds are what is left. */
private val timeUnitIds =
  listOf(
    UnitID.day,
    UnitID.hour,
    UnitID.minute,
    UnitID.second,
    UnitID.millisecond,
    UnitID.microsecond,
    UnitID.nanosecond,
  )
