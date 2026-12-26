/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.about

import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.Config
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Copyright
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Info
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.NavigateUpButton
import xyz.serenitty.calculator.core.ui.firstShapes
import xyz.serenitty.calculator.core.ui.lastShape
import xyz.serenitty.calculator.feature.settings.InfoItem
import xyz.serenitty.calculator.feature.settings.SettingsColumn

@Composable
internal fun AboutScreen(navigateUp: () -> Unit, navigateToThirdParty: () -> Unit) {
  SettingsColumn(Res.string.settings_about, { NavigateUpButton(navigateUp) }) {
    ListItemExpressive(
      icon = Symbols.Copyright,
      headlineText = stringResource(Res.string.settings_third_party_licenses),
      onClick = navigateToThirdParty,
      shapes = ListItemDefaults.firstShapes,
    )
    InfoItem(
      title = stringResource(Res.string.settings_version_name),
      shape = ListItemDefaults.lastShape,
      support = "${Config.VERSION_NAME} (${Config.VERSION_CODE})",
      icon = Symbols.Info,
    )
  }
}
