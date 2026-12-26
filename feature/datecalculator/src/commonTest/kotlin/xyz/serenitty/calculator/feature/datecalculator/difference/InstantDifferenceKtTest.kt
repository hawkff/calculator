/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */
package xyz.serenitty.calculator.feature.datecalculator.difference

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.MAX_SCALE

class InstantDifferenceKtTest {
  private val timeZone = TimeZone.of("Europe/Paris")

  private fun noon(date: String) = Instant.parse("${date}T12:00:00+01:00")

  @Test
  fun `same dates`() {
    val date = noon("2023-05-01")
    assertNull(date.difference(date, MAX_SCALE, timeZone))
  }

  @Test
  fun differences() {
    // from, to, years months days hours minutes, totals in years months weeks days hours minutes
    listOf(
        listOf("2023-05-01", "2023-05-02", "0 0 1 0 0", "0.003 0.033 0.143 1.000 24.000 1440.000"),
        listOf(
          "2023-05-01",
          "2023-06-01",
          "0 1 0 0 0",
          "0.085 1.019 4.429 31.000 744.000 44640.000",
        ),
        // negative
        listOf("2023-05-02", "2023-05-01", "0 0 1 0 0", "0.003 0.033 0.143 1.000 24.000 1440.000"),
        // daylight saving time ends in between
        listOf(
          "2023-10-25",
          "2023-11-25",
          "0 0 30 23 0",
          "0.085 1.019 4.429 31.000 744.000 44640.000",
        ),
        listOf(
          "2023-11-25",
          "2023-12-25",
          "0 1 0 0 0",
          "0.082 0.986 4.286 30.000 720.000 43200.000",
        ),
        listOf(
          "2024-11-01",
          "2027-11-01",
          "3 0 0 0 0",
          "3.000 36.000 156.429 1095.000 26280.000 1576800.000",
        ),
        listOf("2023-05-01", "2023-05-08", "0 0 7 0 0", "0.019 0.230 1.000 7.000 168.000 10080.000"),
      )
      .forEach { case ->
        val (from, to) = case
        val parts = case[2].split(" ").map(String::toLong)
        val sums = case[3].split(" ").map(::KBigDecimal)
        assertEquals(
          InstantDifference(
            years = parts[0],
            months = parts[1],
            days = parts[2],
            hours = parts[3],
            minutes = parts[4],
            sumYears = sums[0],
            sumMonths = sums[1],
            sumWeeks = sums[2],
            sumDays = sums[3],
            sumHours = sums[4],
            sumMinutes = sums[5],
          ),
          noon(from).difference(otherInstant = noon(to), scale = 3, timeZone = timeZone),
          "$from to $to",
        )
      }
  }
}
