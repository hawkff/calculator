/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.unitgroups

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.ReorderableLazyListState
import sh.calvin.reorderable.rememberReorderableLazyListState
import xyz.serenitty.calculator.core.designsystem.icons.symbols.AddCircle
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Cancel
import xyz.serenitty.calculator.core.designsystem.icons.symbols.DragHandle
import xyz.serenitty.calculator.core.designsystem.icons.symbols.SwapVert
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Undo
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.ListHeader
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.NavigateUpButton
import xyz.serenitty.calculator.core.ui.ScaffoldWithLargeTopBar
import xyz.serenitty.calculator.core.ui.animations.animateItemDefault
import xyz.serenitty.calculator.core.ui.listedShapes

@Composable
internal fun UnitGroupsScreen(navigateUp: () -> Unit) {
  val viewModel: UnitGroupsViewModel = metroViewModel()
  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value ?: return EmptyScreen()

  ScaffoldWithLargeTopBar(
    title = stringResource(Res.string.settings_unit_groups_title),
    navigationIcon = { NavigateUpButton(navigateUp) },
    actions = {
      AutoSortButtons(
        isAutoSortEnabled = uiState.isAutoSortEnabled,
        onUndo = viewModel::undoAutoSortUnitGroups,
        onAutoSort = { viewModel.updateAutoSortDialogState(AutoSortDialogState.SHOW) },
      )
    },
  ) { paddingValues ->
    UnitGroupsList(uiState.shownUnitGroups, viewModel, paddingValues)
  }

  if (uiState.autoSortDialogState != AutoSortDialogState.NONE) {
    AutoSortDialog(
      isSorting = uiState.autoSortDialogState == AutoSortDialogState.IN_PROGRESS,
      onConfirm = viewModel::autoSortUnitGroups,
      onDismiss = { viewModel.updateAutoSortDialogState(AutoSortDialogState.NONE) },
    )
  }
}

@Composable
private fun UnitGroupsList(
  savedGroups: List<UnitGroup>,
  viewModel: UnitGroupsViewModel,
  paddingValues: PaddingValues,
) {
  // one state for good: the drag handles keep the one they started with
  var shownGroups by remember { mutableStateOf(savedGroups) }
  val lazyListState = rememberLazyListState()
  val reorderableLazyListState =
    rememberReorderableLazyListState(
      lazyListState = lazyListState,
      onMove = { from, to ->
        // -1 for list header
        shownGroups =
          shownGroups.toMutableList().apply { add(to.index - 1, removeAt(from.index - 1)) }
      },
    )
  LaunchedEffect(savedGroups) {
    // the order of the last drop can arrive during the next drag, which saves its own
    if (!reorderableLazyListState.isAnyItemDragging) shownGroups = savedGroups
  }

  LazyColumn(
    state = lazyListState,
    modifier = Modifier.consumeWindowInsets(paddingValues).fillMaxSize(),
    verticalArrangement = ListItemDefaults.ListArrangement,
    contentPadding =
      paddingValues + PaddingValues(start = Sizes.large, end = Sizes.large, bottom = Sizes.large),
  ) {
    // from the list on screen, so a group is never in both parts
    val hiddenGroups = UnitGroup.entries - shownGroups.toSet()

    item(key = "enabled", contentType = ContentType.HEADER) {
      GroupsHeader(Res.string.common_enabled)
    }
    itemsIndexed(
      items = shownGroups,
      key = { _, item -> item },
      contentType = { _, _ -> ContentType.ENABLED_ITEM },
    ) { index, unitGroup ->
      EnabledUnitGroupItem(
        reorderableLazyListState = reorderableLazyListState,
        unitGroup = unitGroup,
        onClick = { viewModel.removeShownUnitGroup(unitGroup) },
        onDragStopped = { viewModel.updateShownUnitGroups(shownGroups) },
        shapes = ListItemDefaults.listedShapes(index, shownGroups.size),
      )
    }

    item(key = "disabled", contentType = ContentType.HEADER) {
      GroupsHeader(Res.string.common_disabled)
    }
    itemsIndexed(
      items = hiddenGroups,
      key = { _, item -> item },
      contentType = { _, _ -> ContentType.DISABLED_ITEM },
    ) { index, unitGroup ->
      ListItemExpressive(
        modifier = Modifier.animateItemDefault(),
        onClick = { viewModel.addShownUnitGroup(unitGroup) },
        shapes = ListItemDefaults.listedShapes(index, hiddenGroups.size),
        content = { Text(stringResource(unitGroup.res)) },
        trailingContent = {
          Icon(
            imageVector = Symbols.AddCircle,
            contentDescription = stringResource(Res.string.settings_enable_unit_group_description),
          )
        },
      )
    }
  }
}

