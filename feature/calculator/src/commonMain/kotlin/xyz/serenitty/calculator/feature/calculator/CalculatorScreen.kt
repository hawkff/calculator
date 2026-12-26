/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlin.math.abs
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.DrawerButton
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ScaffoldWithTopBar
import xyz.serenitty.calculator.core.ui.calculators.CalculatorHistoryList
import xyz.serenitty.calculator.core.ui.calculators.CalculatorHistoryListItem
import xyz.serenitty.calculator.core.ui.calculators.CalculatorWithHistoryLayoutDefault
import xyz.serenitty.calculator.core.ui.calculators.ClearHistoryButton
import xyz.serenitty.calculator.core.ui.calculators.LiquidCalculatorView
import xyz.serenitty.calculator.core.ui.calculators.OpenHistoryViewButton
import xyz.serenitty.calculator.core.ui.calculators.deferredHeight
import xyz.serenitty.calculator.core.ui.calculators.liquidFlingBehaviour
import xyz.serenitty.calculator.core.ui.calculators.rememberHistoryDrag
import xyz.serenitty.calculator.feature.calculator.ios.IosDisplay
import xyz.serenitty.calculator.feature.calculator.ios.IosDisplayMinHeight
import xyz.serenitty.calculator.feature.calculator.ios.IosKey
import xyz.serenitty.calculator.feature.calculator.ios.IosKeyboard
import xyz.serenitty.calculator.feature.calculator.ios.IosKeypadState
import xyz.serenitty.calculator.feature.calculator.ios.IosModeButton
import xyz.serenitty.calculator.feature.calculator.ios.clearEntry
import xyz.serenitty.calculator.feature.calculator.ios.iosKeypadHeight

@Composable
internal fun CalculatorRoute(openDrawer: () -> Unit, openMathNotes: () -> Unit) {
  val viewModel: CalculatorViewModel = metroViewModel()
  LaunchedEffect(Unit) { viewModel.observeInput() }

  when (val uiState = viewModel.uiState.collectAsStateWithLifecycle().value) {
    CalculatorUIState.Loading -> EmptyScreen()
    is CalculatorUIState.Ready -> {
      val focusManager = LocalFocusManager.current
      Ready(
        uiState = uiState,
        openDrawer = openDrawer,
        onAddTokenClick = viewModel::addTokens,
        onEqualClick = viewModel::onEqualClick,
        onClearHistoryClick = viewModel::clearHistory,
        onDeleteHistoryItemClick = viewModel::deleteHistoryItem,
        onUpdateHistoryItemLabel = viewModel::updateHistoryItemLabel,
        updateInitialPartialHistoryView = viewModel::updateInitialPartialHistoryView,
        onHardwareInput = viewModel::onHardwareInput,
        onSwipeDelete = viewModel::deleteTokens,
        topBarAction = {
          IosModeButton(
            scientific = uiState.additionalButtons,
            onScientificChange = viewModel::updateAdditionalButtons,
            openMathNotes = openMathNotes,
          )
        },
        keyboard = { modifier ->
          IosKeyboard(
            modifier = modifier,
            state =
              IosKeypadState(
                inverse = uiState.inverseMode,
                radian = uiState.radianMode,
                scientific = uiState.additionalButtons,
                // C needs a number being typed, anything else is cleared whole
                acMode =
                  uiState.equalClicked ||
                    clearEntry(uiState.input.text.toString(), uiState.input.selection.min) == null,
                fractional = uiState.formatterSymbols.fractional,
              ),
            onKey = { key ->
              if (key == IosKey.EQUAL) focusManager.clearFocus()
              viewModel.onIosKey(key)
            },
          )
        },
      )
    }
  }
}

