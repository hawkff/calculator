/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.designsystem

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

val LocalWindowSize: ProvidableCompositionLocal<WindowSizeClass> = compositionLocalOf {
  // Phone in portrait mode: WindowWidthSizeClass.Compact and WindowHeightSizeClass.Medium
  WindowSizeClass.calculateFromSize(DpSize(599.dp, 480.dp))
}
