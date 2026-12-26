/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.calculators

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import calculator.core.common.generated.resources.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.LocalHapticFeedbackManager
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Delete
import xyz.serenitty.calculator.core.designsystem.icons.symbols.History
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.ui.BackHandler

enum class DragState {
  CLOSED,
  PARTIAL,
  OPEN,
}

/** Drag state of the history panel over a calculator, with back closing it. */
class HistoryDrag
internal constructor(
  val state: AnchoredDraggableState<DragState>,
  private val onToggle: () -> Unit,
) {
  val isOpen: Boolean
    get() = state.currentValue == DragState.OPEN

  /** Opens a closed panel and closes an open one. */
  fun toggle() = onToggle()
}

/** On a short screen the last calculation would leave the keys too low to read or press. */
@Composable
private fun hasRoomForPartialView() =
  LocalWindowSize.current.heightSizeClass > WindowHeightSizeClass.Compact

@Composable
fun rememberHistoryDrag(
  partialHistoryView: Boolean,
  initialPartialHistoryView: Boolean,
): HistoryDrag {
  val focusManager = LocalFocusManager.current
  val roomForPartialView = hasRoomForPartialView()
  val startPartial = partialHistoryView && initialPartialHistoryView && roomForPartialView
  // starts from the saved choice again when the window grows back
  val state =
    remember(roomForPartialView) {
      val initialValue = if (startPartial) DragState.PARTIAL else DragState.CLOSED
      AnchoredDraggableState(initialValue)
    }
  val scope = rememberCoroutineScope()
  val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
  // true if it goes from CLOSED to OPEN
  var isExpanding by remember(state) { mutableStateOf(true) }
  LaunchedEffect(state.currentValue) {
    focusManager.clearFocus()
    when (state.currentValue) {
      DragState.CLOSED -> isExpanding = true
      DragState.OPEN -> isExpanding = false
      DragState.PARTIAL -> Unit
    }
  }
  BackHandler(state.currentValue != DragState.CLOSED) {
    scope.launch { state.moveOneStep(isExpanding = false, spec) }
  }
  return remember(state, scope, spec) {
    HistoryDrag(state) { scope.launch { state.moveOneStep(isExpanding, spec) } }
  }
}

@Composable
fun AnchoredDraggableState<DragState>.liquidFlingBehaviour() =
  AnchoredDraggableDefaults.flingBehavior(
    state = this,
    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
  )

private suspend fun AnchoredDraggableState<DragState>.moveOneStep(
  isExpanding: Boolean,
  animationSpec: AnimationSpec<Float>,
) {
  val target =
    when (currentValue) {
      DragState.PARTIAL -> if (isExpanding) DragState.OPEN else DragState.CLOSED
      DragState.CLOSED ->
        if (anchors.hasPositionFor(DragState.PARTIAL)) DragState.PARTIAL else DragState.OPEN
      DragState.OPEN ->
        if (anchors.hasPositionFor(DragState.PARTIAL)) DragState.PARTIAL else DragState.CLOSED
    }
  if (anchors.hasPositionFor(target)) animateTo(target, animationSpec)
}

/** Vibrates when a drag gets far enough to change the state on release. */
@Composable
internal fun DragThresholdHaptics(state: AnchoredDraggableState<*>) {
  val haptics = LocalHapticFeedbackManager.current
  LaunchedEffect(state.targetValue, state.settledValue) {
    if (state.targetValue != state.settledValue) haptics.vibrateGestureThresholdActivate()
  }
}

fun Modifier.deferredHeight(height: () -> Dp): Modifier = layout { measurable, constraints ->
  val h = height().roundToPx().coerceAtLeast(0)
  val placeable = measurable.measure(constraints.copy(minHeight = h, maxHeight = h))
  layout(placeable.width, h) { placeable.place(0, 0) }
}

/**
 * @param measureTextBox Height of the text box for the width and height of this layout. Null gives
 *   the text box a fixed share of the height.
 */
