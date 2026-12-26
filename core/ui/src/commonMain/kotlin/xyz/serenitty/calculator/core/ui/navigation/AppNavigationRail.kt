/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.navigation.DrawerItem
import xyz.serenitty.calculator.core.navigation.TopLevelRoute

@Composable
internal fun AppNavigationRail(
  modifier: Modifier,
  mainTabs: List<DrawerItem>,
  additionalTabs: List<DrawerItem>,
  currentDestination: TopLevelRoute?,
  onItemClick: (DrawerItem) -> Unit,
) {
  NavigationRail(
    modifier = modifier,
    // the caller pads for the bars, outside its scroll
    windowInsets = WindowInsets(0, 0, 0, 0),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    contentColor = MaterialTheme.colorScheme.onSurface,
  ) {
    (mainTabs + additionalTabs).forEach { tab ->
      val isSelected = tab.topLevelRoute == currentDestination
      NavigationRailItem(
        selected = isSelected,
        onClick = { onItemClick(tab) },
        icon = {
          Icon(if (isSelected) tab.selectedIcon else tab.defaultIcon, contentDescription = null)
        },
        label = { Text(stringResource(tab.name)) },
      )
    }
  }
}
