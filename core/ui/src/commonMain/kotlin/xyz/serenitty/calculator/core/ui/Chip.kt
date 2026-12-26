/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip as MaterialFilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes

@Composable
fun FilterChip(
  modifier: Modifier = Modifier,
  isSelected: Boolean,
  onClick: () -> Unit,
  label: String,
  unselectedIcon: ImageVector?,
  selectedIcon: ImageVector?,
) {
  val icon = if (isSelected) selectedIcon else unselectedIcon
  MaterialFilterChip(
    selected = isSelected,
    onClick = onClick,
    label = { Text(label) },
    modifier = modifier,
    leadingIcon =
      icon?.let {
        { Icon(it, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) }
      },
    colors =
      FilterChipDefaults.filterChipColors(
        iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
      ),
    border =
      FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = isSelected,
        borderColor = MaterialTheme.colorScheme.outline,
      ),
  )
}

@Composable
fun AssistChip(
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
  imageVector: ImageVector,
  contentDescription: String,
) {
  Row(
    modifier =
      modifier
        .padding(vertical = Sizes.small)
        .clip(AssistChipDefaults.shape)
        .clickable(role = Role.Button, onClick = onClick)
        .border(1.dp, MaterialTheme.colorScheme.outline, AssistChipDefaults.shape)
        .height(AssistChipDefaults.Height)
        .padding(horizontal = Sizes.small),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      modifier = Modifier.height(AssistChipDefaults.IconSize),
      imageVector = imageVector,
      contentDescription = contentDescription,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
