/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.animations

import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset

/**
 * @param fadeIn Fade in new items. Lists that are rebuilt on every keystroke should pass `false`:
 *   rapid updates can leave a fading item invisible while it still takes space.
 */
@Composable
context(scope: LazyItemScope)
fun Modifier.animateItemDefault(fadeIn: Boolean = true): Modifier =
  with(scope) {
    val fadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    this@animateItemDefault.animateItem(
      fadeInSpec = if (fadeIn) fadeSpec else null,
      placementSpec = placementSpec,
      fadeOutSpec = fadeSpec,
    )
  }
