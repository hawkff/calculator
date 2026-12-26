/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import xyz.serenitty.calculator.core.common.FormatterSymbols

/** Removes grouping symbols from expressions copied to the [systemClipboard]. */
internal expect fun createExpressionClipboard(
  formatterSymbols: FormatterSymbols,
  systemClipboard: Clipboard,
): Clipboard

@Composable
internal fun rememberExpressionClipboard(formatterSymbols: FormatterSymbols): Clipboard {
  val systemClipboard = LocalClipboard.current
  return remember(formatterSymbols, systemClipboard) {
    createExpressionClipboard(formatterSymbols, systemClipboard)
  }
}
