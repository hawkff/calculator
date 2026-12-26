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
interface ConverterWidgetUnitPairDao {
  @Query(
    "SELECT * FROM converter_widget_unit_pair WHERE appWidgetId = :appWidgetId ORDER BY position ASC"
  )
  fun getByAppWidgetId(appWidgetId: Int): Flow<List<ConverterWidgetUnitPairEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(converterWidgetUnitPairEntities: List<ConverterWidgetUnitPairEntity>)

  @Query("DELETE FROM converter_widget_unit_pair WHERE appWidgetId = :appWidgetId")
  suspend fun deleteByAppWidgetId(appWidgetId: Int)

  @Transaction
  suspend fun replaceByAppWidgetId(
    appWidgetId: Int,
    converterWidgetUnitPairEntities: List<ConverterWidgetUnitPairEntity>,
  ) {
    deleteByAppWidgetId(appWidgetId)
    insert(converterWidgetUnitPairEntities)
  }
}
