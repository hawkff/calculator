/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.common

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import xyz.serenitty.calculator.core.designsystem.theme.IosColors

/** Backgrounds dark enough for white text and gray secondary text. */
internal enum class WidgetBackground(val color: Color, val label: StringResource) {
  BLACK(Color.Black, Res.string.widget_color_black),
  GRAY(Color(0xFF1C1C1E), Res.string.widget_color_gray),
  BLUE(Color(0xFF0B1F3A), Res.string.widget_color_blue),
  GREEN(Color(0xFF0E2A1C), Res.string.widget_color_green),
  PURPLE(Color(0xFF24143D), Res.string.widget_color_purple),
}

internal enum class WidgetTextSize(val scale: Float, val label: StringResource) {
  SMALL(0.85f, Res.string.widget_size_small),
  MEDIUM(1f, Res.string.widget_size_medium),
  LARGE(1.2f, Res.string.widget_size_large),
}

/** Look of one widget, kept in its own Glance state. [opacity] is in percent. */
internal data class WidgetAppearance(
  val background: WidgetBackground = WidgetBackground.BLACK,
  val opacity: Int = MAX_OPACITY,
  val textSize: WidgetTextSize = WidgetTextSize.MEDIUM,
) {
  val backgroundColor
    get() = background.color.copy(alpha = opacity / MAX_OPACITY.toFloat())

  /**
   * White text would vanish where a light wallpaper shows through, and gray text on most of them.
   */
  fun textColors(lightWallpaper: Boolean): WidgetTextColors {
    val seeThrough = opacity < SEE_THROUGH_OPACITY
    val primary = if (seeThrough && lightWallpaper) Color.Black else IosColors.onBackground
    return WidgetTextColors(
      primary = primary,
      secondary = if (seeThrough) primary.copy(alpha = 0.75f) else IosColors.onSurfaceVariant,
    )
  }
}

internal class WidgetTextColors(val primary: Color, val secondary: Color)

internal fun Preferences.widgetAppearance(): WidgetAppearance {
  val default = WidgetAppearance()
  return WidgetAppearance(
    background =
      WidgetBackground.entries.firstOrNull { it.name == this[backgroundKey] } ?: default.background,
    opacity = (this[opacityKey] ?: default.opacity).coerceIn(0, MAX_OPACITY),
    textSize =
      WidgetTextSize.entries.firstOrNull { it.name == this[textSizeKey] } ?: default.textSize,
  )
}

internal fun MutablePreferences.setWidgetAppearance(appearance: WidgetAppearance) {
  this[backgroundKey] = appearance.background.name
  this[opacityKey] = appearance.opacity
  this[textSizeKey] = appearance.textSize.name
}

/** Android tells apps since version 12 whether dark text suits the wallpaper. */
internal fun Context.hasLightWallpaper(): Boolean {
  if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
  val colors = WallpaperManager.getInstance(this).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
  return colors != null && colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT != 0
}

internal const val MAX_OPACITY = 100
private const val SEE_THROUGH_OPACITY = 50
private val backgroundKey = stringPreferencesKey("WIDGET_BACKGROUND")
private val opacityKey = intPreferencesKey("WIDGET_OPACITY")
private val textSizeKey = stringPreferencesKey("WIDGET_TEXT_SIZE")
