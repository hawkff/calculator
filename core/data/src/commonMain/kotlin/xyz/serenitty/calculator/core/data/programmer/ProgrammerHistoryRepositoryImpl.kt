/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.programmer

import androidx.paging.PagingData
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import xyz.serenitty.calculator.core.data.CalculatorHistoryRepository
import xyz.serenitty.calculator.core.data.pagedHistory
import xyz.serenitty.calculator.core.database.ProgrammerHistoryDao
import xyz.serenitty.calculator.core.database.ProgrammerHistoryEntity
import xyz.serenitty.calculator.core.model.calculator.CalculatorHistoryModel

class ProgrammerHistoryRepositoryImpl(private val programmerHistoryDao: ProgrammerHistoryDao) :
  CalculatorHistoryRepository {

  override val historyFlow: Flow<PagingData<CalculatorHistoryModel>>
    get() = pagedHistory({ programmerHistoryDao.getAllDescending() }) { it.toDomain() }

  override suspend fun add(expression: String, result: String) =
    programmerHistoryDao.insert(
      ProgrammerHistoryEntity(
        timestamp = Clock.System.now().toEpochMilliseconds(),
        expression = expression,
        result = result,
      )
    )

  override suspend fun delete(itemId: Int) = programmerHistoryDao.delete(itemId)

  override suspend fun updateLabel(itemId: Int, label: String) =
    programmerHistoryDao.updateLabel(itemId, label)

  override suspend fun clear() = programmerHistoryDao.clear()

  private fun ProgrammerHistoryEntity.toDomain(): CalculatorHistoryModel.Item =
    CalculatorHistoryModel.Item(
      id = entityId,
      timestamp = timestamp,
      expression = expression,
      result = result,
      isFavorite = isFavorite,
      label = label,
    )
}
