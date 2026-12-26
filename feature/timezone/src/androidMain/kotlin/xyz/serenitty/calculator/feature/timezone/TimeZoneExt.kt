/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone

import android.icu.util.ULocale
import androidx.appcompat.app.AppCompatDelegate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.util.Locale

/** The language picked in the app, or the system language when none is picked. */
internal fun appLocale(): ULocale =
  ULocale.forLocale(AppCompatDelegate.getApplicationLocales()[0] ?: Locale.getDefault())

/**
 * [wallTime] on the clocks of [zone], as the same moment in [target]. In a repeated hour
 * [preferredOffset] wins, a time inside a daylight saving gap moves forward by the gap.
 */
internal fun resolveWallTime(
  wallTime: LocalDateTime,
  zone: ZoneId,
  preferredOffset: ZoneOffset,
  target: ZoneId,
): ZonedDateTime =
  ZonedDateTime.ofLocal(wallTime, zone, preferredOffset).withZoneSameInstant(target)