@Composable
private fun LazyItemScope.GroupsHeader(text: StringResource) {
  ListHeader(
    text = stringResource(text),
    modifier =
      Modifier.animateItemDefault()
        .padding(start = Sizes.small, end = Sizes.small, top = Sizes.large, bottom = Sizes.small),
  )
}

@Composable
private fun RowScope.AutoSortButtons(
  isAutoSortEnabled: Boolean,
  onUndo: () -> Unit,
  onAutoSort: () -> Unit,
) {
  AnimatedVisibility(
    visible = !isAutoSortEnabled,
    label = "Undo button",
    enter = fadeIn() + expandHorizontally(),
    exit = fadeOut() + shrinkHorizontally(),
  ) {
    IconButton(
      onClick = onUndo,
      enabled = !isAutoSortEnabled,
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(Symbols.Undo, stringResource(Res.string.settings_unit_groups_undo))
    }
  }

  IconButton(
    onClick = onAutoSort,
    enabled = isAutoSortEnabled,
    shapes = IconButtonDefaults.shapes(),
  ) {
    Icon(Symbols.SwapVert, stringResource(Res.string.settings_unit_groups_auto_sort))
  }
}

@Composable
private fun AutoSortDialog(isSorting: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
  AlertDialog(
    icon = { Icon(Symbols.SwapVert, contentDescription = null) },
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(onClick = onConfirm, enabled = !isSorting, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(Res.string.common_confirm))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !isSorting, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(Res.string.common_cancel))
      }
    },
    title = { Text(stringResource(Res.string.settings_unit_groups_auto_sort)) },
    text = { Text(stringResource(Res.string.settings_unit_groups_auto_sort_support)) },
  )
}

@Composable
private fun LazyItemScope.EnabledUnitGroupItem(
  reorderableLazyListState: ReorderableLazyListState,
  unitGroup: UnitGroup,
  onClick: () -> Unit,
  onDragStopped: () -> Unit,
  shapes: ListItemShapes,
) {
  ReorderableItem(reorderableLazyListState, unitGroup) { _ ->
    val interactionSource = remember { MutableInteractionSource() }
    ListItemExpressive(
      interactionSource = interactionSource,
      content = { Text(stringResource(unitGroup.res)) },
      onClick = onClick,
      modifier =
        Modifier.longPressDraggableHandle(
          onDragStopped = onDragStopped,
          interactionSource = interactionSource,
        ),
      shapes = shapes,
      leadingContent = {
        Icon(
          imageVector = Symbols.Cancel,
          contentDescription = stringResource(Res.string.settings_disable_unit_group_description),
        )
      },
      trailingContent = {
        IconButton(
          onClick = {},
          shapes = IconButtonDefaults.shapes(),
          modifier =
            Modifier.draggableHandle(
              onDragStopped = onDragStopped,
              interactionSource = interactionSource,
            ),
        ) {
          Icon(
            imageVector = Symbols.DragHandle,
            contentDescription = stringResource(Res.string.settings_reorder_unit_group_description),
          )
        }
      },
    )
  }
}

private enum class ContentType {
  HEADER,
  ENABLED_ITEM,
  DISABLED_ITEM,
}
