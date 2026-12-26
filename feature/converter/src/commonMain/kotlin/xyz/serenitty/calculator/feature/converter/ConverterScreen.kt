/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.navigation.Route
import xyz.serenitty.calculator.core.ui.DrawerButton
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ScaffoldWithTopBar

@Composable
internal fun ConverterRoute(
  viewModel: ConverterViewModel,
  navigateTo: (Route) -> Unit,
  openDrawer: () -> Unit,
) {
  LaunchedEffect(Unit) { viewModel.observeInput() }

  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value ?: return EmptyScreen()
  val content: @Composable (PaddingValues) -> Unit = { paddingValues ->
    ConverterScreenContent(
      modifier = Modifier.padding(paddingValues).consumeWindowInsets(paddingValues),
      uiState = uiState,
      navigateTo = navigateTo,
      swapUnits = viewModel::swapUnits,
    )
  }

  if (LocalWindowSize.current.widthSizeClass < WindowWidthSizeClass.Expanded) {
    ScaffoldWithTopBar(title = {}, navigationIcon = { DrawerButton(openDrawer) }, content = content)
  } else {
    // expanded width does not need drawer button
    Scaffold(containerColor = MaterialTheme.colorScheme.surfaceContainer, content = content)
  }
}
