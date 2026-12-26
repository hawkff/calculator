/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone

import android.icu.util.TimeZone
import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.data.timezone.TimeZonesRepository
import xyz.serenitty.calculator.core.model.timezone.SearchResultZone
import xyz.serenitty.calculator.core.ui.textfield.observe

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class AddTimeZoneViewModel(private val timezonesRepository: TimeZonesRepository) : ViewModel() {
  internal val query = TextFieldState()

  /** Null until the first search is done. */
  internal val searchResults: StateFlow<List<SearchResultZone>?> =
    combine(query.observe(), timezonesRepository.favoriteTimeZones) { query, _ ->
        query.toString()
      }
      .mapLatest { query -> timezonesRepository.filter(query, appLocale()) }
      .stateIn(viewModelScope, null)

  internal fun addToFavorites(timeZone: TimeZone) = viewModelScope.launch {
    timezonesRepository.addToFavorites(timeZone)
  }
}
