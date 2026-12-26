/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import dev.zacsweers.metro.Inject

@Inject
class KeypadPrefsRepository(private val source: UserPrefDataSource) {
  val prefs =
    source.observe {
      KeypadPreferences(
        acButton = it[acButtonKey] ?: true,
        middleZero = it[middleZeroKey] ?: true,
        topToBottom = it[keypadTopToBottomKey] ?: false,
        swapFractionalBackspace = it[swapFractionalBackspaceKey] ?: false,
      )
    }

  suspend fun updateAcButton(enabled: Boolean) = source.set(acButtonKey, enabled)

  suspend fun updateMiddleZero(enabled: Boolean) = source.set(middleZeroKey, enabled)

  suspend fun updateTopToBottom(enabled: Boolean) = source.set(keypadTopToBottomKey, enabled)

  suspend fun updateSwapFractionalBackspace(enabled: Boolean) =
    source.set(swapFractionalBackspaceKey, enabled)

  private val middleZeroKey = booleanPreferencesKey(PrefKeys.MIDDLE_ZERO_PREF_KEY)
  private val keypadTopToBottomKey = booleanPreferencesKey(PrefKeys.KEYPAD_TOP_TO_BOTTOM_PREF_KEY)
  private val acButtonKey = booleanPreferencesKey(PrefKeys.AC_BUTTON_PREF_KEY)
  private val swapFractionalBackspaceKey =
    booleanPreferencesKey(PrefKeys.SWAP_FRACTIONAL_BACKSPACE_PREF_KEY)
}

data class KeypadPreferences(
  val acButton: Boolean,
  val middleZero: Boolean,
  val topToBottom: Boolean,
  val swapFractionalBackspace: Boolean,
)
