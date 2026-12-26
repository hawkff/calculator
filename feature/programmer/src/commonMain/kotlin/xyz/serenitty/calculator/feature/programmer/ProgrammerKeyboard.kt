/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.programmer

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import calculator.core.common.generated.resources.*
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.And
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Base
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.IconPack
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Lsh
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Mod
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Nand
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Nor
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Not
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Or
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.RoL
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.RoR
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Rsh
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Shift
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Size
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Xor
import xyz.serenitty.calculator.core.model.programmer.ShiftType
import xyz.serenitty.calculator.core.ui.DigitRows
import xyz.serenitty.calculator.core.ui.KeyboardButtonToken
import xyz.serenitty.calculator.core.ui.KeypadButton
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.BackspaceKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.BracketsKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.ClearKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.DivideKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.EqualKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.Key0
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.LeftBracketKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.MinusKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.MultiplyKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.PlusKey
import xyz.serenitty.calculator.core.ui.KeypadButton.Companion.RightBracketKey
import xyz.serenitty.calculator.core.ui.KeypadFlow
import xyz.serenitty.calculator.core.ui.KeypadFlowScope
import xyz.serenitty.calculator.core.ui.LetterRows
import xyz.serenitty.calculator.core.ui.NumberKeys

// the numbers are the positions of the number rows
@Suppress("MagicNumber")
@Composable
internal fun ProgrammerKeyboard(
  modifier: Modifier,
  showAcButton: Boolean,
  onClearClick: () -> Unit,
  onBracketsClick: () -> Unit,
  onAddTokenClick: (String) -> Unit,
  onDeleteClick: () -> Unit,
  onEqualClick: () -> Unit,
  middleZero: Boolean,
  toggleSize: () -> Unit,
  toggleBase: () -> Unit,
  toggleShiftType: () -> Unit,
  base: Int,
  shiftType: ShiftType,
  topToBottom: Boolean,
) {
  // a low window has the keys of the three top rows beside the digits
  val compact = LocalWindowSize.current.heightSizeClass < WindowHeightSizeClass.Medium
  val numberRows = (DigitRows + LetterRows).let { if (topToBottom) it else it.asReversed() }

  KeypadFlow(
    modifier = modifier,
    iconHeight = if (compact) 1f else KeyboardButtonToken.ICON_HEIGHT_TALL,
  ) {
    if (!compact) {
      KeypadRow {
        ButtonTransparent(KeyOr, onAddTokenClick)
        ButtonTransparent(KeyAnd, onAddTokenClick)
        ButtonTransparent(KeyNot, onAddTokenClick)
        ButtonTransparent(KeyMod, onAddTokenClick)
      }

      KeypadRow {
        ButtonTransparent(KeyNor, onAddTokenClick)
        ButtonTransparent(KeyNand, onAddTokenClick)
        ButtonTransparent(KeyXor, onAddTokenClick)
        ButtonTransparent(KeySize, toggleSize)
      }

      KeypadRow {
        BracketKeys(this, showAcButton, onClearClick, onBracketsClick, onAddTokenClick)
        ShiftKeys(this, shiftType, onAddTokenClick)
      }
    }

    NumberRow(KeyNot.takeIf { compact }, numberRows[0], onAddTokenClick, base) {
      if (compact) BracketKeys(this, showAcButton, onClearClick, onBracketsClick, onAddTokenClick)
      else ButtonFilled(KeyShiftType, toggleShiftType)
    }

    NumberRow(KeyNand.takeIf { compact }, numberRows[1], onAddTokenClick, base) {
      if (compact) {
        ButtonFilled(KeyMod, onAddTokenClick)
        ButtonFilled(KeySize, toggleSize)
      } else {
        ButtonFilled(DivideKey, onAddTokenClick)
      }
    }

    NumberRow(KeyAnd.takeIf { compact }, numberRows[2], onAddTokenClick, base) {
      if (compact) ShiftKeys(this, shiftType, onAddTokenClick)
      else ButtonFilled(MultiplyKey, onAddTokenClick)
    }

    NumberRow(KeyNor.takeIf { compact }, numberRows[3], onAddTokenClick, base) {
      if (compact) {
        ButtonFilled(MultiplyKey, onAddTokenClick)
        ButtonFilled(KeyShiftType, toggleShiftType)
      } else {
        ButtonFilled(MinusKey, onAddTokenClick)
      }
    }

    NumberRow(KeyXor.takeIf { compact }, numberRows[4], onAddTokenClick, base) {
      if (compact) {
        ButtonFilled(MinusKey, onAddTokenClick)
        ButtonFilled(DivideKey, onAddTokenClick)
      } else {
        ButtonFilled(PlusKey, onAddTokenClick)
      }
    }

    KeypadRow {
      if (compact) ButtonTransparent(KeyOr, onAddTokenClick)
      if (middleZero) {
        ButtonLight(KeyBaseSwitch, null, toggleBase)
        ButtonLight(Key0, onAddTokenClick)
      } else {
        ButtonLight(Key0, onAddTokenClick)
        ButtonLight(KeyBaseSwitch, null, toggleBase)
      }
      ButtonLight(BackspaceKey, onClearClick, onDeleteClick)
      if (compact) ButtonFilled(PlusKey, onAddTokenClick)
      ButtonFilledPrimary(EqualKey, onEqualClick)
    }
  }
}

