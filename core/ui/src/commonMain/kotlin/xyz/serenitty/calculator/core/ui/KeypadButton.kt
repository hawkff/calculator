/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Backspace
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Brackets
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Clear
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Colon
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Comma
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Divide
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Dot
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Equal
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.IconPack
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Key0
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Key1
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Key2
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Key3
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Key4
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Key5
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Key6
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Key7
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Key8
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Key9
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.KeyA
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.KeyB
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.KeyC
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.KeyD
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.KeyE
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.KeyF
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.LeftBracket
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Minus
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Multiply
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Plus
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Power
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.RightBracket
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Root

sealed interface KeypadButton {
  val icon: ImageVector
  val description: StringResource?

  @Immutable
  data class KeypadButtonAdd(
    override val icon: ImageVector,
    override val description: StringResource?,
    val token: String,
  ) : KeypadButton

  @Immutable
  data class KeypadButtonSimple(
    override val icon: ImageVector,
    override val description: StringResource?,
  ) : KeypadButton

  companion object {
    val Key0 = KeypadButtonAdd(IconPack.Key0, null, Token.Digit0.symbol)
    val Key1 = KeypadButtonAdd(IconPack.Key1, null, Token.Digit1.symbol)
    val Key2 = KeypadButtonAdd(IconPack.Key2, null, Token.Digit2.symbol)
    val Key3 = KeypadButtonAdd(IconPack.Key3, null, Token.Digit3.symbol)
    val Key4 = KeypadButtonAdd(IconPack.Key4, null, Token.Digit4.symbol)
    val Key5 = KeypadButtonAdd(IconPack.Key5, null, Token.Digit5.symbol)
    val Key6 = KeypadButtonAdd(IconPack.Key6, null, Token.Digit6.symbol)
    val Key7 = KeypadButtonAdd(IconPack.Key7, null, Token.Digit7.symbol)
    val Key8 = KeypadButtonAdd(IconPack.Key8, null, Token.Digit8.symbol)
    val Key9 = KeypadButtonAdd(IconPack.Key9, null, Token.Digit9.symbol)

    val KeyA = KeypadButtonAdd(IconPack.KeyA, null, Token.LetterA.symbol)
    val KeyB = KeypadButtonAdd(IconPack.KeyB, null, Token.LetterB.symbol)
    val KeyC = KeypadButtonAdd(IconPack.KeyC, null, Token.LetterC.symbol)
    val KeyD = KeypadButtonAdd(IconPack.KeyD, null, Token.LetterD.symbol)
    val KeyE = KeypadButtonAdd(IconPack.KeyE, null, Token.LetterE.symbol)
    val KeyF = KeypadButtonAdd(IconPack.KeyF, null, Token.LetterF.symbol)

    val BackspaceKey = KeypadButtonSimple(IconPack.Backspace, Res.string.common_delete)
    val BracketsKey = KeypadButtonSimple(IconPack.Brackets, Res.string.keyboard_brackets)
    val ClearKey = KeypadButtonSimple(IconPack.Clear, Res.string.common_clear)
    val EqualKey = KeypadButtonSimple(IconPack.Equal, Res.string.keyboard_equal)

    val CommaKey = KeypadButtonAdd(IconPack.Comma, Res.string.common_comma, Token.Dot.symbol)
    val ColonKey = KeypadButtonAdd(IconPack.Colon, Res.string.keyboard_colon, Token.Colon.symbol)
    val DotKey = KeypadButtonAdd(IconPack.Dot, Res.string.keyboard_dot, Token.Dot.symbol)
    val DivideKey =
      KeypadButtonAdd(IconPack.Divide, Res.string.keyboard_divide, Token.Divide.symbol)
    val MinusKey = KeypadButtonAdd(IconPack.Minus, Res.string.keyboard_minus, Token.Minus.symbol)
    val MultiplyKey =
      KeypadButtonAdd(IconPack.Multiply, Res.string.keyboard_multiply, Token.Multiply.symbol)
    val LeftBracketKey =
      KeypadButtonAdd(
        IconPack.LeftBracket,
        Res.string.keyboard_left_bracket,
        Token.LeftBracket.symbol,
      )
    val PlusKey = KeypadButtonAdd(IconPack.Plus, Res.string.keyboard_plus, Token.Plus.symbol)
    val PowerKey = KeypadButtonAdd(IconPack.Power, Res.string.keyboard_power, Token.Power.symbol)
    val RootKey = KeypadButtonAdd(IconPack.Root, Res.string.keyboard_root, Token.Sqrt.symbol)
    val RightBracketKey =
      KeypadButtonAdd(
        IconPack.RightBracket,
        Res.string.keyboard_right_bracket,
        Token.RightBracket.symbol,
      )
  }
}
