/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

internal sealed class TokenizerException(message: String) : Exception(message) {
  class TooManyFractionSymbols : TokenizerException("Number has multiple commas in it")

  class BadScientificNotation : TokenizerException("Expected plus or minus symbol after \"E\"")
}
