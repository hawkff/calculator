/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.designsystem

import androidx.compose.runtime.staticCompositionLocalOf

val LocalHapticFeedbackManager =
  staticCompositionLocalOf<HapticFeedbackManager> { object : HapticFeedbackManager {} }

interface HapticFeedbackManager {
  fun vibrateGestureThresholdActivate() {}

  fun vibrateKeyboardPress() {}

  fun vibrateLongPress() {}
}
