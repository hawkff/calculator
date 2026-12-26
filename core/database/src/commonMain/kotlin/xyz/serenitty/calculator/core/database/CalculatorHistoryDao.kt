/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.database

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CalculatorHistoryDao {
  @Query("SELECT * FROM calculator_history ORDER BY timestamp DESC")
  fun getAllDescending(): PagingSource<Int, CalculatorHistoryEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(vararg historyEntity: CalculatorHistoryEntity)

  @Query("DELETE FROM calculator_history WHERE entityId = :entityId")
  suspend fun delete(entityId: Int)

  @Query(
    """
    UPDATE calculator_history 
    SET 
        label = :label,
        is_favorite = CASE 
            WHEN :label IS NULL OR :label = '' THEN false 
            ELSE true 
        END
    WHERE entityId = :entityId
  """
  )
  suspend fun updateLabel(entityId: Int, label: String)

  @Query("DELETE FROM calculator_history") suspend fun clear()
}
