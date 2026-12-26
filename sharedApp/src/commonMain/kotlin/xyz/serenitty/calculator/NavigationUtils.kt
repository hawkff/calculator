/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import xyz.serenitty.calculator.core.navigation.Route

/** Opens the tool at [route] over the first one. */
internal fun navigateToTab(route: Route, backStack: NavBackStack<NavKey>) {
  // single top
  if (backStack.lastOrNull() == route) return
  val root = backStack.firstOrNull()
  backStack.removeAll { it != root }
  if (route != root) backStack.add(route)
}
