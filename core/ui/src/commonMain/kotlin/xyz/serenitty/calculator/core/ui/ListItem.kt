/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Check
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Close
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes

@Composable
fun ListItemExpressive(
  headlineContent: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  supportingContent: @Composable (() -> Unit)? = null,
  leadingContent: @Composable (() -> Unit)? = null,
  trailingContent: @Composable (() -> Unit)? = null,
  secondaryContent: @Composable (() -> Unit),
  shapes: ListItemShapes,
) {
  Column(
    modifier = modifier.clip(shapes.shape).background(MaterialTheme.colorScheme.surfaceBright)
  ) {
    ListItemExpressive(
      content = headlineContent,
      supportingContent = supportingContent,
      leadingContent = leadingContent,
      trailingContent = trailingContent,
      colors = AppListItemDefaults.colors,
      onClick = {},
      shapes = ListItemDefaults.middleShapes,
    )

    Box(
      modifier =
        Modifier.fillMaxWidth().padding(start = 56.dp, end = Sizes.large, bottom = Sizes.small)
    ) {
      secondaryContent()
    }
  }
}

@Composable
fun ListItemExpressive(
  modifier: Modifier = Modifier,
  headlineText: String,
  supportingText: String? = null,
  icon: ImageVector,
  onClick: (() -> Unit) = {},
  shapes: ListItemShapes,
) =
  ListItemExpressive(
    onClick = onClick,
    shapes = shapes,
    modifier = modifier,
    leadingContent = { Icon(icon, contentDescription = null) },
    supportingContent = supportingText?.let { { Text(it) } },
    content = { Text(headlineText) },
    colors = AppListItemDefaults.colors,
  )

/** The whole row is one switch, for a finger and for a screen reader. */
@Composable
fun ListItemExpressive(
  modifier: Modifier = Modifier,
  headlineText: String,
  icon: ImageVector,
  supportingText: String? = null,
  switchState: Boolean,
  onSwitchChange: (Boolean) -> Unit,
  shapes: ListItemShapes,
) {
  val interactionSource = remember { MutableInteractionSource() }
  ListItemExpressive(
    modifier =
      modifier.semantics {
        role = Role.Switch
        toggleableState = ToggleableState(switchState)
      },
    onClick = { onSwitchChange(!switchState) },
    interactionSource = interactionSource,
    content = { Text(headlineText) },
    shapes = shapes,
    supportingContent = supportingText?.let { { Text(it) } },
    leadingContent = { Icon(icon, contentDescription = null) },
    verticalAlignment = Alignment.CenterVertically,
    trailingContent = {
      Switch(
        checked = switchState,
        onCheckedChange = null,
        modifier = Modifier.minimumInteractiveComponentSize(),
        interactionSource = interactionSource,
        thumbContent = {
          AnimatedContent(if (switchState) Symbols.Check else Symbols.Close) { currentIcon ->
            Icon(
              imageVector = currentIcon,
              contentDescription = null,
              modifier = Modifier.size(SwitchDefaults.IconSize),
            )
          }
        },
      )
    },
    colors = AppListItemDefaults.colors,
  )
}

private object AppListItemDefaults {
  val colors: ListItemColors
    @Composable
    get() = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceBright)

  val headlineTextStyle: TextStyle
    @Stable
    @Composable
    get() =
      MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight(HEADLINE_TEXT_FONT_WEIGHT))

  val supportingTextStyle: TextStyle
    @Stable @Composable get() = MaterialTheme.typography.bodyMedium.copy(lineHeight = 16.sp)

  private const val HEADLINE_TEXT_FONT_WEIGHT = 450
}

@Composable
fun ListItemExpressive(
  onClick: () -> Unit,
  shapes: ListItemShapes,
  modifier: Modifier = Modifier,
  selected: Boolean = false,
  enabled: Boolean = true,
  leadingContent: @Composable (() -> Unit)? = null,
  trailingContent: @Composable (() -> Unit)? = null,
  supportingContent: @Composable (() -> Unit)? = null,
  verticalAlignment: Alignment.Vertical = ListItemDefaults.verticalAlignment(),
  colors: ListItemColors =
    ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceBright),
  interactionSource: MutableInteractionSource? = null,
  content: @Composable () -> Unit,
) {
  SegmentedListItem(
    selected = selected,
    onClick = onClick,
    shapes = shapes,
    modifier = modifier,
    enabled = enabled,
    leadingContent = leadingContent,
    trailingContent = trailingContent,
    supportingContent =
      supportingContent?.let {
        {
          ProvideStyle(
            color = colors.supportingContentColor,
            textStyle = AppListItemDefaults.supportingTextStyle,
            content = it,
          )
        }
      },
    verticalAlignment = verticalAlignment,
    colors = colors,
    interactionSource = interactionSource,
    content = {
      ProvideStyle(
        color = colors.contentColor,
        textStyle = AppListItemDefaults.headlineTextStyle,
        content = content,
      )
    },
  )
}

@Composable
fun ListItemDefaults.listedShapes(indexInList: Int, listSize: Int): ListItemShapes =
  segmentedShapes(
    index = indexInList,
    count = listSize,
    defaultShapes = shapes(if (listSize == 1) singleShape else middleShape),
  )

@Stable
val ListItemDefaults.firstShapes: ListItemShapes
  @Composable get() = shapes(firstShape)

@Stable
val ListItemDefaults.middleShapes: ListItemShapes
  @Composable get() = shapes(middleShape)

@Stable
val ListItemDefaults.lastShapes: ListItemShapes
  @Composable get() = shapes(lastShape)

@Stable
val ListItemDefaults.singleShapes: ListItemShapes
  @Composable get() = shapes(singleShape)

@Suppress("UnusedReceiverParameter")
@Stable
val ListItemDefaults.firstShape: Shape
  get() = RoundedCornerShape(Sizes.large, Sizes.large, Sizes.extraSmall, Sizes.extraSmall)

@Suppress("UnusedReceiverParameter")
@Stable
val ListItemDefaults.middleShape: Shape
  get() = RoundedCornerShape(Sizes.extraSmall)

@Suppress("UnusedReceiverParameter")
@Stable
val ListItemDefaults.lastShape: Shape
  get() = RoundedCornerShape(Sizes.extraSmall, Sizes.extraSmall, Sizes.large, Sizes.large)

@Suppress("UnusedReceiverParameter")
@Stable
val ListItemDefaults.singleShape: Shape
  get() = RoundedCornerShape(Sizes.large)

@Suppress("UnusedReceiverParameter")
@Stable
val ListItemDefaults.ListArrangement
  get() = Arrangement.spacedBy(2.dp)
