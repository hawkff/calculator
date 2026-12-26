/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.programmer

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.DrawerButton
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ScaffoldWithTopBar
import xyz.serenitty.calculator.core.ui.calculators.CalculatorHistoryList
import xyz.serenitty.calculator.core.ui.calculators.CalculatorWithHistoryLayoutDefault
import xyz.serenitty.calculator.core.ui.calculators.ClearHistoryButton
import xyz.serenitty.calculator.core.ui.calculators.LiquidCalculatorView
import xyz.serenitty.calculator.core.ui.calculators.OpenHistoryViewButton
import xyz.serenitty.calculator.core.ui.calculators.deferredHeight
import xyz.serenitty.calculator.core.ui.calculators.liquidFlingBehaviour
import xyz.serenitty.calculator.core.ui.calculators.rememberHistoryDrag

@Composable
internal fun ProgrammerRoute(openDrawer: () -> Unit) {
  val viewModel: ProgrammerViewModel = metroViewModel()
  LaunchedEffect(Unit) { viewModel.observeInput() }

  when (val uiState = viewModel.uiState.collectAsStateWithLifecycle().value) {
    ProgrammerScreenUIState.Loading -> EmptyScreen()
    is ProgrammerScreenUIState.Ready -> ProgrammerScreen(uiState, viewModel, openDrawer)
  }
}

@Composable
private fun ProgrammerScreen(
  uiState: ProgrammerScreenUIState.Ready,
  viewModel: ProgrammerViewModel,
  openDrawer: () -> Unit,
) {
  val focusManager = LocalFocusManager.current
  val history: @Composable (Modifier, showMenuButton: Boolean) -> Unit = { modifier, showMenu ->
    CalculatorHistoryList(
      modifier = modifier,
      itemsFlow = uiState.history,
      formatterSymbols = uiState.formatterSymbols,
      addTokens = viewModel::addTokens,
      onDelete = viewModel::deleteHistoryItem,
      onUpdateLabel = viewModel::updateHistoryItemLabel,
      showMenuButton = showMenu,
    )
  }
  val keyboard: @Composable (Modifier) -> Unit = { modifier ->
    ProgrammerKeyboard(
      modifier = modifier,
      showAcButton = uiState.showAcButton,
      onClearClick = viewModel::cleanInput,
      onBracketsClick = viewModel::addBracket,
      onAddTokenClick = viewModel::addTokens,
      onDeleteClick = viewModel::deleteTokens,
      onEqualClick = {
        focusManager.clearFocus()
        viewModel.onEqual()
      },
      middleZero = uiState.middleZero,
      toggleSize = viewModel::toggleSize,
      toggleBase = viewModel::toggleBase,
      toggleShiftType = viewModel::toggleShiftType,
      base = uiState.base,
      shiftType = uiState.shiftType,
      topToBottom = uiState.topToBottom,
    )
  }
  val windowSizeClass = LocalWindowSize.current
  if (
    windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded &&
      windowSizeClass.heightSizeClass >= WindowHeightSizeClass.Medium
  ) {
    ProgrammerScreenExpanded(uiState, viewModel::clearHistory, history, keyboard)
  } else {
    ProgrammerScreenCompact(uiState, viewModel, openDrawer, history, keyboard)
  }
}

@Composable
private fun ProgrammerScreenCompact(
  uiState: ProgrammerScreenUIState.Ready,
  viewModel: ProgrammerViewModel,
  openDrawer: () -> Unit,
  history: @Composable (Modifier, showMenuButton: Boolean) -> Unit,
  keyboard: @Composable (Modifier) -> Unit,
) {
  val historyDrag =
    rememberHistoryDrag(uiState.partialHistoryView, uiState.initialPartialHistoryView)
  val dragState = historyDrag.state
  val isOpen = historyDrag.isOpen

  ScaffoldWithTopBar(
    title = { ProgrammerTitle(uiState) },
    navigationIcon = { DrawerButton(onClick = openDrawer) },
    actions = {
      ClearHistoryButton(viewModel::clearHistory, isOpen)
      if (uiState.openHistoryViewButton) {
        OpenHistoryViewButton(onClick = historyDrag::toggle, isOpen = isOpen)
      }
    },
  ) { paddingValues ->
    LiquidCalculatorView(
      modifier = Modifier.padding(paddingValues).consumeWindowInsets(paddingValues),
      calculatorHistory = { height ->
        history(
          Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .fillMaxWidth()
            .deferredHeight(height),
          isOpen,
        )
      },
      textBox = { offset, height ->
        TextFieldsBox(
          modifier =
            Modifier.offset(offset)
              .height(height)
              .fillMaxWidth()
              .anchoredDraggable(
                state = dragState,
                orientation = Orientation.Vertical,
                flingBehavior = dragState.liquidFlingBehaviour(),
              ),
          uiState = uiState,
          showHandle = true,
        )
      },
      keyboard = { offset, height ->
        keyboard(
          Modifier.offset(offset)
            .deferredHeight(height)
            .fillMaxWidth()
            .padding(horizontal = Sizes.small, vertical = Sizes.extraSmall)
        )
      },
      partialHistoryView = uiState.partialHistoryView,
      steppedPartialHistoryView = uiState.steppedPartialHistoryView,
      updateInitialPartialHistoryView = viewModel::updateInitialPartialHistoryView,
      dragState = dragState,
    )
  }
}

@Composable
private fun ProgrammerScreenExpanded(
  uiState: ProgrammerScreenUIState.Ready,
  onClearHistoryClick: () -> Unit,
  history: @Composable (Modifier, showMenuButton: Boolean) -> Unit,
  keyboard: @Composable (Modifier) -> Unit,
) {
  Scaffold(containerColor = MaterialTheme.colorScheme.surfaceContainer) { paddingValues ->
    Row(
      modifier = Modifier.padding(paddingValues).consumeWindowInsets(paddingValues).fillMaxSize()
    ) {
      history(
        Modifier.weight(HISTORY_WEIGHT)
          .fillMaxHeight()
          .padding(Sizes.small)
          .clip(MaterialTheme.shapes.small)
          .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        true,
      )
      ScaffoldWithTopBar(
        modifier = Modifier.weight(CALCULATOR_WEIGHT),
        title = { ProgrammerTitle(uiState) },
        navigationIcon = { ClearHistoryButton(onClearHistoryClick, true) },
      ) { paddingValues ->
        Column(
          modifier =
            Modifier.padding(paddingValues).consumeWindowInsets(paddingValues).fillMaxHeight()
        ) {
          TextFieldsBox(
            modifier =
              Modifier.fillMaxHeight(
                  CalculatorWithHistoryLayoutDefault.TEXT_BOX_HEIGHT_FACTOR_COMPACT
                )
                .fillMaxWidth(),
            uiState = uiState,
            showHandle = false,
          )
          keyboard(Modifier.padding(Sizes.large).weight(1f).fillMaxWidth())
        }
      }
    }
  }
}

@Composable
private fun ProgrammerTitle(uiState: ProgrammerScreenUIState.Ready) {
  Text(
    text = "${uiState.base} (${uiState.dataUnit.name})",
    // reads the new base or word size aloud when a key changes it
    modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    textAlign = TextAlign.End,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

private const val HISTORY_WEIGHT = 2f
private const val CALCULATOR_WEIGHT = 3f
