/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "time_zones")
data class TimeZoneEntity(
  @PrimaryKey val id: String,
  @ColumnInfo(name = "position") val position: Int,
  @ColumnInfo(name = "label") val label: String = "",
)
