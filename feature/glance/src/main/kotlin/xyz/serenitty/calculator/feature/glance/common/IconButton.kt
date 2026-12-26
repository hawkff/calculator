/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.common

import android.content.Context
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.IconCompat
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.unit.ColorProvider
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.feature.glance.R

/** The whole cell takes the tap, the pill in it is smaller. */
@Composable
internal fun IconButton(
  glanceModifier: GlanceModifier,
  containerColor: ColorProvider,
  @DrawableRes iconRes: Int,
  contentColor: ColorProvider,
  contentDescription: String,
  onClick: Action,
) {
  Box(
    modifier =
      glanceModifier
        .height(BUTTON_HEIGHT)
        .cornerRadius(BUTTON_HEIGHT / 2)
        .clickable(onClick)
        .padding(4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      modifier =
        GlanceModifier.fillMaxWidth()
          .cornerRadiusWithBackground(LocalContext.current, 24.dp, containerColor)
          .padding(horizontal = Sizes.large, vertical = Sizes.small),
      provider = ImageProvider(iconRes),
      contentDescription = contentDescription,
      colorFilter = ColorFilter.tint(contentColor),
    )
  }
}

/** A 40 dp circle in a cell of 48 dp that takes the tap. */
@Composable
internal fun FloatingActionButton(
  @DrawableRes iconRes: Int,
  contentDescription: String,
  onClick: Action,
) {
  Box(
    modifier =
      GlanceModifier.size(BUTTON_HEIGHT).cornerRadius(BUTTON_HEIGHT / 2).clickable(onClick),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      modifier =
        GlanceModifier.size(40.dp)
          .cornerRadiusWithBackground(LocalContext.current, 20.dp, AppGlanceTheme.primary)
          .padding(Sizes.small),
      provider = ImageProvider(iconRes),
      contentDescription = contentDescription,
      colorFilter = ColorFilter.tint(AppGlanceTheme.onPrimary),
    )
  }
}

/** Before Android 12 the ends are fully round, whatever [cornerRadius] is. */
internal fun GlanceModifier.cornerRadiusWithBackground(
  context: Context,
  cornerRadius: Dp,
  color: ColorProvider,
): GlanceModifier {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    return background(color).cornerRadius(cornerRadius)
  }
  // a plain color would have square corners
  val pill = IconCompat.createWithResource(context, R.drawable.rounded_corners_pill)
  return background(ImageProvider(pill.toIcon(context).setTint(color.getColor(context).toArgb())))
}

internal val BUTTON_HEIGHT = 48.dp
