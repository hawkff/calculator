/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.data.converter.ConverterResult
import xyz.serenitty.calculator.core.data.converter.UnitSearchResultItem
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.SearchBar
import xyz.serenitty.calculator.core.ui.textfield.formatExpression
import xyz.serenitty.calculator.feature.converter.components.FavoritesButton
import xyz.serenitty.calculator.feature.converter.components.UnitGroupFilter
import xyz.serenitty.calculator.feature.converter.components.UnitsList

@Composable
internal fun UnitSelectorRoute(
  viewModel: UnitSelectorViewModel,
  updateUnit: (String) -> Unit,
  navigateUp: () -> Unit,
  navigateToUnitGroups: () -> Unit,
) {
  LaunchedEffect(Unit) { viewModel.observeSearchFilters() }

  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value ?: return EmptyScreen()
  val converterPrefs = uiState.converterPrefs
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    topBar = {
      Column(Modifier.background(MaterialTheme.colorScheme.surfaceContainer)) {
        SearchBar(
          state = uiState.query,
          navigateUp = navigateUp,
          trailingIcon = {
            FavoritesButton(converterPrefs.favoritesOnly) {
              viewModel.updateShowFavoritesOnly(!converterPrefs.favoritesOnly)
            }
          },
          scrollBehavior = scrollBehavior,
        )

        if (uiState.showGroupFilter) {
          UnitGroupFilter(
            modifier =
              Modifier.padding(start = Sizes.small, end = Sizes.small, bottom = Sizes.extraSmall)
                .fillMaxWidth(),
            chosenUnitGroup = uiState.selectedUnitGroup,
            items = converterPrefs.shownUnitGroups,
            selectAction = viewModel::updateSelectedUnitGroup,
            navigateToSettingsAction = navigateToUnitGroups,
            showIcons = converterPrefs.showIcons,
          )
        }
      }
    },
  ) { paddingValues ->
    UnitsList(
      modifier = Modifier.consumeWindowInsets(paddingValues),
      searchState = uiState.searchState,
      navigateToUnitGroups = navigateToUnitGroups,
      selectedUnitId = uiState.selectedUnitId,
      supportLabel = { item ->
        val shortName = stringResource(item.basicUnit.shortName)
        remember(item, shortName, uiState.formatterPrefs) {
          item.supportLabel(shortName, uiState.formatterPrefs)
        }
      },
      onClick = {
        uiState.query.clearText()
        updateUnit(it.basicUnit.id)
        navigateUp()
      },
      favoriteUnit = { viewModel.favoriteUnit(it) },
      contentPadding = paddingValues,
    )
  }
}

/** Short name of the unit, after the converted value when there is one. */
private fun UnitSearchResultItem.supportLabel(
  shortName: String,
  formatterPrefs: FormatterPreferences,
): String =
  when (val conversion = this.conversion) {
    is ConverterResult.Default -> {
      val value =
        conversion.value
          .toFormattedString(formatterPrefs.digitsPrecision, formatterPrefs.outputFormat)
          .formatExpression(formatterPrefs.formatterSymbols)
      "$value $shortName"
    }
    // letters look like in the result of the converter
    is ConverterResult.NumberBase -> "${conversion.value.uppercase()} $shortName"
    else -> shortName
  }
