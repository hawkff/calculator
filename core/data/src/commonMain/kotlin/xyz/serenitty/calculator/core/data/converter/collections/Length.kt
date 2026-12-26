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

private val unit = UnitRows(UnitGroup.LENGTH)

internal val lengthCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(attometer, "1", unit_attometer, unit_attometer_short),
        unit(angstrom, "100000000", unit_angstrom, unit_angstrom_short),
        unit(nanometer, "1000000000", unit_nanometer, unit_nanometer_short),
        unit(micrometer, "1000000000000", unit_micrometer, unit_micrometer_short),
        unit(millimeter, "1000000000000000", unit_millimeter, unit_millimeter_short),
        unit(centimeter, "10000000000000000", unit_centimeter, unit_centimeter_short),
        unit(decimeter, "100000000000000000", unit_decimeter, unit_decimeter_short),
        unit(meter, "1000000000000000000", unit_meter, unit_meter_short),
        unit(kilometer, "1000000000000000000000", unit_kilometer, unit_kilometer_short),
        unit(nautical_mile, "1852000000000000000000", unit_nautical_mile, unit_nautical_mile_short),
        unit(inch, "25400000000000000", unit_inch, unit_inch_short),
        unit(rack_unit, "44450000000000000", unit_rack_unit, unit_rack_unit_short),
        unit(foot, "304800000000000000", unit_foot, unit_foot_short),
        unit(yard, "914400000000000000", unit_yard, unit_yard_short),
        unit(mile, "1609344000000000000000", unit_mile, unit_mile_short),
        unit(astronomical_unit, "149597870700000000000000000000", unit_astronomical_unit, unit_astronomical_unit_short),
        unit(light_year, "9460730472580800000000000000000000", unit_light_year, unit_light_year_short),
        unit(parsec, "30856775814913672789139379577964720", unit_parsec, unit_parsec_short),
        unit(kiloparsec, "30856775814913672789139379577964720000", unit_kiloparsec, unit_kiloparsec_short),
        unit(megaparsec, "30856775814913672789139379577964716107319.2116040917980140402", unit_megaparsec, unit_megaparsec_short),
        unit(mercury_equatorial_radius, "2440500000000000000000000", unit_mercury_equatorial_radius, unit_mercury_equatorial_radius_short),
        unit(venus_equatorial_radius, "6051800000000000000000000", unit_venus_equatorial_radius, unit_venus_equatorial_radius_short),
        unit(earth_equatorial_radius, "6378137000000000000000000", unit_earth_equatorial_radius, unit_earth_equatorial_radius_short),
        unit(mars_equatorial_radius, "3396200000000000000000000", unit_mars_equatorial_radius, unit_mars_equatorial_radius_short),
        unit(jupiter_equatorial_radius, "71492000000000000000000000", unit_jupiter_equatorial_radius, unit_jupiter_equatorial_radius_short),
        unit(saturn_equatorial_radius, "60268000000000000000000000", unit_saturn_equatorial_radius, unit_saturn_equatorial_radius_short),
        unit(uranus_equatorial_radius, "25559000000000000000000000", unit_uranus_equatorial_radius, unit_uranus_equatorial_radius_short),
        unit(neptune_equatorial_radius, "24764000000000000000000000", unit_neptune_equatorial_radius, unit_neptune_equatorial_radius_short),
        unit(sun_equatorial_radius, "695700000000000000000000000", unit_sun_equatorial_radius, unit_sun_equatorial_radius_short),
      )
    }
  }
}
