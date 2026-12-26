/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.model.calculator

import kotlin.time.Instant

sealed interface CalculatorHistoryModel {
  data class Item(
    val id: Int,
    val timestamp: Long,
    val expression: String,
    val result: String,
    val isFavorite: Boolean,
    val label: String?,
  ) : CalculatorHistoryModel

  data class Header(val instant: Instant) : CalculatorHistoryModel
}
