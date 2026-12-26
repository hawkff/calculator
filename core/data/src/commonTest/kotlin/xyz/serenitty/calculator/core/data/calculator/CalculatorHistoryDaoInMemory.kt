/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.calculator

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import xyz.serenitty.calculator.core.database.CalculatorHistoryDao
import xyz.serenitty.calculator.core.database.CalculatorHistoryEntity

class CalculatorHistoryDaoInMemory : CalculatorHistoryDao {
  private val entries = MutableStateFlow(emptyList<CalculatorHistoryEntity>())
  private var activeSource: PagingSource<Int, CalculatorHistoryEntity>? = null

  private inline fun <T> MutableStateFlow<T>.updateAndInvalidateSource(function: (T) -> T): Unit =
    this.update(function).also { activeSource?.invalidate() }

  override fun getAllDescending(): PagingSource<Int, CalculatorHistoryEntity> {
    val source =
      object : PagingSource<Int, CalculatorHistoryEntity>() {
        override suspend fun load(
          params: LoadParams<Int>
        ): LoadResult<Int, CalculatorHistoryEntity> {
          val allItems = entries.value.sortedByDescending { it.timestamp }
          val currentKey = params.key ?: 0
          val prevKey = if (currentKey == 0) null else currentKey - 1
          val fromIndex = currentKey * params.loadSize
          if (fromIndex >= allItems.size) {
            return LoadResult.Page(data = emptyList(), prevKey = prevKey, nextKey = null)
          }

          val toIndex = minOf(fromIndex + params.loadSize, allItems.size)
          val pageData = allItems.subList(fromIndex, toIndex)

          return LoadResult.Page(data = pageData, prevKey = prevKey, nextKey = currentKey + 1)
        }

        override fun getRefreshKey(state: PagingState<Int, CalculatorHistoryEntity>): Int? {
          return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
              ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
          }
        }
      }

    activeSource = source
    return source
  }

  override suspend fun insert(vararg historyEntity: CalculatorHistoryEntity) =
    entries.updateAndInvalidateSource { currentEntities ->
      val maxId = currentEntities.maxOfOrNull { it.entityId } ?: -1
      val newEntities =
        historyEntity.asList().mapIndexed { index, entity ->
          entity.copy(entityId = maxId + 1 + index)
        }

      (currentEntities + newEntities).distinctBy { it.entityId }
    }

  override suspend fun delete(entityId: Int) =
    entries.updateAndInvalidateSource { currentEntries ->
      currentEntries.filter { it.entityId != entityId }
    }

  override suspend fun updateLabel(entityId: Int, label: String) =
    entries.updateAndInvalidateSource { currentEntries ->
      currentEntries.map {
        if (it.entityId == entityId) it.copy(isFavorite = label.isNotEmpty(), label = label) else it
      }
    }

  override suspend fun clear() = entries.updateAndInvalidateSource { emptyList() }
}