/** Three digits, with [startKey] in front of them and [endKeys] after them. */
@Composable
private fun KeypadFlowScope.NumberRow(
  startKey: KeypadButton.KeypadButtonAdd?,
  keys: List<KeypadButton.KeypadButtonAdd>,
  onAddTokenClick: (String) -> Unit,
  base: Int,
  endKeys: @Composable RowScope.() -> Unit,
) = KeypadRow {
  if (startKey != null) ButtonTransparent(startKey, onAddTokenClick)
  NumberKeys(this, keys, onAddTokenClick, base)
  endKeys()
}

@Composable
private fun KeypadFlowScope.BracketKeys(
  rowScope: RowScope,
  showAcButton: Boolean,
  onClearClick: () -> Unit,
  onBracketsClick: () -> Unit,
  onAddTokenClick: (String) -> Unit,
) =
  with(rowScope) {
    if (showAcButton) {
      ButtonFilled(ClearKey, onClearClick)
      ButtonFilled(BracketsKey, onBracketsClick)
    } else {
      ButtonFilled(LeftBracketKey, onAddTokenClick)
      ButtonFilled(RightBracketKey, onAddTokenClick)
    }
  }

@Composable
private fun KeypadFlowScope.ShiftKeys(
  rowScope: RowScope,
  shiftType: ShiftType,
  onAddTokenClick: (String) -> Unit,
) =
  with(rowScope) {
    val rotates = shiftType == ShiftType.ROTATE
    ButtonFilled(if (rotates) KeyRoL else KeyLsh, onAddTokenClick)
    ButtonFilled(if (rotates) KeyRoR else KeyRsh, onAddTokenClick)
  }

private val KeyOr = KeypadButton.KeypadButtonAdd(IconPack.Or, null, Token.Or.symbol)
private val KeyAnd = KeypadButton.KeypadButtonAdd(IconPack.And, null, Token.And.symbol)
private val KeyNot = KeypadButton.KeypadButtonAdd(IconPack.Not, null, Token.Not.symbol)
private val KeyNand = KeypadButton.KeypadButtonAdd(IconPack.Nand, null, Token.Nand.symbol)
private val KeyNor = KeypadButton.KeypadButtonAdd(IconPack.Nor, null, Token.Nor.symbol)
private val KeyXor = KeypadButton.KeypadButtonAdd(IconPack.Xor, null, Token.Xor.symbol)
private val KeyMod = KeypadButton.KeypadButtonAdd(IconPack.Mod, null, Token.Mod.symbol)
private val KeyLsh = KeypadButton.KeypadButtonAdd(IconPack.Lsh, null, Token.Lsh.symbol)
private val KeyRsh = KeypadButton.KeypadButtonAdd(IconPack.Rsh, null, Token.Rsh.symbol)
private val KeyRoL = KeypadButton.KeypadButtonAdd(IconPack.RoL, null, Token.RoL.symbol)
private val KeyRoR = KeypadButton.KeypadButtonAdd(IconPack.RoR, null, Token.RoR.symbol)
private val KeyBaseSwitch = KeypadButton.KeypadButtonSimple(IconPack.Base, Res.string.keyboard_base)
private val KeyShiftType =
  KeypadButton.KeypadButtonSimple(IconPack.Shift, Res.string.keyboard_shift_type)
private val KeySize = KeypadButton.KeypadButtonSimple(IconPack.Size, Res.string.keyboard_size)
