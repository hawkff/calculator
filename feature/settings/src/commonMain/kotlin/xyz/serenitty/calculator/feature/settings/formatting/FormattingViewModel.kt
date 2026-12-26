/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.formatting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.MAX_SCALE
import xyz.serenitty.calculator.core.common.OutputFormat
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class FormattingViewModel(private val formatterPrefsRepository: FormatterPrefsRepository) :
  ViewModel() {
  internal val prefs = formatterPrefsRepository.prefs.stateIn(viewModelScope, null)

  internal fun updatePrecision(precision: Int) = viewModelScope.launch {
    // In UI the slider for precision goes from 0 to 16, where 16 is treated as 1000 (MAX)
    val newPrecision = if (precision < MAX_SCALE_ALIAS) precision else MAX_SCALE
    formatterPrefsRepository.updateDigitsPrecision(newPrecision)
    // the standard format has no decimal places to set, so a chosen precision leaves it
    if (prefs.value?.outputFormat == OutputFormat.STANDARD) {
      formatterPrefsRepository.updateOutputFormat(OutputFormat.ALLOW_ENGINEERING)
    }
  }

  internal fun updateFormatterSymbols(
    grouping: Token.Formatter,
    fractional: Token.Formatter,
    indian: Boolean,
  ) = viewModelScope.launch {
    formatterPrefsRepository.updateFormatterSymbols(grouping, fractional, indian)
  }

  internal fun updateOutputFormat(outputFormat: Int) = viewModelScope.launch {
    formatterPrefsRepository.updateOutputFormat(outputFormat)
  }
}
