/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.common

import androidx.compose.runtime.Composable
import androidx.glance.GlanceModifier
import androidx.glance.action.Action
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.feature.glance.R

@Composable
internal fun LoadingUI(onClick: Action) {
  Box(
    modifier =
      GlanceModifier.appWidgetBackground()
        .background(AppGlanceTheme.surfaceContainer)
        .fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    IconButton(
      glanceModifier = GlanceModifier,
      containerColor = AppGlanceTheme.primary,
      contentColor = AppGlanceTheme.onPrimary,
      iconRes = R.drawable.refresh,
      contentDescription = stringResource(Res.string.common_refresh),
      onClick = onClick,
    )
  }
}
