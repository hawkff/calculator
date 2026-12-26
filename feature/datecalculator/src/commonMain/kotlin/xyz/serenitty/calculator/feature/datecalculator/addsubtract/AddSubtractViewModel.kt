/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.addsubtract

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.DateTimePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.plus
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class AddSubtractViewModel(formatterPrefsRepository: FormatterPrefsRepository) : ViewModel() {
  internal val fields = PeriodFields()
  private val start = MutableStateFlow(Clock.System.now())
  private val addition = MutableStateFlow(true)

  internal val uiState =
    combine(start, addition, snapshotFlow { fields.toPeriod() }, formatterPrefsRepository.prefs) {
        start,
        addition,
        period,
        prefs ->
        val sign = if (addition) 1 else -1
        val result = start.shift(sign, period, TimeZoneContext.System.currentTimeZone())
        AddSubtractUIState(addition, start, result, prefs.formatterSymbols)
      }
      .stateIn(viewModelScope, null)

  internal fun updateStart(newValue: Instant) {
    start.value = newValue
  }

  internal fun updateAddition(newValue: Boolean) {
    addition.value = newValue
  }
}

internal data class AddSubtractUIState(
  val addition: Boolean,
  val start: Instant,
  val result: Instant,
  val formatterSymbols: FormatterSymbols,
)

internal class PeriodFields {
  val years = TextFieldState()
  val months = TextFieldState()
  val weeks = TextFieldState()
  val days = TextFieldState()
  val hours = TextFieldState()
  val minutes = TextFieldState()

  fun toPeriod() =
    Period(
      years = years.toInt(),
      months = months.toInt(),
      days = weeks.toInt() * 7 + days.toInt(),
      hours = hours.toInt(),
      minutes = minutes.toInt(),
    )

  /** The fields only take digits up to a limit, so anything else is an empty field. */
  private fun TextFieldState.toInt(): Int = text.toString().toIntOrNull() ?: 0
}

/**
 * What to add or subtract. [DateTimePeriod] can't hold more than 2 562 047 hours, so hours and
 * minutes stay apart from it.
 */
internal data class Period(
  val years: Int = 0,
  val months: Int = 0,
  val days: Int = 0,
  val hours: Int = 0,
  val minutes: Int = 0,
)

/**
 * Moves this moment by the calendar part of [period], then by its exact time.
 *
 * @param sign 1 to add, -1 to subtract
 */
internal fun Instant.shift(sign: Int, period: Period, timeZone: TimeZone): Instant {
  val calendarPart =
    DateTimePeriod(
      years = sign * period.years,
      months = sign * period.months,
      days = sign * period.days,
    )
  return plus(calendarPart, timeZone) + (period.hours.hours + period.minutes.minutes) * sign
}
