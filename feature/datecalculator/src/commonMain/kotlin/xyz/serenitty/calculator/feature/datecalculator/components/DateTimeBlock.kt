/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import kotlin.time.Instant
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.datetime.LocalPlatformDateFormatSettings
import xyz.serenitty.calculator.core.ui.datetime.formatDateWeekDayMonthYear
import xyz.serenitty.calculator.core.ui.datetime.formatTime
import xyz.serenitty.calculator.core.ui.datetimepicker.DateTimeDialogState
import xyz.serenitty.calculator.core.ui.datetimepicker.DateTimeDialogs
import xyz.serenitty.calculator.core.ui.firstShape
import xyz.serenitty.calculator.core.ui.lastShape
import xyz.serenitty.calculator.feature.datecalculator.nowWithMinutes

/** A moment as time and date. With [onUpdate] a tap edits it and a long press sets it to now. */
@Composable
internal fun DateTimeBlock(
  modifier: Modifier,
  title: String,
  dateTime: Instant,
  onUpdate: ((Instant) -> Unit)? = null,
) {
  var dialogState by rememberSaveable { mutableStateOf(DateTimeDialogState.NONE) }
  val platformDateFormatSettings = LocalPlatformDateFormatSettings.current

  fun Modifier.editable(dialog: DateTimeDialogState): Modifier =
    if (onUpdate == null) this
    else
      combinedClickable(
        onClick = { dialogState = dialog },
        onLongClick = { onUpdate(nowWithMinutes()) },
      )

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.Start,
    verticalArrangement = ListItemDefaults.ListArrangement,
  ) {
    Column(
      modifier =
        Modifier.clip(ListItemDefaults.firstShape)
          .editable(DateTimeDialogState.FROM_TIME)
          .background(MaterialTheme.colorScheme.secondaryContainer)
          .padding(
            start = Sizes.large,
            end = Sizes.large,
            top = Sizes.large,
            bottom = Sizes.extraSmall,
          )
          .fillMaxWidth()
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
      val formattedTime =
        remember(dateTime, platformDateFormatSettings) {
          dateTime.formatTime(platformDateFormatSettings)
        }
      AnimatedText(targetState = formattedTime, style = MaterialTheme.typography.displaySmall)
    }
    val formattedDate =
      remember(dateTime, platformDateFormatSettings) {
        dateTime.formatDateWeekDayMonthYear(platformDateFormatSettings)
      }
    AnimatedText(
      modifier =
        Modifier.clip(ListItemDefaults.lastShape)
          .editable(DateTimeDialogState.FROM_DATE)
          .background(MaterialTheme.colorScheme.secondaryContainer)
          .padding(Sizes.large)
          .fillMaxWidth(),
      targetState = formattedDate,
      style = MaterialTheme.typography.bodyLarge,
    )
  }

  if (onUpdate != null) {
    val timeZone = platformDateFormatSettings.timeZone
    DateTimeDialogs(
      dialogState = dialogState,
      updateDialogState = { dialogState = it },
      date = dateTime.toLocalDateTime(timeZone),
      updateDate = { onUpdate(it.toInstant(timeZone, TransitionHandler.USE_OFFSET_BEFORE)) },
    )
  }
}

@Composable
private fun AnimatedText(targetState: String, style: TextStyle, modifier: Modifier = Modifier) {
  AnimatedContent(
    modifier = modifier,
    targetState = targetState,
    transitionSpec = {
      slideInVertically { height -> height } + fadeIn() togetherWith
        slideOutVertically { height -> -height } + fadeOut() using
        SizeTransform()
    },
    label = "Animated date",
  ) { text ->
    // narrow blocks shrink the text instead of cutting off the year
    Text(
      text = text,
      style = style,
      maxLines = 1,
      autoSize = TextAutoSize.StepBased(minFontSize = MIN_FONT_SIZE, maxFontSize = style.fontSize),
      color = MaterialTheme.colorScheme.onSecondaryContainer,
    )
  }
}

private val MIN_FONT_SIZE = 10.sp
