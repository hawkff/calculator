/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import calculator.core.common.generated.resources.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.DrawerButton
import xyz.serenitty.calculator.core.ui.ScaffoldWithTopBar
import xyz.serenitty.calculator.feature.datecalculator.addsubtract.AddSubtractPage
import xyz.serenitty.calculator.feature.datecalculator.difference.DateDifferencePage
import xyz.serenitty.calculator.feature.datecalculator.duration.DurationPage

@Composable
internal fun DateCalculatorScreen(openDrawer: () -> Unit) {
  val add = stringResource(Res.string.date_calculator_add)
  val subtract = stringResource(Res.string.date_calculator_subtract)
  val allTabs =
    listOf(
      "$add / $subtract",
      stringResource(Res.string.date_calculator_difference),
      stringResource(Res.string.duration_title),
    )
  val focusManager = LocalFocusManager.current
  val pagerState = rememberPagerState { allTabs.size }
  val coroutineScope = rememberCoroutineScope()

  ScaffoldWithTopBar(
    title = { Text(stringResource(Res.string.date_calculator_title)) },
    navigationIcon = { DrawerButton(openDrawer) },
  ) { paddingValues ->
    Column(Modifier.consumeWindowInsets(paddingValues).padding(paddingValues)) {
      PrimaryTabRow(
        selectedTabIndex = pagerState.currentPage,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.primary,
      ) {
        allTabs.forEachIndexed { index, tab ->
          Tab(
            selected = index == pagerState.currentPage,
            onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
          ) {
            // less padding than the text slot, large fonts broke "Difference" in two
            Box(Modifier.heightIn(min = 48.dp).padding(Sizes.extraSmall), Alignment.Center) {
              Text(tab, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleSmall)
            }
          }
        }
      }

      HorizontalPager(state = pagerState, verticalAlignment = Alignment.Top) { page ->
        when (page) {
          0 -> AddSubtractPage()
          1 -> {
            SideEffect { focusManager.clearFocus(true) }
            DateDifferencePage()
          }
          2 -> DurationPage()
        }
      }
    }
  }
}
