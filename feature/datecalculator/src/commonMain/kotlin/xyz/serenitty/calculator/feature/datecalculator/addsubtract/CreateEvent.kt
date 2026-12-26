/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.addsubtract

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import kotlin.time.Instant
import xyz.serenitty.calculator.core.common.Logger

/** Opens the calendar app with a new event between two moments, in any order. */
internal fun createEvent(context: Context, first: Instant, second: Instant) {
  val start = minOf(first, second).toEpochMilliseconds()
  val end = maxOf(first, second).toEpochMilliseconds()
  val intent =
    Intent(Intent.ACTION_INSERT)
      .setData(CalendarContract.Events.CONTENT_URI)
      .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
      .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end)
      .putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)

  try {
    context.startActivity(intent)
  } catch (e: Exception) {
    Logger.e(e, TAG) { "Failed to create event" }
  }
}

private const val TAG = "CreateEvent"
