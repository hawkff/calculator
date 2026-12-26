/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.calculators

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import calculator.core.common.generated.resources.*
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Delete
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Edit
import xyz.serenitty.calculator.core.designsystem.icons.symbols.History
import xyz.serenitty.calculator.core.designsystem.icons.symbols.MoreHoriz
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.designsystem.theme.LocalNumberTypography
import xyz.serenitty.calculator.core.ui.ProvideColor
import xyz.serenitty.calculator.core.ui.animations.animateItemDefault
import xyz.serenitty.calculator.core.ui.datetime.LocalPlatformDateFormatSettings
import xyz.serenitty.calculator.core.ui.datetime.formatDateWeekDayMonthYear
import xyz.serenitty.calculator.core.ui.textfield.FixedExpressionInputTextField

@Composable
fun CalculatorHistoryList(
  modifier: Modifier,
  itemsFlow: Flow<PagingData<CalculatorHistoryListItem>>,
  formatterSymbols: FormatterSymbols,
  addTokens: (String) -> Unit,
  onDelete: (CalculatorHistoryListItem.Item) -> Unit,
  onUpdateLabel: (CalculatorHistoryListItem.Item, String) -> Unit,
  showMenuButton: Boolean,
) {
  val pagingItems = itemsFlow.collectAsLazyPagingItems()
  val showPlaceHolder =
    remember(pagingItems) {
      derivedStateOf {
        val refreshState = pagingItems.loadState.refresh
        refreshState is LoadState.NotLoading && pagingItems.itemCount == 0
      }
    }

  Crossfade(targetState = showPlaceHolder.value, label = "History list", modifier = modifier) {
    emptyList ->
    if (emptyList) {
      HistoryListPlaceholder(modifier = Modifier.fillMaxSize())
    } else {
      HistoryListContent(
        modifier = Modifier.fillMaxSize(),
        pagingItems = pagingItems,
        formatterSymbols = formatterSymbols,
        addTokens = addTokens,
        onDelete = onDelete,
        onUpdateLabel = onUpdateLabel,
        showMenuButton = showMenuButton,
      )
    }
  }
}

@Composable
private fun HistoryListPlaceholder(modifier: Modifier) {
  Column(
    modifier = modifier.wrapContentHeight(unbounded = true).height(HistoryItemHeight),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    ProvideColor(MaterialTheme.colorScheme.onSurfaceVariant) {
      Icon(Symbols.History, contentDescription = null)
      Text(stringResource(Res.string.calculator_no_history))
    }
  }
}

@Composable
private fun HistoryListContent(
  modifier: Modifier,
  pagingItems: LazyPagingItems<CalculatorHistoryListItem>,
  formatterSymbols: FormatterSymbols,
  addTokens: (String) -> Unit,
  onDelete: (CalculatorHistoryListItem.Item) -> Unit,
  onUpdateLabel: (CalculatorHistoryListItem.Item, String) -> Unit,
  showMenuButton: Boolean,
) {
  val listState = rememberLazyListState()
  val focusManager = LocalFocusManager.current
  var openedItemId by remember { mutableStateOf<Int?>(null) }

  LaunchedEffect(showMenuButton) {
    // force close all
    if (!showMenuButton) openedItemId = null
  }

  LaunchedEffect(listState.isScrollInProgress) {
    if (listState.isScrollInProgress) openedItemId = null
  }

  // Selection handles cause lag. Only a drag: the scroll to a new answer leaves the input focused
  val dragged by listState.interactionSource.collectIsDraggedAsState()
  LaunchedEffect(dragged) { if (dragged) focusManager.clearFocus(true) }

  LaunchedEffect(pagingItems.itemCount) {
    // scroll only when list is not expanded. This fixes items placement animation
    if (!showMenuButton) listState.animateScrollToItem(0)
  }

  LazyColumn(modifier = modifier, state = listState, reverseLayout = true) {
    items(
      count = pagingItems.itemCount,
      key =
        pagingItems.itemKey {
          when (it) {
            is CalculatorHistoryListItem.Header -> "header_$it"
            is CalculatorHistoryListItem.Item -> "item_${it.id}"
          }
        },
    ) { index ->
      val item = pagingItems[index]
      if (item == null) {
        Spacer(Modifier.fillMaxWidth().height(HistoryItemHeight))
      } else {
        when (item) {
          is CalculatorHistoryListItem.Header ->
            HistoryListHeader(modifier = Modifier.fillMaxWidth(), header = item)
          is CalculatorHistoryListItem.Item ->
            HistoryListItem(
              modifier =
                Modifier.animateItemDefault().fillMaxWidth().heightIn(min = HistoryItemHeight),
              item = item,
              formatterSymbols = formatterSymbols,
              addTokens = addTokens,
              onDelete = { onDelete(item) },
              showMenuButton = showMenuButton,
              onUpdateLabel = { label -> onUpdateLabel(item, label) },
              isOpened = openedItemId == item.id,
              onOpened = { openedItemId = item.id },
              onClosed = { if (openedItemId == item.id) openedItemId = null },
            )
        }
      }
    }
  }
}

