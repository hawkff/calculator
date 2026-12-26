/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.difference

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import xyz.serenitty.calculator.core.common.Logger
import xyz.serenitty.calculator.core.common.MAX_SCALE
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository
import xyz.serenitty.calculator.feature.datecalculator.nowWithMinutes

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class DateDifferenceViewModel(formatterPrefsRepository: FormatterPrefsRepository) : ViewModel() {
  private val start = MutableStateFlow(nowWithMinutes())
  private val end = MutableStateFlow(start.value)

  internal val uiState =
    combine(start, end, formatterPrefsRepository.prefs) { start, end, prefs ->
        DifferenceUIState(start, end, differenceOrNull(start, end), prefs)
      }
      .flowOn(Dispatchers.Default)
      .stateIn(viewModelScope, null)

  internal fun setStartDate(newValue: Instant) {
    start.value = newValue
  }

  internal fun setEndDate(newValue: Instant) {
    end.value = newValue
  }

  private fun differenceOrNull(start: Instant, end: Instant): InstantDifference? =
    try {
      start.difference(end, MAX_SCALE)
    } catch (e: Exception) {
      Logger.e(e, TAG) { "Failed to update result" }
      null
    }
}

internal data class DifferenceUIState(
  val start: Instant,
  val end: Instant,
  /** Null when there is nothing to show. */
  val result: InstantDifference?,
  val prefs: FormatterPreferences,
)

private const val TAG = "DateDifferenceViewModel"
