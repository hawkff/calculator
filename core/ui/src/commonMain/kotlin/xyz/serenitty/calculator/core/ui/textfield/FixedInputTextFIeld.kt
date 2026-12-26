/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.TextStyle
import xyz.serenitty.calculator.core.common.FormatterSymbols

@Composable
fun FixedExpressionInputTextField(
  modifier: Modifier = Modifier,
  value: String,
  formatterSymbols: FormatterSymbols,
  textStyle: TextStyle,
  onClick: () -> Unit,
) {
  val text = remember(value, formatterSymbols) { value.formatExpression(formatterSymbols) }
  CompositionLocalProvider(LocalClipboard provides rememberExpressionClipboard(formatterSymbols)) {
    SelectionContainer(
      modifier =
        Modifier.horizontalScroll(rememberScrollState()) // Must be first
          .clickable(onClick = onClick)
          .then(modifier)
    ) {
      Text(modifier = Modifier.fillMaxWidth(), text = text, style = textStyle)
    }
  }
}
