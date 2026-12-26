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

private val unit = UnitRows(UnitGroup.SPEED)

internal val speedCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(millimeter_per_hour, "1", unit_millimeter_per_hour, unit_millimeter_per_hour_short),
        unit(millimeter_per_minute, "60", unit_millimeter_per_minute, unit_millimeter_per_minute_short),
        unit(millimeter_per_second, "3600", unit_millimeter_per_second, unit_millimeter_per_second_short),
        unit(centimeter_per_hour, "10", unit_centimeter_per_hour, unit_centimeter_per_hour_short),
        unit(centimeter_per_minute, "600", unit_centimeter_per_minute, unit_centimeter_per_minute_short),
        unit(centimeter_per_second, "36000", unit_centimeter_per_second, unit_centimeter_per_second_short),
        unit(meter_per_hour, "1000", unit_meter_per_hour, unit_meter_per_hour_short),
        unit(meter_per_minute, "60000", unit_meter_per_minute, unit_meter_per_minute_short),
        unit(meter_per_second, "3600000", unit_meter_per_second, unit_meter_per_second_short),
        unit(kilometer_per_hour, "1000000", unit_kilometer_per_hour, unit_kilometer_per_hour_short),
        unit(kilometer_per_minute, "60000000", unit_kilometer_per_minute, unit_kilometer_per_minute_short),
        unit(kilometer_per_second, "3600000000", unit_kilometer_per_second, unit_kilometer_per_second_short),
        unit(foot_per_hour, "304.8", unit_foot_per_hour, unit_foot_per_hour_short),
        unit(foot_per_minute, "18288", unit_foot_per_minute, unit_foot_per_minute_short),
        unit(foot_per_second, "1097280", unit_foot_per_second, unit_foot_per_second_short),
        unit(yard_per_hour, "914.4", unit_yard_per_hour, unit_yard_per_hour_short),
        unit(yard_per_minute, "54864", unit_yard_per_minute, unit_yard_per_minute_short),
        unit(yard_per_second, "3291840", unit_yard_per_second, unit_yard_per_second_short),
        unit(mile_per_hour, "1609344", unit_mile_per_hour, unit_mile_per_hour_short),
        unit(mile_per_minute, "96560640", unit_mile_per_minute, unit_mile_per_minute_short),
        unit(mile_per_second, "5793638400", unit_mile_per_second, unit_mile_per_second_short),
        unit(minute_per_kilometer, "60000000", unit_minute_per_kilometer, unit_minute_per_kilometer_short, true),
        unit(minute_per_mile, "96560640", unit_minute_per_mile, unit_minute_per_mile_short, true),
        unit(hour_per_kilometer, "1000000", unit_hour_per_kilometer, unit_hour_per_kilometer_short, true),
        unit(hour_per_mile, "1609344", unit_hour_per_mile, unit_hour_per_mile_short, true),
        unit(knot, "1852000", unit_knot, unit_knot_short),
        unit(velocity_of_light_in_vacuum, "1079252848800000", unit_velocity_of_light_in_vacuum, unit_velocity_of_light_in_vacuum_short),
        unit(cosmic_velocity_first, "28440000000", unit_cosmic_velocity_first, unit_cosmic_velocity_first_short),
        unit(cosmic_velocity_second, "40320000000", unit_cosmic_velocity_second, unit_cosmic_velocity_second_short),
        unit(cosmic_velocity_third, "60012000000", unit_cosmic_velocity_third, unit_cosmic_velocity_third_short),
        unit(earths_orbital_speed, "107154000000", unit_earths_orbital_speed, unit_earths_orbital_speed_short),
        unit(mach, "1236960000", unit_mach, unit_mach_short),
        unit(mach_si_standard, "1062167040", unit_mach_si_standard, unit_mach_si_standard_short),
      )
    }
  }
}
