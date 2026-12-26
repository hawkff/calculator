/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.startingscreen

import android.os.Build
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.AppShortcut
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.navigation.DrawerItem
import xyz.serenitty.calculator.core.navigation.addShortcut
import xyz.serenitty.calculator.core.navigation.mainDrawerItems
import xyz.serenitty.calculator.core.navigation.shortcutIcon
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.listedShapes
import xyz.serenitty.calculator.feature.settings.RadioItem
import xyz.serenitty.calculator.feature.settings.SettingsLazyColumn
import xyz.serenitty.calculator.feature.settings.SettingsViewModel

@Composable
internal fun StartingScreenScreen(navigateUp: () -> Unit) {
  val viewModel: SettingsViewModel = metroViewModel()
  val prefs = viewModel.prefs.collectAsStateWithLifecycle().value ?: return EmptyScreen()

  SettingsLazyColumn(Res.string.settings_starting_screen, navigateUp) {
    itemsIndexed(mainDrawerItems, { _, item -> item.topLevelRoute.routeId }) { index, item ->
      val routeId = item.topLevelRoute.routeId
      RadioItem(
        text = stringResource(item.name),
        selected = routeId == prefs.startingScreen.routeId,
        onClick = { viewModel.updateStartingScreen(routeId) },
        shapes = ListItemDefaults.listedShapes(index, mainDrawerItems.size),
        trailingContent = { AddShortcutButton(item) },
      )
    }
  }
}

@Composable
private fun AddShortcutButton(destination: DrawerItem) {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1 && shortcutIcon(destination) != null) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    IconButton(
      onClick = { coroutineScope.launch { destination.addShortcut(context) } },
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(Symbols.AppShortcut, stringResource(Res.string.common_add))
    }
  }
}
