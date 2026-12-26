/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes

/** Shows the unit called [label]. A screen reader gets its side of the conversion too. */
@Composable
internal fun UnitSelectionButton(
  modifier: Modifier,
  onClick: () -> Unit,
  description: String,
  label: String,
) {
  Button(
    modifier = modifier.semantics { contentDescription = "$description: $label" },
    onClick = onClick,
    shapes = ButtonDefaults.shapes(),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
      ),
    contentPadding = PaddingValues(vertical = Sizes.large, horizontal = Sizes.small),
  ) {
    AnimatedContent(
      targetState = label,
      transitionSpec = {
        if (targetState > initialState) {
            (slideInVertically { height -> height } + fadeIn()) togetherWith
              slideOutVertically { height -> -height } + fadeOut()
          } else {
            (slideInVertically { height -> -height } + fadeIn()) togetherWith
              slideOutVertically { height -> height } + fadeOut()
          }
          .using(SizeTransform(clip = false))
      },
      label = "Unit change",
    ) {
      Text(text = it, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }
}
