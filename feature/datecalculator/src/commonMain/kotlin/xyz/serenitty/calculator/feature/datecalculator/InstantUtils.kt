/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime

/** The current moment without seconds. */
internal fun nowWithMinutes(): Instant {
  val now = Clock.System.now()
  val localDateTime = now.toLocalDateTime(TimeZoneContext.System.currentTimeZone())
  return Instant.fromEpochSeconds(now.epochSeconds - localDateTime.second)
}
