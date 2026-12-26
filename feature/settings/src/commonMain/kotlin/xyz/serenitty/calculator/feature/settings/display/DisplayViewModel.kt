/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.display

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.datastore.CalculatorHistoryPrefsRepository
import xyz.serenitty.calculator.core.datastore.KeypadPrefsRepository
import xyz.serenitty.calculator.core.datastore.ThemePrefsRepository

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class DisplayViewModel(
  private val keypadPrefsRepository: KeypadPrefsRepository,
  private val themePrefsRepository: ThemePrefsRepository,
  private val calculatorHistoryPrefsRepository: CalculatorHistoryPrefsRepository,
) : ViewModel() {
  internal val calculatorHistoryPrefs =
    calculatorHistoryPrefsRepository.prefs.stateIn(viewModelScope, null)
  internal val keypadPrefs = keypadPrefsRepository.prefs.stateIn(viewModelScope, null)
  internal val themePrefs = themePrefsRepository.prefs.stateIn(viewModelScope, null)

  internal fun updateLiquidGlass(enabled: Boolean) {
    viewModelScope.launch { themePrefsRepository.updateLiquidGlass(enabled) }
  }

  internal fun updatePartialHistoryView(enabled: Boolean) =
    viewModelScope.launch { calculatorHistoryPrefsRepository.updatePartialHistoryView(enabled) }

  internal fun updateSteppedPartialHistoryView(enabled: Boolean) =
    viewModelScope.launch {
      calculatorHistoryPrefsRepository.updateSteppedPartialHistoryView(enabled)
    }

  internal fun updateOpenHistoryViewButton(enabled: Boolean) =
    viewModelScope.launch { calculatorHistoryPrefsRepository.updateOpenHistoryViewButton(enabled) }

  internal fun updateAcButton(enabled: Boolean) {
    viewModelScope.launch { keypadPrefsRepository.updateAcButton(enabled) }
  }

  internal fun updateMiddleZero(enabled: Boolean) =
    viewModelScope.launch { keypadPrefsRepository.updateMiddleZero(enabled) }

  internal fun updateTopToBottom(enabled: Boolean) =
    viewModelScope.launch { keypadPrefsRepository.updateTopToBottom(enabled) }

  internal fun updateSwapFractionalBackspace(enabled: Boolean) =
    viewModelScope.launch { keypadPrefsRepository.updateSwapFractionalBackspace(enabled) }
}
