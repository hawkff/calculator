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

private val unit = UnitRows(UnitGroup.FLUX)

internal val fluxCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(maxwell, "1", unit_maxwell, unit_maxwell_short),
        unit(microweber, "100", unit_microweber, unit_microweber_short),
        unit(milliweber, "100000", unit_milliweber, unit_milliweber_short),
        unit(weber, "100000000", unit_weber, unit_weber_short),
        unit(kiloweber, "100000000000", unit_kiloweber, unit_kiloweber_short),
        unit(megaweber, "100000000000000", unit_megaweber, unit_megaweber_short),
        unit(gigaweber, "100000000000000000", unit_gigaweber, unit_gigaweber_short),
      )
    }
  }
}