@Composable
private fun HistoryListHeader(modifier: Modifier, header: CalculatorHistoryListItem.Header) {
  val platformDateFormatSettings = LocalPlatformDateFormatSettings.current
  val formattedDate =
    remember(header.instant, platformDateFormatSettings) {
      header.instant.formatDateWeekDayMonthYear(platformDateFormatSettings)
    }
  Text(
    modifier =
      modifier.padding(start = Sizes.small, end = Sizes.small, top = Sizes.small).semantics {
        heading()
      },
    text = formattedDate,
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

@Composable
private fun HistoryListItem(
  modifier: Modifier,
  item: CalculatorHistoryListItem.Item,
  formatterSymbols: FormatterSymbols,
  addTokens: (String) -> Unit,
  onDelete: () -> Unit,
  onUpdateLabel: (String) -> Unit,
  showMenuButton: Boolean,
  isOpened: Boolean,
  onOpened: () -> Unit,
  onClosed: () -> Unit,
) {
  Box(
    modifier =
      modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh).height(IntrinsicSize.Min)
  ) {
    val density = LocalDensity.current
    val maxDragPx = remember(density) { with(density) { HistoryItemButtonRowWidth.toPx() } }
    // true when the buttons behind the item are open
    val dragState = remember {
      AnchoredDraggableState(
        initialValue = false,
        anchors =
          DraggableAnchors {
            false at 0f
            true at -maxDragPx
          },
      )
    }

    // react to parent
    LaunchedEffect(isOpened) { dragState.animateTo(isOpened) }
    // react to gesture
    LaunchedEffect(dragState.settledValue) {
      if (dragState.settledValue) onOpened() else onClosed()
    }
    DragThresholdHaptics(dragState)

    HistoryListItemBackgroundContent(
      modifier =
        Modifier.graphicsLayer { alpha = dragState.progress(false, true) }
          .align(Alignment.CenterEnd)
          .fillMaxHeight()
          .clipToBounds()
          .layout { measurable, constraints ->
            val revealedPx =
              (-dragState.requireOffset())
                .roundToInt()
                .coerceIn(0, maxDragPx.roundToInt().coerceAtMost(constraints.maxWidth))
            val placeable =
              measurable.measure(constraints.copy(minWidth = revealedPx, maxWidth = revealedPx))
            layout(revealedPx, placeable.height) { placeable.place(0, 0) }
          }
          .padding(end = Sizes.small),
      onDelete = onDelete,
      onUpdateLabel = onUpdateLabel,
      item = item,
    )

    HistoryListItemContent(
      modifier =
        Modifier.fillMaxWidth()
          .offset { IntOffset(x = dragState.requireOffset().roundToInt(), y = 0) }
          .background(MaterialTheme.colorScheme.surfaceContainerHigh),
      item = item,
      formatterSymbols = formatterSymbols,
      addTokens = addTokens,
      onMenuClick = { if (isOpened) onClosed() else onOpened() },
      showMenuButton = showMenuButton,
      draggableState = dragState,
    )
  }
}

@Composable
private fun HistoryListItemBackgroundContent(
  modifier: Modifier,
  onDelete: () -> Unit,
  onUpdateLabel: (String) -> Unit,
  item: CalculatorHistoryListItem.Item,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(Sizes.extraSmall, Alignment.End),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
    FilledTonalIconButton(
      onClick = { if (item.isFavorite) showDeleteConfirmation = true else onDelete() },
      modifier = Modifier.fillMaxHeight().weight(1f),
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(
        imageVector = Symbols.Delete,
        contentDescription = stringResource(Res.string.common_delete),
        modifier = Modifier.requiredWidthIn(min = 48.dp),
      )
    }
    if (showDeleteConfirmation) {
      DeleteDialog(
        title = Res.string.calculator_delete_history_entry,
        text = Res.string.calculator_delete_history_entry_support,
        confirmLabel = Res.string.common_delete,
        onConfirm = onDelete,
        onDismiss = { showDeleteConfirmation = false },
      )
    }
    var showLabelEditDialog by rememberSaveable { mutableStateOf(false) }
    FilledIconButton(
      onClick = { showLabelEditDialog = true },
      modifier = Modifier.fillMaxHeight().weight(1f),
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(
        imageVector = Symbols.Edit,
        contentDescription = stringResource(Res.string.common_label),
        modifier = Modifier.requiredWidthIn(min = 48.dp),
      )
    }
    if (showLabelEditDialog) {
      HistoryListItemLabelDialog(
        onConfirm = onUpdateLabel,
        onDismiss = { showLabelEditDialog = false },
        label = item.label,
      )
    }
  }
}

