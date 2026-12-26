/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.calculators

import kotlin.time.Instant

sealed interface CalculatorHistoryListItem {
  data class Item(
    val id: Int,
    val timestamp: Long,
    val expression: String,
    val result: String,
    val isFavorite: Boolean,
    val label: String?,
  ) : CalculatorHistoryListItem

  data class Header(val instant: Instant) : CalculatorHistoryListItem
}
