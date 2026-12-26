/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.programmer

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.core.navigation.ProgrammerStartRoute

fun EntryProviderScope<NavKey>.programmerNavigation() {
  entry<ProgrammerStartRoute> {
    val navigator = LocalNavigator.current
    ProgrammerRoute(openDrawer = navigator::openDrawer)
  }
}
