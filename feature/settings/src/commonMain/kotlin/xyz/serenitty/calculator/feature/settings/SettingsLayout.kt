/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.NavigateUpButton
import xyz.serenitty.calculator.core.ui.ScaffoldWithLargeTopBar

/** A settings screen: list items under a large title. */
@Composable
internal fun SettingsColumn(
  title: StringResource,
  navigationIcon: @Composable () -> Unit,
  content: @Composable ColumnScope.() -> Unit,
) {
  ScaffoldWithLargeTopBar(stringResource(title), navigationIcon) { padding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(padding)
          .consumeWindowInsets(padding)
          .padding(start = Sizes.large, end = Sizes.large, bottom = Sizes.large),
      verticalArrangement = ListItemDefaults.ListArrangement,
      content = content,
    )
  }
}

/** [SettingsColumn] for long lists. */
@Composable
internal fun SettingsLazyColumn(
  title: StringResource,
  navigateUp: () -> Unit,
  content: LazyListScope.() -> Unit,
) {
  ScaffoldWithLargeTopBar(stringResource(title), { NavigateUpButton(navigateUp) }) { padding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().consumeWindowInsets(padding),
      contentPadding =
        padding + PaddingValues(start = Sizes.large, end = Sizes.large, bottom = Sizes.large),
      verticalArrangement = ListItemDefaults.ListArrangement,
      content = content,
    )
  }
}

/** One option of several, the whole row is the radio button. */
@Composable
internal fun RadioItem(
  text: String,
  selected: Boolean,
  onClick: () -> Unit,
  shapes: ListItemShapes,
  trailingContent: @Composable (() -> Unit)? = null,
) {
  ListItemExpressive(
    onClick = onClick,
    shapes = shapes,
    modifier =
      Modifier.semantics {
        role = Role.RadioButton
        this.selected = selected
      },
    leadingContent = {
      RadioButton(selected, onClick = null, Modifier.minimumInteractiveComponentSize())
    },
    trailingContent = trailingContent,
    content = { Text(text) },
  )
}

/** Text in the look of a list item, nothing to tap. */
@Composable
internal fun InfoItem(
  title: String,
  shape: Shape,
  support: String? = null,
  note: String = "",
  icon: ImageVector? = null,
  titleColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  val supportColor = MaterialTheme.colorScheme.onSurfaceVariant
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(shape)
        .background(MaterialTheme.colorScheme.surfaceBright)
        .semantics(mergeDescendants = true) {}
        .padding(Sizes.large),
    horizontalArrangement = Arrangement.spacedBy(Sizes.large),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (icon != null) Icon(icon, contentDescription = null, tint = supportColor)
    Column {
      Text(title, color = titleColor, style = MaterialTheme.typography.bodyLarge)
      if (support != null) {
        Text(support, color = supportColor, style = MaterialTheme.typography.bodyMedium)
      }
      if (note.isNotEmpty()) {
        Text(
          text = note,
          modifier = Modifier.padding(top = Sizes.small),
          color = supportColor,
          style = MaterialTheme.typography.bodySmall,
        )
      }
    }
  }
}
