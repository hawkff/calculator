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

private val unit = UnitRows(UnitGroup.ACCELERATION)

internal val accelerationCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(attometer_per_square_second, "1", unit_attometer_per_square_second, unit_attometer_per_square_second_short),
        unit(femtometer_per_square_second, "1000", unit_femtometer_per_square_second, unit_femtometer_per_square_second_short),
        unit(picometer_per_square_second, "1000000", unit_picometer_per_square_second, unit_picometer_per_square_second_short),
        unit(nanometer_per_square_second, "1000000000", unit_nanometer_per_square_second, unit_nanometer_per_square_second_short),
        unit(micrometer_per_square_second, "1000000000000", unit_micrometer_per_square_second, unit_micrometer_per_square_second_short),
        unit(millimeter_per_square_second, "1000000000000000", unit_millimeter_per_square_second, unit_millimeter_per_square_second_short),
        unit(centimeter_per_square_second, "10000000000000000", unit_centimeter_per_square_second, unit_centimeter_per_square_second_short),
        unit(decimeter_per_square_second, "100000000000000000", unit_decimeter_per_square_second, unit_decimeter_per_square_second_short),
        unit(meter_per_square_second, "1000000000000000000", unit_meter_per_square_second, unit_meter_per_square_second_short),
        unit(kilometer_per_square_second, "1000000000000000000000", unit_kilometer_per_square_second, unit_kilometer_per_square_second_short),
        unit(dekameter_per_square_second, "10000000000000000000", unit_dekameter_per_square_second, unit_dekameter_per_square_second_short),
        unit(hectometer_per_square_second, "100000000000000000000", unit_hectometer_per_square_second, unit_hectometer_per_square_second_short),
        unit(gal, "10000000000000000", unit_gal, unit_gal_short),
        unit(mercury_surface_gravity, "3700000000000000000", unit_mercury_surface_gravity, unit_mercury_surface_gravity_short),
        unit(venus_surface_gravity, "8870000000000000000", unit_venus_surface_gravity, unit_venus_surface_gravity_short),
        unit(earth_surface_gravity, "9806650000000000000", unit_earth_surface_gravity, unit_earth_surface_gravity_short),
        unit(mars_surface_gravity, "3710000000000000000", unit_mars_surface_gravity, unit_mars_surface_gravity_short),
        unit(jupiter_surface_gravity, "24790000000000000000", unit_jupiter_surface_gravity, unit_jupiter_surface_gravity_short),
        unit(saturn_surface_gravity, "10440000000000000000", unit_saturn_surface_gravity, unit_saturn_surface_gravity_short),
        unit(uranus_surface_gravity, "8870000000000000000", unit_uranus_surface_gravity, unit_uranus_surface_gravity_short),
        unit(neptune_surface_gravity, "11150000000000000000", unit_neptune_surface_gravity, unit_neptune_surface_gravity_short),
        unit(sun_surface_gravity, "274000000000000000000", unit_sun_surface_gravity, unit_sun_surface_gravity_short),
      )
    }
  }
}
