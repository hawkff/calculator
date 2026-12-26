/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator

import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.designsystem.enterTransitionDefault
import xyz.serenitty.calculator.core.designsystem.exitTransitionDefault
import xyz.serenitty.calculator.core.navigation.DrawerItem
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.core.navigation.Navigator
import xyz.serenitty.calculator.core.navigation.TopLevelRoute
import xyz.serenitty.calculator.core.navigation.additionalDrawerItems
import xyz.serenitty.calculator.core.navigation.mainDrawerItems
import xyz.serenitty.calculator.core.ui.BackHandler
import xyz.serenitty.calculator.core.ui.navigation.NavigationDrawer
import xyz.serenitty.calculator.feature.bodymass.navigation.bodyMassNavigation
import xyz.serenitty.calculator.feature.calculator.navigation.calculatorNavigation
import xyz.serenitty.calculator.feature.converter.navigation.converterNavigation
import xyz.serenitty.calculator.feature.datecalculator.navigation.dateCalculatorNavigation
import xyz.serenitty.calculator.feature.mathnotes.mathNotesNavigation
import xyz.serenitty.calculator.feature.programmer.programmerNavigation
import xyz.serenitty.calculator.feature.settings.navigation.navigateToUnitGroups
import xyz.serenitty.calculator.feature.settings.navigation.settingNavigation
import xyz.serenitty.calculator.feature.timezone.navigation.timeZoneNavigation
import xyz.serenitty.calculator.feature.tools.toolsNavigation

@Composable
fun MainAppContent(
  backStack: NavBackStack<NavKey>,
  onDrawerItemClick: (DrawerItem) -> Unit,
  hiddenTools: Set<String>,
) {
  val drawerScope = rememberCoroutineScope()
  val drawerState = rememberDrawerState(DrawerValue.Closed)

  val currentRoute = backStack.lastOrNull()
  val currentTopLevelRoute =
    remember(currentRoute) { backStack.filterIsInstance<TopLevelRoute>().lastOrNull() }
  // allow opening drawer only when at top level route
  val edgeGesture = currentRoute is TopLevelRoute
  // above the drawer: rail and drawer put the screens at different places in the composition, saved
  // state and view models must not change with the layout, as on rotation
  val saveableStateDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>()
  val viewModelStoreDecorator = rememberViewModelStoreNavEntryDecorator<NavKey>()

  NavigationDrawer(
    modifier = Modifier,
    state = drawerState,
    edgeGesture = edgeGesture,
    mainTabs =
      remember(hiddenTools) { mainDrawerItems.filter { it.topLevelRoute.routeId !in hiddenTools } },
    additionalTabs = additionalDrawerItems,
    currentDestination = currentTopLevelRoute,
    onItemClick = { destination ->
      drawerScope.launch { drawerState.close() }
      navigateToTab(destination.topLevelRoute, backStack)
      onDrawerItemClick(destination)
    },
  ) {
    AppNavigation(
      backStack = backStack,
      drawerState = drawerState,
      stateDecorators = listOf(saveableStateDecorator, viewModelStoreDecorator),
    )
  }
}

@Composable
private fun AppNavigation(
  backStack: NavBackStack<NavKey>,
  drawerState: DrawerState,
  stateDecorators: List<NavEntryDecorator<NavKey>>,
) {
  val drawerScope = rememberCoroutineScope()
  val navigator =
    remember(backStack, drawerState) {
      Navigator(
        backStack = backStack,
        openDrawerAction = { drawerScope.launch { drawerState.open() } },
        navigateToUnitGroupsAction = backStack::navigateToUnitGroups,
      )
    }
  CompositionLocalProvider(LocalNavigator provides navigator) {
    NavDisplay(
      modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainer),
      backStack = backStack,
      popTransitionSpec = { enterTransitionDefault() togetherWith exitTransitionDefault() },
      transitionSpec = { enterTransitionDefault() togetherWith exitTransitionDefault() },
      predictivePopTransitionSpec = {
        enterTransitionDefault() togetherWith exitTransitionDefault()
      },
      entryDecorators =
        stateDecorators +
          remember(drawerState) { DrawerCloseGestureNavEntryDecorator(drawerState, drawerScope) },
      entryProvider =
        entryProvider {
          calculatorNavigation()
          converterNavigation()
          bodyMassNavigation()
          dateCalculatorNavigation()
          programmerNavigation()
          settingNavigation()
          timeZoneNavigation()
          toolsNavigation()
          mathNotesNavigation()
        },
    )
  }
}

private class DrawerCloseGestureNavEntryDecorator(
  drawerState: DrawerState,
  coroutineScope: CoroutineScope,
) :
  NavEntryDecorator<NavKey>(
    decorate = { entry ->
      entry.Content()
      // must be composed after Content to override any BackHandler that was composed before it
      BackHandler(drawerState.isOpen) { coroutineScope.launch { drawerState.close() } }
    }
  )