@Composable
private fun HistoryListItemLabelDialog(
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit,
  label: String?,
) {
  val focusRequester = remember { FocusRequester() }
  val textFieldState = rememberTextFieldState(label ?: "")
  AlertDialog(
    title = { Text(text = stringResource(Res.string.common_label)) },
    text = {
      OutlinedTextField(
        state = textFieldState,
        modifier = Modifier.focusRequester(focusRequester),
        shape = MaterialTheme.shapes.large,
        lineLimits = TextFieldLineLimits.SingleLine,
      )
      LaunchedEffect(Unit) { focusRequester.requestFocus() }
    },
    confirmButton = {
      TextButton(
        onClick = {
          onConfirm(textFieldState.text.toString())
          onDismiss()
        },
        content = { Text(text = stringResource(Res.string.common_ok)) },
        shapes = ButtonDefaults.shapes(),
      )
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        content = { Text(text = stringResource(Res.string.common_cancel)) },
        shapes = ButtonDefaults.shapes(),
      )
    },
    onDismissRequest = onDismiss,
  )
}

@Composable
private fun HistoryListItemContent(
  modifier: Modifier,
  item: CalculatorHistoryListItem.Item,
  formatterSymbols: FormatterSymbols,
  addTokens: (String) -> Unit,
  onMenuClick: () -> Unit,
  showMenuButton: Boolean,
  draggableState: AnchoredDraggableState<Boolean>,
) {
  Row(
    modifier = modifier.heightIn(min = HistoryItemHeight),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    val mainColor = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
      modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = Sizes.small),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.End,
    ) {
      AnimatedContent(targetState = item.label, label = "Label reveal") { label ->
        if (!label.isNullOrEmpty()) Text(text = label, color = mainColor)
      }

      FixedExpressionInputTextField(
        modifier = Modifier.fillMaxWidth(),
        value = item.expression,
        formatterSymbols = formatterSymbols,
        textStyle =
          LocalNumberTypography.current.titleLarge.copy(
            color = mainColor,
            textAlign = TextAlign.End,
          ),
        onClick = { addTokens(item.expression) },
      )

      FixedExpressionInputTextField(
        modifier = Modifier.fillMaxWidth(),
        value = item.result,
        formatterSymbols = formatterSymbols,
        textStyle =
          LocalNumberTypography.current.displaySmall.copy(
            color = mainColor,
            textAlign = TextAlign.End,
          ),
        onClick = { addTokens(item.result) },
      )
    }

    AnimatedVisibility(
      visible = showMenuButton,
      modifier = Modifier.fillMaxHeight().anchoredDraggable(draggableState, Orientation.Horizontal),
    ) {
      IconButton(onClick = onMenuClick, shapes = IconButtonDefaults.shapes()) {
        Icon(
          imageVector = Symbols.MoreHoriz,
          contentDescription = stringResource(Res.string.common_open_menu_description),
          tint = mainColor,
        )
      }
    }
  }
}

internal val HistoryItemHeight = 108.dp
internal val HistoryItemButtonRowWidth = 112.dp
