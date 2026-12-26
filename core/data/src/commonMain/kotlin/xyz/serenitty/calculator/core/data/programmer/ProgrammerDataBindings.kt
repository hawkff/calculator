/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.programmer

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.Qualifier
import xyz.serenitty.calculator.core.data.CalculatorHistoryRepository
import xyz.serenitty.calculator.core.database.ProgrammerHistoryDao

@Qualifier annotation class Programmer

@BindingContainer
object ProgrammerDataBindings {
  @Provides
  @Programmer
  fun provideCalculatorHistoryRepository(
    programmerHistoryDao: ProgrammerHistoryDao
  ): CalculatorHistoryRepository =
    ProgrammerHistoryRepositoryImpl(programmerHistoryDao = programmerHistoryDao)
}
