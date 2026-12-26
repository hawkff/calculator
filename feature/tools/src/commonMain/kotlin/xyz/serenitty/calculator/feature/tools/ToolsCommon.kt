/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.OutputFormat
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.DrawerButton
import xyz.serenitty.calculator.core.ui.ScaffoldWithTopBar
import xyz.serenitty.calculator.core.ui.textfield.formatExpression

@Composable
internal fun ToolScaffold(
  title: String,
  openDrawer: () -> Unit,
  content: @Composable ColumnScope.() -> Unit,
) {
  ScaffoldWithTopBar(title = { Text(title) }, navigationIcon = { DrawerButton(openDrawer) }) {
    paddingValues ->
    Column(
      modifier =
        Modifier.verticalScroll(rememberScrollState())
          .padding(paddingValues)
          .consumeWindowInsets(paddingValues)
          .padding(Sizes.large)
          .fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(Sizes.large),
      content = content,
    )
  }
}

/** One result: a large value with a label under it. */
@Composable
internal fun ResultBlock(value: String, label: String) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.extraLarge)
        .background(MaterialTheme.colorScheme.secondaryContainer)
        .semantics(mergeDescendants = true) {}
        .padding(Sizes.large)
  ) {
    Text(
      text = value,
      style = MaterialTheme.typography.displaySmall,
      color = MaterialTheme.colorScheme.onSecondaryContainer,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSecondaryContainer,
    )
  }
}

/** Null while the text isn't a number yet: empty, a lone dot or more than one dot. */
internal fun TextFieldState.toNumber(): KBigDecimal? = text.toString().toBigDecimalOrNull()

internal fun KBigDecimal.format(prefs: FormatterPreferences): String =
  toFormattedString(prefs.digitsPrecision, OutputFormat.PLAIN)
    .formatExpression(prefs.formatterSymbols)
