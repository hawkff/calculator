/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.navigation.DrawerItem
import xyz.serenitty.calculator.core.navigation.TopLevelRoute

@Composable
fun NavigationDrawer(
  modifier: Modifier,
  edgeGesture: Boolean,
  state: DrawerState,
  mainTabs: List<DrawerItem>,
  additionalTabs: List<DrawerItem>,
  currentDestination: TopLevelRoute?,
  onItemClick: (DrawerItem) -> Unit,
  content: @Composable () -> Unit,
) {
  if (LocalWindowSize.current.widthSizeClass == WindowWidthSizeClass.Expanded) {
    Row(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainer)) {
      AppNavigationRail(
        // the bars inset sits outside the scroll, so items never slide under the status bar
        modifier =
          Modifier.windowInsetsPadding(
              NavigationRailDefaults.windowInsets.only(
                WindowInsetsSides.Vertical + WindowInsetsSides.Start
              )
            )
            .verticalScroll(rememberScrollState())
            .padding(vertical = Sizes.large, horizontal = Sizes.small),
        mainTabs = mainTabs,
        additionalTabs = additionalTabs,
        currentDestination = currentDestination,
        onItemClick = onItemClick,
      )
      VerticalDivider()
      // only consume start and pass the rest
      Scaffold(
        modifier =
          Modifier.consumeWindowInsets(
            NavigationRailDefaults.windowInsets.only(WindowInsetsSides.Start)
          ),
        contentWindowInsets =
          NavigationRailDefaults.windowInsets.only(
            WindowInsetsSides.Vertical + WindowInsetsSides.End
          ),
      ) {
        content()
      }
    }
  } else {
    ModalNavigationDrawer(
      modifier = modifier.drawerEdgeGesture(edgeGesture, state),
      drawerContent = {
        ModalDrawerSheet(
          modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
          drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer,
          drawerContentColor = MaterialTheme.colorScheme.onSurface,
        ) {
          SheetContent(
            mainTabs = mainTabs,
            additionalTabs = additionalTabs,
            currentDestination = currentDestination,
            onItemClick = onItemClick,
          )
        }
      },
      gesturesEnabled = state.isOpen,
      drawerState = state,
      content = content,
    )
  }
}

@Composable
private fun Modifier.drawerEdgeGesture(enabled: Boolean, state: DrawerState): Modifier {
  val dragThresholdPx = with(LocalDensity.current) { ModalDrawerDragHandleThreshold.toPx() }
  val dragStartPx = with(LocalDensity.current) { ModalDrawerDragHandleWidth.toPx() }
  val scope = rememberCoroutineScope()
  return this.pointerInput(enabled) {
    if (!enabled) return@pointerInput
    var consumedDistance = 0f
    var startX = 0f
    detectHorizontalDragGestures(
      onDragStart = {
        consumedDistance = 0f
        startX = it.x
      },
      onHorizontalDrag = { _, dragAmount ->
        if (dragAmount <= 0f || startX > dragStartPx) return@detectHorizontalDragGestures
        consumedDistance += dragAmount
        if (consumedDistance >= dragThresholdPx) {
          scope.launch { state.open() }
        }
      },
    )
  }
}

private val ModalDrawerDragHandleWidth = 60.dp
private val ModalDrawerDragHandleThreshold = 20.dp
