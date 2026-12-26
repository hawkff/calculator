/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance

import xyz.serenitty.calculator.core.data.converter.UnitsRepository
import xyz.serenitty.calculator.core.database.ConverterWidgetUnitPairDao
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository

interface WidgetDependencies {
  val formatterPrefsRepository: FormatterPrefsRepository
  val converterWidgetUnitPairDao: ConverterWidgetUnitPairDao
  val unitsRepository: UnitsRepository
}

object GraphProvider {
  lateinit var widgetDependencies: WidgetDependencies
}
