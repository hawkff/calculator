/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.converter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.DrawAbstract
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Rule
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Sort
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Timer
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.model.converter.UnitsListSorting
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.NavigateUpButton
import xyz.serenitty.calculator.core.ui.firstShapes
import xyz.serenitty.calculator.core.ui.lastShapes
import xyz.serenitty.calculator.core.ui.middleShapes
import xyz.serenitty.calculator.feature.settings.SettingsColumn

@Composable
internal fun ConverterSettingsScreen(navigateUp: () -> Unit, navigateToUnitGroups: () -> Unit) {
  val viewModel: ConverterSettingsViewModel = metroViewModel()
  val prefs = viewModel.prefs.collectAsStateWithLifecycle().value ?: return EmptyScreen()

  SettingsColumn(Res.string.converter_title, { NavigateUpButton(navigateUp) }) {
    ListItemExpressive(
      icon = Symbols.Rule,
      headlineText = stringResource(Res.string.settings_unit_groups_title),
      supportingText = stringResource(Res.string.settings_unit_groups_support),
      onClick = navigateToUnitGroups,
      shapes = ListItemDefaults.firstShapes,
    )
    ListItemExpressive(
      shapes = ListItemDefaults.middleShapes,
      leadingContent = { Icon(Symbols.Sort, contentDescription = null) },
      headlineContent = { Text(stringResource(Res.string.settings_units_sorting)) },
      supportingContent = { Text(stringResource(Res.string.settings_units_sorting_support)) },
      secondaryContent = {
        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          state = rememberLazyListState(initialFirstVisibleItemIndex = prefs.sorting.ordinal),
          horizontalArrangement = Arrangement.spacedBy(Sizes.small),
        ) {
          items(UnitsListSorting.entries) { sorting ->
            ToggleButton(
              checked = prefs.sorting == sorting,
              onCheckedChange = { viewModel.updateUnitConverterSorting(sorting) },
            ) {
              Text(stringResource(sorting.res))
            }
          }
        }
      },
    )
    ListItemExpressive(
      icon = Symbols.DrawAbstract,
      headlineText = stringResource(Res.string.settings_show_unit_group_icons),
      supportingText = stringResource(Res.string.settings_show_unit_group_icons_support),
      switchState = prefs.showIcons,
      onSwitchChange = viewModel::updateUnitConverterShowIcons,
      shapes = ListItemDefaults.middleShapes,
    )
    ListItemExpressive(
      icon = Symbols.Timer,
      headlineText = stringResource(Res.string.settings_format_time),
      supportingText = stringResource(Res.string.settings_format_time_support),
      switchState = prefs.formatTime,
      onSwitchChange = viewModel::updateUnitConverterFormatTime,
      shapes = ListItemDefaults.lastShapes,
    )
  }
}
