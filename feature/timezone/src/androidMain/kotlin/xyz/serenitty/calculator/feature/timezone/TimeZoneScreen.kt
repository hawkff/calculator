/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone

import android.icu.text.LocaleDisplayNames
import android.icu.text.TimeZoneNames
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.delay
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toKotlinLocalDateTime
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import xyz.serenitty.calculator.core.common.toZoneId
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Add
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.DrawerButton
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.ScaffoldWithTopBar
import xyz.serenitty.calculator.core.ui.datetimepicker.DateTimeDialogState
import xyz.serenitty.calculator.core.ui.datetimepicker.DateTimeDialogs
import xyz.serenitty.calculator.core.ui.listedShapes
import xyz.serenitty.calculator.feature.timezone.components.FavoriteTimeZoneItem
import xyz.serenitty.calculator.feature.timezone.components.UserTimeZone

@Composable
internal fun TimeZoneScreen(
  openDrawer: () -> Unit,
  navigateToAddTimeZone: (ZonedDateTime) -> Unit,
) {
  val viewModel: TimeZoneViewModel = metroViewModel()
  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value ?: return EmptyScreen()
  var currentUserTime by
    remember(uiState.customUserTime) { mutableStateOf(uiState.customUserTime ?: currentMinute()) }

  val locale = appLocale()
  val timeZoneNames = remember(locale) { TimeZoneNames.getInstance(locale) }
  val localeDisplayNames = remember(locale) { LocaleDisplayNames.getInstance(locale) }

  LaunchedEffect(uiState.customUserTime) {
    while (uiState.customUserTime == null) {
      currentUserTime = currentMinute()
      delay(USER_TIME_UPDATE_FREQUENCY_MS)
    }
  }

  // one state for good: the drag handles keep the one they started with
  var mutableFavorites by remember { mutableStateOf(uiState.favorites) }
  val lazyListState = rememberLazyListState()
  val reorderableLazyListState =
    rememberReorderableLazyListState(
      lazyListState = lazyListState,
      onMove = { from, to ->
        // -1 because list header
        mutableFavorites =
          mutableFavorites.toMutableList().apply { add(to.index - 1, removeAt(from.index - 1)) }
      },
    )
  LaunchedEffect(uiState.favorites) {
    // the order of the last drop can arrive during the next drag, which saves its own
    if (!reorderableLazyListState.isAnyItemDragging) mutableFavorites = uiState.favorites
  }

  ScaffoldWithTopBar(
    title = { Text(stringResource(Res.string.time_zone_title)) },
    navigationIcon = { DrawerButton(openDrawer) },
    floatingActionButton = {
      LargeFloatingActionButton(onClick = { navigateToAddTimeZone(currentUserTime) }) {
        Icon(
          imageVector = Symbols.Add,
          contentDescription = stringResource(Res.string.time_zone_add_title),
          modifier = Modifier.size(FloatingActionButtonDefaults.LargeIconSize),
        )
      }
    },
    floatingActionButtonPosition = FabPosition.Center,
  ) { padding ->
    LazyColumn(
      state = lazyListState,
      modifier = Modifier.consumeWindowInsets(padding).fillMaxSize(),
      contentPadding =
        padding + PaddingValues(start = Sizes.large, end = Sizes.large, bottom = 124.dp),
      verticalArrangement = ListItemDefaults.ListArrangement,
    ) {
      item(key = "user time", contentType = ContentType.USER_TIME) {
        UserTimeZone(
          modifier = Modifier.fillMaxWidth().padding(vertical = Sizes.small),
          time = currentUserTime,
          onUpdateTime = viewModel::setSelectedTime,
          onResetClick = viewModel::setCurrentTime,
          showReset = uiState.customUserTime != null,
        )
      }

      itemsIndexed(
        items = mutableFavorites,
        key = { _, item -> item.timeZone.id },
        contentType = { _, _ -> ContentType.ITEM },
      ) { index, item ->
        ReorderableItem(reorderableLazyListState, item.timeZone.id) { isDragging ->
          val isSelected = uiState.selectedTimeZone?.timeZone?.id == item.timeZone.id
          FavoriteTimeZoneItem(
            modifier =
              Modifier.dragDecoration(
                  isDragging,
                  ListItemDefaults.listedShapes(index, mutableFavorites.size).shape,
                )
                .longPressDraggableHandle(
                  onDragStopped = { viewModel.updateOrder(mutableFavorites) }
                ),
            item = item,
            fromTime = currentUserTime,
            expanded = isSelected,
            onClick = { viewModel.selectTimeZone(if (isSelected) null else item) },
            onDelete = { viewModel.delete(item) },
            onLabelClick = { viewModel.setDialogState(TimeZoneDialogState.LabelEditPicker(item)) },
            onPrimaryClick = { time ->
              viewModel.setDialogState(TimeZoneDialogState.FavoriteTimePicker(item, time))
            },
            isDragging = isDragging,
            timeZoneNames = timeZoneNames,
            localeDisplayNames = localeDisplayNames,
          )
        }
      }
    }
  }

  TimeZoneDialogs(uiState.dialogState, viewModel)
}

