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

private val unit = UnitRows(UnitGroup.FORCE)

val forceCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(attonewton, "1", unit_attonewton, unit_attonewton_short),
        unit(dyne, "10000000000000", unit_dyne, unit_dyne_short),
        unit(millinewton, "1000000000000000", unit_millinewton, unit_millinewton_short),
        unit(joule_per_centimeter, "10000000000000000", unit_joule_per_centimeter, unit_joule_per_centimeter_short),
        unit(newton, "1000000000000000000", unit_newton, unit_newton_short),
        unit(joule_per_meter, "1000000000000000000", unit_joule_per_meter, unit_joule_per_meter_short),
        unit(kilonewton, "1000000000000000000000", unit_kilonewton, unit_kilonewton_short),
        unit(gram_force, "9806650000000000", unit_gram_force, unit_gram_force_short),
        unit(kilogram_force, "9806650000000000000", unit_kilogram_force, unit_kilogram_force_short),
        unit(ton_force, "9806650000000000000000", unit_ton_force, unit_ton_force_short),
        unit(ounce_force, "278013850953781250", unit_ounce_force, unit_ounce_force_short),
        unit(pound_force, "4448221615260500000", unit_pound_force, unit_pound_force_short),
        unit(kilopound_force, "4448221615260500000000", unit_kilopound_force, unit_kilopound_force_short),
        unit(pond, "9806650000000000", unit_pond, unit_pond_short),
        unit(kilopond, "9806650000000000000", unit_kilopond, unit_kilopond_short),
      )
    }
  }
}
