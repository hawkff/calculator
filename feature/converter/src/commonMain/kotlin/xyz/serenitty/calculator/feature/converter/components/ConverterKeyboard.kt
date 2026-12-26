/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter.components

import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.datastore.KeypadPreferences
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.ui.DigitRows
import xyz.serenitty.calculator.core.ui.KeyboardButtonToken
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.BackspaceKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.BracketsKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.ClearKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.ColonKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.DivideKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.Key0
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.LeftBracketKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.MinusKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.MultiplyKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.PlusKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.PowerKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.RightBracketKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.RootKey
import xyz.serenitty.calculator.core.ui.KeypadFlow
import xyz.serenitty.calculator.core.ui.LetterRows
import xyz.serenitty.calculator.core.ui.NumberKeys
import xyz.serenitty.calculator.core.ui.ZeroFractionalBackspace
import xyz.serenitty.calculator.core.ui.keySpanWeight

@Composable
internal fun DefaultKeyboard(
  onAddTokenClick: (String) -> Unit,
  onClearClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onBracketsClick: () -> Unit,
  fractional: Token.Formatter,
  keypadPrefs: KeypadPreferences,
  colonKey: Boolean,
) {
  val digitRows = digitRows(keypadPrefs.topToBottom)

  KeypadFlow(Modifier, keyIconHeight()) {
    KeypadRow {
      if (keypadPrefs.acButton) {
        ButtonFilled(ClearKey, onClearClick)
        ButtonFilled(BracketsKey, onBracketsClick)
      } else {
        ButtonFilled(LeftBracketKey, onAddTokenClick)
        ButtonFilled(RightBracketKey, onAddTokenClick)
      }
      ButtonFilled(PowerKey, onAddTokenClick)
      // h:m input for time units
      ButtonFilled(if (colonKey) ColonKey else RootKey, onAddTokenClick)
    }

    KeypadRow {
      NumberKeys(this, digitRows[0], onAddTokenClick)
      ButtonFilled(DivideKey, onAddTokenClick)
    }

    KeypadRow {
      NumberKeys(this, digitRows[1], onAddTokenClick)
      ButtonFilled(MultiplyKey, onAddTokenClick)
    }

    KeypadRow {
      NumberKeys(this, digitRows[2], onAddTokenClick)
      ButtonFilled(MinusKey, onAddTokenClick)
    }

    KeypadRow {
      ZeroFractionalBackspace(
        rowScope = this,
        fractional = fractional,
        middleZero = keypadPrefs.middleZero,
        swapFractionalBackspace = keypadPrefs.swapFractionalBackspace,
        onAddTokenClick = onAddTokenClick,
        onClearClick = onClearClick,
        onDeleteClick = onDeleteClick,
      )
      ButtonFilled(PlusKey, onAddTokenClick)
    }
  }
}

@Composable
internal fun NumberBaseKeyboard(
  onAddTokenClick: (String) -> Unit,
  onClearClick: () -> Unit,
  onDeleteClick: () -> Unit,
  topToBottom: Boolean,
  base: Int,
) {
  KeypadFlow(Modifier, keyIconHeight()) {
    (LetterRows + digitRows(topToBottom)).forEach { keys ->
      KeypadRow { NumberKeys(this, keys, onAddTokenClick, base) }
    }

    KeypadRow {
      ButtonLight(Key0, onAddTokenClick)
      ButtonLight(
        BackspaceKey,
        onClearClick,
        onDeleteClick,
        weight = keySpanWeight(span = 2, columns = 3),
      )
    }
  }
}

private fun digitRows(topToBottom: Boolean) = if (topToBottom) DigitRows else DigitRows.asReversed()

@Composable
private fun keyIconHeight(): Float =
  if (LocalWindowSize.current.heightSizeClass < WindowHeightSizeClass.Medium)
    KeyboardButtonToken.ICON_HEIGHT_SHORT
  else KeyboardButtonToken.ICON_HEIGHT_TALL
