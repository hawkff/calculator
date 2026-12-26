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
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TimeZoneDao {

  @Query("SELECT * FROM time_zones WHERE position >= 0 ORDER BY position ASC")
  fun getFavorites(): Flow<List<TimeZoneEntity>>

  @Query("SELECT MAX(position) FROM time_zones") suspend fun getMaxPosition(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(vararg timeZoneEntity: TimeZoneEntity)

  @Transaction
  suspend fun addToFavorites(id: String) {
    insert(TimeZoneEntity(id = id, position = getMaxPosition() + 1))
  }

  @Query("UPDATE time_zones SET position = -1 WHERE id = :id")
  suspend fun removeFromFavorites(id: String)

  @Query("UPDATE time_zones SET label = :label WHERE id = :id")
  suspend fun updateLabel(id: String, label: String)

  @Query("UPDATE time_zones SET position = :position WHERE id = :id")
  suspend fun setPosition(id: String, position: Int)

  /** The whole order, so positions that got mixed up are right again after any drag. */
  @Transaction
  suspend fun updateOrder(ids: List<String>) {
    ids.forEachIndexed { position, id -> setPosition(id, position) }
  }
}
