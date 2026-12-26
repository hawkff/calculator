/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter.collections

import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.setMaxScale
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit

/** Temperature scales have offsets, so every conversion goes through kelvin. */
private class TemperatureUnit(
  override val id: String,
  override val displayName: StringResource,
  override val shortName: StringResource,
  val toKelvin: (KBigDecimal) -> KBigDecimal,
  val fromKelvin: (KBigDecimal) -> KBigDecimal,
) : BasicUnit.Default {
  override val group: UnitGroup = UnitGroup.TEMPERATURE
  override val factor: KBigDecimal = KBigDecimal.ONE
  override val backward: Boolean = false

  override fun convert(unitTo: BasicUnit.Default, value: KBigDecimal): KBigDecimal {
    if (unitTo.id == id || unitTo !is TemperatureUnit) return value
    return unitTo.fromKelvin(toKelvin(value.setMaxScale()))
  }
}

private val absoluteZeroCelsius = KBigDecimal("273.15")
private val absoluteZeroFahrenheit = KBigDecimal("459.67")
private val five = KBigDecimal("5")
private val nine = KBigDecimal("9")
private val oneDotEight = KBigDecimal("1.8")

internal val temperatureCollection: List<BasicUnit> by lazy {
  listOf(
    TemperatureUnit(
      id = UnitID.celsius,
      displayName = Res.string.unit_celsius,
      shortName = Res.string.unit_celsius_short,
      toKelvin = { it.plus(absoluteZeroCelsius) },
      fromKelvin = { it.minus(absoluteZeroCelsius) },
    ),
    TemperatureUnit(
      id = UnitID.fahrenheit,
      displayName = Res.string.unit_fahrenheit,
      shortName = Res.string.unit_fahrenheit_short,
      toKelvin = { it.plus(absoluteZeroFahrenheit).times(five).div(nine) },
      fromKelvin = { it.times(oneDotEight).minus(absoluteZeroFahrenheit) },
    ),
    TemperatureUnit(
      id = UnitID.kelvin,
      displayName = Res.string.unit_kelvin,
      shortName = Res.string.unit_kelvin_short,
      toKelvin = { it },
      fromKelvin = { it },
    ),
    TemperatureUnit(
      id = UnitID.rankine,
      displayName = Res.string.unit_rankine,
      shortName = Res.string.unit_rankine_short,
      toKelvin = { it.times(five).div(nine) },
      fromKelvin = { it.times(oneDotEight) },
    ),
  )
}
