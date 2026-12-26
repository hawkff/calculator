/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ResolveWallTimeTest {
  @Test
  fun dateAfterGapKeepsPickedTime() {
    // 02:30 doesn't exist on March 8 in New York, but it does on March 9
    val picked = resolveWallTime(LocalDateTime.parse("2026-03-09T02:30"), NEW_YORK, EST, NEW_YORK)
    assertEquals(LocalDateTime.parse("2026-03-09T02:30"), picked.toLocalDateTime())
    assertEquals(EDT, picked.offset)
  }

  @Test
  fun timeInsideGapMovesForward() {
    val picked = resolveWallTime(LocalDateTime.parse("2026-03-08T02:30"), NEW_YORK, EST, NEW_YORK)
    assertEquals(LocalDateTime.parse("2026-03-08T03:30"), picked.toLocalDateTime())
  }

  @Test
  fun repeatedHourKeepsOriginalOffset() {
    // 01:30 happens twice on November 1, once in EDT and once in EST
    val wallTime = LocalDateTime.parse("2026-11-01T01:30")
    assertEquals(EDT, resolveWallTime(wallTime, NEW_YORK, EDT, NEW_YORK).offset)
    assertEquals(EST, resolveWallTime(wallTime, NEW_YORK, EST, NEW_YORK).offset)
  }

  @Test
  fun unchangedInputKeepsInstant() {
    val original = ZonedDateTime.parse("2026-11-01T01:30-05:00[America/New_York]")
    val picked =
      resolveWallTime(original.toLocalDateTime(), NEW_YORK, original.offset, ZoneId.of("UTC"))
    assertEquals(original.toInstant(), picked.toInstant())
  }

  @Test
  fun convertsToTargetZone() {
    val picked =
      resolveWallTime(
        LocalDateTime.parse("2026-03-09T12:00"),
        NEW_YORK,
        EDT,
        ZoneId.of("Europe/London"),
      )
    // London is still on winter time until March 29
    assertEquals(LocalDateTime.parse("2026-03-09T16:00"), picked.toLocalDateTime())
  }
}

private val NEW_YORK = ZoneId.of("America/New_York")
private val EST = ZoneOffset.ofHours(-5)
private val EDT = ZoneOffset.ofHours(-4)
