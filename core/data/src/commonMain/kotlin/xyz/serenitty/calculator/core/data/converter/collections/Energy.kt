/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter.collections

import calculator.core.common.generated.resources.*
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit

private val unit = UnitRows(UnitGroup.ENERGY)

internal val energyCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(electron_volt, "0.1602176634", unit_electron_volt, unit_electron_volt_short),
        unit(attojoule, "1.00", unit_attojoule, unit_attojoule_short),
        unit(joule, "1000000000000000000", unit_joule, unit_joule_short),
        unit(watt_second, "1000000000000000000", unit_watt_second, unit_watt_second_short),
        unit(kilojoule, "1000000000000000000000", unit_kilojoule, unit_kilojoule_short),
        unit(watt_hour, "3600000000000000000000", unit_watt_hour, unit_watt_hour_short),
        unit(megajoule, "1000000000000000000000000", unit_megajoule, unit_megajoule_short),
        unit(kilowatt_hour, "3600000000000000000000000", unit_kilowatt_hour, unit_kilowatt_hour_short),
        unit(gigajoule, "1000000000000000000000000000", unit_gigajoule, unit_gigajoule_short),
        unit(energy_ton, "4184000000000000000000000000", unit_energy_ton, unit_energy_ton_short),
        unit(kiloton, "4184000000000000000000000000000", unit_kiloton, unit_kiloton_short),
        unit(megaton, "4184000000000000000000000000000000", unit_megaton, unit_megaton_short),
        unit(gigaton, "4184000000000000000000000000000000000", unit_gigaton, unit_gigaton_short),
        unit(energy_horse_power_metric, "2647795500000000000000000", unit_energy_horse_power_metric, unit_energy_horse_power_metric_short),
        unit(calorie_th, "4184000000000000000", unit_calorie_th, unit_calorie_th_short),
        unit(calorie_it, "4186800000000000000", unit_calorie_it, unit_calorie_it_short),
        unit(kilocalorie_th, "4184000000000000000000", unit_kilocalorie_th, unit_kilocalorie_th_short),
        unit(btu_th, "1054350264488888888888.888889", unit_btu_th, unit_btu_th_short),
        unit(btu_it, "1055055852620000000000", unit_btu_it, unit_btu_it_short),
      )
    }
  }
}
