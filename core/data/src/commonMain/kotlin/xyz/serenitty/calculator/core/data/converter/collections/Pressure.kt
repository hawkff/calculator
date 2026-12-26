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

private val unit = UnitRows(UnitGroup.PRESSURE)

internal val pressureCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(attopascal, "1", unit_attopascal, unit_attopascal_short),
        unit(femtopascal, "1000", unit_femtopascal, unit_femtopascal_short),
        unit(picopascal, "1000000", unit_picopascal, unit_picopascal_short),
        unit(nanopascal, "1000000000", unit_nanopascal, unit_nanopascal_short),
        unit(micropascal, "1000000000000", unit_micropascal, unit_micropascal_short),
        unit(millipascal, "1000000000000000", unit_millipascal, unit_millipascal_short),
        unit(centipascal, "10000000000000000", unit_centipascal, unit_centipascal_short),
        unit(decipascal, "100000000000000000", unit_decipascal, unit_decipascal_short),
        unit(pascal, "1000000000000000000", unit_pascal, unit_pascal_short),
        unit(dekapascal, "10000000000000000000", unit_dekapascal, unit_dekapascal_short),
        unit(hectopascal, "100000000000000000000", unit_hectopascal, unit_hectopascal_short),
        unit(millibar, "100000000000000000000", unit_millibar, unit_millibar_short),
        unit(bar, "100000000000000000000000", unit_bar, unit_bar_short),
        unit(kilopascal, "1000000000000000000000", unit_kilopascal, unit_kilopascal_short),
        unit(megapascal, "1000000000000000000000000", unit_megapascal, unit_megapascal_short),
        unit(gigapascal, "1000000000000000000000000000", unit_gigapascal, unit_gigapascal_short),
        unit(terapascal, "1000000000000000000000000000000", unit_terapascal, unit_terapascal_short),
        unit(petapascal, "1000000000000000000000000000000000", unit_petapascal, unit_petapascal_short),
        unit(exapascal, "1000000000000000000000000000000000000", unit_exapascal, unit_exapascal_short),
        unit(psi, "6894757293168361336722.673445346891", unit_psi, unit_psi_short),
        unit(ksi, "6894757293168361336722673.445346891", unit_ksi, unit_ksi_short),
        unit(standard_atmosphere, "101325000000000000000000", unit_standard_atmosphere, unit_standard_atmosphere_short),
        unit(torr, "133322368421052631578.9473684210526", unit_torr, unit_torr_short),
        unit(micron_of_mercury, "133322387415000000", unit_micron_of_mercury, unit_micron_of_mercury_short),
        unit(millimeter_of_mercury, "133322387415000000000", unit_millimeter_of_mercury, unit_millimeter_of_mercury_short),
        unit(kilogram_force_per_square_meter, "9806650000000000000", unit_kilogram_force_per_square_meter, unit_kilogram_force_per_square_meter_short),
        unit(kilogram_force_per_square_centimeter, "98066500000000000000000", unit_kilogram_force_per_square_centimeter, unit_kilogram_force_per_square_centimeter_short),
        unit(gram_force_per_square_centimeter, "98066500000000000000", unit_gram_force_per_square_centimeter, unit_gram_force_per_square_centimeter_short),
        unit(pound_force_per_square_foot, "47880258980335842616.12967670379785", unit_pound_force_per_square_foot, unit_pound_force_per_square_foot_short),
        unit(pound_force_per_square_inch, "6894757293168361336722.673445346891", unit_pound_force_per_square_inch, unit_pound_force_per_square_inch_short),
      )
    }
  }
}
