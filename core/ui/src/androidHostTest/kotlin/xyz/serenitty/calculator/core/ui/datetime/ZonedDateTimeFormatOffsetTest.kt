/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */
package xyz.serenitty.calculator.core.ui.datetime

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ZonedDateTimeFormatOffsetTest {
  private fun ZonedDateTime.offsetFrom(currentTime: ZonedDateTime) =
    formatOffset(
      currentTime = currentTime,
      hourShort = "h",
      minuteLabel = "m",
      tomorrowLabel = "Tomorrow",
      yesterdayLabel = "Yesterday",
    )

  @Test
  fun formatOffset() {
    // current time, seconds to add, label
    listOf(
        Triple("2026-06-15T12:00", 0L, null),
        Triple("2026-06-15T12:00", 7200L, "+2h"),
        Triple("2026-06-15T12:00", 9000L, "+2h 30m"),
        Triple("2026-06-15T12:00", 50400L, "+14h, tomorrow"),
        Triple("2026-06-15T12:00", 1800L, "+30m"),
        Triple("2026-06-15T23:45", 1800L, "+30m, tomorrow"),
        Triple("2026-06-15T12:00", -7200L, "-2h"),
        Triple("2026-06-15T12:00", -9000L, "-2h 30m"),
        Triple("2026-06-15T12:00", -50400L, "-14h, yesterday"),
        Triple("2026-06-15T12:00", -1800L, "-30m"),
        Triple("2026-06-15T00:15", -1800L, "-30m, yesterday"),
        Triple("2026-12-31T23:00", 7200L, "+2h, tomorrow"),
      )
      .forEach { (time, seconds, expected) ->
        val now = ZonedDateTime.parse("$time:00Z")
        assertEquals("$time + ${seconds}s", expected, now.plusSeconds(seconds).offsetFrom(now))
      }
  }

  @Test
  fun formatOffset_followsDaylightSavingOfBothZones() {
    val newYork = ZoneId.of("America/New_York")
    val london = ZoneId.of("Europe/London")
    fun offsetAt(time: String): String? {
      val userTime = ZonedDateTime.of(LocalDateTime.parse(time), newYork)
      return userTime.withZoneSameInstant(london).offsetFrom(userTime)
    }
    // New York moves its clocks on March 8 2026, London only on March 29
    assertEquals("+5h", offsetAt("2026-03-07T12:00"))
    assertEquals("+4h", offsetAt("2026-03-09T12:00"))
    assertEquals("+5h", offsetAt("2026-03-30T12:00"))
  }
}
