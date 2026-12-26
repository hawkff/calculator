/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.datastore.AppPrefsRepository

/** App-wide settings, also for the start screen and the tools in the menu. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class SettingsViewModel(private val appPrefsRepository: AppPrefsRepository) : ViewModel() {
  internal val prefs = appPrefsRepository.prefs.stateIn(viewModelScope, null)

  internal fun updateVibrations(enabled: Boolean) =
    viewModelScope.launch { appPrefsRepository.updateVibrations(enabled) }

  internal fun updateEnableKeepScreenOn(enabled: Boolean) =
    viewModelScope.launch { appPrefsRepository.updateEnableKeepScreenOn(enabled) }

  internal fun updateEnableCursorBlink(enabled: Boolean) =
    viewModelScope.launch { appPrefsRepository.updateEnableCursorBlink(enabled) }

  internal fun updateShowWhenLocked(enabled: Boolean) =
    viewModelScope.launch { appPrefsRepository.updateShowWhenLocked(enabled) }

  internal fun updateStartingScreen(startingScreen: String) =
    viewModelScope.launch { appPrefsRepository.updateStartingScreen(startingScreen) }

  internal fun updateToolHidden(routeId: String, hidden: Boolean) =
    viewModelScope.launch { appPrefsRepository.updateToolHidden(routeId, hidden) }
}
