/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository

/** Tools only need number formatting from the shared settings. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class ToolsViewModel(formatterPrefsRepository: FormatterPrefsRepository) : ViewModel() {
  internal val formatterPrefs = formatterPrefsRepository.prefs.stateIn(viewModelScope, null)
}
