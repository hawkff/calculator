/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import xyz.serenitty.calculator.core.common.DataUnit
import xyz.serenitty.calculator.core.model.programmer.ShiftType

@Inject
class ProgrammerPrefsRepository(private val source: UserPrefDataSource) {
  val prefs: Flow<ProgrammerPreferences> =
    source.observe {
      ProgrammerPreferences(
        base = it[baseKey] ?: DECIMAL_BASE,
        dataUnit = it.getEnum<DataUnit>(dataUnitKey) ?: DataUnit.QWORD,
        shiftType = it.getEnum<ShiftType>(shiftTypeKey) ?: ShiftType.SHIFT,
        initialPartialHistoryView = it[initialPartialHistoryViewKey] ?: false,
      )
    }

  suspend fun updateBase(base: Int) = source.set(baseKey, base)

  suspend fun updateDataUnit(dataUnit: DataUnit) = source.set(dataUnitKey, dataUnit.name)

  suspend fun updateShiftType(shiftType: ShiftType) = source.set(shiftTypeKey, shiftType.name)

  suspend fun updateInitialPartialHistoryView(initialPartialHistoryView: Boolean) =
    source.set(initialPartialHistoryViewKey, initialPartialHistoryView)

  private val baseKey = intPreferencesKey(PrefKeys.PROGRAMMER_BASE_PREF_KEY)
  private val dataUnitKey = stringPreferencesKey(PrefKeys.PROGRAMMER_DATA_UNIT_PREF_KEY)
  private val shiftTypeKey = stringPreferencesKey(PrefKeys.PROGRAMMER_SHIFT_TYPE_PREF_KEY)
  private val initialPartialHistoryViewKey =
    booleanPreferencesKey(PrefKeys.PROGRAMMER_INITIAL_PARTIAL_HISTORY_VIEW_PREF_KEY)
}

private const val DECIMAL_BASE = 10

data class ProgrammerPreferences(
  val base: Int,
  val dataUnit: DataUnit,
  val shiftType: ShiftType,
  val initialPartialHistoryView: Boolean,
)
