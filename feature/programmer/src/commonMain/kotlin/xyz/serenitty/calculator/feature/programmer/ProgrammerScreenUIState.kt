/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.programmer

import androidx.compose.foundation.text.input.TextFieldState
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import xyz.serenitty.calculator.core.common.DataUnit
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.model.programmer.ShiftType
import xyz.serenitty.calculator.core.ui.calculators.CalculationResult
import xyz.serenitty.calculator.core.ui.calculators.CalculatorHistoryListItem

internal sealed interface ProgrammerScreenUIState {
  data class Ready(
    val input: TextFieldState,
    val output: CalculationResult,
    val showAcButton: Boolean,
    val formatterSymbols: FormatterSymbols,
    val middleZero: Boolean,
    val dataUnit: DataUnit,
    val base: Int,
    val shiftType: ShiftType,
    val partialHistoryView: Boolean,
    val steppedPartialHistoryView: Boolean,
    val initialPartialHistoryView: Boolean,
    val openHistoryViewButton: Boolean,
    val history: Flow<PagingData<CalculatorHistoryListItem>>,
    val topToBottom: Boolean,
  ) : ProgrammerScreenUIState

  data object Loading : ProgrammerScreenUIState
}
