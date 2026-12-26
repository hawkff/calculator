/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.unitgroups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.data.converter.UnitSearchResultItem
import xyz.serenitty.calculator.core.data.converter.UnitsRepository
import xyz.serenitty.calculator.core.datastore.ConverterPrefsRepository
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitsListSorting

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class UnitGroupsViewModel(
  private val converterPrefsRepository: ConverterPrefsRepository,
  private val unitsRepository: UnitsRepository,
) : ViewModel() {
  private val autoSortDialogState = MutableStateFlow(AutoSortDialogState.NONE)
  private val groupsBeforeAutoSort = MutableStateFlow(emptyList<UnitGroup>())
  private val shownUnitGroups =
    converterPrefsRepository.prefs.map { it.shownUnitGroups }.stateIn(viewModelScope, null)

  internal val uiState =
    combine(shownUnitGroups, autoSortDialogState, groupsBeforeAutoSort) { shown, dialog, before ->
        shown?.let { UnitGroupsUIState(it, isAutoSortEnabled = before.isEmpty(), dialog) }
      }
      .stateIn(viewModelScope, null)

  internal fun removeShownUnitGroup(unitGroup: UnitGroup) = change {
    it.removeShownUnitGroup(unitGroup)
  }

  internal fun addShownUnitGroup(unitGroup: UnitGroup) = change { it.addShownUnitGroup(unitGroup) }

  internal fun updateShownUnitGroups(unitGroups: List<UnitGroup>) = change {
    it.updateShownUnitGroups(unitGroups)
  }

  internal fun undoAutoSortUnitGroups() = change {
    it.updateShownUnitGroups(groupsBeforeAutoSort.value)
  }

  internal fun autoSortUnitGroups() {
    if (autoSortDialogState.value == AutoSortDialogState.IN_PROGRESS) return
    autoSortDialogState.value = AutoSortDialogState.IN_PROGRESS
    val unitGroups = shownUnitGroups.value.orEmpty()
    groupsBeforeAutoSort.value = unitGroups
    viewModelScope.launch(Dispatchers.Default) {
      val units =
        unitsRepository.filter(
          query = "",
          unitGroups = unitGroups,
          favoritesOnly = false,
          sorting = UnitsListSorting.USAGE,
        )
      converterPrefsRepository.updateShownUnitGroups(sortUnitGroupsByUsage(units.toList()))
      autoSortDialogState.value = AutoSortDialogState.NONE
    }
  }

  internal fun updateAutoSortDialogState(value: AutoSortDialogState) {
    if (autoSortDialogState.value != AutoSortDialogState.IN_PROGRESS) {
      autoSortDialogState.value = value
    }
  }

  /** Any change of the list makes the order from before the last auto-sort outdated. */
  private fun change(update: suspend (ConverterPrefsRepository) -> Unit) {
    viewModelScope.launch {
      update(converterPrefsRepository)
      groupsBeforeAutoSort.value = emptyList()
    }
  }
}

internal fun sortUnitGroupsByUsage(units: List<UnitSearchResultItem>): List<UnitGroup> =
  units
    .groupBy { it.basicUnit.group }
    .entries
    .sortedByDescending { (_, units) -> units.sumOf { it.stats.frequency } }
    .map { it.key }
