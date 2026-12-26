/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.addsubtract

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.datetime.TimeZone

class InstantShiftTest {
  private val start = Instant.parse("2026-01-31T12:00:00Z")

  private fun shift(sign: Int, period: Period, timeZone: TimeZone = TimeZone.UTC) =
    start.shift(sign, period, timeZone)

  @Test
  fun largestInputFits() {
    val time = 9_999_999.hours + 99_999_999.minutes
    val period = Period(hours = 9_999_999, minutes = 99_999_999)
    assertEquals(start + time, shift(1, period))
    assertEquals(start - time, shift(-1, period))
  }

  @Test
  fun dateMovesBeforeTime() {
    // February has no 31st, the time is added to the 28th
    val period = Period(years = 1, months = 1, days = 1, hours = 25, minutes = 30)
    assertEquals(Instant.parse("2027-03-02T13:30:00Z"), shift(1, period))
    assertEquals(Instant.parse("2024-12-29T10:30:00Z"), shift(-1, period))
  }

  @Test
  fun daysKeepTheWallClock() {
    // summer time starts on March 29, 57 days after the start
    assertEquals(
      Instant.parse("2026-04-01T11:00:00Z"),
      shift(1, Period(days = 60), TimeZone.of("Europe/Paris")),
    )
  }
}
