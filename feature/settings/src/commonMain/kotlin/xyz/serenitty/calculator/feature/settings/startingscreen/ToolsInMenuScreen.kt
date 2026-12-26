/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.startingscreen

import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.navigation.mainDrawerItems
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.listedShapes
import xyz.serenitty.calculator.feature.settings.SettingsLazyColumn
import xyz.serenitty.calculator.feature.settings.SettingsViewModel

@Composable
internal fun ToolsInMenuScreen(navigateUp: () -> Unit) {
  val viewModel: SettingsViewModel = metroViewModel()
  val prefs = viewModel.prefs.collectAsStateWithLifecycle().value ?: return EmptyScreen()

  SettingsLazyColumn(Res.string.settings_tools_in_menu, navigateUp) {
    itemsIndexed(mainDrawerItems, { _, item -> item.topLevelRoute.routeId }) { index, item ->
      val routeId = item.topLevelRoute.routeId
      val shown = routeId !in prefs.hiddenTools
      // the starting tool stays in the menu
      val isStartingScreen = routeId == prefs.startingScreen.routeId
      ListItemExpressive(
        onClick = { viewModel.updateToolHidden(routeId, hidden = shown) },
        enabled = !isStartingScreen,
        shapes = ListItemDefaults.listedShapes(index, mainDrawerItems.size),
        modifier =
          Modifier.semantics {
            role = Role.Switch
            toggleableState = ToggleableState(shown)
          },
        leadingContent = { Icon(item.defaultIcon, contentDescription = null) },
        content = { Text(stringResource(item.name)) },
        supportingContent =
          if (isStartingScreen) {
            { Text(stringResource(Res.string.settings_starting_screen)) }
          } else null,
        trailingContent = {
          Switch(
            checked = shown,
            onCheckedChange = null,
            modifier = Modifier.minimumInteractiveComponentSize(),
            enabled = !isStartingScreen,
          )
        },
      )
    }
  }
}
