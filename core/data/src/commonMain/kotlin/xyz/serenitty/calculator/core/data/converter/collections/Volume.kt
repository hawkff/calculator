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

private val unit = UnitRows(UnitGroup.VOLUME)

internal val volumeCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(attoliter, "1", unit_attoliter, unit_attoliter_short),
        unit(milliliter, "1000000000000000", unit_milliliter, unit_milliliter_short),
        unit(centiliter, "10000000000000000", unit_centiliter, unit_centiliter_short),
        unit(deciliter, "100000000000000000", unit_deciliter, unit_deciliter_short),
        unit(liter, "1000000000000000000", unit_liter, unit_liter_short),
        unit(us_liquid_gallon, "3785411784000000000", unit_us_liquid_gallon, unit_us_liquid_gallon_short),
        unit(us_liquid_quart, "946352946000000000", unit_us_liquid_quart, unit_us_liquid_quart_short),
        unit(us_liquid_pint, "473176473000000000", unit_us_liquid_pint, unit_us_liquid_pint_short),
        unit(us_legal_cup, "240000000000000000", unit_us_legal_cup, unit_us_legal_cup_short),
        unit(us_fluid_ounce, "29573529562500000", unit_us_fluid_ounce, unit_us_fluid_ounce_short),
        unit(us_tablespoon, "14786764781250000", unit_us_tablespoon, unit_us_tablespoon_short),
        unit(us_teaspoon, "4928921593750000", unit_us_teaspoon, unit_us_teaspoon_short),
        unit(imperial_gallon, "4546090000000000000", unit_imperial_gallon, unit_imperial_gallon_short),
        unit(imperial_quart, "1136522500000000000", unit_imperial_quart, unit_imperial_quart_short),
        unit(imperial_pint, "568261250000000000", unit_imperial_pint, unit_imperial_pint_short),
        unit(imperial_cup, "284130625000000000", unit_imperial_cup, unit_imperial_cup_short),
        unit(imperial_fluid_ounce, "28413062500000000", unit_imperial_fluid_ounce, unit_imperial_fluid_ounce_short),
        unit(imperial_tablespoon, "17758164062500000", unit_imperial_tablespoon, unit_imperial_tablespoon_short),
        unit(imperial_teaspoon, "5919388020833333.333333333333333333", unit_imperial_teaspoon, unit_imperial_teaspoon_short),
        unit(cubic_millimeter, "1000000000000", unit_cubic_millimeter, unit_cubic_millimeter_short),
        unit(cubic_centimeter, "1000000000000000", unit_cubic_centimeter, unit_cubic_centimeter_short),
        unit(cubic_meter, "1000000000000000000000", unit_cubic_meter, unit_cubic_meter_short),
        unit(cubic_kilometer, "1000000000000000000000000000000", unit_cubic_kilometer, unit_cubic_kilometer_short),
        unit(cubic_inch, "16387064000000000", unit_cubic_inch, unit_cubic_inch_short),
        unit(cubic_foot, "28316846592000000000", unit_cubic_foot, unit_cubic_foot_short),
        unit(cubic_yard, "764554857984000000000", unit_cubic_yard, unit_cubic_yard_short),
        unit(cubic_mile, "4168181825440579584000000000000", unit_cubic_mile, unit_cubic_mile_short),
      )
    }
  }
}
