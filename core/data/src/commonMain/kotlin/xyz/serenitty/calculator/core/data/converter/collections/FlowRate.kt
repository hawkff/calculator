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

private val unit = UnitRows(UnitGroup.FLOW_RATE)

val flowRateCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(liter_per_hour, "3600000", unit_liter_per_hour, unit_liter_per_hour_short, true),
        unit(liter_per_minute, "60000", unit_liter_per_minute, unit_liter_per_minute_short, true),
        unit(liter_per_second, "1000", unit_liter_per_second, unit_liter_per_second_short, true),
        unit(milliliter_per_hour, "3600000000", unit_milliliter_per_hour, unit_milliliter_per_hour_short, true),
        unit(milliliter_per_minute, "60000000", unit_milliliter_per_minute, unit_milliliter_per_minute_short, true),
        unit(milliliter_per_second, "1000000", unit_milliliter_per_second, unit_milliliter_per_second_short, true),
        unit(cubic_meter_per_hour, "3600", unit_cubic_meter_per_hour, unit_cubic_meter_per_hour_short, true),
        unit(cubic_meter_per_minute, "60", unit_cubic_meter_per_minute, unit_cubic_meter_per_minute_short, true),
        unit(cubic_meter_per_second, "1", unit_cubic_meter_per_second, unit_cubic_meter_per_second_short, true),
        unit(cubic_millimeter_per_hour, "3600000000000", unit_cubic_millimeter_per_hour, unit_cubic_millimeter_per_hour_short, true),
        unit(cubic_millimeter_per_minute, "60000000000", unit_cubic_millimeter_per_minute, unit_cubic_millimeter_per_minute_short, true),
        unit(cubic_millimeter_per_second, "1000000000", unit_cubic_millimeter_per_second, unit_cubic_millimeter_per_second_short, true),
        unit(cubic_foot_per_hour, "127132.8001973589249015768372744095", unit_cubic_foot_per_hour, unit_cubic_foot_per_hour_short, true),
        unit(cubic_foot_per_minute, "2118.880003289315415026280621240158", unit_cubic_foot_per_minute, unit_cubic_foot_per_minute_short, true),
        unit(cubic_foot_per_second, "35.31466672148859025043801035400263", unit_cubic_foot_per_second, unit_cubic_foot_per_second_short, true),
        unit(gallons_per_hour_us, "951019.388489334295367639717792985", unit_gallon_per_hour_us, unit_gallon_per_hour_us_short, true),
        unit(gallons_per_minute_us, "15850.32314148890492279399529654975", unit_gallon_per_minute_us, unit_gallon_per_minute_us_short, true),
        unit(gallons_per_second_us, "264.1720523581484153798999216091625", unit_gallon_per_second_us, unit_gallon_per_second_us_short, true),
        unit(gallons_per_hour_imperial, "791889.2938767160350982932586024474", unit_gallon_per_hour_imperial, unit_gallon_per_hour_imperial_short, true),
        unit(gallons_per_minute_imperial, "13198.15489794526725163822097670746", unit_gallon_per_minute_imperial, unit_gallon_per_minute_imperial_short, true),
        unit(gallons_per_second_imperial, "219.9692482990877875273036829451243", unit_gallon_per_second_imperial, unit_gallon_per_second_imperial_short, true),
      )
    }
  }
}
