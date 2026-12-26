/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import xyz.serenitty.calculator.core.navigation.DateCalculatorStartRoute
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.feature.datecalculator.DateCalculatorScreen

fun EntryProviderScope<NavKey>.dateCalculatorNavigation() {
  entry<DateCalculatorStartRoute> {
    val navigator = LocalNavigator.current
    DateCalculatorScreen(openDrawer = navigator::openDrawer)
  }
}
