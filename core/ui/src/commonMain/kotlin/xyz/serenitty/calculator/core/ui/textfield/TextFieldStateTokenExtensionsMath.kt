/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import xyz.serenitty.calculator.core.common.Token

object TextFieldStateTokenExtensionsMath : TextFieldStateTokenExtensions {
  override val closeBeforeOperators by lazy {
    listOf(
      Token.Multiply.symbol,
      Token.Divide.symbol,
      Token.Plus.symbol,
      Token.Minus.symbol,
      Token.Power.symbol,
    )
  }
  override val openAfterOperators by lazy {
    closeBeforeOperators + Token.LeftBracket.symbol + Token.MathFunc.allMathSymbolsWithBracket
  }

  override val longTokens = Token.MathFunc.allMathSymbolsWithBracket

  override val binaryOperators =
    setOf(Token.Plus.symbol, Token.Multiply.symbol, Token.Divide.symbol, Token.Power.symbol)
  override val replacedByBinary = binaryOperators + setOf(Token.Minus.symbol, Token.Sqrt.symbol)
}
