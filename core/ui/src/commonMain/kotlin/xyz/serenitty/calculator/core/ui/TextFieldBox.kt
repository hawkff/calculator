/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes

@Composable
fun TextFieldBox(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(Sizes.extraSmall),
    content = content,
  )
}

@Suppress("UnusedReceiverParameter")
@Composable
fun ColumnScope.TextFieldRow(
  modifier: Modifier = Modifier,
  content: @Composable RowScope.() -> Unit,
) {
  Row(
    modifier = modifier.fillMaxWidth().heightIn(60.dp), // 56 + 4 for text field without labels
    horizontalArrangement = Arrangement.spacedBy(Sizes.small),
    verticalAlignment = Alignment.Bottom,
  ) {
    content()
  }
}
