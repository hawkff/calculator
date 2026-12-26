/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

import android.icu.text.LocaleDisplayNames
import android.icu.text.TimeZoneNames
import android.icu.util.TimeZone
import android.icu.util.ULocale
import java.time.DateTimeException
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

/** The same moment as [currentTime], on the wall clock of this time zone. */
fun TimeZone.offset(currentTime: ZonedDateTime): ZonedDateTime =
  currentTime.withZoneSameInstant(toZoneId())

/** java.time zone for this ICU zone, a fixed offset when java.time doesn't know the id. */
fun TimeZone.toZoneId(): ZoneId =
  try {
    ZoneId.of(id, ZoneId.SHORT_IDS)
  } catch (_: DateTimeException) {
    ZoneOffset.ofTotalSeconds((getOffset(System.currentTimeMillis()) / MS_IN_S).toInt())
  }

fun TimeZone.regionName(
  timeZoneNames: TimeZoneNames,
  localeDisplayNames: LocaleDisplayNames,
): String {
  val location = timeZoneNames.getExemplarLocationName(this.id) ?: return fallbackRegionName()
  val region =
    localeDisplayNames.regionDisplayName(TimeZone.getRegion(id)) ?: return fallbackRegionName()

  return "$location, $region"
}

fun TimeZone.displayName(locale: ULocale): String {
  return this.getDisplayName(locale) ?: id
}

private fun TimeZone.fallbackRegionName(): String =
  id.replace("_", " ").split("/").reversed().joinToString()

// How many milliseconds are in 1 second
private const val MS_IN_S = 1_000L
