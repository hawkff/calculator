/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.unitgroups

import calculator.core.common.generated.resources.*
import kotlin.test.Test
import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.data.converter.UnitSearchResultItem
import xyz.serenitty.calculator.core.data.converter.UnitStats
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.unit.NormalUnit

class SortUnitGroupsByUsage {
  private fun unitWithFrequency(group: UnitGroup, value: Int): UnitSearchResultItem {
    // sorting algorithm cares about frequency only, group is taken from map
    val unit =
      NormalUnit(
        id = "unit",
        factor = KBigDecimal.ZERO,
        group = group,
        displayName = Res.string.unit_kilometer,
        shortName = Res.string.unit_kilometer_short,
        backward = false,
      )

    return UnitSearchResultItem(
      basicUnit = unit,
      stats = UnitStats(unit.id, isFavorite = true, frequency = value),
      conversion = null,
    )
  }

  @Test
  fun sortUnitGroupsByUsage_ordersByFrequency() {
    listOf(
        emptyList<UnitSearchResultItem>() to emptyList<UnitGroup>(),
        listOf(
          unitWithFrequency(UnitGroup.LENGTH, 10),
          unitWithFrequency(UnitGroup.LENGTH, 8),
          unitWithFrequency(UnitGroup.LENGTH, 6),
          unitWithFrequency(UnitGroup.LENGTH, 4),
        ) to listOf(UnitGroup.LENGTH),
        listOf(
          unitWithFrequency(UnitGroup.LENGTH, 10),
          unitWithFrequency(UnitGroup.LENGTH, 8),
          unitWithFrequency(UnitGroup.LENGTH, 6),
          unitWithFrequency(UnitGroup.LENGTH, 4),
          unitWithFrequency(UnitGroup.AREA, 4),
          unitWithFrequency(UnitGroup.AREA, 3),
          unitWithFrequency(UnitGroup.AREA, 2),
          unitWithFrequency(UnitGroup.AREA, 1),
          unitWithFrequency(UnitGroup.DATA, 100),
          unitWithFrequency(UnitGroup.DATA, 80),
          unitWithFrequency(UnitGroup.DATA, 60),
          unitWithFrequency(UnitGroup.DATA, 40),
        ) to listOf(UnitGroup.DATA, UnitGroup.LENGTH, UnitGroup.AREA),
      )
      .forEach { (units, expected) -> assertEquals(expected, sortUnitGroupsByUsage(units)) }
  }
}
