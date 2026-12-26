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

private val unit = UnitRows(UnitGroup.TIME)

internal val timeCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(attosecond, "1", unit_attosecond, unit_attosecond_short),
        unit(nanosecond, "1000000000", unit_nanosecond, unit_nanosecond_short),
        unit(microsecond, "1000000000000", unit_microsecond, unit_microsecond_short),
        unit(millisecond, "1000000000000000", unit_millisecond, unit_millisecond_short),
        unit(jiffy, "10000000000000000", unit_jiffy, unit_jiffy_short),
        unit(second, "1000000000000000000", unit_second, unit_second_short),
        unit(minute, "60000000000000000000", unit_minute, unit_minute_short),
        unit(hour, "3600000000000000000000", unit_hour, unit_hour_short),
        unit(day, "86400000000000000000000", unit_day, unit_day_short),
        unit(week, "604800000000000000000000", unit_week, unit_week_short),
      )
    }
  }
}
