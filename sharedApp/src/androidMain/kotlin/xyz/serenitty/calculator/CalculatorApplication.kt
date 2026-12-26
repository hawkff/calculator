/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator

import android.app.Application
import android.app.LocaleManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.appcompat.app.AppLocalesMetadataHolderService
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraphFactory
import dev.zacsweers.metrox.viewmodel.ViewModelGraph
import xyz.serenitty.calculator.core.backup.BackupManager
import xyz.serenitty.calculator.core.backup.recoverInterruptedRestore
import xyz.serenitty.calculator.core.data.calculator.CalculatorDataBindings
import xyz.serenitty.calculator.core.data.programmer.ProgrammerDataBindings
import xyz.serenitty.calculator.core.database.DatabaseBindings
import xyz.serenitty.calculator.core.datastore.AppPrefsRepository
import xyz.serenitty.calculator.core.datastore.DataStoreBindings
import xyz.serenitty.calculator.core.datastore.ThemePrefsRepository
import xyz.serenitty.calculator.feature.glance.GraphProvider
import xyz.serenitty.calculator.feature.glance.WidgetDependencies

class CalculatorApplication : Application() {
  val appGraph by lazy { createGraphFactory<AndroidAppGraph.Factory>().create(application = this) }

  override fun onCreate() {
    super.onCreate()
    keepSystemLanguage()
    // before the graph exists, so nothing has opened the database yet
    recoverInterruptedRestore(this)
    GraphProvider.widgetDependencies = appGraph
  }

  /**
   * On its first run AppCompat replaces the language set in the system settings with its own, still
   * empty one. Enabling this service is how it marks that step as done.
   */
  private fun keepSystemLanguage() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    if (getSystemService(LocaleManager::class.java).applicationLocales.isEmpty) return
    packageManager.setComponentEnabledSetting(
      ComponentName(this, AppLocalesMetadataHolderService::class.java),
      PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
      PackageManager.DONT_KILL_APP,
    )
  }
}

@DependencyGraph(
  AppScope::class,
  bindingContainers =
    [
      DataStoreBindings::class,
      DatabaseBindings::class,
      CalculatorDataBindings::class,
      ProgrammerDataBindings::class,
    ],
)
interface AndroidAppGraph : ViewModelGraph, WidgetDependencies {
  @DependencyGraph.Factory
  fun interface Factory {
    fun create(@Provides application: Application): AndroidAppGraph
  }

  @Provides
  private fun provideContext(application: Application): Context = application.applicationContext

  val appPrefsRepository: AppPrefsRepository
  val backupManager: BackupManager
  val themePrefsRepository: ThemePrefsRepository
}

internal fun getApplicationGraph(context: Context): AndroidAppGraph =
  (context as? CalculatorApplication)?.appGraph ?: error("wrong $context type")
