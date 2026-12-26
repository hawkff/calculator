/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.converter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.data.converter.UnitSearchResultItem
import xyz.serenitty.calculator.core.data.converter.UnitsRepository
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitsListSorting
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.ListHeader
import xyz.serenitty.calculator.core.ui.SearchBar
import xyz.serenitty.calculator.core.ui.listedShapes
import xyz.serenitty.calculator.core.ui.textfield.observe

@Composable
internal fun ConverterWidgetConfigureSelectorRoute(
  navigateUp: () -> Unit,
  unitFromId: String,
  onClick: (unitId: String) -> Unit,
) {
  val viewModel: ConverterWidgetConfigureSelectorViewModel =
    assistedMetroViewModel<
      ConverterWidgetConfigureSelectorViewModel,
      ConverterWidgetConfigureSelectorViewModel.Factory,
    > {
      create(unitFromId)
    }
  LaunchedEffect(Unit) { viewModel.observeFilter() }

  val groupedUnits = viewModel.result.collectAsStateWithLifecycle().value ?: return EmptyScreen()
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    topBar = {
      SearchBar(state = viewModel.query, navigateUp = navigateUp, scrollBehavior = scrollBehavior)
    },
  ) { paddingValues ->
    ConverterWidgetUnitList(
      modifier =
        Modifier.consumeWindowInsets(paddingValues)
          .padding(start = Sizes.large, end = Sizes.large, bottom = Sizes.large),
      groupedUnits = groupedUnits,
      onClick = onClick,
      contentPadding = paddingValues,
    )
  }
}

@Composable
private fun ConverterWidgetUnitList(
  modifier: Modifier,
  groupedUnits: Map<UnitGroup, List<UnitSearchResultItem>>,
  onClick: (unitId: String) -> Unit,
  contentPadding: PaddingValues,
) {
  LazyColumn(
    modifier = modifier,
    verticalArrangement = ListItemDefaults.ListArrangement,
    contentPadding = contentPadding,
  ) {
    if (groupedUnits.isEmpty()) {
      item {
        Text(
          text = stringResource(Res.string.common_no_results),
          modifier = Modifier.fillMaxWidth().padding(Sizes.large),
          textAlign = TextAlign.Center,
        )
      }
    }

    groupedUnits.forEach { (group, units) ->
      item(group.name, ContentType.HEADER) { ListHeader(text = stringResource(group.res)) }

      itemsIndexed(
        items = units,
        key = { _, item -> item.basicUnit.id },
        contentType = { _, _ -> ContentType.ITEM },
      ) { index, unit ->
        Text(
          text = stringResource(unit.basicUnit.displayName),
          style = MaterialTheme.typography.bodyMedium,
          modifier =
            Modifier.clip(ListItemDefaults.listedShapes(index, units.size).shape)
              .clickable { onClick(unit.basicUnit.id) }
              .background(MaterialTheme.colorScheme.surfaceBright)
              .padding(Sizes.medium)
              .fillMaxWidth(),
        )
      }
    }
  }
}

private enum class ContentType {
  HEADER,
  ITEM,
}

@AssistedInject
class ConverterWidgetConfigureSelectorViewModel(
  @Assisted private val unitFromId: String,
  private val unitsRepo: UnitsRepository,
) : ViewModel() {
  @AssistedFactory
  @ManualViewModelAssistedFactoryKey
  @ContributesIntoMap(AppScope::class)
  fun interface Factory : ManualViewModelAssistedFactory {
    fun create(unitFromId: String): ConverterWidgetConfigureSelectorViewModel
  }

  internal val query = TextFieldState()

  /** Null until the first search is done. */
  internal val result = MutableStateFlow<Map<UnitGroup, List<UnitSearchResultItem>>?>(null)

  internal suspend fun observeFilter() {
    // the second unit has to be from the group of the first one
    val groups =
      if (unitFromId.isEmpty()) UnitGroup.entries else listOf(unitsRepo.getById(unitFromId).group)

    query.observe().collectLatest { query ->
      result.value =
        unitsRepo
          .filter(
            query = query.toString(),
            unitGroups = groups,
            favoritesOnly = false,
            sorting = UnitsListSorting.USAGE,
          )
          .groupBy { it.basicUnit.group }
    }
  }
}
