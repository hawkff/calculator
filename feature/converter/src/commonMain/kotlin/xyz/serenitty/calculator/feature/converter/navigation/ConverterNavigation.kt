/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.result.ResultEffect
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.serialization.Serializable
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.navigation.ConverterStartRoute
import xyz.serenitty.calculator.core.navigation.LocalEventBus
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.core.navigation.Route
import xyz.serenitty.calculator.feature.converter.ConverterRoute
import xyz.serenitty.calculator.feature.converter.ConverterViewModel
import xyz.serenitty.calculator.feature.converter.UnitSelectorRoute
import xyz.serenitty.calculator.feature.converter.UnitSelectorViewModel

fun EntryProviderScope<NavKey>.converterNavigation() {
  entry<ConverterStartRoute> { route ->
    val viewModel =
      assistedMetroViewModel<ConverterViewModel, ConverterViewModel.Factory> { create(route) }
    val resultEventBus = LocalEventBus.current
    val navigator = LocalNavigator.current
    ResultEffect<String>(RESULT_TAG_FROM, resultEventBus) { viewModel.updateUnitFrom(it) }
    ResultEffect<String>(RESULT_TAG_TO, resultEventBus) { viewModel.updateUnitTo(it) }
    ConverterRoute(
      viewModel = viewModel,
      navigateTo = navigator::goTo,
      openDrawer = navigator::openDrawer,
    )
  }
  entry<UnitFromRoute> { route ->
    UnitSelectorEntry(route.unitFromId, route.unitGroup, unitTo = null, RESULT_TAG_FROM)
  }
  entry<UnitToRoute> { route ->
    UnitSelectorEntry(route.unitFromId, route.unitGroup, unitTo = route, RESULT_TAG_TO)
  }
}

@Composable
private fun UnitSelectorEntry(
  unitFromId: String,
  unitGroup: UnitGroup,
  unitTo: UnitToRoute?,
  resultTag: String,
) {
  val resultEventBus = LocalEventBus.current
  val navigator = LocalNavigator.current
  UnitSelectorRoute(
    viewModel =
      assistedMetroViewModel<UnitSelectorViewModel, UnitSelectorViewModel.Factory> {
        create(unitFromId, unitGroup, unitTo)
      },
    updateUnit = { unitId -> resultEventBus.sendResult(resultTag, unitId) },
    navigateUp = navigator::goBack,
    navigateToUnitGroups = navigator::navigateToUnitGroups,
  )
}

@Serializable
data class UnitFromRoute(val unitFromId: String, val unitGroup: UnitGroup) : Route {
  override val routeId = "unit_from"
}

@Serializable
data class UnitToRoute(
  val unitFromId: String,
  val unitToId: String,
  val unitGroup: UnitGroup,
  val input1: String,
  val input2: String,
) : Route {
  override val routeId = "unit_to"
}

private const val RESULT_TAG_FROM = "from"
private const val RESULT_TAG_TO = "to"
