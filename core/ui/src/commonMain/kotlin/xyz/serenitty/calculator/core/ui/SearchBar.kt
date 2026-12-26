/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.constrain
import androidx.compose.ui.unit.dp
import calculator.core.common.generated.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Close
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Search
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes

@Composable
fun SearchBar(
  state: TextFieldState,
  navigateUp: () -> Unit,
  trailingIcon: @Composable () -> Unit = { SearchButton() },
  scrollBehavior: TopAppBarScrollBehavior,
) {
  val focusManager = LocalFocusManager.current
  val focusRequester = remember { FocusRequester() }
  val notEmpty = remember(state.text) { state.text.isNotEmpty() }
  fun clear() = state.clearText()
  LaunchedEffect(Unit) { focusRequester.requestFocus() }
  LaunchedEffect(scrollBehavior) {
    snapshotFlow { scrollBehavior.state.collapsedFraction > COLLAPSED_TOP_BAR_THRESHOLD }
      .collect { collapsed -> if (collapsed) focusManager.clearFocus() }
  }
  BackHandler(notEmpty, ::clear)

  val heightOffsetLimit =
    with(LocalDensity.current) { -(SearchBarTokens.SearchBarFullHeight).toPx() }
  SideEffect {
    if (scrollBehavior.state.heightOffsetLimit != heightOffsetLimit) {
      scrollBehavior.state.heightOffsetLimit = heightOffsetLimit
    }
  }

  Box(
    modifier =
      Modifier.windowInsetsPadding(TopAppBarDefaults.windowInsets)
        // the offset is read here, so scrolling measures the bar again without recomposing it
        .layout { measurable, constraints ->
          val height =
            SearchBarTokens.SearchBarFullHeight.toPx() + scrollBehavior.state.heightOffset
          val fixedHeight = Constraints.fixedHeight(height.roundToInt().coerceAtLeast(0))
          val placeable = measurable.measure(constraints.constrain(fixedHeight))
          layout(placeable.width, placeable.height) { placeable.place(0, 0) }
        },
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier =
        Modifier.offset { IntOffset(x = 0, y = scrollBehavior.state.heightOffset.roundToInt()) }
          .padding(horizontal = SearchBarTokens.SearchBarHorizontalPadding)
          .requiredHeight(SearchBarTokens.SearchBarHeight)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.surfaceContainerHighest)
          .fillMaxWidth()
          .padding(horizontal = Sizes.extraSmall),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ProvideColor(MaterialTheme.colorScheme.onSurface) {
        NavigateUpButton(if (notEmpty) ::clear else navigateUp)

        SearchTextField(
          modifier = Modifier.focusRequester(focusRequester).fillMaxWidth().weight(1f),
          state = state,
          placeholder = stringResource(Res.string.common_search_text_field_placeholder),
          onSearch = { focusManager.clearFocus() },
        )

        ClearButton(notEmpty, ::clear)

        trailingIcon()
      }
    }
  }
}

@Composable
private fun SearchTextField(
  modifier: Modifier,
  state: TextFieldState,
  placeholder: String,
  onSearch: () -> Unit,
) {
  BasicTextField(
    modifier = modifier,
    state = state,
    lineLimits = TextFieldLineLimits.SingleLine,
    textStyle =
      MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
    cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    onKeyboardAction = { onSearch() },
    decorator = { innerTextField ->
      innerTextField()
      if (state.text.isEmpty()) {
        Text(
          text = placeholder,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
  )
}

@Composable
private fun SearchButton() {
  val focusManager = LocalFocusManager.current
  IconButton(onClick = { focusManager.clearFocus() }, shapes = IconButtonDefaults.shapes()) {
    Icon(
      imageVector = Symbols.Search,
      contentDescription = stringResource(Res.string.common_search_button_description),
    )
  }
}

@Composable
private fun ClearButton(visible: Boolean, onClick: () -> Unit) {
  AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
    IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
      Icon(
        imageVector = Symbols.Close,
        contentDescription = stringResource(Res.string.common_clear_input_description),
      )
    }
  }
}

private object SearchBarTokens {
  val SearchBarHeight = 56.dp
  val SearchBarHorizontalPadding = 16.dp
  val SearchBarVerticalPadding = 8.dp
  val SearchBarFullHeight = SearchBarHeight + SearchBarVerticalPadding * 2
}

private const val COLLAPSED_TOP_BAR_THRESHOLD = 0.5f