@Composable
internal fun Ready(
  uiState: CalculatorUIState.Ready,
  openDrawer: () -> Unit,
  onAddTokenClick: (String) -> Unit,
  onEqualClick: () -> Unit,
  onClearHistoryClick: () -> Unit,
  onDeleteHistoryItemClick: (CalculatorHistoryListItem.Item) -> Unit,
  onUpdateHistoryItemLabel: (CalculatorHistoryListItem.Item, String) -> Unit,
  updateInitialPartialHistoryView: (Boolean) -> Unit,
  onHardwareInput: (TextFieldBuffer) -> Unit,
  onSwipeDelete: () -> Unit,
  topBarAction: @Composable () -> Unit,
  keyboard: @Composable (Modifier) -> Unit,
) {
  val history: @Composable (Modifier, Boolean) -> Unit = { modifier, showMenuButton ->
    CalculatorHistoryList(
      modifier = modifier,
      itemsFlow = uiState.history,
      formatterSymbols = uiState.formatterSymbols,
      addTokens = onAddTokenClick,
      onDelete = onDeleteHistoryItemClick,
      onUpdateLabel = onUpdateHistoryItemLabel,
      showMenuButton = showMenuButton,
    )
  }
  val display: @Composable (Modifier, (() -> Unit)?) -> Unit = { modifier, onHandleClick ->
    IosDisplay(
      modifier = modifier.swipeToDelete(onSwipeDelete),
      formatterSymbols = uiState.formatterSymbols,
      state = uiState.input,
      output = uiState.output,
      expression = uiState.expression,
      indicator = displayMarks(uiState),
      onHandleClick = onHandleClick,
      onEnter = onEqualClick,
      onHardwareInput = onHardwareInput,
    )
  }
  val windowSizeClass = LocalWindowSize.current
  if (
    windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded &&
      windowSizeClass.heightSizeClass >= WindowHeightSizeClass.Medium
  ) {
    ReadyExpanded(
      onClearHistoryClick = onClearHistoryClick,
      topBarAction = topBarAction,
      history = history,
      display = display,
      keyboard = keyboard,
    )
  } else {
    ReadyCompact(
      uiState = uiState,
      openDrawer = openDrawer,
      onClearHistoryClick = onClearHistoryClick,
      updateInitialPartialHistoryView = updateInitialPartialHistoryView,
      topBarAction = topBarAction,
      history = history,
      display = display,
      keyboard = keyboard,
    )
  }
}

@Composable
private fun ReadyCompact(
  uiState: CalculatorUIState.Ready,
  openDrawer: () -> Unit,
  onClearHistoryClick: () -> Unit,
  updateInitialPartialHistoryView: (Boolean) -> Unit,
  topBarAction: @Composable () -> Unit,
  history: @Composable (Modifier, showMenuButton: Boolean) -> Unit,
  display: @Composable (Modifier, onHandleClick: (() -> Unit)?) -> Unit,
  keyboard: @Composable (Modifier) -> Unit,
) {
  val historyDrag =
    rememberHistoryDrag(uiState.partialHistoryView, uiState.initialPartialHistoryView)
  val dragState = historyDrag.state
  val isOpen = historyDrag.isOpen
  // the iOS keypad takes the height that makes its keys round, the display gets the rest
  val scientific = uiState.additionalButtons
  val iosPortrait = LocalWindowSize.current.heightSizeClass > WindowHeightSizeClass.Compact
  val measureTextBox: ((Dp, Dp) -> Dp)? =
    if (iosPortrait) {
      { width, height ->
        val keypad = iosKeypadHeight(width - Sizes.small * 2, scientific) + Sizes.extraSmall * 2
        (height - keypad).coerceAtLeast(IosDisplayMinHeight)
      }
    } else {
      null
    }

  ScaffoldWithTopBar(
    title = {},
    navigationIcon = { DrawerButton(onClick = openDrawer) },
    actions = {
      ClearHistoryButton(onClearHistoryClick, isOpen)
      if (uiState.openHistoryViewButton) {
        OpenHistoryViewButton(onClick = historyDrag::toggle, isOpen = isOpen)
      }
      topBarAction()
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
        display(
          Modifier.offset(offset)
            .height(height)
            .fillMaxWidth()
            .anchoredDraggable(
              state = dragState,
              orientation = Orientation.Vertical,
              flingBehavior = dragState.liquidFlingBehaviour(),
            ),
          historyDrag::toggle,
        )
      },
      keyboard = { offset, height ->
        keyboard(
          Modifier.semantics { testTag = "ready" }
            .offset(offset)
            .deferredHeight(height)
            .fillMaxWidth()
            .padding(horizontal = Sizes.small, vertical = Sizes.extraSmall)
        )
      },
      partialHistoryView = uiState.partialHistoryView,
      steppedPartialHistoryView = uiState.steppedPartialHistoryView,
      updateInitialPartialHistoryView = updateInitialPartialHistoryView,
      dragState = dragState,
      measureTextBox = measureTextBox,
    )
  }
}

