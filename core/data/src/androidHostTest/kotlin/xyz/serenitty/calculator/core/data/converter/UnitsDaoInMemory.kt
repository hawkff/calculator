/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import xyz.serenitty.calculator.core.database.UnitsDao
import xyz.serenitty.calculator.core.database.UnitsEntity

class UnitsDaoInMemory : UnitsDao {
  private val entries = MutableStateFlow(emptyList<UnitsEntity>())

  override suspend fun insertUnit(unit: UnitsEntity) =
    entries.update { currentEntries ->
      // upsert
      currentEntries.filter { it.unitId != unit.unitId } + unit
    }

  override suspend fun getByIdsSortedByFavoriteAndFrequencyDesc(
    unitIds: List<String>
  ): UnitsEntity? =
    entries.value
      .filter { it.unitId in unitIds }
      .sortedWith(
        compareByDescending<UnitsEntity> { it.isFavorite }.thenByDescending { it.frequency }
      )
      .firstOrNull()

  override suspend fun getByIds(unitIds: List<String>): List<UnitsEntity> =
    entries.value.filter { it.unitId in unitIds }

  override suspend fun getById(unitId: String): UnitsEntity? =
    entries.value.firstOrNull { it.unitId == unitId }
}
