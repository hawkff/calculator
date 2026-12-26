/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.converter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.navigation3.runtime.rememberNavBackStack
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import dev.zacsweers.metrox.viewmodel.MetroViewModelFactory
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.feature.glance.common.WidgetConfigureActivity

abstract class AbstractConverterWidgetConfigureActivity : WidgetConfigureActivity() {
  abstract fun provideMetroViewModelFactory(): MetroViewModelFactory

  @Composable
  override fun Content(appWidgetId: Int) {
    CompositionLocalProvider(LocalMetroViewModelFactory provides provideMetroViewModelFactory()) {
      val backStack = rememberNavBackStack(ConverterWidgetConfigureStartRoute(appWidgetId))
      val coroutineScope = rememberCoroutineScope()
      ConverterWidgetConfigureNavigation(
        backStack = backStack,
        onDone = {
          confirm(appWidgetId)
          coroutineScope.launch {
            // closing first would cancel the update and leave the widget on its loading layout
            ConverterWidget()
              .update(
                this@AbstractConverterWidgetConfigureActivity,
                GlanceAppWidgetManager(this@AbstractConverterWidgetConfigureActivity)
                  .getGlanceIdBy(appWidgetId),
              )
            finish()
          }
        },
      )
    }
  }
}
