/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.data.timezone.TimeZonesRepository
import xyz.serenitty.calculator.core.model.timezone.FavoriteZone

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class TimeZoneViewModel(private val timezonesRepository: TimeZonesRepository) : ViewModel() {
  private val customUserTime = MutableStateFlow<ZonedDateTime?>(null)
  private val selectedTimeZone = MutableStateFlow<FavoriteZone?>(null)
  private val dialogState = MutableStateFlow<TimeZoneDialogState>(TimeZoneDialogState.Nothing)

  internal val uiState =
    combine(
        timezonesRepository.favoriteTimeZones,
        customUserTime,
        selectedTimeZone,
        dialogState,
        ::TimeZoneUIState,
      )
      .stateIn(viewModelScope, null)

  internal fun setCurrentTime() = customUserTime.update { null }

  internal fun setSelectedTime(time: ZonedDateTime) = customUserTime.update { time }

  internal fun setDialogState(state: TimeZoneDialogState) = dialogState.update { state }

  internal fun updateOrder(favorites: List<FavoriteZone>) = viewModelScope.launch {
    timezonesRepository.updateOrder(favorites)
  }

  internal fun delete(timeZone: FavoriteZone) = viewModelScope.launch {
    timezonesRepository.removeFromFavorites(timeZone)
    // it would open expanded when the same zone is added again
    selectedTimeZone.update { if (it?.timeZone?.id == timeZone.timeZone.id) null else it }
  }

  internal fun selectTimeZone(timeZone: FavoriteZone?) = selectedTimeZone.update { timeZone }

  internal fun updateLabel(timeZone: FavoriteZone, label: String) = viewModelScope.launch {
    timezonesRepository.updateLabel(timeZone = timeZone, label = label)
  }
}
