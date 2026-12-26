/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import xyz.serenitty.calculator.core.navigation.CalculatorStartRoute
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.core.navigation.MathNotesStartRoute
import xyz.serenitty.calculator.feature.calculator.CalculatorRoute

fun EntryProviderScope<NavKey>.calculatorNavigation() {
  entry<CalculatorStartRoute> {
    val navigator = LocalNavigator.current
    CalculatorRoute(
      openDrawer = navigator::openDrawer,
      openMathNotes = { navigator.goTo(MathNotesStartRoute) },
    )
  }
}
