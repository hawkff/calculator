/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.datetime

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.absoluteValue

/** 23:59 or 11:59 AM */
fun ZonedDateTime.formatTime(locale: Locale, is24Hour: Boolean): String =
  format(DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "hh:mm a", locale))

/** 23 or 11 */
fun ZonedDateTime.formatTimeHours(locale: Locale, is24Hour: Boolean): String =
  format(DateTimeFormatter.ofPattern(if (is24Hour) "HH" else "hh", locale))

/** 59 */
fun ZonedDateTime.formatTimeMinutes(locale: Locale): String =
  format(DateTimeFormatter.ofPattern("mm", locale))

/** AM */
fun ZonedDateTime.formatTimeAmPm(locale: Locale): String =
  format(DateTimeFormatter.ofPattern("a", locale))

/** GMT+3 */
fun ZonedDateTime.formatZone(locale: Locale): String =
  format(DateTimeFormatter.ofPattern("O", locale))

/** 31 Dec 2077 */
fun ZonedDateTime.formatDateDayMonthYear(locale: Locale): String =
  format(DateTimeFormatter.ofPattern("d MMM y", locale))

fun ZonedDateTime.formatOffset(
  currentTime: ZonedDateTime,
  hourShort: String,
  minuteLabel: String,
  tomorrowLabel: String,
  yesterdayLabel: String,
): String? {
  // compare wall clocks: both sides can be the same instant in different zones
  val offsetFixed = ChronoUnit.SECONDS.between(currentTime.toLocalDateTime(), toLocalDateTime())
  var resultBuffer = ""

  // Add a positive/negative prefix symbol
  resultBuffer +=
    when {
      offsetFixed > 0 -> "+"
      offsetFixed < 0 -> "-"
      else -> return null
    }

  val absoluteOffset = offsetFixed.absoluteValue

  // Formatted hours and minutes
  val hour = absoluteOffset / 3600
  val minute = absoluteOffset % 3600 / 60

  if (hour != 0L) {
    resultBuffer += "${hour}${hourShort}"
  }

  if (minute != 0L) {
    if (hour != 0L) resultBuffer += " "
    resultBuffer += "${minute}${minuteLabel}"
  }

  // Day after time string. Compare dates, day of year breaks on Dec 31 vs Jan 1
  val diff = this.toLocalDate().compareTo(currentTime.toLocalDate())
  when {
    diff > 0 -> resultBuffer += ", ${tomorrowLabel.lowercase()}"
    diff < 0 -> resultBuffer += ", ${yesterdayLabel.lowercase()}"
  }

  return resultBuffer
}
