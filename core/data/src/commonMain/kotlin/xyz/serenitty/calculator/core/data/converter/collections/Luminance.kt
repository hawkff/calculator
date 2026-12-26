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

private val unit = UnitRows(UnitGroup.LUMINANCE)

val luminanceCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(candela_per_square_meter, "31415926.5359", unit_candela_per_square_meter, unit_candela_per_square_meter_short),
        unit(candela_per_square_centimeter, "314159265359", unit_candela_per_square_centimeter, unit_candela_per_square_centimeter_short),
        unit(candela_per_square_foot, "338158218.8903613918338947789006689", unit_candela_per_square_foot, unit_candela_per_square_foot_short),
        unit(candela_per_square_inch, "48694783520.21204042408084816169632", unit_candela_per_square_inch, unit_candela_per_square_inch_short),
        unit(kilocandela_per_square_meter, "31415926535.9", unit_kilocandela_per_square_meter, unit_kilocandela_per_square_meter_short),
        unit(stilb, "314159265359", unit_stilb, unit_stilb_short),
        unit(lumen_per_square_meter_per_steradian, "31415926.5359", unit_lumen_per_square_meter_per_steradian, unit_lumen_per_square_meter_per_steradian_short),
        unit(lumen_per_square_centimeter_per_steradian, "314159265359", unit_lumen_per_square_centimeter_per_steradian, unit_lumen_per_square_centimeter_per_steradian_short),
        unit(lumen_per_square_foot_per_steradian, "338158218.8903613918338947789006689", unit_lumen_per_square_foot_per_steradian, unit_lumen_per_square_foot_per_steradian_short),
        unit(watt_per_square_centimeter_per_steradian, "214570778240197", unit_watt_per_square_centimeter_per_steradian, unit_watt_per_square_centimeter_per_steradian_short),
        unit(nit, "31415926.5359", unit_nit, unit_nit_short),
        unit(millinit, "31415.9265359", unit_millinit, unit_millinit_short),
        unit(lambert, "100000000000.0065814241423170251446", unit_lambert, unit_lambert_short),
        unit(millilambert, "100000000.0000065814241423170251446", unit_millilambert, unit_millilambert_short),
        unit(foot_lambert, "107639104.1671043072693232826666863", unit_foot_lambert, unit_foot_lambert_short),
        unit(apostilb, "10000000.00000065814241423170251446", unit_apostilb, unit_apostilb_short),
        unit(blondel, "10000000.00000065814241423170251446", unit_blondel, unit_blondel_short),
        unit(skot, "10000.00000000065814241423170251446", unit_skot, unit_skot_short),
        unit(bril, "1.000000000000065814241423170251446", unit_bril, unit_bril_short),
      )
    }
  }
}
