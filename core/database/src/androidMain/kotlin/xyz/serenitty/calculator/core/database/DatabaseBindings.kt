/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.database

import android.content.Context
import androidx.room.Room
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

const val DATABASE_NAME = "calculator.db"

@BindingContainer
object DatabaseBindings {
  @Provides
  @SingleIn(AppScope::class)
  fun provideDatabaseAndroid(context: Context): AppDatabaseAndroid =
    Room.databaseBuilder(context.applicationContext, AppDatabaseAndroid::class.java, DATABASE_NAME)
      .build()

  @Provides fun provideUnitsDao(database: AppDatabaseAndroid): UnitsDao = database.unitsDao()

  @Provides
  fun provideCalculatorHistoryDao(database: AppDatabaseAndroid): CalculatorHistoryDao =
    database.calculatorHistoryDao()

  @Provides
  fun provideProgrammerHistoryDao(database: AppDatabaseAndroid): ProgrammerHistoryDao =
    database.programmerHistoryDao()

  @Provides
  fun provideTimeZoneDao(database: AppDatabaseAndroid): TimeZoneDao = database.timeZoneDao()

  @Provides
  fun provideConverterWidgetUnitPairDao(database: AppDatabaseAndroid): ConverterWidgetUnitPairDao =
    database.converterWidgetUnitsPairDao()

  @Provides
  fun provideAppStatsDao(database: AppDatabaseAndroid): AppStatsDao = database.appStatsDao()

  @Provides
  fun provideMathNotesDao(database: AppDatabaseAndroid): MathNotesDao = database.mathNotesDao()
}
