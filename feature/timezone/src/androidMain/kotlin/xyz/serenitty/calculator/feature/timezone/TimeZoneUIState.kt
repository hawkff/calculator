/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone

import java.time.ZonedDateTime
import xyz.serenitty.calculator.core.model.timezone.FavoriteZone

internal data class TimeZoneUIState(
  val favorites: List<FavoriteZone>,
  /** Null while the clock follows the current time. */
  val customUserTime: ZonedDateTime?,
  val selectedTimeZone: FavoriteZone?,
  val dialogState: TimeZoneDialogState,
)

internal sealed interface TimeZoneDialogState {
  data object Nothing : TimeZoneDialogState

  /** [time] is the moment shown when the picker opened, in the user zone */
  data class FavoriteTimePicker(val timeZone: FavoriteZone, val time: ZonedDateTime) :
    TimeZoneDialogState

  data class LabelEditPicker(val timeZone: FavoriteZone) : TimeZoneDialogState
}
