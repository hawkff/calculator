/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.datetimepicker

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import calculator.core.common.generated.resources.*
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DatePickerDialog(
  dateTime: LocalDateTime,
  onDismiss: () -> Unit,
  onConfirm: (LocalDateTime) -> Unit,
) {
  // the picker reads and returns dates as UTC milliseconds
  val pickerState =
    rememberDatePickerState(
      initialSelectedDateMillis = dateTime.toInstant(TimeZone.UTC).toEpochMilliseconds(),
      yearRange = 0..9_999,
    )

  DatePickerDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = {
          val millis = pickerState.selectedDateMillis ?: return@TextButton
          val date = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date
          onConfirm(LocalDateTime(date, dateTime.time))
        },
        shapes = ButtonDefaults.shapes(),
      ) {
        Text(stringResource(Res.string.common_ok))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(Res.string.common_cancel))
      }
    },
    content = { DatePicker(pickerState) },
  )
}
