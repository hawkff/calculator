/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculator_history")
data class CalculatorHistoryEntity(
  @PrimaryKey(autoGenerate = true) val entityId: Int = 0,
  @ColumnInfo(name = "timestamp") val timestamp: Long,
  @ColumnInfo(name = "expression") val expression: String,
  @ColumnInfo(name = "result") val result: String,
  @ColumnInfo(name = "is_favorite", defaultValue = "false") val isFavorite: Boolean = false,
  @ColumnInfo(name = "label") val label: String? = null,
)
