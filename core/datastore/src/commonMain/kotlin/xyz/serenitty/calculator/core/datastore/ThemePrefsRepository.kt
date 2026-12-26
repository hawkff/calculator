/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import dev.zacsweers.metro.Inject

@Inject
class ThemePrefsRepository(private val source: UserPrefDataSource) {
  val prefs = source.observe { ThemePreferences(liquidGlass = it[liquidGlassKey] ?: false) }

  suspend fun updateLiquidGlass(enabled: Boolean) = source.set(liquidGlassKey, enabled)

  private val liquidGlassKey = booleanPreferencesKey(PrefKeys.LIQUID_GLASS_PREF_KEY)
}

data class ThemePreferences(
  /** Translucent glass keys in the iOS style, where the device can draw them. */
  val liquidGlass: Boolean
)
