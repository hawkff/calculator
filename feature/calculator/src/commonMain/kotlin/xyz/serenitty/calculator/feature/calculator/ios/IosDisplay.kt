/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */
package xyz.serenitty.calculator.feature.calculator.ios

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.calculators.CalculationResult
import xyz.serenitty.calculator.core.ui.calculators.HistoryHandle
import xyz.serenitty.calculator.core.ui.calculators.errorMessage
import xyz.serenitty.calculator.core.ui.textfield.ExpressionTextField
import xyz.serenitty.calculator.core.ui.textfield.SimpleTextField
import xyz.serenitty.calculator.core.ui.textfield.formatExpression

/**
 * Display laid out like the iOS calculator. The number being typed sits right above the keys. The
 * smaller gray line over it shows the result so far and, after equal, what was calculated.
 *
 * @param expression What the last equal calculated, empty while typing.
 * @param indicator Memory and angle marks for the top corner.
 * @param onHandleClick Opens the history for a screen reader, which can't drag the handle. Null
 *   without a handle.
 */
@Composable
internal fun IosDisplay(
  modifier: Modifier,
  formatterSymbols: FormatterSymbols,
  state: TextFieldState,
  output: CalculationResult,
  expression: String,
  indicator: String,
  onHandleClick: (() -> Unit)?,
  onEnter: () -> Unit,
  onHardwareInput: (TextFieldBuffer) -> Unit,
) {
  Box(
    modifier
      .semantics { testTag = "inputBox" }
      .background(MaterialTheme.colorScheme.surfaceVariant, DisplayShape)
  ) {
    if (indicator.isNotEmpty()) {
      Text(
        text = indicator,
        modifier =
          Modifier.align(Alignment.TopStart)
            .padding(horizontal = Sizes.large, vertical = Sizes.small),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Column(
      modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      SecondaryLine(output, expression, formatterSymbols)
      ExpressionTextField(
        modifier = Modifier.fillMaxWidth().height(NUMBER_HEIGHT).padding(horizontal = Sizes.large),
        state = state,
        minRatio = NUMBER_MIN_RATIO,
        formatterSymbols = formatterSymbols,
        textColor = MaterialTheme.colorScheme.onSurface,
        placeholder = Token.Digit0.symbol,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        onKeyboardAction =
          KeyboardActionHandler {
            onEnter()
            it()
          },
        onHardwareInput = onHardwareInput,
      )
      if (onHandleClick != null) {
        val description = stringResource(Res.string.settings_history_view)
        HistoryHandle(
          Modifier.semantics {
            contentDescription = description
            role = Role.Button
            onClick {
              onHandleClick()
              true
            }
          }
        )
      }
    }
  }
}

/** Read-only, so its text can be selected and copied like the number under it. */
@Composable
private fun SecondaryLine(
  output: CalculationResult,
  expression: String,
  formatterSymbols: FormatterSymbols,
) {
  val modifier = Modifier.fillMaxWidth().height(SECONDARY_HEIGHT).padding(horizontal = Sizes.large)
  val gray = MaterialTheme.colorScheme.onSurfaceVariant
  // the result so far while typing. After equal: the answer as a fraction, when it has one
  val result = (output as? CalculationResult.Success)?.text.orEmpty()
  val error = output.errorMessage?.let { stringResource(it) }
  when {
    error != null ->
      PlainLine(
        // read out, the focus of a screen reader stays on the equal key
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        text = error,
        color = MaterialTheme.colorScheme.error,
      )
    expression.isNotEmpty() && result.isNotEmpty() ->
      PlainLine(
        modifier = modifier,
        text =
          expression.formatExpression(formatterSymbols) +
            " = " +
            result.formatExpression(formatterSymbols),
        color = gray,
      )
    expression.isEmpty() && result.isEmpty() -> Spacer(modifier)
    else ->
      ExpressionTextField(
        modifier = modifier,
        state = remember(result, expression) { TextFieldState(result.ifEmpty { expression }) },
        minRatio = SECONDARY_MIN_RATIO,
        textColor = gray,
        formatterSymbols = formatterSymbols,
        readOnly = true,
      )
  }
}

/** Text shown as it is, without the formatting of an expression. */
@Composable
private fun PlainLine(modifier: Modifier, text: String, color: Color) =
  SimpleTextField(
    modifier = modifier,
    state = remember(text) { TextFieldState(text) },
    minRatio = SECONDARY_MIN_RATIO,
    textColor = color,
    readOnly = true,
  )

/** Room for the marks, both lines and the handle. */
internal val IosDisplayMinHeight = 160.dp

private val DisplayShape =
  RoundedCornerShape(bottomStart = Sizes.extraLarge, bottomEnd = Sizes.extraLarge)
private val NUMBER_HEIGHT = 76.dp
private val SECONDARY_HEIGHT = 34.dp
private const val NUMBER_MIN_RATIO = 0.4f
private const val SECONDARY_MIN_RATIO = 0.5f