@Composable
fun LiquidCalculatorView(
  modifier: Modifier,
  calculatorHistory: @Composable (height: () -> Dp) -> Unit,
  textBox: @Composable (offset: Density.() -> IntOffset, height: Dp) -> Unit,
  keyboard: @Composable (offset: Density.() -> IntOffset, height: () -> Dp) -> Unit,
  partialHistoryView: Boolean,
  steppedPartialHistoryView: Boolean,
  updateInitialPartialHistoryView: (Boolean) -> Unit,
  dragState: AnchoredDraggableState<DragState>,
  measureTextBox: ((maxWidth: Dp, maxHeight: Dp) -> Dp)? = null,
) =
  BoxWithConstraints(modifier) {
    val density = LocalDensity.current
    val roomForPartialView = hasRoomForPartialView()
    val showPartialView = partialHistoryView && roomForPartialView
    val textBoxHeight =
      measureTextBox?.invoke(maxWidth, maxHeight)
        ?: (maxHeight *
          if (roomForPartialView) CalculatorWithHistoryLayoutDefault.TEXT_BOX_HEIGHT_FACTOR_EXPANDED
          else CalculatorWithHistoryLayoutDefault.TEXT_BOX_HEIGHT_FACTOR_COMPACT)

    val panelHeight = maxHeight
    val settledValue = dragState.settledValue

    LaunchedEffect(
      showPartialView,
      steppedPartialHistoryView,
      textBoxHeight,
      panelHeight,
      settledValue,
    ) {
      // the stepped gesture always stops at the last calculation, between closed and open
      val stepped = showPartialView && steppedPartialHistoryView
      val anchors =
        with(density) {
          DraggableAnchors {
            if (!stepped || settledValue != DragState.OPEN) DragState.CLOSED at 0f
            if (showPartialView) DragState.PARTIAL at HistoryItemHeight.toPx()
            if (!stepped || settledValue != DragState.CLOSED) {
              DragState.OPEN at (panelHeight - textBoxHeight).toPx()
            }
          }
        }
      dragState.updateAnchors(anchors)
      dragState.settle(snap())
    }

    // called while measuring and placing, so a drag recomposes nothing
    val historyHeight: () -> Dp = {
      val offset = dragState.offset
      if (offset.isNaN()) 0.dp else with(density) { offset.toDp() }
    }
    val keyboardHeight: () -> Dp = {
      panelHeight - textBoxHeight - minOf(historyHeight(), HistoryItemHeight)
    }
    val textBoxOffset: Density.() -> IntOffset = { IntOffset(0, historyHeight().roundToPx()) }
    val keyboardOffset: Density.() -> IntOffset = {
      IntOffset(0, (historyHeight() + textBoxHeight).roundToPx())
    }

    DragThresholdHaptics(dragState)
    LaunchedEffect(dragState.settledValue, roomForPartialView) {
      // a short screen says nothing about the choice made on a tall one
      if (!roomForPartialView) return@LaunchedEffect
      delay(CalculatorWithHistoryLayoutDefault.REMEMBER_PARTIAL_HISTORY_VIEW_STATE_DELAY_MS)
      updateInitialPartialHistoryView(dragState.settledValue == DragState.PARTIAL)
    }

    calculatorHistory(historyHeight)
    textBox(textBoxOffset, textBoxHeight)
    keyboard(keyboardOffset, keyboardHeight)
  }

@Composable
fun OpenHistoryViewButton(onClick: () -> Unit, isOpen: Boolean) {
  IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
    val rotation =
      animateFloatAsState(
        targetValue = if (isOpen) 360f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "Open history view",
      )
    Icon(
      imageVector = Symbols.History,
      contentDescription = stringResource(Res.string.settings_history_view),
      modifier = Modifier.graphicsLayer { rotationZ = rotation.value },
    )
  }
}

@Composable
fun ClearHistoryButton(onClearHistoryClick: () -> Unit, isOpen: Boolean) {
  val transitionSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
  var showClearHistoryDialog by rememberSaveable { mutableStateOf(false) }
  AnimatedVisibility(
    visible = isOpen,
    label = "History buttons reveal",
    enter = fadeIn(transitionSpec) + scaleIn(transitionSpec, HISTORY_BUTTON_START_SCALE),
    exit = fadeOut(transitionSpec) + scaleOut(transitionSpec, HISTORY_BUTTON_START_SCALE),
  ) {
    IconButton(
      onClick = { showClearHistoryDialog = true },
      shapes = IconButtonDefaults.shapes(),
      modifier = Modifier.semantics { testTag = "historyButton" },
    ) {
      Icon(Symbols.Delete, stringResource(Res.string.calculator_clear_history))
    }
  }
  if (showClearHistoryDialog) {
    DeleteDialog(
      title = Res.string.calculator_clear_history,
      text = Res.string.calculator_clear_history_support,
      confirmLabel = Res.string.common_clear,
      onConfirm = {
        onClearHistoryClick()
        showClearHistoryDialog = false
      },
      onDismiss = { showClearHistoryDialog = false },
    )
  }
}

@Composable
internal fun DeleteDialog(
  title: StringResource,
  text: StringResource,
  confirmLabel: StringResource,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    icon = { Icon(Symbols.Delete, contentDescription = null) },
    title = { Text(stringResource(title)) },
    text = { Text(stringResource(text)) },
    confirmButton = {
      TextButton(onClick = onConfirm, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(confirmLabel))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(Res.string.common_cancel))
      }
    },
    onDismissRequest = onDismiss,
  )
}

data object CalculatorWithHistoryLayoutDefault {
  const val TEXT_BOX_HEIGHT_FACTOR_COMPACT = 0.4f
  const val TEXT_BOX_HEIGHT_FACTOR_EXPANDED = 0.25f
  const val REMEMBER_PARTIAL_HISTORY_VIEW_STATE_DELAY_MS = 1_000L
}

private const val HISTORY_BUTTON_START_SCALE = 0.5f
