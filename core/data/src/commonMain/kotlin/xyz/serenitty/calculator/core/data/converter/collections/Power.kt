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

private val unit = UnitRows(UnitGroup.POWER)

internal val powerCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(attowatt, "1", unit_attowatt, unit_attowatt_short),
        unit(watt, "1000000000000000000", unit_watt, unit_watt_short),
        unit(kilowatt, "1000000000000000000000", unit_kilowatt, unit_kilowatt_short),
        unit(ton_of_refrigeration, "3516852842066666666666.666667", unit_ton_of_refrigeration, unit_ton_of_refrigeration_short),
        unit(megawatt, "1000000000000000000000000", unit_megawatt, unit_megawatt_short),
        unit(horse_power_mechanical, "745699871582270220000", unit_horse_power_mechanical, unit_horse_power_mechanical_short),
      )
    }
  }
}