@Composable
private fun TimeZoneDialogs(dialogState: TimeZoneDialogState, viewModel: TimeZoneViewModel) {
  when (dialogState) {
    TimeZoneDialogState.Nothing -> Unit
    is TimeZoneDialogState.FavoriteTimePicker ->
      FavoriteTimeDialogs(
        dialogState = dialogState,
        onDismiss = { viewModel.setDialogState(TimeZoneDialogState.Nothing) },
        onTimeChange = viewModel::setSelectedTime,
      )
    is TimeZoneDialogState.LabelEditPicker ->
      LabelDialog(
        label = dialogState.timeZone.label,
        onDismiss = { viewModel.setDialogState(TimeZoneDialogState.Nothing) },
        onConfirm = { label ->
          viewModel.setDialogState(TimeZoneDialogState.Nothing)
          viewModel.updateLabel(dialogState.timeZone, label)
        },
      )
  }
}

/** Lifts the dragged item: padding, rounder corners and a raised background. */
@Composable
private fun Modifier.dragDecoration(isDragging: Boolean, shape: Shape): Modifier {
  val transition = updateTransition(isDragging, label = "draggedTransition")
  val itemPadding by transition.animateDp(label = "itemPadding") { if (it) Sizes.small else 0.dp }
  val background by
    transition.animateColor(label = "background") {
      if (it) MaterialTheme.colorScheme.surfaceContainerHighest
      else MaterialTheme.colorScheme.surfaceBright
    }
  val cornerRadius by transition.animateDp(label = "cornerRadius") { if (it) Sizes.large else 0.dp }
  return padding(itemPadding)
    .clip(RoundedCornerShape(cornerRadius))
    .clip(shape)
    .background(background)
}

/**
 * Time first, then date. The picked wall clock stays a plain local date and time, so a time inside
 * a daylight saving gap isn't shifted before the date step.
 */
@Composable
private fun FavoriteTimeDialogs(
  dialogState: TimeZoneDialogState.FavoriteTimePicker,
  onDismiss: () -> Unit,
  onTimeChange: (ZonedDateTime) -> Unit,
) {
  val zone = remember(dialogState) { dialogState.timeZone.timeZone.toZoneId() }
  val initial = remember(dialogState) { dialogState.time.withZoneSameInstant(zone) }
  var step by remember(dialogState) { mutableStateOf(DateTimeDialogState.FROM_TIME) }
  var wallTime by
    remember(dialogState) { mutableStateOf(initial.toLocalDateTime().toKotlinLocalDateTime()) }
  DateTimeDialogs(
    dialogState = step,
    updateDialogState = { if (it == DateTimeDialogState.NONE) onDismiss() else step = it },
    date = wallTime,
    updateDate = { picked ->
      wallTime = picked
      // the original offset wins in a repeated hour, unchanged input keeps the same moment
      onTimeChange(
        resolveWallTime(picked.toJavaLocalDateTime(), zone, initial.offset, dialogState.time.zone)
      )
    },
  )
}

@Composable
private fun LabelDialog(label: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
  val focusRequester = remember { FocusRequester() }
  val textFieldState = rememberTextFieldState(label)
  AlertDialog(
    title = { Text(stringResource(Res.string.common_label)) },
    text = {
      OutlinedTextField(
        state = textFieldState,
        modifier = Modifier.focusRequester(focusRequester),
        shape = MaterialTheme.shapes.large,
        lineLimits = TextFieldLineLimits.SingleLine,
      )
      LaunchedEffect(Unit) {
        awaitFrame()
        focusRequester.requestFocus()
      }
    },
    confirmButton = {
      TextButton(
        onClick = { onConfirm(textFieldState.text.toString()) },
        shapes = ButtonDefaults.shapes(),
      ) {
        Text(stringResource(Res.string.common_ok))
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

/** The screen shows no seconds: a value that stays the same for a minute saves recompositions. */
private fun currentMinute(): ZonedDateTime = ZonedDateTime.now().truncatedTo(ChronoUnit.MINUTES)

private enum class ContentType {
  USER_TIME,
  ITEM,
}

private const val USER_TIME_UPDATE_FREQUENCY_MS = 5_000L
