/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.datetime

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.intl.Locale
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import xyz.serenitty.calculator.core.common.Logger

val LocalPlatformDateFormatSettings = staticCompositionLocalOf {
  Logger.e { "Using default PlatformDateFormatSettings" }
  PlatformDateFormatSettings(
    is24Hour = true,
    timeZone = TimeZoneContext.System.currentTimeZone(),
    locale = Locale("en-US"),
  )
}

data class PlatformDateFormatSettings(
  val is24Hour: Boolean,
  val timeZone: TimeZone,
  val locale: Locale,
)

/** Thu, Dec 31, 2077 */
fun Instant.formatDateWeekDayMonthYear(
  platformDateFormatSettings: PlatformDateFormatSettings
): String =
  toZonedDateTime(platformDateFormatSettings)
    .format(
      DateTimeFormatter.ofPattern("EEE, MMM dd, uuuu", platformDateFormatSettings.javaLocale())
    )

/** 23:59 or 11:59 AM */
fun Instant.formatTime(platformDateFormatSettings: PlatformDateFormatSettings): String =
  toZonedDateTime(platformDateFormatSettings)
    .formatTime(platformDateFormatSettings.javaLocale(), platformDateFormatSettings.is24Hour)

private fun Instant.toZonedDateTime(settings: PlatformDateFormatSettings): ZonedDateTime =
  java.time.Instant.ofEpochMilli(toEpochMilliseconds()).atZone(ZoneId.of(settings.timeZone.id))

private fun PlatformDateFormatSettings.javaLocale(): java.util.Locale =
  java.util.Locale.forLanguageTag(locale.toLanguageTag())
