/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.difference

import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.periodFrom
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode

/** Time between two moments as calendar parts, and as the whole span in each unit. */
internal data class InstantDifference(
  val years: Long,
  val months: Long,
  val days: Long,
  val hours: Long,
  val minutes: Long,
  val sumYears: KBigDecimal,
  val sumMonths: KBigDecimal,
  val sumWeeks: KBigDecimal,
  val sumDays: KBigDecimal,
  val sumHours: KBigDecimal,
  val sumMinutes: KBigDecimal,
)

/** Null when both moments are less than a minute apart. */
internal fun Instant.difference(
  otherInstant: Instant,
  scale: Int,
  timeZone: TimeZone = TimeZoneContext.System.currentTimeZone(),
): InstantDifference? {
  val from = minOf(this, otherInstant)
  val to = maxOf(this, otherInstant)
  val period = to.periodFrom(from, timeZone)
  if (period.years + period.months + period.days + period.hours + period.minutes == 0) return null

  val seconds = KBigDecimal.valueOf(to.epochSeconds - from.epochSeconds)
  fun total(secondsInUnit: Long) =
    seconds.divide(KBigDecimal.valueOf(secondsInUnit), scale, KRoundingMode.HALF_EVEN)
  return InstantDifference(
    years = period.years.toLong(),
    months = period.months.toLong(),
    days = period.days.toLong(),
    hours = period.hours.toLong(),
    minutes = period.minutes.toLong(),
    sumYears = total(SECONDS_IN_YEAR),
    sumMonths = total(SECONDS_IN_MONTH),
    sumWeeks = total(SECONDS_IN_WEEK),
    sumDays = total(SECONDS_IN_DAY),
    sumHours = total(SECONDS_IN_HOUR),
    sumMinutes = total(SECONDS_IN_MINUTE),
  )
}

private const val SECONDS_IN_MINUTE = 60L
private const val SECONDS_IN_HOUR = 60 * SECONDS_IN_MINUTE
private const val SECONDS_IN_DAY = 24 * SECONDS_IN_HOUR
private const val SECONDS_IN_WEEK = 7 * SECONDS_IN_DAY
private const val SECONDS_IN_YEAR = 365 * SECONDS_IN_DAY
private const val SECONDS_IN_MONTH = SECONDS_IN_YEAR / 12
