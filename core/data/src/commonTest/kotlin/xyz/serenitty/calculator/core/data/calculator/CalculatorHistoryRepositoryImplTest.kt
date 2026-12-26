/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.calculator

import androidx.paging.testing.asSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import xyz.serenitty.calculator.core.database.CalculatorHistoryEntity
import xyz.serenitty.calculator.core.model.calculator.CalculatorHistoryModel

class CalculatorHistoryRepositoryImplTest {
  private val calculatorHistoryDao = CalculatorHistoryDaoInMemory()
  private val calculatorHistoryRepository = CalculatorHistoryRepositoryImpl(calculatorHistoryDao)

  @Test
  fun historyFlow_returnCorrectItems() = runTest {
    insertThreeEntries()

    // get back same data but converted and in right order
    val expected =
      listOf(
        CalculatorHistoryModel.Item(2, 2, "expression 2", "result 2", false, null),
        CalculatorHistoryModel.Item(1, 1, "expression 1", "result 1", false, null),
        CalculatorHistoryModel.Item(0, 0, "expression 0", "result 0", false, null),
        CalculatorHistoryModel.Header(Instant.fromEpochMilliseconds(0)),
      )
    val actual = calculatorHistoryRepository.historyFlow.asSnapshot()

    assertEquals(expected, actual)
  }

  @Test
  fun add_addToFlow() = runTest {
    insertThreeEntries()

    // add one
    calculatorHistoryRepository.add("expression 3", "result 3")

    // descending list, latest added item is first
    val actual =
      calculatorHistoryRepository.historyFlow.asSnapshot().first() as CalculatorHistoryModel.Item
    // timestamp is handled internally and not exposed, can't compare entire item
    assertEquals("expression 3", actual.expression)
    assertEquals("result 3", actual.result)
  }

  @Test
  fun delete_removesFromFlow() = runTest {
    insertThreeEntries()

    // remove one
    calculatorHistoryRepository.delete(1)

    // make sure it is removed and other entries are in place
    val expected =
      listOf(
        CalculatorHistoryModel.Item(2, 2, "expression 2", "result 2", false, null),
        CalculatorHistoryModel.Item(0, 0, "expression 0", "result 0", false, null),
        CalculatorHistoryModel.Header(Instant.fromEpochMilliseconds(0)),
      )
    val actual = calculatorHistoryRepository.historyFlow.asSnapshot()

    assertEquals(expected, actual)
  }

  @Test
  fun clear_emptyFlow() = runTest {
    insertThreeEntries()

    // clear database
    calculatorHistoryRepository.clear()

    // make sure flow is empty
    val expected = emptyList<CalculatorHistoryModel>()
    val actual = calculatorHistoryRepository.historyFlow.asSnapshot()

    assertEquals(expected, actual)
  }

  private suspend fun insertThreeEntries() =
    calculatorHistoryDao.insert(
      CalculatorHistoryEntity(0, 0, "expression 0", "result 0"),
      CalculatorHistoryEntity(1, 1, "expression 1", "result 1"),
      CalculatorHistoryEntity(2, 2, "expression 2", "result 2"),
    )
}
