/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge

/** Edge to edge with light status and navigation bar icons, since the app is always black. */
fun ComponentActivity.enableDarkEdgeToEdge() =
  enableEdgeToEdge(
    statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    navigationBarStyle = SystemBarStyle.dark(darkScrim),
  )

// the default dark scrim of androidx and the platform
private val darkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
