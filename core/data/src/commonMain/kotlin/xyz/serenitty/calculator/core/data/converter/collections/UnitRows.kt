/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter.collections

import org.jetbrains.compose.resources.StringResource
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit
import xyz.serenitty.calculator.core.model.converter.unit.NormalUnit

/** Makes the units of one [group], so that its table needs one row per unit. */
internal class UnitRows(private val group: UnitGroup) {
  operator fun invoke(
    id: String,
    factor: String,
    name: StringResource,
    shortName: StringResource,
    backward: Boolean = false,
  ): BasicUnit = NormalUnit(id, KBigDecimal(factor), group, name, shortName, backward)
}

/** Every unit. Groups and units keep this order in lists without another sorting. */
internal val allUnits: List<BasicUnit> by lazy {
  lengthCollection +
    massCollection +
    speedCollection +
    temperatureCollection +
    areaCollection +
    timeCollection +
    volumeCollection +
    dataCollection +
    pressureCollection +
    accelerationCollection +
    energyCollection +
    powerCollection +
    angleCollection +
    dataTransferCollection +
    fluxCollection +
    numberBaseCollection +
    electrostaticCapacitance +
    prefixCollection +
    forceCollection +
    torqueCollection +
    flowRateCollection +
    luminanceCollection +
    fuelConsumptionCollection
}
