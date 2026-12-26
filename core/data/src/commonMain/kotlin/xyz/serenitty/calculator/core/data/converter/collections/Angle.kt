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

private val unit = UnitRows(UnitGroup.ANGLE)

internal val angleCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(angle_second, "1", unit_angle_second, unit_angle_second_short),
        unit(angle_minute, "60", unit_angle_minute, unit_angle_minute_short),
        unit(degree, "3600", unit_degree, unit_degree_short),
        unit(radian, "206264.8062470963551564733573307786", unit_radian, unit_radian_short),
        unit(sextant, "216000", unit_sextant, unit_sextant_short),
        unit(turn, "1296000", unit_turn, unit_turn_short),
      )
    }
  }
}
