/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.calculator

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.Qualifier
import xyz.serenitty.calculator.core.data.CalculatorHistoryRepository
import xyz.serenitty.calculator.core.database.CalculatorHistoryDao

@Qualifier annotation class Calculator

@BindingContainer
object CalculatorDataBindings {
  @Provides
  @Calculator
  fun provideCalculatorHistoryRepository(
    calculatorHistoryDao: CalculatorHistoryDao
  ): CalculatorHistoryRepository =
    CalculatorHistoryRepositoryImpl(calculatorHistoryDao = calculatorHistoryDao)
}
