/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

/** File name of the settings, a new one would lose the settings of every user. */
const val USER_PREFERENCES = "settings"

@BindingContainer
object DataStoreBindings {
  @Provides
  @SingleIn(AppScope::class)
  fun provideDataStore(context: Context): DataStore<Preferences> =
    PreferenceDataStoreFactory.create(
      corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
      produceFile = { context.preferencesDataStoreFile(USER_PREFERENCES) },
    )

  @Provides
  fun provideUserPrefDataSource(dataStore: DataStore<Preferences>): UserPrefDataSource =
    UserPrefDataSource(dataStore)
}
