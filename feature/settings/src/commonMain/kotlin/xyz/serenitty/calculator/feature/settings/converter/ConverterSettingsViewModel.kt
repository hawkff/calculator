/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.converter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.datastore.ConverterPrefsRepository
import xyz.serenitty.calculator.core.model.converter.UnitsListSorting

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class ConverterSettingsViewModel(private val converterPrefsRepository: ConverterPrefsRepository) :
  ViewModel() {
  internal val prefs = converterPrefsRepository.prefs.stateIn(viewModelScope, null)

  internal fun updateUnitConverterFormatTime(enabled: Boolean) = viewModelScope.launch {
    converterPrefsRepository.updateUnitConverterFormatTime(enabled)
  }

  internal fun updateUnitConverterSorting(sorting: UnitsListSorting) = viewModelScope.launch {
    converterPrefsRepository.updateUnitConverterSorting(sorting)
  }

  internal fun updateUnitConverterShowIcons(enabled: Boolean) = viewModelScope.launch {
    converterPrefsRepository.updateUnitConverterShowIcons(enabled)
  }
}
