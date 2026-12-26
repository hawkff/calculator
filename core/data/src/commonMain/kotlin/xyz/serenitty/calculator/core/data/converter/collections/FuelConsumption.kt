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

private val unit = UnitRows(UnitGroup.FUEL_CONSUMPTION)

val fuelConsumptionCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(kilometer_per_liter, "1", unit_km_per_l, unit_km_per_l_short),
        unit(liter_per_kilometer, "1", unit_l_per_km, unit_l_per_km_short, true),
        unit(liter_per_100_kilometer, "100", unit_l_per_100_km, unit_l_per_100_km_short, true),
        unit(mile_per_gallon_uk, "0.3540061899346471363303410183256381", unit_mi_per_gallon_uk, unit_mi_per_gallon_uk_short),
        unit(mile_per_gallon_us, "0.425143707430272003401149659442176", unit_mi_per_gallon_us, unit_mi_per_gallon_us_short),
        unit(mile_us_per_liter, "1.609344", unit_mi_us_per_l, unit_mi_us_per_l_short),
        unit(gallon_us_per_mile, "0.425143707430272003401149659442176", unit_gallon_us_per_mile, unit_gallon_us_per_mile_short, true),
        unit(gallon_uk_per_mile, "0.3540061899346471363303410183256381", unit_gallon_uk_per_mile, unit_gallon_uk_per_mile_short, true),
        unit(gallon_us_per_100_mile, "42.5143707430272003401149659442176", unit_gallon_us_per_100_mile, unit_gallon_us_per_100_mile_short, true),
        unit(gallon_uk_per_100_mile, "35.40061899346471363303410183256381", unit_gallon_uk_per_100_mile, unit_gallon_uk_per_100_mile_short, true),
      )
    }
  }
}
