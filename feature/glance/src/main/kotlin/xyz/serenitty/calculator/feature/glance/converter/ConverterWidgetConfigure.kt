/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.converter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import calculator.core.common.generated.resources.*
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.data.converter.UnitsRepository
import xyz.serenitty.calculator.core.database.ConverterWidgetUnitPairDao
import xyz.serenitty.calculator.core.database.ConverterWidgetUnitPairEntity
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Add
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Check
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ChevronRight
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Close
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Palette
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.ScaffoldWithTopBar
import xyz.serenitty.calculator.core.ui.listedShapes

@Composable
internal fun ConverterWidgetConfigureRoute(
  viewModel: ConverterWidgetConfigureViewModel,
  navigateToSelectFrom: () -> Unit,
  navigateToAppearance: () -> Unit,
) {
  val pairs = viewModel.pairs.collectAsStateWithLifecycle().value ?: return EmptyScreen()
  val submitProgress = viewModel.submitProgress.collectAsStateWithLifecycle().value
  val isNotSubmitting = submitProgress == ConverterWidgetConfigureSubmitProgress.NONE

  ScaffoldWithTopBar(
    title = { Text(stringResource(Res.string.converter_widget_configure_select_pairs)) },
    navigationIcon = {},
    actions = {
      IconButton(navigateToAppearance, shapes = IconButtonDefaults.shapes()) {
        Icon(Symbols.Palette, stringResource(Res.string.widget_appearance))
      }
      IconButton(
        onClick = viewModel::submitNewPairs,
        enabled = pairs.isNotEmpty() && isNotSubmitting,
        shapes = IconButtonDefaults.shapes(),
      ) {
        Icon(Symbols.Check, stringResource(Res.string.common_confirm))
      }
    },
    floatingActionButton = {
      FloatingActionButton(onClick = navigateToSelectFrom) {
        Icon(imageVector = Symbols.Add, contentDescription = stringResource(Res.string.common_add))
      }
    },
  ) { paddingValues ->
    if (pairs.isEmpty()) {
      Box(
        modifier = Modifier.padding(paddingValues).consumeWindowInsets(paddingValues).fillMaxSize(),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(Res.string.converter_widget_configure_list_placeholder),
          modifier = Modifier.padding(horizontal = Sizes.large),
          textAlign = TextAlign.Center,
        )
      }

      return@ScaffoldWithTopBar
    }

    LazyColumn(
      modifier =
        Modifier.padding(paddingValues)
          .consumeWindowInsets(paddingValues)
          .padding(horizontal = Sizes.large),
      // the last pair can scroll out from under the add button
      contentPadding = PaddingValues(bottom = 88.dp),
      verticalArrangement = ListItemDefaults.ListArrangement,
    ) {
      itemsIndexed(pairs) { index, pair ->
        ListItemExpressive(
          shapes = ListItemDefaults.listedShapes(index, pairs.size),
          onClick = {},
          content = {
            Row(
              horizontalArrangement = Arrangement.spacedBy(Sizes.small),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // a long name wraps instead of pushing the other one out
              Text(stringResource(pair.from.displayName), Modifier.weight(1f, fill = false))
              Icon(Symbols.ChevronRight, null)
              Text(stringResource(pair.to.displayName), Modifier.weight(1f, fill = false))
            }
          },
          trailingContent = {
            IconButton(
              onClick = { viewModel.removePair(index) },
              enabled = isNotSubmitting,
              shapes = IconButtonDefaults.shapes(),
            ) {
              Icon(
                imageVector = Symbols.Close,
                contentDescription = stringResource(Res.string.common_delete),
              )
            }
          },
        )
      }
    }
  }
}

@AssistedInject
class ConverterWidgetConfigureViewModel(
  @Assisted private val appWidgetId: Int,
  private val converterWidgetUnitPairDao: ConverterWidgetUnitPairDao,
  private val unitsRepo: UnitsRepository,
) : ViewModel() {
  @AssistedFactory
  @ManualViewModelAssistedFactoryKey
  @ContributesIntoMap(AppScope::class)
  fun interface Factory : ManualViewModelAssistedFactory {
    fun create(appWidgetId: Int): ConverterWidgetConfigureViewModel
  }

  /** Null until the saved pairs are loaded. */
  internal val pairs = MutableStateFlow<List<SelectedUnitPair>?>(null)
  internal val submitProgress = MutableStateFlow(ConverterWidgetConfigureSubmitProgress.NONE)

  init {
    viewModelScope.launch {
      val entities = converterWidgetUnitPairDao.getByAppWidgetId(appWidgetId).first()
      pairs.value = entityListToDomainList(unitsRepo, entities)
    }
  }

  internal fun addNewPair(unitFromId: String, unitToId: String) {
    val pair =
      SelectedUnitPair(from = unitsRepo.getById(unitFromId), to = unitsRepo.getById(unitToId))
    pairs.update { it?.plus(pair) }
  }

  internal fun removePair(index: Int) {
    pairs.update { unitPairs -> unitPairs?.filterIndexed { i, _ -> i != index } }
  }

  internal fun submitNewPairs() {
    val entities =
      pairs.value?.mapIndexed { index, pair ->
        ConverterWidgetUnitPairEntity(
          appWidgetId = appWidgetId,
          unitFromId = pair.from.id,
          unitToId = pair.to.id,
          position = index,
        )
      } ?: return
    // Already submitting
    if (submitProgress.value != ConverterWidgetConfigureSubmitProgress.NONE) return
    submitProgress.value = ConverterWidgetConfigureSubmitProgress.ACTIVE
    viewModelScope.launch {
      converterWidgetUnitPairDao.replaceByAppWidgetId(appWidgetId, entities)
      submitProgress.value = ConverterWidgetConfigureSubmitProgress.FINISHED
    }
  }
}

internal enum class ConverterWidgetConfigureSubmitProgress {
  NONE,
  ACTIVE,
  FINISHED,
}
