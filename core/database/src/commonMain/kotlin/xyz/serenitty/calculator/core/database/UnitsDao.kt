/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UnitsDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertUnit(unit: UnitsEntity)

  @Query("SELECT * FROM units WHERE unitId == :unitId LIMIT 1")
  suspend fun getById(unitId: String): UnitsEntity?

  @Query(
    "SELECT * FROM units WHERE unitId IN (:unitIds) ORDER BY is_favorite DESC, frequency DESC LIMIT 1"
  )
  suspend fun getByIdsSortedByFavoriteAndFrequencyDesc(unitIds: List<String>): UnitsEntity?

  @Query("SELECT * FROM units WHERE unitId IN (:unitIds)")
  suspend fun getByIds(unitIds: List<String>): List<UnitsEntity>
}
