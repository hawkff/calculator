/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.autosize

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Gives [content] a [LocalTextStyle] with the largest font size at which [text] fits the box in one
 * line. The box sets the size, so the system font scale does not count.
 *
 * @param minRatio Smallest font size, as a share of the shorter side of the box.
 */
@Composable
internal fun AutoSizeTextStyleBox(
  modifier: Modifier,
  text: AnnotatedString,
  style: TextStyle,
  minRatio: Float,
  content: @Composable () -> Unit,
) {
  val density = Density(LocalDensity.current.density, fontScale = 1f)
  CompositionLocalProvider(LocalDensity provides density) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.BottomEnd) {
      // a new one when the density, layout direction or fonts change
      val textMeasurer = rememberTextMeasurer()
      val endStyle = LocalTextStyle.current + style.copy(textAlign = TextAlign.End)
      val lineSpacing =
        (style.lineHeight.value / style.fontSize.value).takeIf { it.isFinite() && it >= 1 } ?: 1f

      val autoStyle =
        remember(text, endStyle, constraints, density, minRatio, textMeasurer) {
          fun styleOf(pixels: Int): TextStyle {
            val fontSize = with(density) { pixels.toSp() }
            return endStyle.copy(fontSize = fontSize, lineHeight = fontSize * lineSpacing)
          }
          fun fits(pixels: Int): Boolean =
            !textMeasurer
              .measure(
                text = text,
                style = styleOf(pixels),
                softWrap = false,
                maxLines = 1,
                constraints = constraints,
              )
              .hasVisualOverflow

          val largest = min(constraints.maxWidth, constraints.maxHeight)
          val smallest = (largest * minRatio).roundToInt()
          // binary search
          var low = smallest
          var high = largest
          while (low <= high) {
            val middle = (low + high) / 2
            if (fits(middle)) low = middle + 1 else high = middle - 1
          }
          styleOf(high.coerceAtLeast(smallest))
        }

      CompositionLocalProvider(LocalTextStyle provides autoStyle, content = content)
    }
  }
}
