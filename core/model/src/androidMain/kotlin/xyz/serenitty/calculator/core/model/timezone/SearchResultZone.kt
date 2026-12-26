/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.model.timezone

import android.icu.util.TimeZone

/**
 * Use cached name and region properties!
 *
 * @property timeZone Same as [TimeZone]
 * @property name Cached localized [TimeZone.getDisplayName]
 * @property region Cached localized [TimeZone.getRegion]
 * @property rank Higher is better, closer to the search query
 */
data class SearchResultZone(
  val timeZone: TimeZone,
  val name: String,
  val region: String,
  val rank: Int,
)
