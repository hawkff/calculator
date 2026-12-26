/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.programmer

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import xyz.serenitty.calculator.core.designsystem.theme.LocalNumberTypography
import xyz.serenitty.calculator.core.ui.calculators.CalculatorTextBoxDefaults
import xyz.serenitty.calculator.core.ui.calculators.TextBox
import xyz.serenitty.calculator.core.ui.textfield.AutoSizeTextField

@Composable
internal fun TextFieldsBox(
  modifier: Modifier,
  uiState: ProgrammerScreenUIState.Ready,
  showHandle: Boolean,
) {
  val formatterSymbols = uiState.formatterSymbols
  val inputTransformation =
    remember(formatterSymbols.grouping) { ProgrammerInputTransformation(formatterSymbols.grouping) }

  TextBox(
    modifier = modifier,
    formatterSymbols = formatterSymbols,
    input = {
      AutoSizeTextField(
        state = uiState.input,
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        inputTransformation = inputTransformation,
        textStyle =
          LocalNumberTypography.current.displayLarge.copy(MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
        minRatio = CalculatorTextBoxDefaults.INPUT_TEXT_FIELD_MIN_RATIO,
      )
    },
    output = uiState.output,
    showHandle = showHandle,
  )
}
