/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class UserPrefDataSource(private val dataStore: DataStore<Preferences>) {
  private val rawData: Flow<Preferences> =
    dataStore.data
      .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
      .distinctUntilChanged()

  /** Emits only when [transform] result changes, not on every unrelated preference write. */
  fun <T> observe(transform: (Preferences) -> T): Flow<T> =
    rawData.map(transform).distinctUntilChanged()

  suspend fun edit(transform: suspend (MutablePreferences) -> Unit) {
    dataStore.edit(transform)
  }

  suspend fun <T> set(key: Preferences.Key<T>, value: T) = edit { it[key] = value }
}

/** The constant saved by its name, null when there is none or it no longer exists. */
internal inline fun <reified T : Enum<T>> Preferences.getEnum(key: Preferences.Key<String>): T? =
  enumValues<T>().firstOrNull { it.name == this[key] }
