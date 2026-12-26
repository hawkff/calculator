/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter

data class UnitStats(
  val id: String,
  val isFavorite: Boolean = false,
  val pairedUnitId: String? = null,
  val frequency: Int = 0,
)
