/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.tools

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.navigation.CompoundInterestStartRoute
import xyz.serenitty.calculator.core.navigation.DiceStartRoute
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.core.navigation.PriceComparisonStartRoute
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.feature.tools.compoundinterest.CompoundInterestScreen
import xyz.serenitty.calculator.feature.tools.dice.DiceScreen
import xyz.serenitty.calculator.feature.tools.pricecomparison.PriceComparisonScreen

fun EntryProviderScope<NavKey>.toolsNavigation() {
  toolEntry<PriceComparisonStartRoute> { prefs, openDrawer ->
    PriceComparisonScreen(prefs, openDrawer)
  }
  toolEntry<CompoundInterestStartRoute> { prefs, openDrawer ->
    CompoundInterestScreen(prefs, openDrawer)
  }
  toolEntry<DiceStartRoute> { prefs, openDrawer -> DiceScreen(prefs, openDrawer) }
}

private inline fun <reified K : NavKey> EntryProviderScope<NavKey>.toolEntry(
  noinline screen: @Composable (prefs: FormatterPreferences, openDrawer: () -> Unit) -> Unit
) =
  entry<K> {
    val viewModel: ToolsViewModel = metroViewModel()
    when (val prefs = viewModel.formatterPrefs.collectAsStateWithLifecycle().value) {
      null -> EmptyScreen()
      else -> screen(prefs, LocalNavigator.current::openDrawer)
    }
  }
