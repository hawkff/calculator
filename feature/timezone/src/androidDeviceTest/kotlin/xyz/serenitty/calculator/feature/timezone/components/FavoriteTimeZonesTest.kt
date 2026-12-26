/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone.components

import android.icu.text.LocaleDisplayNames
import android.icu.text.TimeZoneNames
import android.icu.util.TimeZone
import android.icu.util.ULocale
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import java.time.ZoneOffset
import java.time.ZonedDateTime
import org.junit.Rule
import org.junit.Test
import xyz.serenitty.calculator.core.model.timezone.FavoriteZone

class FavoriteTimeZonesTest {
  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun convertTime(): Unit =
    with(composeTestRule) {
      val timeZone = TimeZone.getTimeZone("Africa/Addis_Ababa")
      val fromTime = ZonedDateTime.of(2023, 5, 1, 11, 0, 0, 0, ZoneOffset.UTC)
      setContent {
        val locale = ULocale.getDefault()
        val timeZoneNames = remember(locale) { TimeZoneNames.getInstance(locale) }
        val localeDisplayNames = remember(locale) { LocaleDisplayNames.getInstance(locale) }

        FavoriteTimeZoneItem(
          modifier = Modifier.background(MaterialTheme.colorScheme.secondaryContainer),
          item = FavoriteZone(timeZone = timeZone, label = "label text"),
          fromTime = fromTime,
          expanded = true,
          onClick = {},
          onDelete = {},
          onPrimaryClick = {},
          onLabelClick = {},
          isDragging = false,
          timeZoneNames = timeZoneNames,
          localeDisplayNames = localeDisplayNames,
        )
      }

      // the default LocalPlatformDateFormatSettings use the 24 hour format
      onNodeWithText("14:00").assertExists()
    }
}
