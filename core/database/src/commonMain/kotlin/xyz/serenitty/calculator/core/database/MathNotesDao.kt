/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MathNotesDao {
  @Query("SELECT * FROM math_notes ORDER BY updated_at DESC")
  fun observeAll(): Flow<List<MathNoteEntity>>

  @Query("SELECT * FROM math_notes WHERE id = :id") suspend fun get(id: Long): MathNoteEntity?

  /** @return id of the new note */
  @Insert suspend fun insert(note: MathNoteEntity): Long

  /** @return 0 when the note was deleted meanwhile, it is not created again */
  @Query("UPDATE math_notes SET body = :body, updated_at = :updatedAt WHERE id = :id")
  suspend fun update(id: Long, body: String, updatedAt: Long): Int

  @Query("DELETE FROM math_notes WHERE id = :id") suspend fun delete(id: Long)
}
