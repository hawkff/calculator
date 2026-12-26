/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.datastore

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import dev.zacsweers.metro.Inject
import xyz.serenitty.calculator.core.navigation.CalculatorStartRoute
import xyz.serenitty.calculator.core.navigation.Route
import xyz.serenitty.calculator.core.navigation.graphRoutes

@Inject
class AppPrefsRepository(private val source: UserPrefDataSource) {
  val prefs =
    source.observe {
      AppPreferences(
        enableVibrations = it[enableVibrationsKey] ?: true,
        enableKeepScreenOn = it[enableKeepScreenOn] ?: false,
        startingScreen = it.getStartingScreen(),
        enableCursorBlink = it[enableCursorBlinkKey] ?: true,
        showWhenLocked = it[showWhenLockedKey] ?: false,
        hiddenTools = it[hiddenToolsKey].orEmpty(),
      )
    }

  suspend fun updateVibrations(enabled: Boolean) = source.set(enableVibrationsKey, enabled)

  suspend fun updateEnableKeepScreenOn(enabled: Boolean) = source.set(enableKeepScreenOn, enabled)

  suspend fun updateStartingScreen(graphId: String) =
    source.edit { preferences ->
      preferences[startingScreenKey] = graphId
      // the starting tool is always in the menu
      preferences[hiddenToolsKey] = preferences[hiddenToolsKey].orEmpty() - graphId
    }

  /** Hides or shows a tool in the menu. The starting tool can't be hidden. */
  suspend fun updateToolHidden(routeId: String, hidden: Boolean) =
    source.edit { preferences ->
      if (hidden && preferences.getStartingScreen().routeId == routeId) return@edit
      val current = preferences[hiddenToolsKey].orEmpty()
      preferences[hiddenToolsKey] = if (hidden) current + routeId else current - routeId
    }

  suspend fun updateEnableCursorBlink(enabled: Boolean) = source.set(enableCursorBlinkKey, enabled)

  suspend fun updateShowWhenLocked(enabled: Boolean) = source.set(showWhenLockedKey, enabled)

  private fun Preferences.getStartingScreen() =
    graphRoutes.firstOrNull { it.routeId == this[startingScreenKey] } ?: CalculatorStartRoute

  private val startingScreenKey = stringPreferencesKey(PrefKeys.STARTING_SCREEN_PREF_KEY)
  private val enableVibrationsKey = booleanPreferencesKey(PrefKeys.ENABLE_VIBRATIONS_PREF_KEY)
  private val enableKeepScreenOn = booleanPreferencesKey(PrefKeys.ENABLE_KEEP_SCREEN_ON_PREF_KEY)
  private val enableCursorBlinkKey = booleanPreferencesKey(PrefKeys.ENABLE_CURSOR_BLINK_PREF_KEY)
  private val showWhenLockedKey = booleanPreferencesKey(PrefKeys.SHOW_WHEN_LOCKED_PREF_KEY)
  private val hiddenToolsKey = stringSetPreferencesKey(PrefKeys.HIDDEN_TOOLS_PREF_KEY)
}

data class AppPreferences(
  val enableVibrations: Boolean,
  val enableKeepScreenOn: Boolean,
  val startingScreen: Route,
  val enableCursorBlink: Boolean,
  val showWhenLocked: Boolean,
  /** Route ids of tools that are not shown in the menu */
  val hiddenTools: Set<String>,
)
