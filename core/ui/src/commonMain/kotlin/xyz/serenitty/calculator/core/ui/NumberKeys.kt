/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable

/** Rows with the digits 1 to 9. Zero sits in the bottom row of every keypad. */
val DigitRows =
  listOf(
    listOf(KeypadButton.Key1, KeypadButton.Key2, KeypadButton.Key3),
    listOf(KeypadButton.Key4, KeypadButton.Key5, KeypadButton.Key6),
    listOf(KeypadButton.Key7, KeypadButton.Key8, KeypadButton.Key9),
  )

/** Rows with the digits A to F of number bases above ten. */
val LetterRows =
  listOf(
    listOf(KeypadButton.KeyA, KeypadButton.KeyB, KeypadButton.KeyC),
    listOf(KeypadButton.KeyD, KeypadButton.KeyE, KeypadButton.KeyF),
  )

/** One of [DigitRows] or [LetterRows]. A key works when its digit is below [base]. */
@Composable
fun KeypadFlowScope.NumberKeys(
  rowScope: RowScope,
  keys: List<KeypadButton.KeypadButtonAdd>,
  onAddTokenClick: (String) -> Unit,
  base: Int = HEX_BASE,
) =
  with(rowScope) {
    keys.forEach { key ->
      ButtonLight(key, onAddTokenClick, enabled = key.token.toInt(HEX_BASE) < base)
    }
  }

private const val HEX_BASE = 16
