/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.database

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppStatsDao {
  @Query("SELECT COUNT(*) from units WHERE is_favorite == 1") fun favoriteUnitsSize(): Flow<Int>

  @Query("SELECT SUM(frequency) from units") fun usedUnitsCount(): Flow<Int>

  @Query("SELECT COUNT(*) from time_zones WHERE position >= 0") fun favoriteTimeZones(): Flow<Int>

  @Query("SELECT COUNT(*) from calculator_history") fun savedExpressionCount(): Flow<Int>
}
