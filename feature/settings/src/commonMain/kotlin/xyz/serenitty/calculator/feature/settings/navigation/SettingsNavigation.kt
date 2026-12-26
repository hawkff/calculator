/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import xyz.serenitty.calculator.core.designsystem.stackedTransition
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.core.navigation.Navigator
import xyz.serenitty.calculator.core.navigation.Route
import xyz.serenitty.calculator.core.navigation.SettingsStartRoute
import xyz.serenitty.calculator.feature.settings.SettingsScreen
import xyz.serenitty.calculator.feature.settings.about.AboutScreen
import xyz.serenitty.calculator.feature.settings.backup.BackupScreen
import xyz.serenitty.calculator.feature.settings.calculator.CalculatorSettingsScreen
import xyz.serenitty.calculator.feature.settings.converter.ConverterSettingsScreen
import xyz.serenitty.calculator.feature.settings.display.DisplayScreen
import xyz.serenitty.calculator.feature.settings.formatting.FormattingScreen
import xyz.serenitty.calculator.feature.settings.language.LanguageScreen
import xyz.serenitty.calculator.feature.settings.startingscreen.StartingScreenScreen
import xyz.serenitty.calculator.feature.settings.startingscreen.ToolsInMenuScreen
import xyz.serenitty.calculator.feature.settings.thirdparty.ThirdPartyLicensesScreen
import xyz.serenitty.calculator.feature.settings.unitgroups.UnitGroupsScreen

fun NavBackStack<NavKey>.navigateToUnitGroups() = add(UnitGroupRoute)

fun EntryProviderScope<NavKey>.settingNavigation() {
  entry<SettingsStartRoute> {
    val navigator = LocalNavigator.current
    SettingsScreen(openDrawer = navigator::openDrawer, navigateTo = navigator::goTo)
  }
  stackedEntry<DisplayRoute> { navigator ->
    DisplayScreen(
      navigateUp = navigator::goBack,
      navigateToLanguages = { navigator.goTo(LanguageRoute) },
    )
  }
  stackedEntry<LanguageRoute> { LanguageScreen(it::goBack) }
  stackedEntry<StartingScreenRoute> { StartingScreenScreen(it::goBack) }
  stackedEntry<ToolsInMenuRoute> { ToolsInMenuScreen(it::goBack) }
  stackedEntry<FormattingRoute> { FormattingScreen(it::goBack) }
  stackedEntry<CalculatorSettingsRoute> { CalculatorSettingsScreen(it::goBack) }
  stackedEntry<ConverterSettingsRoute> { navigator ->
    ConverterSettingsScreen(
      navigateUp = navigator::goBack,
      navigateToUnitGroups = { navigator.goTo(UnitGroupRoute) },
    )
  }
  stackedEntry<UnitGroupRoute> { UnitGroupsScreen(it::goBack) }
  stackedEntry<BackupRoute> { BackupScreen(it::goBack) }
  stackedEntry<AboutRoute> { navigator ->
    AboutScreen(
      navigateUp = navigator::goBack,
      navigateToThirdParty = { navigator.goTo(ThirdPartyRoute) },
    )
  }
  stackedEntry<ThirdPartyRoute> { ThirdPartyLicensesScreen(it::goBack) }
}

/** A screen that slides in over the settings. */
private inline fun <reified K : NavKey> EntryProviderScope<NavKey>.stackedEntry(
  noinline content: @Composable (Navigator) -> Unit
) = entry<K>(metadata = NavDisplay.stackedTransition()) { content(LocalNavigator.current) }

@Serializable
internal data object DisplayRoute : Route {
  override val routeId = "display_route"
}

@Serializable
internal data object LanguageRoute : Route {
  override val routeId = "language_route"
}

@Serializable
internal data object StartingScreenRoute : Route {
  override val routeId = "starting_screen_route"
}

@Serializable
internal data object ToolsInMenuRoute : Route {
  override val routeId = "tools_in_menu_route"
}

@Serializable
internal data object FormattingRoute : Route {
  override val routeId = "formatting_route"
}

@Serializable
internal data object CalculatorSettingsRoute : Route {
  override val routeId = "calculator_settings_route"
}

@Serializable
internal data object ConverterSettingsRoute : Route {
  override val routeId = "converter_settings_route"
}

@Serializable
internal data object UnitGroupRoute : Route {
  override val routeId = "unit_group_route"
}

@Serializable
internal data object BackupRoute : Route {
  override val routeId = "backup_route"
}

@Serializable
internal data object AboutRoute : Route {
  override val routeId = "about_route"
}

@Serializable
internal data object ThirdPartyRoute : Route {
  override val routeId = "third_party_route"
}
