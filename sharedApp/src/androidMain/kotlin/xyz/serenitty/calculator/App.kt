/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation3.runtime.rememberNavBackStack
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.datastore.AppPreferences
import xyz.serenitty.calculator.core.datastore.ThemePreferences
import xyz.serenitty.calculator.core.designsystem.theme.AppTheme
import xyz.serenitty.calculator.core.designsystem.theme.LocalLiquidGlass
import xyz.serenitty.calculator.core.navigation.Route
import xyz.serenitty.calculator.core.navigation.pushDynamicShortcut

@Composable
internal fun ComponentActivity.App(
  deepLinkRoute: Route?,
  newRoute: Route?,
  onNewRouteOpened: () -> Unit,
  appPrefs: AppPreferences,
  themePrefs: ThemePreferences,
) {
  AppTheme {
    val shortcutsScope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(deepLinkRoute ?: appPrefs.startingScreen)
    LaunchedEffect(newRoute) {
      if (newRoute != null) {
        navigateToTab(newRoute, backStack)
        onNewRouteOpened()
      }
    }
    CompositionLocalProvider(LocalLiquidGlass provides themePrefs.liquidGlass) {
      MainAppContent(
        backStack = backStack,
        onDrawerItemClick = { drawerItem ->
          shortcutsScope.launch { drawerItem.pushDynamicShortcut(this@App) }
        },
        hiddenTools = appPrefs.hiddenTools,
      )
    }
  }
}
