/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
  version = 10,
  exportSchema = true,
  entities =
    [
      UnitsEntity::class,
      CalculatorHistoryEntity::class,
      ProgrammerHistoryEntity::class,
      TimeZoneEntity::class,
      ConverterWidgetUnitPairEntity::class,
      MathNoteEntity::class,
    ],
)
abstract class AppDatabaseAndroid : RoomDatabase() {
  abstract fun unitsDao(): UnitsDao

  abstract fun calculatorHistoryDao(): CalculatorHistoryDao

  abstract fun programmerHistoryDao(): ProgrammerHistoryDao

  abstract fun timeZoneDao(): TimeZoneDao

  abstract fun converterWidgetUnitsPairDao(): ConverterWidgetUnitPairDao

  abstract fun appStatsDao(): AppStatsDao

  abstract fun mathNotesDao(): MathNotesDao
}
