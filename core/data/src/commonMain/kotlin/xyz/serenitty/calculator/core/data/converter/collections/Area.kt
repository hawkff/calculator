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

private val unit = UnitRows(UnitGroup.AREA)

internal val areaCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(cent, "40468564224000", unit_cent, unit_cent_short),
        unit(are, "100000000000000", unit_are, unit_are_short),
        unit(acre, "4046856422400000", unit_acre, unit_acre_short),
        unit(hectare, "10000000000000000", unit_hectare, unit_hectare_short),
        unit(square_foot, "92903040000", unit_square_foot, unit_square_foot_short),
        unit(square_mile, "2589988110336000000", unit_square_mile, unit_square_mile_short),
        unit(square_yard, "836127360000", unit_square_yard, unit_square_yard_short),
        unit(square_inch, "645160000", unit_square_inch, unit_square_inch_short),
        unit(square_micrometer, "1", unit_square_micrometer, unit_square_micrometer_short),
        unit(square_millimeter, "1000000", unit_square_millimeter, unit_square_millimeter_short),
        unit(square_centimeter, "100000000", unit_square_centimeter, unit_square_centimeter_short),
        unit(square_decimeter, "10000000000", unit_square_decimeter, unit_square_decimeter_short),
        unit(square_meter, "1000000000000", unit_square_meter, unit_square_meter_short),
        unit(square_kilometer, "1000000000000000000", unit_square_kilometer, unit_square_kilometer_short),
        unit(electron_cross_section, "0.000000000000000066524587051", unit_electron_cross_section, unit_electron_cross_section_short),
      )
    }
  }
}
