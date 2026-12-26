/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.converter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.data.converter.UnitsRepository
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Add
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit
import xyz.serenitty.calculator.core.ui.ListArrangement
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.NavigateUpButton
import xyz.serenitty.calculator.core.ui.ScaffoldWithLargeTopBar
import xyz.serenitty.calculator.core.ui.firstShapes
import xyz.serenitty.calculator.core.ui.lastShapes
import xyz.serenitty.calculator.core.ui.singleShapes

@Composable
internal fun ConverterWidgetConfigureCreateNewRoute(
  viewModel: ConverterWidgetConfigureCreateNewViewModel,
  navigateUp: () -> Unit,
  navigateToSelectFrom: () -> Unit,
  navigateToSelectTo: (unitFromId: String) -> Unit,
  onAdd: (unitFromId: String, unitToId: String) -> Unit,
) {
  val (unitFrom, unitTo) = viewModel.units.collectAsStateWithLifecycle().value

  ScaffoldWithLargeTopBar(
    title = stringResource(Res.string.converter_widget_configure_create_pair),
    navigationIcon = { NavigateUpButton(navigateUp) },
    actions = {
      FilledIconButton(
        onClick = { if (unitFrom != null && unitTo != null) onAdd(unitFrom.id, unitTo.id) },
        enabled = unitFrom != null && unitTo != null,
        shapes = IconButtonDefaults.shapes(),
        modifier =
          Modifier.size(
            IconButtonDefaults.smallContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide)
          ),
      ) {
        Icon(
          imageVector = Symbols.Add,
          contentDescription = stringResource(Res.string.common_add),
          modifier = Modifier.size(IconButtonDefaults.smallIconSize),
        )
      }
    },
  ) { paddingValues ->
    Column(
      modifier =
        Modifier.verticalScroll(rememberScrollState())
          .padding(paddingValues)
          .consumeWindowInsets(paddingValues)
          .padding(start = Sizes.large, end = Sizes.large, bottom = Sizes.large),
      verticalArrangement = ListItemDefaults.ListArrangement,
    ) {
      ListItemExpressive(
        onClick = navigateToSelectFrom,
        shapes =
          if (unitFrom != null) ListItemDefaults.firstShapes else ListItemDefaults.singleShapes,
        content = { Text(stringResource(Res.string.converter_widget_configure_left_unit)) },
        supportingContent = {
          Text(
            stringResource(
              unitFrom?.displayName ?: Res.string.converter_widget_configure_not_selected
            )
          )
        },
      )

      AnimatedVisibility(
        visible = unitFrom != null,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        ListItemExpressive(
          onClick = { if (unitFrom != null) navigateToSelectTo(unitFrom.id) },
          shapes = ListItemDefaults.lastShapes,
          content = { Text(stringResource(Res.string.converter_widget_configure_right_unit)) },
          supportingContent = {
            Text(
              stringResource(
                unitTo?.displayName ?: Res.string.converter_widget_configure_not_selected
              )
            )
          },
        )
      }
    }
  }
}

internal data class NewUnitPair(val from: BasicUnit? = null, val to: BasicUnit? = null)

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class ConverterWidgetConfigureCreateNewViewModel(private val unitsRepo: UnitsRepository) :
  ViewModel() {
  internal val units = MutableStateFlow(NewUnitPair())

  internal fun selectUnitFromById(id: String) {
    val unitFrom = unitsRepo.getById(id)
    units.update { NewUnitPair(unitFrom, it.to?.takeIf { to -> to.group == unitFrom.group }) }
  }

  internal fun selectUnitToById(id: String) {
    val unitTo = unitsRepo.getById(id)
    units.update { if (unitTo.group == it.from?.group) it.copy(to = unitTo) else it }
  }
}
