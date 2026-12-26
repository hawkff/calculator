/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Close
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols

/** Outlined field for one number up to [maxValue], grouped with [formatterSymbols]. */
@Composable
fun NumberField(
  modifier: Modifier,
  state: TextFieldState,
  label: String,
  formatterSymbols: FormatterSymbols,
  maxValue: Double = MAX_INPUT,
  allowFraction: Boolean = true,
  imeAction: ImeAction = ImeAction.Next,
) {
  OutlinedTextField(
    state = state,
    modifier = modifier,
    label = { AnimatedContent(label, label = "Text field label") { Text(it) } },
    // no slot while empty, otherwise its space makes long labels wrap
    trailingIcon =
      if (state.text.isBlank()) null
      else {
        {
          IconButton(onClick = state::clearText, shapes = IconButtonDefaults.shapes()) {
            Icon(Symbols.Close, stringResource(Res.string.common_clear_input_description))
          }
        }
      },
    inputTransformation = UnexpectedDigitsInputTransformation(maxValue, allowFraction),
    outputTransformation = ExpressionOutputTransformation(formatterSymbols),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
    lineLimits = TextFieldLineLimits.SingleLine,
    shape = MaterialTheme.shapes.large,
  )
}

private const val MAX_INPUT = 999_999_999_999.0
