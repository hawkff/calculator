/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.display

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.datastore.CalculatorHistoryPreferences
import xyz.serenitty.calculator.core.datastore.KeypadPreferences
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.ClearBold
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.IconPack
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Dialpad
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ExposureZero
import xyz.serenitty.calculator.core.designsystem.icons.symbols.History
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Language
import xyz.serenitty.calculator.core.designsystem.icons.symbols.LightbulbFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.MoveSelectionDown
import xyz.serenitty.calculator.core.designsystem.icons.symbols.SplitscreenBottom
import xyz.serenitty.calculator.core.designsystem.icons.symbols.SwapHoriz
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListHeader
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.NavigateUpButton
import xyz.serenitty.calculator.core.ui.ToggleRow
import xyz.serenitty.calculator.core.ui.firstShapes
import xyz.serenitty.calculator.core.ui.lastShapes
import xyz.serenitty.calculator.core.ui.middleShapes
import xyz.serenitty.calculator.core.ui.singleShapes
import xyz.serenitty.calculator.feature.settings.SettingsColumn

@Composable
internal fun DisplayScreen(navigateUp: () -> Unit, navigateToLanguages: () -> Unit) {
  val viewModel: DisplayViewModel = metroViewModel()
  val keypadPrefs = viewModel.keypadPrefs.collectAsStateWithLifecycle().value
  val historyPrefs = viewModel.calculatorHistoryPrefs.collectAsStateWithLifecycle().value
  val themePrefs = viewModel.themePrefs.collectAsStateWithLifecycle().value
  if (keypadPrefs == null || historyPrefs == null || themePrefs == null) return EmptyScreen()

  SettingsColumn(Res.string.settings_display, { NavigateUpButton(navigateUp) }) {
    ListItemExpressive(
      icon = Symbols.LightbulbFill,
      headlineText = stringResource(Res.string.settings_liquid_glass),
      supportingText = stringResource(Res.string.settings_liquid_glass_support),
      switchState = themePrefs.liquidGlass,
      onSwitchChange = viewModel::updateLiquidGlass,
      shapes = ListItemDefaults.singleShapes,
    )
    HistorySection(historyPrefs, viewModel)
    KeypadSection(keypadPrefs, viewModel)
    ListHeader(stringResource(Res.string.settings_additional))
    ListItemExpressive(
      icon = Symbols.Language,
      headlineText = stringResource(Res.string.settings_language),
      supportingText = stringResource(Res.string.settings_language_support),
      onClick = navigateToLanguages,
      shapes = ListItemDefaults.singleShapes,
    )
  }
}

@Composable
private fun HistorySection(prefs: CalculatorHistoryPreferences, viewModel: DisplayViewModel) {
  ListHeader(stringResource(Res.string.settings_history_view))
  ListItemExpressive(
    headlineText = stringResource(Res.string.settings_history_view_button),
    icon = Symbols.History,
    supportingText = stringResource(Res.string.settings_history_view_button_support),
    switchState = prefs.openHistoryViewButton,
    onSwitchChange = viewModel::updateOpenHistoryViewButton,
    shapes = ListItemDefaults.firstShapes,
  )
  ListItemExpressive(
    headlineText = stringResource(Res.string.settings_partial_history_view),
    icon = Symbols.SplitscreenBottom,
    supportingText = stringResource(Res.string.settings_partial_history_view_support),
    switchState = prefs.partialHistoryView,
    onSwitchChange = viewModel::updatePartialHistoryView,
    shapes =
      if (prefs.partialHistoryView) ListItemDefaults.middleShapes else ListItemDefaults.lastShapes,
  )
  AnimatedVisibility(
    visible = prefs.partialHistoryView,
    enter = expandVertically() + fadeIn(),
    exit = shrinkVertically() + fadeOut(),
    modifier = Modifier.fillMaxWidth(),
  ) {
    ListItemExpressive(
      headlineText = stringResource(Res.string.settings_stepped_drag_gesture),
      icon = Symbols.MoveSelectionDown,
      supportingText = stringResource(Res.string.settings_stepped_drag_gesture_support),
      switchState = prefs.steppedPartialHistoryView,
      onSwitchChange = viewModel::updateSteppedPartialHistoryView,
      shapes = ListItemDefaults.lastShapes,
    )
  }
}

@Composable
private fun KeypadSection(prefs: KeypadPreferences, viewModel: DisplayViewModel) {
  ListHeader(stringResource(Res.string.settings_keypad))
  ListItemExpressive(
    icon = IconPack.ClearBold,
    headlineText = stringResource(Res.string.settings_ac_button),
    supportingText = stringResource(Res.string.settings_ac_button_support),
    switchState = prefs.acButton,
    onSwitchChange = viewModel::updateAcButton,
    shapes = ListItemDefaults.firstShapes,
  )
  ListItemExpressive(
    icon = Symbols.ExposureZero,
    headlineText = stringResource(Res.string.settings_middle_zero),
    supportingText = stringResource(Res.string.settings_middle_zero_support),
    switchState = prefs.middleZero,
    onSwitchChange = viewModel::updateMiddleZero,
    shapes = ListItemDefaults.middleShapes,
  )
  ListItemExpressive(
    icon = Symbols.SwapHoriz,
    headlineText = stringResource(Res.string.settings_swap_fractional_backspace),
    supportingText = stringResource(Res.string.settings_swap_fractional_backspace_support),
    switchState = prefs.swapFractionalBackspace,
    onSwitchChange = viewModel::updateSwapFractionalBackspace,
    shapes = ListItemDefaults.middleShapes,
  )
  ListItemExpressive(
    shapes = ListItemDefaults.lastShapes,
    leadingContent = { Icon(Symbols.Dialpad, contentDescription = null) },
    headlineContent = { Text(stringResource(Res.string.settings_button_order)) },
    supportingContent = { Text(stringResource(Res.string.settings_button_order_support)) },
    secondaryContent = {
      ToggleRow(
        options = listOf(true, false),
        selected = prefs.topToBottom,
        onSelect = viewModel::updateTopToBottom,
      ) { topToBottom ->
        Text(
          stringResource(
            if (topToBottom) Res.string.settings_button_order_top_to_bottom
            else Res.string.settings_button_order_bottom_to_top
          )
        )
      }
    },
  )
}
