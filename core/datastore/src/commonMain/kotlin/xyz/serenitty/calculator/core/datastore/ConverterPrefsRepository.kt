/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.UnitsListSorting

@Inject
class ConverterPrefsRepository(private val source: UserPrefDataSource) {
  val prefs: Flow<ConverterPreferences> =
    source.observe {
      ConverterPreferences(
        formatTime = it[formatTimeKey] ?: false,
        latestLeftSideUnit = it[latestLeftSideKey] ?: UnitID.kilometer,
        latestRightSideUnit = it[latestRightSideKey] ?: UnitID.mile,
        shownUnitGroups = it.getShownUnitGroups(),
        favoritesOnly = it[favoritesOnlyKey] ?: false,
        sorting = it.getEnum<UnitsListSorting>(sortingKey) ?: UnitsListSorting.USAGE,
        showIcons = it[showIconsKey] ?: true,
      )
    }

  suspend fun updateUnitConverterFavoritesOnly(value: Boolean) = source.set(favoritesOnlyKey, value)

  suspend fun updateLatestPairOfUnits(unitFrom: String, unitTo: String) =
    source.edit {
      it[latestLeftSideKey] = unitFrom
      it[latestRightSideKey] = unitTo
    }

  suspend fun updateUnitConverterFormatTime(enabled: Boolean) = source.set(formatTimeKey, enabled)

  suspend fun updateUnitConverterSorting(sorting: UnitsListSorting) =
    source.set(sortingKey, sorting.name)

  suspend fun updateUnitConverterShowIcons(enabled: Boolean) = source.set(showIconsKey, enabled)

  suspend fun updateShownUnitGroups(shownUnitGroups: List<UnitGroup>) =
    source.set(shownUnitGroupsKey, shownUnitGroups.packToString())

  suspend fun addShownUnitGroup(unitGroup: UnitGroup) =
    source.edit { preferences ->
      preferences[shownUnitGroupsKey] =
        (preferences.getShownUnitGroups() + unitGroup).packToString()
    }

  suspend fun removeShownUnitGroup(unitGroup: UnitGroup) =
    source.edit { preferences ->
      preferences[shownUnitGroupsKey] =
        (preferences.getShownUnitGroups() - unitGroup).packToString()
    }

  private fun Preferences.getShownUnitGroups(): List<UnitGroup> =
    this[shownUnitGroupsKey]
      ?.split(",")
      // skip groups that no longer exist instead of resetting the whole list
      ?.mapNotNull { name -> UnitGroup.entries.firstOrNull { it.name == name } }
      // a double tap in the settings adds a group twice, lists can't show it twice
      ?.distinct() ?: UnitGroup.entries

  private fun List<UnitGroup>.packToString(): String = joinToString(",")

  private val latestLeftSideKey = stringPreferencesKey(PrefKeys.LATEST_LEFT_SIDE_PREF_KEY)
  private val latestRightSideKey = stringPreferencesKey(PrefKeys.LATEST_RIGHT_SIDE_PREF_KEY)
  private val shownUnitGroupsKey = stringPreferencesKey(PrefKeys.SHOWN_UNIT_GROUPS_PREF_KEY)
  private val favoritesOnlyKey =
    booleanPreferencesKey(PrefKeys.UNIT_CONVERTER_FAVORITES_ONLY_PREF_KEY)
  private val formatTimeKey = booleanPreferencesKey(PrefKeys.UNIT_CONVERTER_FORMAT_TIME_PREF_KEY)
  private val sortingKey = stringPreferencesKey(PrefKeys.UNIT_CONVERTER_SORTING_PREF_KEY)
  private val showIconsKey = booleanPreferencesKey(PrefKeys.UNIT_CONVERTER_SHOW_ICONS_PREF_KEY)
}

data class ConverterPreferences(
  val formatTime: Boolean,
  val latestLeftSideUnit: String,
  val latestRightSideUnit: String,
  val shownUnitGroups: List<UnitGroup>,
  val favoritesOnly: Boolean,
  val sorting: UnitsListSorting,
  val showIcons: Boolean,
)
