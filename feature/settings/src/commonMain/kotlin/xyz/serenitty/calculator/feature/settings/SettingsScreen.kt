/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings

import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.datastore.AppPreferences
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.designsystem.icons.symbols.BacklightHigh
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Calculate
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Edit
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Home
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Info
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Menu
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Palette
import xyz.serenitty.calculator.core.designsystem.icons.symbols.PrivacyTip
import xyz.serenitty.calculator.core.designsystem.icons.symbols.RestorePage
import xyz.serenitty.calculator.core.designsystem.icons.symbols.SwapHoriz
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Vibration
import xyz.serenitty.calculator.core.designsystem.icons.symbols._123
import xyz.serenitty.calculator.core.navigation.Route
import xyz.serenitty.calculator.core.ui.DrawerButton
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListHeader
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.firstShapes
import xyz.serenitty.calculator.core.ui.lastShapes
import xyz.serenitty.calculator.core.ui.middleShapes
import xyz.serenitty.calculator.feature.settings.navigation.AboutRoute
import xyz.serenitty.calculator.feature.settings.navigation.BackupRoute
import xyz.serenitty.calculator.feature.settings.navigation.CalculatorSettingsRoute
import xyz.serenitty.calculator.feature.settings.navigation.ConverterSettingsRoute
import xyz.serenitty.calculator.feature.settings.navigation.DisplayRoute
import xyz.serenitty.calculator.feature.settings.navigation.FormattingRoute
import xyz.serenitty.calculator.feature.settings.navigation.StartingScreenRoute
import xyz.serenitty.calculator.feature.settings.navigation.ToolsInMenuRoute

@Composable
internal fun SettingsScreen(openDrawer: () -> Unit, navigateTo: (Route) -> Unit) {
  val viewModel: SettingsViewModel = metroViewModel()
  val prefs = viewModel.prefs.collectAsStateWithLifecycle().value ?: return EmptyScreen()

  SettingsColumn(
    title = Res.string.settings_title,
    navigationIcon = {
      if (LocalWindowSize.current.widthSizeClass != WindowWidthSizeClass.Expanded) {
        DrawerButton(openDrawer)
      }
    },
  ) {
    ListItemExpressive(
      icon = Symbols.Palette,
      headlineText = stringResource(Res.string.settings_display),
      supportingText = stringResource(Res.string.settings_display_support),
      onClick = { navigateTo(DisplayRoute) },
      shapes = ListItemDefaults.firstShapes,
    )
    ListItemExpressive(
      icon = Symbols.Home,
      headlineText = stringResource(Res.string.settings_starting_screen),
      supportingText = stringResource(Res.string.settings_starting_screen_support),
      onClick = { navigateTo(StartingScreenRoute) },
      shapes = ListItemDefaults.middleShapes,
    )
    ListItemExpressive(
      icon = Symbols.Menu,
      headlineText = stringResource(Res.string.settings_tools_in_menu),
      supportingText = stringResource(Res.string.settings_tools_in_menu_support),
      onClick = { navigateTo(ToolsInMenuRoute) },
      shapes = ListItemDefaults.middleShapes,
    )
    ListItemExpressive(
      icon = Symbols._123,
      headlineText = stringResource(Res.string.settings_formatting),
      supportingText = stringResource(Res.string.settings_formatting_support),
      onClick = { navigateTo(FormattingRoute) },
      shapes = ListItemDefaults.middleShapes,
    )
    ListItemExpressive(
      icon = Symbols.Calculate,
      headlineText = stringResource(Res.string.calculator_title),
      supportingText = stringResource(Res.string.settings_calculator_support),
      onClick = { navigateTo(CalculatorSettingsRoute) },
      shapes = ListItemDefaults.middleShapes,
    )
    ListItemExpressive(
      icon = Symbols.SwapHoriz,
      headlineText = stringResource(Res.string.converter_title),
      supportingText = stringResource(Res.string.settings_converter_support),
      onClick = { navigateTo(ConverterSettingsRoute) },
      shapes = ListItemDefaults.lastShapes,
    )
    ListHeader(stringResource(Res.string.settings_additional))
    GeneralSettings(prefs, viewModel, navigateTo)
  }
}

@Composable
private fun GeneralSettings(
  prefs: AppPreferences,
  viewModel: SettingsViewModel,
  navigateTo: (Route) -> Unit,
) {
  ListItemExpressive(
    icon = Symbols.Vibration,
    headlineText = stringResource(Res.string.settings_vibrations),
    supportingText = stringResource(Res.string.settings_vibrations_support),
    switchState = prefs.enableVibrations,
    onSwitchChange = viewModel::updateVibrations,
    shapes = ListItemDefaults.firstShapes,
  )
  ListItemExpressive(
    icon = Symbols.BacklightHigh,
    headlineText = stringResource(Res.string.settings_keep_screen_on),
    supportingText = stringResource(Res.string.settings_keep_screen_on_support),
    switchState = prefs.enableKeepScreenOn,
    onSwitchChange = viewModel::updateEnableKeepScreenOn,
    shapes = ListItemDefaults.middleShapes,
  )
  ListItemExpressive(
    icon = Symbols.PrivacyTip,
    headlineText = stringResource(Res.string.settings_show_when_locked),
    supportingText = stringResource(Res.string.settings_show_when_locked_support),
    switchState = prefs.showWhenLocked,
    onSwitchChange = viewModel::updateShowWhenLocked,
    shapes = ListItemDefaults.middleShapes,
  )
  ListItemExpressive(
    icon = Symbols.Edit,
    headlineText = stringResource(Res.string.settings_cursor_blink),
    supportingText = stringResource(Res.string.settings_cursor_blink_support),
    switchState = prefs.enableCursorBlink,
    onSwitchChange = viewModel::updateEnableCursorBlink,
    shapes = ListItemDefaults.middleShapes,
  )
  ListItemExpressive(
    icon = Symbols.RestorePage,
    headlineText = stringResource(Res.string.settings_backup),
    supportingText = stringResource(Res.string.settings_backup_support),
    onClick = { navigateTo(BackupRoute) },
    shapes = ListItemDefaults.middleShapes,
  )
  ListItemExpressive(
    icon = Symbols.Info,
    headlineText = stringResource(Res.string.settings_about),
    supportingText = stringResource(Res.string.settings_about_support),
    onClick = { navigateTo(AboutRoute) },
    shapes = ListItemDefaults.lastShapes,
  )
}
