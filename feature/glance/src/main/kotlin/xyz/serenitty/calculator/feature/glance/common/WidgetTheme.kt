/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.common

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.glance.unit.ColorProvider
import xyz.serenitty.calculator.core.designsystem.theme.IosColors
import xyz.serenitty.calculator.core.designsystem.theme.IosKeys

/** The same black look as the app, no wallpaper colors. */
internal object AppGlanceTheme {
  val primary = ColorProvider(IosColors.primary)
  val onPrimary = ColorProvider(IosColors.onPrimary)
  val secondaryContainer = ColorProvider(IosColors.secondaryContainer)
  val onSecondaryContainer = ColorProvider(IosColors.onSecondaryContainer)
  val surfaceContainer = ColorProvider(IosColors.surfaceContainer)
  val outline = ColorProvider(IosColors.outline)
  val error = ColorProvider(IosColors.error)
  val digitKey = KeyColors(IosKeys.digit, IosKeys.onDigit)
  val functionKey = KeyColors(IosKeys.function, IosKeys.onFunction)
  val operatorKey = KeyColors(IosKeys.operator, IosKeys.onOperator)
}

/** A key background and the color of its label. */
internal class KeyColors(container: Color, content: Color) {
  val container = ColorProvider(container)
  val content = ColorProvider(content)
}

/** String resources read the density and language, which a widget doesn't provide on its own. */
@Composable
internal fun WidgetEnvironment(context: Context, content: @Composable () -> Unit) =
  CompositionLocalProvider(
    LocalConfiguration provides Configuration(context.resources.configuration),
    LocalDensity provides Density(context),
    content = content,
  )
