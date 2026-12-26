/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.datastore.CalculatorPrefsRepository

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CalculatorSettingsViewModel(
  private val calculatorPrefsRepository: CalculatorPrefsRepository
) : ViewModel() {
  internal val prefs = calculatorPrefsRepository.prefs.stateIn(viewModelScope, null)

  internal fun updateFractionalOutput(enabled: Boolean) = viewModelScope.launch {
    calculatorPrefsRepository.updateFractionalOutput(enabled)
  }

  internal fun updateConstantCalculation(enabled: Boolean) = viewModelScope.launch {
    calculatorPrefsRepository.updateConstantCalculation(enabled)
  }
}
