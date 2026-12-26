/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow

@Inject
class CalculatorPrefsRepository(private val source: UserPrefDataSource) {
  val prefs: Flow<CalculatorPreferences> = source.observe {
    CalculatorPreferences(
      radianMode = it[radianModeKey] ?: true,
      inverseMode = it[inverseModeKey] ?: false,
      additionalButtons = it[additionalButtonsKey] ?: false,
      initialPartialHistoryView = it[initialPartialHistoryViewKey] ?: false,
      constantCalculation = it[constantCalculationKey] ?: false,
      fractionalOutput = it[fractionalOutputKey] ?: true,
      memory = it[memoryKey],
    )
  }

  suspend fun updateRadianMode(radianMode: Boolean) = source.set(radianModeKey, radianMode)

  suspend fun updateAdditionalButtons(additionalButtons: Boolean) =
    source.set(additionalButtonsKey, additionalButtons)

  suspend fun updateInverseMode(inverseMode: Boolean) = source.set(inverseModeKey, inverseMode)

  suspend fun updateInitialPartialHistoryView(initialPartialHistoryView: Boolean) =
    source.set(initialPartialHistoryViewKey, initialPartialHistoryView)

  suspend fun updateFractionalOutput(enabled: Boolean) = source.set(fractionalOutputKey, enabled)

  suspend fun updateConstantCalculation(enabled: Boolean) =
    source.set(constantCalculationKey, enabled)

  /** [value] is a plain number, null clears the memory. */
  suspend fun updateMemory(value: String?) = updateMemory { value }

  /** Reads and writes the memory in one edit, so concurrent changes don't overwrite each other. */
  suspend fun updateMemory(transform: (String?) -> String?) = source.edit { preferences ->
    val value = transform(preferences[memoryKey])
    if (value == null) {
      preferences.remove(memoryKey)
    } else {
      preferences[memoryKey] = value
    }
  }

  private val memoryKey = stringPreferencesKey(PrefKeys.CALCULATOR_MEMORY_PREF_KEY)
  private val radianModeKey = booleanPreferencesKey(PrefKeys.RADIAN_MODE_PREF_KEY)
  private val fractionalOutputKey = booleanPreferencesKey(PrefKeys.FRACTIONAL_OUTPUT_PREF_KEY)
  private val additionalButtonsKey = booleanPreferencesKey(PrefKeys.ADDITIONAL_BUTTONS_PREF_KEY)
  private val inverseModeKey = booleanPreferencesKey(PrefKeys.INVERSE_MODE_PREF_KEY)
  private val constantCalculationKey = booleanPreferencesKey(PrefKeys.CONSTANT_CALCULATION_PREF_KEY)
  private val initialPartialHistoryViewKey =
    booleanPreferencesKey(PrefKeys.INITIAL_PARTIAL_HISTORY_VIEW_PREF_KEY)
}

data class CalculatorPreferences(
  val radianMode: Boolean,
  val inverseMode: Boolean,
  val additionalButtons: Boolean,
  val initialPartialHistoryView: Boolean,
  val constantCalculation: Boolean,
  val fractionalOutput: Boolean,
  /** Value kept by the memory keys, a plain number. Null when empty. */
  val memory: String? = null,
)
