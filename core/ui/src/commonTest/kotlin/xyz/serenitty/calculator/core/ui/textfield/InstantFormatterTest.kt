/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.ui.text.intl.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import xyz.serenitty.calculator.core.ui.datetime.PlatformDateFormatSettings
import xyz.serenitty.calculator.core.ui.datetime.formatDateWeekDayMonthYear
import xyz.serenitty.calculator.core.ui.datetime.formatTime

class InstantFormatterTest {
  @Test
  fun formatTime_test() {
    val platformDateFormatSettings24 =
      PlatformDateFormatSettings(
        is24Hour = true,
        timeZone = TimeZone.of("UTC+1"),
        locale = Locale("en-US"),
      )
    val platformDateFormatSettings12 = platformDateFormatSettings24.copy(is24Hour = false)
    val instant = Instant.parse("2020-08-30T18:43:00Z")
    assertEquals("19:43", instant.formatTime(platformDateFormatSettings24))
    assertEquals("07:43 PM", instant.formatTime(platformDateFormatSettings12))
  }

  @Test
  fun formatDateWeekDayMonthYear_test() {
    val platformDateFormatSettings =
      PlatformDateFormatSettings(
        is24Hour = true,
        timeZone = TimeZone.of("UTC+1"),
        locale = Locale("en-US"),
      )
    val instant = Instant.parse("2020-08-30T18:43:00Z")
    assertEquals(
      "Sun, Aug 30, 2020",
      instant.formatDateWeekDayMonthYear(platformDateFormatSettings),
    )
  }
}
