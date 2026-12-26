/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.annotation.IntRange
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import kotlin.math.roundToInt

@Composable
fun Slider(
  modifier: Modifier = Modifier,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  onValueChangeFinished: () -> Unit = {},
  @IntRange(from = 0) steps: Int = 0,
) {
  val animated =
    animateFloatAsState(
      targetValue = value.roundToInt().toFloat(),
      animationSpec = spring(),
      label = "Thumb animation",
    )

  val state = remember(steps, valueRange) { SliderState(animated.value, steps, valueRange) }
  state.value = animated.value

  Slider(
    state = state,
    onValueChange = onValueChange,
    // the thumb can end up where an edge swipe goes back
    modifier = modifier.systemGestureExclusion(),
    onValueChangeFinished = onValueChangeFinished,
  )
}
