/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.designsystem

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

class HapticFeedbackManagerImpl(private val view: View, private val enabled: Boolean) :
  HapticFeedbackManager {
  override fun vibrateGestureThresholdActivate() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
    vibrate(HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE)
  }

  override fun vibrateKeyboardPress() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return
    vibrate(HapticFeedbackConstants.KEYBOARD_PRESS)
  }

  override fun vibrateLongPress() = vibrate(HapticFeedbackConstants.LONG_PRESS)

  private fun vibrate(feedbackConstant: Int) {
    if (!enabled) return
    try {
      view.performHapticFeedback(feedbackConstant)
    } catch (_: SecurityException) {
      // missing android.permission.VIBRATE
    }
  }
}
