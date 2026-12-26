/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone.components

import android.icu.text.LocaleDisplayNames
import android.icu.text.TimeZoneNames
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import calculator.core.common.generated.resources.*
import java.time.ZonedDateTime
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.offset
import xyz.serenitty.calculator.core.common.regionName
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Delete
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Edit
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Schedule
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.model.timezone.FavoriteZone
import xyz.serenitty.calculator.core.ui.ProvideColor
import xyz.serenitty.calculator.core.ui.ProvideStyle
import xyz.serenitty.calculator.core.ui.datetime.LocalPlatformDateFormatSettings
import xyz.serenitty.calculator.core.ui.datetime.formatOffset
import xyz.serenitty.calculator.core.ui.datetime.formatTime

@Composable
internal fun FavoriteTimeZoneItem(
  modifier: Modifier,
  item: FavoriteZone,
  fromTime: ZonedDateTime,
  isDragging: Boolean,
  expanded: Boolean,
  onClick: () -> Unit,
  onDelete: () -> Unit,
  onLabelClick: () -> Unit,
  onPrimaryClick: (ZonedDateTime) -> Unit,
  timeZoneNames: TimeZoneNames,
  localeDisplayNames: LocaleDisplayNames,
) {
  val settings = LocalPlatformDateFormatSettings.current
  var deleteAnimationRunning by remember { mutableStateOf(false) }
  val animatedAlpha by
    animateFloatAsState(
      label = "delete animation",
      targetValue = if (deleteAnimationRunning) 0f else 1f,
      finishedListener = { if (it == 0f) onDelete() },
    )

  val regionName =
    remember(timeZoneNames, localeDisplayNames) {
      item.timeZone.regionName(timeZoneNames, localeDisplayNames)
    }

  val offsetTime = remember(fromTime) { item.timeZone.offset(fromTime) }
  val timeFormatted =
    remember(offsetTime, settings) {
      offsetTime.formatTime(settings.locale.platformLocale, settings.is24Hour)
    }
  val hourLabel = stringResource(Res.string.unit_hour_short)
  val minuteLabel = stringResource(Res.string.unit_minute_short)
  val tomorrowLabel = stringResource(Res.string.common_tomorrow)
  val yesterdayLabel = stringResource(Res.string.common_yesterday)
  val offsetTimeFormatted =
    remember(offsetTime) {
      offsetTime.formatOffset(fromTime, hourLabel, minuteLabel, tomorrowLabel, yesterdayLabel)
    }

  Column(
    modifier =
      Modifier.graphicsLayer(alpha = animatedAlpha)
        .then(modifier)
        .clickable(
          enabled = !isDragging,
          onClickLabel =
            stringResource(
              if (expanded) Res.string.common_expand_less_description
              else Res.string.common_expand_more_description
            ),
          onClick = onClick,
        )
        .padding(vertical = 16.dp, horizontal = 12.dp)
  ) {
    TimeZoneLabel(label = item.label, expanded = expanded, onLabelClick = onLabelClick)
    Row(
      modifier = Modifier.heightIn(min = 56.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(Sizes.extraSmall),
    ) {
      Column(
        modifier = Modifier.weight(1f).padding(2.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = regionName,
          style = MaterialTheme.typography.bodyLarge,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          color = MaterialTheme.colorScheme.onSurface,
        )
        AnimatedVisibility(visible = offsetTimeFormatted != null, label = "Nullable offset") {
          Text(
            text = offsetTimeFormatted ?: "",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      AnimatedContent(
        targetState = timeFormatted,
        label = "Time change",
        transitionSpec = { fadeIn() togetherWith fadeOut() using (SizeTransform(clip = false)) },
      ) { time ->
        Text(
          text = time,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    AnimatedVisibility(visible = expanded) {
      Column {
        TimeZoneOption(
          title = stringResource(Res.string.common_select_time),
          icon = Symbols.Schedule,
          onClick = { onPrimaryClick(fromTime) },
        )
        TimeZoneOption(
          title = stringResource(Res.string.common_delete),
          icon = Symbols.Delete,
          onClick = { deleteAnimationRunning = true },
        )
      }
    }
  }
}

@Composable
private fun TimeZoneOption(title: String, icon: ImageVector, onClick: () -> Unit) =
  ProvideColor(MaterialTheme.colorScheme.onSurfaceVariant) {
    Row(
      modifier =
        Modifier.clip(MaterialTheme.shapes.small)
          .clickable(role = Role.Button, onClick = onClick)
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(Sizes.small),
    ) {
      Icon(icon, contentDescription = null)
      Text(text = title)
    }
  }

/** The label, or a hint to add one while the item is [expanded]. */
@Composable
private fun TimeZoneLabel(label: String, expanded: Boolean, onLabelClick: () -> Unit) =
  ProvideStyle(
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textStyle = MaterialTheme.typography.bodyMedium,
  ) {
    AnimatedVisibility(visible = expanded || label.isNotBlank()) {
      Row(
        modifier =
          if (expanded) {
            Modifier.clickable(role = Role.Button, onClick = onLabelClick).heightIn(min = 48.dp)
          } else {
            Modifier.heightIn(min = 24.dp)
          },
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AnimatedVisibility(visible = expanded) {
          Icon(
            imageVector = Symbols.Edit,
            contentDescription = null,
            modifier = Modifier.padding(end = Sizes.small),
          )
        }
        Text(text = label.ifBlank { stringResource(Res.string.common_add) })
      }
    }
  }
