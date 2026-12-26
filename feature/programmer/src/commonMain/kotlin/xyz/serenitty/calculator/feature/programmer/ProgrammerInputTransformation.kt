/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.programmer

import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.runtime.Stable
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.ui.textfield.InputTransformationWithReplacement
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsProgrammer

@Stable
internal data class ProgrammerInputTransformation(private val grouping: Token.Formatter) :
  InputTransformationWithReplacement {
  override val legalTokens: List<String> = programmerLegalTokens

  override val replacementMap: Map<String, String> =
    mapOf(
      grouping.symbol to "",
      "-" to Token.Minus.symbol,
      "–" to Token.Minus.symbol,
      "—" to Token.Minus.symbol,
      "/" to Token.Divide.symbol,
      "*" to Token.Multiply.symbol,
      "•" to Token.Multiply.symbol,
    ) + Token.Letter.allSymbols.associateBy { it.lowercase() }

  override val illegalTokens: List<String> = emptyList()

  override fun TextFieldBuffer.transformInput() =
    transformInputWithReplacements(longProgrammerTokens)
}

private val programmerLegalTokens =
  Token.parseableProgrammerTokens.map(Token::symbol) +
    Token.Digit.allSymbols +
    Token.Letter.allSymbols

private val longProgrammerTokens = TextFieldStateTokenExtensionsProgrammer().longTokens
