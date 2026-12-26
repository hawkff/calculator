/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.datetimepicker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Keyboard
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Schedule
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.ui.datetime.LocalPlatformDateFormatSettings

// https://cs.android.com/androidx/platform/tools/dokka-devsite-plugin/+/master:testData/compose/samples/material3/samples/TimePickerSamples.kt
@Composable
internal fun TimePickerDialog(
  hour: Int,
  minute: Int,
  onCancel: () -> Unit,
  onConfirm: (hour: Int, minute: Int) -> Unit,
  confirmLabel: String,
) {
  val pickerState =
    rememberTimePickerState(
      initialHour = hour,
      initialMinute = minute,
      is24Hour = LocalPlatformDateFormatSettings.current.is24Hour,
    )
  var showingPicker by rememberSaveable { mutableStateOf(true) }

  BasicAlertDialog(
    onDismissRequest = onCancel,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = MaterialTheme.shapes.extraLarge,
      // the date picker's container: a tonal elevation would tint it with the orange primary
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      modifier = Modifier.width(IntrinsicSize.Min).height(IntrinsicSize.Min),
    ) {
      // the clock face does not fit a short window
      val isTallWindow = LocalWindowSize.current.heightSizeClass >= WindowHeightSizeClass.Medium
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp).semantics { heading() },
          text = stringResource(Res.string.common_select_time),
          style = MaterialTheme.typography.labelMedium,
        )
        if (showingPicker && isTallWindow) {
          TimePicker(state = pickerState)
        } else {
          TimeInput(state = pickerState)
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
          if (isTallWindow) {
            IconButton(
              onClick = { showingPicker = !showingPicker },
              shapes = IconButtonDefaults.shapes(),
            ) {
              Icon(
                imageVector = if (showingPicker) Symbols.Keyboard else Symbols.Schedule,
                contentDescription = stringResource(Res.string.common_select_time),
              )
            }
          }
          Spacer(modifier = Modifier.weight(1f))
          TextButton(onClick = onCancel, shapes = ButtonDefaults.shapes()) {
            Text(stringResource(Res.string.common_cancel))
          }
          TextButton(
            onClick = { onConfirm(pickerState.hour, pickerState.minute) },
            shapes = ButtonDefaults.shapes(),
          ) {
            Text(confirmLabel)
          }
        }
      }
    }
  }
}
