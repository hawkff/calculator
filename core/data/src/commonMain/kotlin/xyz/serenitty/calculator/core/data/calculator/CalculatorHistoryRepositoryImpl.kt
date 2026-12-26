/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.calculator

import androidx.paging.PagingData
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import xyz.serenitty.calculator.core.data.CalculatorHistoryRepository
import xyz.serenitty.calculator.core.data.pagedHistory
import xyz.serenitty.calculator.core.database.CalculatorHistoryDao
import xyz.serenitty.calculator.core.database.CalculatorHistoryEntity
import xyz.serenitty.calculator.core.model.calculator.CalculatorHistoryModel

class CalculatorHistoryRepositoryImpl(private val calculatorHistoryDao: CalculatorHistoryDao) :
  CalculatorHistoryRepository {

  override val historyFlow: Flow<PagingData<CalculatorHistoryModel>>
    get() = pagedHistory({ calculatorHistoryDao.getAllDescending() }) { it.toDomain() }

  override suspend fun add(expression: String, result: String) =
    calculatorHistoryDao.insert(
      CalculatorHistoryEntity(
        timestamp = Clock.System.now().toEpochMilliseconds(),
        expression = expression,
        result = result,
      )
    )

  override suspend fun delete(itemId: Int) = calculatorHistoryDao.delete(itemId)

  override suspend fun updateLabel(itemId: Int, label: String) =
    calculatorHistoryDao.updateLabel(itemId, label)

  override suspend fun clear() = calculatorHistoryDao.clear()

  private fun CalculatorHistoryEntity.toDomain(): CalculatorHistoryModel.Item =
    CalculatorHistoryModel.Item(
      id = entityId,
      timestamp = timestamp,
      expression = expression,
      result = result,
      isFavorite = isFavorite,
      label = label,
    )
}
