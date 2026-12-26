/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.common

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import xyz.serenitty.calculator.core.designsystem.theme.AppTheme
import xyz.serenitty.calculator.core.ui.enableDarkEdgeToEdge

/** Settings of one widget, opened by the launcher. Leaving without [confirm] cancels a new one. */
abstract class WidgetConfigureActivity : AppCompatActivity() {
  @Composable internal abstract fun Content(appWidgetId: Int)

  override fun onCreate(savedInstanceState: Bundle?) {
    enableDarkEdgeToEdge()
    super.onCreate(savedInstanceState)

    val appWidgetId =
      intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
    setWidgetResult(RESULT_CANCELED, appWidgetId)
    if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
      finish()
      return
    }
    setContent { AppTheme { Content(appWidgetId) } }
  }

  protected fun confirm(appWidgetId: Int) = setWidgetResult(RESULT_OK, appWidgetId)

  private fun setWidgetResult(result: Int, appWidgetId: Int) =
    setResult(result, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
}
