/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetAppearanceTest {
  @Test
  fun savedLookIsRead() {
    val look = WidgetAppearance(WidgetBackground.BLUE, 35, WidgetTextSize.LARGE)
    val state = mutablePreferencesOf()
    assertEquals(WidgetAppearance(), state.widgetAppearance())
    state.setWidgetAppearance(look)
    assertEquals(look, state.widgetAppearance())
  }

  @Test
  fun unknownValuesFallBack() {
    val state =
      mutablePreferencesOf(
        stringPreferencesKey("WIDGET_BACKGROUND") to "PLAID",
        intPreferencesKey("WIDGET_OPACITY") to 900,
        stringPreferencesKey("WIDGET_TEXT_SIZE") to "",
      )
    assertEquals(WidgetAppearance(), state.widgetAppearance())
  }

  @Test
  fun textIsReadableOnEveryBackground() {
    WidgetBackground.entries.forEach { background ->
      val text = WidgetAppearance(background).textColors(lightWallpaper = true)
      listOf(text.primary, text.secondary).forEach {
        val contrast = (it.luminance() + 0.05f) / (background.color.luminance() + 0.05f)
        assertTrue("$background $contrast", contrast >= 4.5f)
      }
    }
    val seeThrough = WidgetAppearance(opacity = 0)
    assertEquals(Color.Black, seeThrough.textColors(lightWallpaper = true).primary)
    assertEquals(Color.White, seeThrough.textColors(lightWallpaper = false).primary)
  }
}