@Composable
private fun ReadyExpanded(
  onClearHistoryClick: () -> Unit,
  topBarAction: @Composable () -> Unit,
  history: @Composable (Modifier, showMenuButton: Boolean) -> Unit,
  display: @Composable (Modifier, onHandleClick: (() -> Unit)?) -> Unit,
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
        title = {},
        navigationIcon = {},
        actions = {
          ClearHistoryButton(onClearHistoryClick, true)
          topBarAction()
        },
      ) { innerPadding ->
        Column(
          modifier =
            Modifier.padding(innerPadding).consumeWindowInsets(innerPadding).fillMaxHeight()
        ) {
          display(
            Modifier.fillMaxHeight(
                CalculatorWithHistoryLayoutDefault.TEXT_BOX_HEIGHT_FACTOR_COMPACT
              )
              .fillMaxWidth(),
            null,
          )
          keyboard(Modifier.padding(Sizes.large).weight(1f).fillMaxWidth())
        }
      }
    }
  }
}

/** Memory and angle marks the iOS display shows in its corner, the angle only where it counts. */
@Composable
private fun displayMarks(uiState: CalculatorUIState.Ready): String {
  // landscape always has the scientific keys
  val scientific =
    uiState.additionalButtons ||
      LocalWindowSize.current.heightSizeClass == WindowHeightSizeClass.Compact
  // the history can bring sin(30) to the basic keypad
  val usesAngle by
    remember(uiState.input, uiState.expression) {
      derivedStateOf {
        ANGLE_FUNCTIONS.any { it in uiState.input.text || it in uiState.expression }
      }
    }
  return listOfNotNull(
      "m".takeIf { uiState.memory },
      "Rad".takeIf { uiState.radianMode && (scientific || usesAngle) },
    )
    .joinToString("  ")
}

/** Swiping the display sideways deletes the last character, as on iOS. Vertical drags pass. */
private fun Modifier.swipeToDelete(onDelete: () -> Unit): Modifier =
  pointerInput(onDelete) {
    awaitEachGesture {
      val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
      var total = Offset.Zero
      var claimed = false
      var vertical = false
      while (true) {
        val change =
          awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
        if (change == null || !change.pressed) break
        total += change.positionChange()
        val slop = viewConfiguration.touchSlop
        // a drag that went vertical first belongs to the history panel to the end
        if (!claimed && abs(total.y) > slop && abs(total.y) >= abs(total.x)) vertical = true
        val horizontal = abs(total.x) > slop && abs(total.x) > abs(total.y)
        if (!claimed && !vertical && horizontal) {
          claimed = true
          onDelete()
        }
        // the text field and the history drag never see a claimed swipe
        if (claimed) change.consume()
      }
    }
  }

// the history takes two fifths of a wide screen, the calculator the rest
private const val HISTORY_WEIGHT = 2f
private const val CALCULATOR_WEIGHT = 3f
private val ANGLE_FUNCTIONS = listOf("sin", "cos", "tan")
