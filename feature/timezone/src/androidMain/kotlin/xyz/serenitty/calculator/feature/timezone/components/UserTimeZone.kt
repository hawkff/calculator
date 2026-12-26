/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import calculator.core.common.generated.resources.*
import java.time.ZonedDateTime
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toKotlinLocalDateTime
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.History
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.datetime.LocalPlatformDateFormatSettings
import xyz.serenitty.calculator.core.ui.datetime.PlatformDateFormatSettings
import xyz.serenitty.calculator.core.ui.datetime.formatDateDayMonthYear
import xyz.serenitty.calculator.core.ui.datetime.formatTimeAmPm
import xyz.serenitty.calculator.core.ui.datetime.formatTimeHours
import xyz.serenitty.calculator.core.ui.datetime.formatTimeMinutes
import xyz.serenitty.calculator.core.ui.datetime.formatZone
import xyz.serenitty.calculator.core.ui.datetimepicker.DateTimeDialogState
import xyz.serenitty.calculator.core.ui.datetimepicker.DateTimeDialogs
import xyz.serenitty.calculator.core.ui.firstShape
import xyz.serenitty.calculator.core.ui.lastShape
import xyz.serenitty.calculator.feature.timezone.resolveWallTime

@Composable
internal fun UserTimeZone(
  modifier: Modifier,
  time: ZonedDateTime,
  onUpdateTime: (ZonedDateTime) -> Unit,
  onResetClick: () -> Unit,
  showReset: Boolean,
) {
  val settings = LocalPlatformDateFormatSettings.current
  Row(
    modifier = modifier.height(IntrinsicSize.Min),
    horizontalArrangement = ListItemDefaults.ListArrangement,
  ) {
    Column(
      modifier = Modifier.weight(1f).height(IntrinsicSize.Min),
      verticalArrangement = ListItemDefaults.ListArrangement,
    ) {
      var dialogState by rememberSaveable { mutableStateOf(DateTimeDialogState.NONE) }
      Column(
        Modifier.fillMaxWidth()
          .clip(ListItemDefaults.firstShape)
          .clickable(onClickLabel = stringResource(Res.string.common_select_time)) {
            dialogState = DateTimeDialogState.FROM_TIME
          }
          .background(MaterialTheme.colorScheme.tertiaryContainer)
          .padding(horizontal = 16.dp, vertical = 12.dp)
      ) {
        Text(
          text = time.formatZone(settings.locale.platformLocale),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        Time(time, settings)
      }
      Box(
        Modifier.fillMaxWidth()
          .clip(ListItemDefaults.lastShape)
          .clickable { dialogState = DateTimeDialogState.FROM_DATE }
          .background(MaterialTheme.colorScheme.tertiaryContainer)
          .padding(horizontal = 16.dp, vertical = 12.dp)
      ) {
        Text(
          text = time.formatDateDayMonthYear(settings.locale.platformLocale),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
      }
      DateTimeDialogs(
        dialogState = dialogState,
        updateDialogState = { dialogState = it },
        date = time.toLocalDateTime().toKotlinLocalDateTime(),
        updateDate = { picked ->
          onUpdateTime(
            resolveWallTime(picked.toJavaLocalDateTime(), time.zone, time.offset, time.zone)
          )
        },
        nextButton = false,
      )
    }

    AnimatedVisibility(modifier = Modifier.fillMaxHeight(), visible = showReset) {
      ResetButton(modifier = Modifier.animateEnterExit().fillMaxHeight(), onClick = onResetClick)
    }
  }
}

@Composable
private fun Time(time: ZonedDateTime, settings: PlatformDateFormatSettings) {
  val locale = settings.locale.platformLocale
  // AM and PM go below when large text or the reset button leave no room for them
  FlowRow(horizontalArrangement = Arrangement.spacedBy(Sizes.small)) {
    Row {
      SlidingText(time.formatTimeHours(locale, settings.is24Hour))
      TimeText(":")
      SlidingText(time.formatTimeMinutes(locale))
    }
    if (!settings.is24Hour) SlidingText(time.formatTimeAmPm(locale))
  }
}

@Composable
private fun ResetButton(modifier: Modifier, onClick: () -> Unit) {
  IconButton(
    modifier =
      modifier.width(
        IconButtonDefaults.mediumContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide).width
      ),
    onClick = onClick,
    shapes = IconButtonDefaults.shapes(),
    colors =
      IconButtonDefaults.iconButtonColors(
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
      ),
  ) {
    Icon(
      imageVector = Symbols.History,
      contentDescription = stringResource(Res.string.time_zone_reset),
      modifier = Modifier.size(IconButtonDefaults.mediumIconSize),
    )
  }
}

@Composable
private fun SlidingText(text: String) {
  AnimatedContent(
    targetState = text,
    label = "user time change",
    transitionSpec = {
      slideInVertically { height -> height } + fadeIn() togetherWith
        slideOutVertically { height -> -height } + fadeOut() using
        SizeTransform()
    },
  ) { target ->
    TimeText(target)
  }
}

@Composable
private fun TimeText(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.displayLarge,
    color = MaterialTheme.colorScheme.onTertiaryContainer,
    overflow = TextOverflow.Visible,
    maxLines = 1,
  )
}
