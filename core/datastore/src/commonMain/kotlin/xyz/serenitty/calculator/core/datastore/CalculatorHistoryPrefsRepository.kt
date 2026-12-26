/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import dev.zacsweers.metro.Inject

@Inject
class CalculatorHistoryPrefsRepository(private val source: UserPrefDataSource) {
  val prefs =
    source.observe {
      CalculatorHistoryPreferences(
        partialHistoryView = it[partialHistoryViewKey] ?: true,
        steppedPartialHistoryView = it[steppedPartialHistoryViewKey] ?: true,
        openHistoryViewButton = it[openHistoryViewButtonKey] ?: false,
      )
    }

  suspend fun updatePartialHistoryView(enabled: Boolean) =
    source.set(partialHistoryViewKey, enabled)

  suspend fun updateSteppedPartialHistoryView(enabled: Boolean) =
    source.set(steppedPartialHistoryViewKey, enabled)

  suspend fun updateOpenHistoryViewButton(enabled: Boolean) =
    source.set(openHistoryViewButtonKey, enabled)

  private val partialHistoryViewKey = booleanPreferencesKey(PrefKeys.PARTIAL_HISTORY_VIEW_PREF_KEY)
  private val steppedPartialHistoryViewKey =
    booleanPreferencesKey(PrefKeys.STEPPED_PARTIAL_HISTORY_VIEW_PREF_KEY)
  private val openHistoryViewButtonKey =
    booleanPreferencesKey(PrefKeys.OPEN_HISTORY_VIEW_BUTTON_PREF_KEY)
}

data class CalculatorHistoryPreferences(
  val partialHistoryView: Boolean,
  val steppedPartialHistoryView: Boolean,
  val openHistoryViewButton: Boolean,
)
