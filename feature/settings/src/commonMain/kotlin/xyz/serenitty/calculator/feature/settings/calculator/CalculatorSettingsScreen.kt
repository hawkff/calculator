/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.calculator

import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Fraction
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.IconPack
import xyz.serenitty.calculator.core.designsystem.icons.symbols.AddRowBelow
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.NavigateUpButton
import xyz.serenitty.calculator.core.ui.firstShapes
import xyz.serenitty.calculator.core.ui.lastShapes
import xyz.serenitty.calculator.feature.settings.SettingsColumn

@Composable
internal fun CalculatorSettingsScreen(navigateUp: () -> Unit) {
  val viewModel: CalculatorSettingsViewModel = metroViewModel()
  val prefs = viewModel.prefs.collectAsStateWithLifecycle().value ?: return EmptyScreen()

  SettingsColumn(Res.string.calculator_title, { NavigateUpButton(navigateUp) }) {
    ListItemExpressive(
      headlineText = stringResource(Res.string.settings_fractional_output),
      icon = IconPack.Fraction,
      supportingText = stringResource(Res.string.settings_fractional_output_support),
      switchState = prefs.fractionalOutput,
      onSwitchChange = viewModel::updateFractionalOutput,
      shapes = ListItemDefaults.firstShapes,
    )
    ListItemExpressive(
      headlineText = stringResource(Res.string.settings_constant_calculation),
      icon = Symbols.AddRowBelow,
      supportingText = stringResource(Res.string.settings_constant_calculation_support),
      switchState = prefs.constantCalculation,
      onSwitchChange = viewModel::updateConstantCalculation,
      shapes = ListItemDefaults.lastShapes,
    )
  }
}
