/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import xyz.serenitty.calculator.core.common.Token

class TextFieldStateTokenExtensionsProgrammer : TextFieldStateTokenExtensions {
  override val openAfterOperators by lazy { closeBeforeOperators + Token.LeftBracket.symbol }

  override val longTokens: List<String> by lazy {
    listOf(
      Token.Nand.symbol,
      Token.Xor.symbol,
      Token.And.symbol,
      Token.Not.symbol,
      Token.Nor.symbol,
      Token.Lsh.symbol,
      Token.Rsh.symbol,
      Token.RoL.symbol,
      Token.RoR.symbol,
      Token.Mod.symbol,
      Token.Or.symbol,
    )
  }

  override val closeBeforeOperators: List<String> by lazy {
    longTokens +
      listOf(Token.Plus.symbol, Token.Minus.symbol, Token.Multiply.symbol, Token.Divide.symbol)
  }

  override val binaryOperators =
    setOf(Token.Plus.symbol, Token.Multiply.symbol, Token.Divide.symbol)
  override val replacedByBinary = binaryOperators + Token.Minus.symbol
}
