/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.data.converter.UnitConverterRepository
import xyz.serenitty.calculator.core.data.converter.UnitSearchResultItem
import xyz.serenitty.calculator.core.data.converter.UnitsRepository
import xyz.serenitty.calculator.core.datastore.ConverterPreferences
import xyz.serenitty.calculator.core.datastore.ConverterPrefsRepository
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.ui.textfield.observe
import xyz.serenitty.calculator.feature.converter.navigation.UnitToRoute

/** Units to convert from, or to when there is a [UnitToRoute]. */
@AssistedInject
class UnitSelectorViewModel(
  @Assisted private val unitFromId: String,
  @Assisted unitGroup: UnitGroup,
  @Assisted private val unitTo: UnitToRoute?,
  private val converterPrefsRepository: ConverterPrefsRepository,
  private val unitsRepo: UnitsRepository,
  private val unitConverterRepo: UnitConverterRepository,
  formatterPrefsRepository: FormatterPrefsRepository,
) : ViewModel() {
  @AssistedFactory
  @ManualViewModelAssistedFactoryKey
  @ContributesIntoMap(AppScope::class)
  fun interface Factory : ManualViewModelAssistedFactory {
    fun create(
      unitFromId: String,
      unitGroup: UnitGroup,
      unitTo: UnitToRoute?,
    ): UnitSelectorViewModel
  }

  private var _searchJob: Job? = null
  private val _query = TextFieldState()
  private val _searchResults =
    MutableStateFlow(UnitSearchState(units = emptyMap(), isLoading = true))
  private val _selectedUnitGroup = MutableStateFlow<UnitGroup?>(unitGroup)

  internal val uiState: StateFlow<UnitSelectorUIState?> =
    combine(
        _searchResults,
        _selectedUnitGroup,
        converterPrefsRepository.prefs,
        formatterPrefsRepository.prefs,
      ) { searchResults, selectedUnitGroup, converterPrefs, formatterPrefs ->
        UnitSelectorUIState(
          query = _query,
          selectedUnitId = unitTo?.unitToId ?: unitFromId,
          searchState = searchResults,
          showGroupFilter = unitTo == null,
          selectedUnitGroup = selectedUnitGroup,
          converterPrefs = converterPrefs,
          formatterPrefs = formatterPrefs,
        )
      }
      .stateIn(viewModelScope, null)

  internal suspend fun observeSearchFilters() {
    combine(_query.observe(), _selectedUnitGroup, converterPrefsRepository.prefs) {
        query,
        selectedUnitGroup,
        converterPrefs ->
        onSearch(converterPrefs, query.toString(), selectedUnitGroup)
      }
      .collect()
  }

  internal fun updateShowFavoritesOnly(value: Boolean) =
    viewModelScope.launch { converterPrefsRepository.updateUnitConverterFavoritesOnly(value) }

  internal fun updateSelectedUnitGroup(value: UnitGroup?) {
    _selectedUnitGroup.value = value
  }

  internal fun favoriteUnit(unit: UnitSearchResultItem) =
    viewModelScope.launch {
      unitsRepo.favorite(unit.basicUnit.id)
      onSearch(
        converterPrefsRepository.prefs.first(),
        _query.text.toString(),
        _selectedUnitGroup.value,
      )
    }

  private fun onSearch(prefs: ConverterPreferences, query: String, selectedUnitGroup: UnitGroup?) {
    _searchJob?.cancel()
    _searchJob =
      viewModelScope.launch {
        _searchResults.update { it.copy(isLoading = true) }
        val result =
          if (unitTo == null) {
            unitsRepo
              .filter(
                query = query,
                unitGroups = selectedUnitGroup?.let(::listOf) ?: prefs.shownUnitGroups,
                favoritesOnly = prefs.favoritesOnly,
                sorting = prefs.sorting,
              )
              .groupBy { it.basicUnit.group }
          } else {
            unitConverterRepo.filterUnitsAndBatchConvert(
              query = query,
              unitGroup = unitTo.unitGroup,
              favoritesOnly = prefs.favoritesOnly,
              sorting = prefs.sorting,
              unitFromId = unitFromId,
              input1 = unitTo.input1,
              input2 = unitTo.input2,
            )
          }

        _searchResults.value = UnitSearchState(units = result, isLoading = false)
      }
  }
}
