/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.navigation

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

val LocalNavigator = staticCompositionLocalOf<Navigator> { error("No LocalNavigator provided") }

// TODO separate for widget configuration
class Navigator(
  val backStack: NavBackStack<NavKey>,
  private val openDrawerAction: () -> Unit = {},
  private val navigateToUnitGroupsAction: () -> Unit = {},
  private val onDoneAction: () -> Unit = {},
) {
  fun goTo(destination: Route) {
    if (destination != backStack.lastOrNull()) backStack.add(destination)
  }

  fun goBack() = backStack.removeLastOrNull()

  fun openDrawer() = openDrawerAction()

  fun navigateToUnitGroups() = navigateToUnitGroupsAction()

  fun onDone() = onDoneAction()
}
