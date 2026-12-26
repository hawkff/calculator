/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import calculator.core.common.generated.resources.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.navigation.DrawerItem
import xyz.serenitty.calculator.core.navigation.TopLevelRoute

@Composable
internal fun SheetContent(
  mainTabs: List<DrawerItem>,
  additionalTabs: List<DrawerItem>,
  currentDestination: TopLevelRoute?,
  onItemClick: (DrawerItem) -> Unit,
) {
  var showHello by remember { mutableStateOf(false) }
  val interactionSource = remember { MutableInteractionSource() }
  LaunchedEffect(showHello) {
    if (showHello) {
      delay(HELLO_DURATION_MS)
      showHello = false
    }
  }

  AnimatedContent(
    targetState = showHello,
    label = "Hello reveal",
    modifier =
      Modifier.clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = { showHello = true },
      ),
  ) { hello ->
    Text(
      text =
        if (hello) stringResource(Res.string.common_hello) else stringResource(Res.string.app_name),
      modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.primary,
    )
  }

  DrawerItems(mainTabs, currentDestination, onItemClick)

  HorizontalDivider(Modifier.padding(horizontal = 12.dp, vertical = 8.dp))

  DrawerItems(additionalTabs, currentDestination, onItemClick)
}

@Composable
private fun DrawerItems(
  items: List<DrawerItem>,
  currentDestination: TopLevelRoute?,
  onItemClick: (DrawerItem) -> Unit,
) {
  val colors =
    NavigationDrawerItemDefaults.colors(
      unselectedIconColor = MaterialTheme.colorScheme.onSurface,
      unselectedTextColor = MaterialTheme.colorScheme.onSurface,
    )
  items.forEach { item ->
    val selected = item.topLevelRoute == currentDestination
    NavigationDrawerItem(
      modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
      label = { Text(stringResource(item.name)) },
      icon = {
        Icon(if (selected) item.selectedIcon else item.defaultIcon, contentDescription = null)
      },
      selected = selected,
      onClick = { onItemClick(item) },
      colors = colors,
    )
  }
}

private const val HELLO_DURATION_MS = 2_000L
