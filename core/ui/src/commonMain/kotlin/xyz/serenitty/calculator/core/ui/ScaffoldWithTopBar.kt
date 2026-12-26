/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize

/**
 * Screen with a centered title. A short window has no top bar, and a wide one has the navigation
 * rail in place of [navigationIcon].
 */
@Composable
fun ScaffoldWithTopBar(
  modifier: Modifier = Modifier,
  title: @Composable () -> Unit,
  navigationIcon: @Composable () -> Unit,
  actions: @Composable RowScope.() -> Unit = {},
  floatingActionButton: @Composable () -> Unit = {},
  floatingActionButtonPosition: FabPosition = FabPosition.End,
  content: @Composable (PaddingValues) -> Unit,
) {
  Scaffold(
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    modifier = modifier,
    topBar = {
      if (LocalWindowSize.current.heightSizeClass > WindowHeightSizeClass.Compact) {
        TopAppBar(
          title = title,
          subtitle = {},
          navigationIcon = {
            if (LocalWindowSize.current.widthSizeClass != WindowWidthSizeClass.Expanded) {
              navigationIcon()
            }
          },
          titleHorizontalAlignment = Alignment.CenterHorizontally,
          actions = actions,
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
        )
      }
    },
    floatingActionButton = floatingActionButton,
    floatingActionButtonPosition = floatingActionButtonPosition,
    content = content,
  )
}
