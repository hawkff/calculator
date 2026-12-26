/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize

/** [content1] over [content2] in portrait, side by side in landscape. */
@Composable
internal fun PortraitLandscape(
  modifier: Modifier,
  content1: @Composable BoxScope.() -> Unit,
  content2: @Composable BoxScope.() -> Unit,
) {
  val portrait = LocalWindowSize.current.heightSizeClass > WindowHeightSizeClass.Compact
  BoxWithConstraints(modifier) {
    if (portrait) {
      val horizontal = maxWidth * EXPANDED_CONTENT_HORIZONTAL_PADDING_FACTOR
      val vertical = maxHeight * EXPANDED_CONTENT2_VERTICAL_PADDING_FACTOR
      Column(Modifier.fillMaxSize()) {
        Box(
          modifier =
            Modifier.fillMaxHeight(EXPANDED_CONTENT1_HEIGHT_FACTOR)
              .padding(horizontal = horizontal),
          content = content1,
        )
        Box(
          modifier = Modifier.fillMaxSize().padding(horizontal = horizontal, vertical = vertical),
          content = content2,
        )
      }
    } else {
      val horizontal = maxWidth * COMPACT_CONTENT_HORIZONTAL_PADDING_FACTOR
      val bottom = maxHeight * COMPACT_CONTENT_BOTTOM_PADDING_FACTOR
      Row(Modifier.fillMaxSize()) {
        val contentModifier =
          Modifier.weight(1f)
            .fillMaxSize()
            .padding(start = horizontal, end = horizontal, bottom = bottom)
        Box(contentModifier, content = content1)
        Box(contentModifier, content = content2)
      }
    }
  }
}

private const val EXPANDED_CONTENT1_HEIGHT_FACTOR = 0.38f
private const val EXPANDED_CONTENT_HORIZONTAL_PADDING_FACTOR = 0.03f
private const val EXPANDED_CONTENT2_VERTICAL_PADDING_FACTOR = 0.015f
private const val COMPACT_CONTENT_HORIZONTAL_PADDING_FACTOR = 0.015f
private const val COMPACT_CONTENT_BOTTOM_PADDING_FACTOR = 0.03f
