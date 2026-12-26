/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.converter

import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.ResultEffect
import androidx.navigation3.ui.NavDisplay
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.serialization.Serializable
import xyz.serenitty.calculator.core.designsystem.enterTransitionDefault
import xyz.serenitty.calculator.core.designsystem.exitTransitionDefault
import xyz.serenitty.calculator.core.navigation.LocalEventBus
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.core.navigation.Navigator
import xyz.serenitty.calculator.core.navigation.Route
import xyz.serenitty.calculator.feature.glance.common.WidgetAppearanceRoute

@Composable
internal fun ConverterWidgetConfigureNavigation(
  backStack: NavBackStack<NavKey>,
  onDone: () -> Unit,
) {
  val navigator =
    remember(backStack, onDone) { Navigator(backStack = backStack, onDoneAction = onDone) }
  CompositionLocalProvider(LocalNavigator provides navigator) {
    NavDisplay(
      backStack = backStack,
      modifier = Modifier.background(MaterialTheme.colorScheme.background),
      popTransitionSpec = { enterTransitionDefault() togetherWith exitTransitionDefault() },
      transitionSpec = { enterTransitionDefault() togetherWith exitTransitionDefault() },
      predictivePopTransitionSpec = {
        enterTransitionDefault() togetherWith exitTransitionDefault()
      },
      entryDecorators =
        listOf(
          rememberSaveableStateHolderNavEntryDecorator(),
          rememberViewModelStoreNavEntryDecorator(),
        ),
      entryProvider = entryProvider { converterWidgetNavigation() },
    )
  }
}

private fun EntryProviderScope<NavKey>.converterWidgetNavigation() {
  entry<ConverterWidgetConfigureStartRoute> { route ->
    val viewModel =
      assistedMetroViewModel<
        ConverterWidgetConfigureViewModel,
        ConverterWidgetConfigureViewModel.Factory,
      > {
        create(route.appWidgetId)
      }

    val resultEventBus = LocalEventBus.current
    val navigator = LocalNavigator.current
    // listen for result when adding unit pair
    ResultEffect<AddUnitPairResult>(resultEventBus) {
      viewModel.addNewPair(it.unitFromId, it.unitToId)
    }

    val submitProgress = viewModel.submitProgress.collectAsStateWithLifecycle().value
    LaunchedEffect(submitProgress) {
      if (submitProgress == ConverterWidgetConfigureSubmitProgress.FINISHED) navigator.onDone()
    }

    ConverterWidgetConfigureRoute(
      viewModel = viewModel,
      navigateToSelectFrom = { navigator.goTo(ConverterWidgetConfigureCreateNewRoute) },
      navigateToAppearance = { navigator.goTo(ConverterWidgetAppearanceRoute(route.appWidgetId)) },
    )
  }

  entry<ConverterWidgetAppearanceRoute> { route ->
    WidgetAppearanceRoute(ConverterWidget(), route.appWidgetId, LocalNavigator.current::goBack)
  }

  entry<ConverterWidgetConfigureCreateNewRoute> {
    val viewModel = metroViewModel<ConverterWidgetConfigureCreateNewViewModel>()
    val resultEventBus = LocalEventBus.current
    val navigator = LocalNavigator.current

    ResultEffect<String>(SELECT_UNIT_FROM_RESULT, resultEventBus) {
      viewModel.selectUnitFromById(it)
    }

    ResultEffect<String>(SELECT_UNIT_TO_RESULT, resultEventBus) { viewModel.selectUnitToById(it) }

    ConverterWidgetConfigureCreateNewRoute(
      viewModel = viewModel,
      navigateUp = navigator::goBack,
      navigateToSelectFrom = { navigator.goTo(ConverterWidgetConfigureSelectorRoute("")) },
      navigateToSelectTo = { unitFromId ->
        navigator.goTo(ConverterWidgetConfigureSelectorRoute(unitFromId))
      },
      onAdd = { unitFromId, unitToId ->
        resultEventBus.sendResult(result = AddUnitPairResult(unitFromId, unitToId))
        navigator.goBack()
      },
    )
  }

  entry<ConverterWidgetConfigureSelectorRoute> {
    val resultEventBus = LocalEventBus.current
    val navigator = LocalNavigator.current
    ConverterWidgetConfigureSelectorRoute(
      navigateUp = navigator::goBack,
      unitFromId = it.unitFromId,
      onClick = { unitId ->
        val key = if (it.unitFromId.isEmpty()) SELECT_UNIT_FROM_RESULT else SELECT_UNIT_TO_RESULT
        resultEventBus.sendResult(key, unitId)
        navigator.goBack()
      },
    )
  }
}

private const val SELECT_UNIT_FROM_RESULT = "SELECT_UNIT_FROM_RESULT"
private const val SELECT_UNIT_TO_RESULT = "SELECT_UNIT_TO_RESULT"

@Serializable internal data class AddUnitPairResult(val unitFromId: String, val unitToId: String)

@Serializable
internal data class ConverterWidgetConfigureStartRoute(val appWidgetId: Int) : Route {
  override val routeId = "converter_widget_configure_start_route"
}

@Serializable
private data class ConverterWidgetAppearanceRoute(val appWidgetId: Int) : Route {
  override val routeId = "converter_widget_appearance_route"
}

@Serializable
private data object ConverterWidgetConfigureCreateNewRoute : Route {
  override val routeId = "converter_widget_configure_create_new_route"
}

@Serializable
private data class ConverterWidgetConfigureSelectorRoute(val unitFromId: String) : Route {
  override val routeId = "converter_widget_configure_selector_route"
}
