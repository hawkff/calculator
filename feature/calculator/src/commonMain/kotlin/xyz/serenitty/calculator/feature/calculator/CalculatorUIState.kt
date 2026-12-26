/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator

import androidx.compose.foundation.text.input.TextFieldState
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.ui.calculators.CalculationResult
import xyz.serenitty.calculator.core.ui.calculators.CalculatorHistoryListItem

internal sealed interface CalculatorUIState {
  data object Loading : CalculatorUIState

  data class Ready(
    val input: TextFieldState,
    val output: CalculationResult,
    val radianMode: Boolean,
    val formatterSymbols: FormatterSymbols,
    val history: Flow<PagingData<CalculatorHistoryListItem>>,
    val additionalButtons: Boolean,
    val inverseMode: Boolean,
    val partialHistoryView: Boolean,
    val steppedPartialHistoryView: Boolean,
    val initialPartialHistoryView: Boolean,
    val openHistoryViewButton: Boolean,
    /** Memory keys hold a value. */
    val memory: Boolean = false,
    /** The input shows the result of the last equal, or the expression of a failed one. */
    val equalClicked: Boolean = false,
    /** What the last equal calculated, empty unless [equalClicked]. */
    val expression: String = "",
  ) : CalculatorUIState
}
