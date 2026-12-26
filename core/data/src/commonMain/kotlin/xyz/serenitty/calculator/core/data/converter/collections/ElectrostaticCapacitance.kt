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

private val unit = UnitRows(UnitGroup.ELECTROSTATIC_CAPACITANCE)

internal val electrostaticCapacitance: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(attofarad, "1", unit_attofarad, unit_attofarad_short),
        unit(picofarad, "1000000", unit_picofarad, unit_picofarad_short),
        unit(statfarad, "1112650.0561", unit_statfarad, unit_statfarad_short),
        unit(nanofarad, "1000000000", unit_nanofarad, unit_nanofarad_short),
        unit(microfarad, "1000000000000", unit_microfarad, unit_microfarad_short),
        unit(millifarad, "1000000000000000", unit_millifarad, unit_millifarad_short),
        unit(farad, "1000000000000000000", unit_farad, unit_farad_short),
        unit(kilofarad, "1000000000000000000000", unit_kilofarad, unit_kilofarad_short),
        unit(megafarad, "1000000000000000000000000", unit_megafarad, unit_megafarad_short),
        unit(gigafarad, "1000000000000000000000000000", unit_gigafarad, unit_gigafarad_short),
        unit(petafarad, "1000000000000000000000000000000000", unit_petafarad, unit_petafarad_short),
        unit(exafarad, "1000000000000000000000000000000000000", unit_exafarad, unit_exafarad_short),
      )
    }
  }
}
