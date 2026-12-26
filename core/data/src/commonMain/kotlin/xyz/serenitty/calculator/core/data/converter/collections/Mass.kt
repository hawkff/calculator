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

private val unit = UnitRows(UnitGroup.MASS)

internal val massCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(electron_mass_rest, "0.00000000000000000000000000091093837139", unit_electron_mass_rest, unit_electron_mass_rest_short),
        unit(atomic_mass_unit, "0.00000000000000000000000166053906892", unit_atomic_mass_unit, unit_atomic_mass_unit_short),
        unit(microgram, "0.000001", unit_microgram, unit_microgram_short),
        unit(milligram, "0.001", unit_milligram, unit_milligram_short),
        unit(grain, "0.06479891", unit_grain, unit_grain_short),
        unit(gram, "1", unit_gram, unit_gram_short),
        unit(kilogram, "1000", unit_kilogram, unit_kilogram_short),
        unit(metric_ton, "1000000", unit_metric_ton, unit_metric_ton_short),
        unit(short_ton, "907184.74", unit_short_ton, unit_short_ton_short),
        unit(imperial_ton, "1016046.9088", unit_imperial_ton, unit_imperial_ton_short),
        unit(ounce, "28.349523125", unit_ounce, unit_ounce_short),
        unit(carat, "0.2", unit_carat, unit_carat_short),
        unit(pound, "453.59237", unit_pound, unit_pound_short),
        unit(stone_uk, "6350.29318", unit_stone_uk, unit_stone_uk_short),
        unit(mercury_mass, "330104000000000000000000000", unit_mercury_mass, unit_mercury_mass_short),
        unit(venus_mass, "4867320000000000000000000000", unit_venus_mass, unit_venus_mass_short),
        unit(earth_mass, "5972190000000000000000000000", unit_earth_mass, unit_earth_mass_short),
        unit(mars_mass, "641693000000000000000000000", unit_mars_mass, unit_mars_mass_short),
        unit(jupiter_mass, "1898130000000000000000000000000", unit_jupiter_mass, unit_jupiter_mass_short),
        unit(saturn_mass, "568319000000000000000000000000", unit_saturn_mass, unit_saturn_mass_short),
        unit(uranus_mass, "86810300000000000000000000000", unit_uranus_mass, unit_uranus_mass_short),
        unit(neptune_mass, "102410000000000000000000000000", unit_neptune_mass, unit_neptune_mass_short),
        unit(sun_mass, "1989100000000000000000000000000000", unit_sun_mass, unit_sun_mass_short),
      )
    }
  }
}
