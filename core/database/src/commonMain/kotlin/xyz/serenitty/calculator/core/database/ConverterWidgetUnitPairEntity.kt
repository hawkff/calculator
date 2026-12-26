/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "converter_widget_unit_pair")
data class ConverterWidgetUnitPairEntity(
  @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val entityId: Int = 0,
  @ColumnInfo(name = "appWidgetId") val appWidgetId: Int,
  @ColumnInfo(name = "unitFromId") val unitFromId: String,
  @ColumnInfo(name = "unitToId") val unitToId: String,
  @ColumnInfo(name = "position") val position: Int,
)
