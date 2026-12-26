/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.programmer

import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.evaluator.fixupUnary
import xyz.serenitty.calculator.core.evaluator.missingClosingBrackets
import xyz.serenitty.calculator.core.evaluator.tokenize

/** Numbers use uppercase, everything else uses lowercase */
internal fun String.tokenizeProgrammer(): List<Token> =
  tokenize(Token.parseableProgrammerTokens, Char::isDigitOrUpperCase) { cursor ->
      val number = substring(cursor).takeWhile(Char::isDigitOrUpperCase)
      Token.Number(number) to number.length
    }
    .fixupUnary()
    .missingClosingBrackets()

private fun Char.isDigitOrUpperCase() = isDigit() || isUpperCase()
