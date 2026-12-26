/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.insertSeparators
import androidx.paging.map
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import xyz.serenitty.calculator.core.common.defaultIODispatcher
import xyz.serenitty.calculator.core.model.calculator.CalculatorHistoryModel

interface CalculatorHistoryRepository {
  /** Calculator history sorted by items timestamp from new to old (DESC). */
  val historyFlow: Flow<PagingData<CalculatorHistoryModel>>

  /**
   * Save [expression] and [result] in calculator history. Both parameters must use tokens
   * recognized by evalutatto - don't forget to replace minus symbol.
   */
  suspend fun add(expression: String, result: String)

  /** Delete [CalculatorHistoryModel] by id from calculator history */
  suspend fun delete(itemId: Int)

  /**
   * Update [CalculatorHistoryModel.Item.label] and toggle [CalculatorHistoryModel.Item.isFavorite]
   */
  suspend fun updateLabel(itemId: Int, label: String)

  /** Deletes all entries from calculator history. */
  suspend fun clear()
}

/** History items from [pagingSourceFactory] with a header above every day. */
internal fun <Entity : Any> pagedHistory(
  pagingSourceFactory: () -> PagingSource<Int, Entity>,
  toDomain: (Entity) -> CalculatorHistoryModel.Item,
): Flow<PagingData<CalculatorHistoryModel>> {
  val systemTZ = TimeZoneContext.System.currentTimeZone()
  return Pager(
      config = PagingConfig(pageSize = 50, enablePlaceholders = true),
      pagingSourceFactory = pagingSourceFactory,
    )
    .flow
    .map { pagingData -> pagingData.map { toDomain(it) }.insertDateSeparators(systemTZ) }
    .flowOn(defaultIODispatcher)
}

private fun PagingData<CalculatorHistoryModel.Item>.insertDateSeparators(
  systemTZ: TimeZone
): PagingData<CalculatorHistoryModel> = insertSeparators { before, after ->
  // the list is reversed in the UI, the header of a day goes after its oldest item
  val instant = before?.let { Instant.fromEpochMilliseconds(it.timestamp) }
  val nextInstant = after?.let { Instant.fromEpochMilliseconds(it.timestamp) }
  val date = instant?.toLocalDateTime(systemTZ)?.date
  val nextDate = nextInstant?.toLocalDateTime(systemTZ)?.date
  if (instant == null || date == nextDate) null else CalculatorHistoryModel.Header(instant)
}
