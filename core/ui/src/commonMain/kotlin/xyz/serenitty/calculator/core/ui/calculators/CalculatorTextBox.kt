/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.calculators

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.textfield.ExpressionTextField
import xyz.serenitty.calculator.core.ui.textfield.SimpleTextField

sealed interface CalculationResult {
  data class Success(val text: String) : CalculationResult

  data object Empty : CalculationResult

  data object DivideByZeroError : CalculationResult

  data object Error : CalculationResult
}

/** What to show for an error, null for any other result. */
val CalculationResult.errorMessage: StringResource?
  get() =
    when (this) {
      CalculationResult.DivideByZeroError -> Res.string.calculator_divide_by_zero_error
      CalculationResult.Error -> Res.string.common_error
      CalculationResult.Empty,
      is CalculationResult.Success -> null
    }

@Composable
fun TextBox(
  modifier: Modifier,
  formatterSymbols: FormatterSymbols,
  input: @Composable () -> Unit,
  output: CalculationResult,
  showHandle: Boolean,
) {
  Column(
    modifier =
      modifier
        .semantics { testTag = "inputBox" }
        .background(
          MaterialTheme.colorScheme.surfaceVariant,
          RoundedCornerShape(
            topStartPercent = 0,
            topEndPercent = 0,
            bottomStartPercent = 20,
            bottomEndPercent = 20,
          ),
        )
        .padding(top = Sizes.extraSmall),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      Modifier.weight(CalculatorTextBoxDefaults.INPUT_WEIGHT)
        .fillMaxWidth()
        .padding(horizontal = Sizes.small)
    ) {
      input()
    }
    if (LocalWindowSize.current.heightSizeClass > WindowHeightSizeClass.Compact) {
      CalculationResultTextField(
        modifier =
          Modifier.weight(CalculatorTextBoxDefaults.CALCULATION_WEIGHT)
            .fillMaxWidth()
            .padding(horizontal = Sizes.small),
        output = output,
        formatterSymbols = formatterSymbols,
      )
    }
    if (showHandle) HistoryHandle()
  }
}

/** Marks the edge that pulls the history down. */
@Composable
fun HistoryHandle(modifier: Modifier = Modifier) {
  Box(
    modifier
      .padding(Sizes.small)
      .background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(2.dp))
      .size(24.dp, 4.dp)
  )
}

@Composable
private fun CalculationResultTextField(
  modifier: Modifier,
  output: CalculationResult,
  formatterSymbols: FormatterSymbols,
) {
  val error = output.errorMessage?.let { stringResource(it) }
  when {
    output is CalculationResult.Success ->
      ExpressionTextField(
        modifier = modifier,
        state = remember(output) { TextFieldState(output.text) },
        minRatio = CalculatorTextBoxDefaults.OUTPUT_TEXT_FIELD_MIN_RATIO,
        textColor = MaterialTheme.colorScheme.onSurface,
        formatterSymbols = formatterSymbols,
        readOnly = true,
      )
    error != null ->
      SimpleTextField(
        // read out, the focus of a screen reader stays on the equal key
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        state = remember(error) { TextFieldState(error) },
        minRatio = CalculatorTextBoxDefaults.OUTPUT_TEXT_FIELD_MIN_RATIO,
        textColor = MaterialTheme.colorScheme.error,
        readOnly = true,
      )
    else -> Spacer(modifier)
  }
}

data object CalculatorTextBoxDefaults {
  const val INPUT_WEIGHT = 3f
  const val CALCULATION_WEIGHT = 2f
  const val INPUT_TEXT_FIELD_MIN_RATIO = 0.25f
  const val OUTPUT_TEXT_FIELD_MIN_RATIO = 0.35f
}
