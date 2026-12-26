/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.SearchOff
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes

@Composable
fun SearchPlaceholder(
  modifier: Modifier = Modifier,
  supportText: String,
  buttonLabel: String? = null,
  onButtonClick: () -> Unit = {},
) {
  Column(
    // a landscape screen with an open keyboard is too short for all of it
    modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(Sizes.large),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(Sizes.large),
  ) {
    Icon(Symbols.SearchOff, contentDescription = null, modifier = Modifier.size(48.dp))
    Text(
      text = stringResource(Res.string.common_no_results),
      textAlign = TextAlign.Center,
      style = MaterialTheme.typography.bodyLarge,
    )
    Text(
      text = supportText,
      textAlign = TextAlign.Center,
      style = MaterialTheme.typography.bodySmall,
    )
    if (buttonLabel != null) {
      OutlinedButton(
        onClick = onButtonClick,
        shapes = ButtonDefaults.shapes(),
        contentPadding = ButtonDefaults.SmallContentPadding,
      ) {
        Text(buttonLabel)
      }
    }
  }
}
