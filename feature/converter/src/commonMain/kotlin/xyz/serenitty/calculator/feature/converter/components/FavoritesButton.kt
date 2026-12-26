/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Favorite
import xyz.serenitty.calculator.core.designsystem.icons.symbols.FavoriteFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols

@Composable
internal fun FavoritesButton(state: Boolean, onClick: () -> Unit) {
  IconButton(
    onClick = onClick,
    shapes = IconButtonDefaults.shapes(),
    // without it a screen reader can't tell the filled star from the empty one
    modifier = Modifier.semantics { toggleableState = ToggleableState(state) },
  ) {
    val animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedContent(
      targetState = state,
      transitionSpec = {
        (scaleIn(animationSpec) togetherWith scaleOut(animationSpec)).using(
          SizeTransform(clip = false)
        )
      },
      label = "Animated click",
    ) {
      Icon(
        if (it) Symbols.FavoriteFill else Symbols.Favorite,
        contentDescription = stringResource(Res.string.converter_favorite_button_description),
      )
    }
  }
}
