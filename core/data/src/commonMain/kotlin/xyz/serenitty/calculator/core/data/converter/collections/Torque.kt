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

private val unit = UnitRows(UnitGroup.TORQUE)

val torqueCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(dyne_millimeter, "1", unit_dyne_millimeter, unit_dyne_millimeter_short),
        unit(dyne_centimeter, "10", unit_dyne_centimeter, unit_dyne_centimeter_short),
        unit(dyne_meter, "1000", unit_dyne_meter, unit_dyne_meter_short),
        unit(newton_millimeter, "100000", unit_newton_millimeter, unit_newton_millimeter_short),
        unit(newton_centimeter, "1000000", unit_newton_centimeter, unit_newton_centimeter_short),
        unit(newton_meter, "100000000", unit_newton_meter, unit_newton_meter_short),
        unit(kilonewton_meter, "100000000000", unit_kilonewton_meter, unit_kilonewton_meter_short),
        unit(gram_force_millimeter, "980.665", unit_gram_force_millimeter, unit_gram_force_millimeter_short),
        unit(gram_force_centimeter, "9806.65", unit_gram_force_centimeter, unit_gram_force_centimeter_short),
        unit(kilogram_force_millimeter, "980665", unit_kilogram_force_millimeter, unit_kilogram_force_millimeter_short),
        unit(gram_force_meter, "980665", unit_gram_force_meter, unit_gram_force_meter_short),
        unit(kilogram_force_centimeter, "9806650", unit_kilogram_force_centimeter, unit_kilogram_force_centimeter_short),
        unit(kilogram_force_meter, "980665000", unit_kilogram_force_meter, unit_kilogram_force_meter_short),
        unit(ounce_force_foot, "8473862.1770712525", unit_ounce_force_foot, unit_ounce_force_foot_short),
        unit(ounce_force_inch, "706155.181422604375", unit_ounce_force_inch, unit_ounce_force_inch_short),
        unit(pound_force_foot, "135581794.83314004", unit_pound_force_foot, unit_pound_force_foot_short),
        unit(pound_force_inch, "11298482.90276167", unit_pound_force_inch, unit_pound_force_inch_short),
      )
    }
  }
}
