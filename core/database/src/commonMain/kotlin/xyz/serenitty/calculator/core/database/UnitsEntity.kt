/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents one Row in units table in database
 *
 * @param isFavorite Is this Unit favorite? Used in a favorites filter in units list
 * @param pairedUnitId Latest unitId of a unit on the right side.
 * @param frequency Show the amount of time this unit was used
 */
@Entity(tableName = "units")
data class UnitsEntity(
  @PrimaryKey val unitId: String,
  @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
  @ColumnInfo(name = "paired_unit_id") val pairedUnitId: String? = null,
  @ColumnInfo(name = "frequency") val frequency: Int = 0,
)
