/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter

import androidx.compose.foundation.text.input.TextFieldState
import xyz.serenitty.calculator.core.data.converter.UnitSearchResultItem
import xyz.serenitty.calculator.core.datastore.ConverterPreferences
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.model.converter.UnitGroup

internal data class UnitSelectorUIState(
  val query: TextFieldState,
  val selectedUnitId: String,
  val searchState: UnitSearchState,
  /** The unit to convert to stays in the group of the first one, so it has no group filter. */
  val showGroupFilter: Boolean,
  val selectedUnitGroup: UnitGroup?,
  val converterPrefs: ConverterPreferences,
  val formatterPrefs: FormatterPreferences,
)

internal data class UnitSearchState(
  val units: Map<UnitGroup, List<UnitSearchResultItem>>,
  val isLoading: Boolean,
)
