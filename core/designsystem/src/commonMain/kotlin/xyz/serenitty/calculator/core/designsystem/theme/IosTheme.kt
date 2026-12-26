/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Whether the keys of the iOS style are drawn as glass. */
val LocalLiquidGlass = staticCompositionLocalOf { false }

private val IosOrange = Color(0xFFFF9F0A)

/** Calculator key colors of the iOS style. */
object IosKeys {
  val digit = Color(0xFF333333)
  val onDigit = Color.White
  val function = Color(0xFF5C5C5F)
  val onFunction = Color.White
  val operator = IosOrange
  val onOperator = Color.White
  val scientific = Color(0xFF212121)
  val onScientific = Color.White
}

/** The app has one look: the dark iOS calculator. */
val IosColors: ColorScheme by lazy {
  darkColorScheme(
    primary = IosOrange,
    onPrimary = Color.White,
    primaryContainer = IosOrange,
    onPrimaryContainer = Color.White,
    inversePrimary = Color(0xFFC76E00),
    secondary = Color(0xFFA5A5A5),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF333333),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFA5A5A5),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF5C5C5F),
    onTertiaryContainer = Color.White,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color.Black,
    onSurfaceVariant = Color(0xFF8E8E93),
    surfaceTint = IosOrange,
    inverseSurface = Color(0xFFE5E5EA),
    inverseOnSurface = Color.Black,
    error = Color(0xFFFF453A),
    onError = Color.White,
    errorContainer = Color(0xFF3B0D0A),
    onErrorContainer = Color(0xFFFF453A),
    // 3:1 on black, the border of a text field has to be visible
    outline = Color(0xFF636366),
    outlineVariant = Color(0xFF2C2C2E),
    scrim = Color.Black,
    surfaceBright = Color(0xFF1C1C1E),
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E0E0F),
    surfaceContainer = Color(0xFF000000),
    surfaceContainerHigh = Color(0xFF1C1C1E),
    surfaceContainerHighest = Color(0xFF2C2C2E),
  )
}

@Composable
fun AppTheme(content: @Composable () -> Unit) =
  MaterialExpressiveTheme(colorScheme = IosColors, content = content)
