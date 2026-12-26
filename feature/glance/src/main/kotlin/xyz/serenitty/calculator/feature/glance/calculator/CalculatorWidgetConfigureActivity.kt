/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.calculator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import xyz.serenitty.calculator.feature.glance.common.WidgetAppearanceRoute
import xyz.serenitty.calculator.feature.glance.common.WidgetConfigureActivity

internal class CalculatorWidgetConfigureActivity : WidgetConfigureActivity() {
  @Composable
  override fun Content(appWidgetId: Int) {
    // the widget works without any choice, so leaving keeps a new one
    LaunchedEffect(appWidgetId) { confirm(appWidgetId) }
    WidgetAppearanceRoute(CalculatorWidget(), appWidgetId, navigateUp = ::finish)
  }
}
