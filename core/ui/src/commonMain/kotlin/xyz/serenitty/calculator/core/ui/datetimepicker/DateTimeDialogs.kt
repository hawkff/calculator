/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.datetimepicker

import androidx.compose.runtime.Composable
import calculator.core.common.generated.resources.*
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

/**
 * Edits a wall clock without a time zone, callers convert the result to their zone.
 *
 * @param nextButton Show button to switch from time to date input (stepped input).
 */
@Composable
fun DateTimeDialogs(
  dialogState: DateTimeDialogState,
  updateDialogState: (DateTimeDialogState) -> Unit,
  date: LocalDateTime,
  updateDate: (LocalDateTime) -> Unit,
  nextButton: Boolean = true,
) {
  when (dialogState) {
    DateTimeDialogState.FROM_TIME ->
      TimePickerDialog(
        hour = date.hour,
        minute = date.minute,
        onCancel = { updateDialogState(DateTimeDialogState.NONE) },
        onConfirm = { hour, minute ->
          updateDate(
            LocalDateTime(date.date, LocalTime(hour, minute, date.second, date.nanosecond))
          )
          updateDialogState(
            if (nextButton) DateTimeDialogState.FROM_DATE else DateTimeDialogState.NONE
          )
        },
        confirmLabel =
          stringResource(if (nextButton) Res.string.common_next else Res.string.common_ok),
      )
    DateTimeDialogState.FROM_DATE ->
      DatePickerDialog(
        dateTime = date,
        onDismiss = { updateDialogState(DateTimeDialogState.NONE) },
        onConfirm = {
          updateDate(it)
          updateDialogState(DateTimeDialogState.NONE)
        },
      )
    DateTimeDialogState.NONE -> Unit
  }
}

enum class DateTimeDialogState {
  NONE,
  FROM_TIME,
  FROM_DATE,
}
