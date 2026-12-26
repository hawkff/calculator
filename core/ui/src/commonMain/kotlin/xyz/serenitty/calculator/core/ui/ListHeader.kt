/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes

@Composable
fun ListHeader(
  text: String,
  modifier: Modifier =
    Modifier.padding(
      start = Sizes.small,
      end = Sizes.small,
      top = Sizes.large,
      bottom = Sizes.small,
    ),
) {
  Text(
    text = text,
    modifier = modifier.semantics { heading() },
    color = MaterialTheme.colorScheme.primary,
    style = MaterialTheme.typography.labelLarge,
  )
}
