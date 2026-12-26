/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.delete
import androidx.compose.runtime.Stable
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.trimZeros

/**
 * - Removes formatter symbol (for evaluator)
 * - Replaces ugly tokens with appropriate versions (for evaluator)
 * - Allows only legal tokens
 * - Fixes cursor position
 *
 * This will always convert into parseable expression, where fractional part is separated by dot, no
 * grouping symbols.
 *
 * 123456.789 is parseable by evaluator
 */
@Stable
data class ExpressionInputTransformation(private val formatterSymbols: FormatterSymbols) :
  InputTransformationWithReplacement {
  override fun TextFieldBuffer.transformInput() {
    fixInsertedSeparators(formatterSymbols.fractional.symbol)
    transformInputWithReplacements(longTokens = Token.MathFunc.allMathSymbolsWithBracket)
  }

  override val legalTokens = expressionLegalTokens

  override val replacementMap =
    inverseFunctionNames +
      mapOf(
        formatterSymbols.fractional.symbol to Token.Dot.symbol,
        "-" to Token.Minus.symbol,
        "–" to Token.Minus.symbol,
        "—" to Token.Minus.symbol,
        "/" to Token.Divide.symbol,
        "*" to Token.Multiply.symbol,
        "•" to Token.Multiply.symbol,
      )

  override val illegalTokens: List<String> = listOf(formatterSymbols.grouping.symbol)
}

private val expressionLegalTokens =
  Token.MathFunc.allMathSymbolsWithBracket +
    Token.digitsWithDotSymbols +
    listOf(
        Token.Minus,
        Token.Divide,
        Token.Multiply,
        Token.Plus,
        Token.LeftBracket,
        Token.RightBracket,
        Token.Power,
        Token.Factorial,
        Token.Modulo,
        Token.Percent,
        Token.Sqrt,
        Token.Pi,
        Token.E,
        Token.EngineeringE,
        Token.Colon,
      )
      .map { it.symbol }

/** Names of inverse functions: arcsin(, arsin( and asin( are all sin⁻¹( */
private val inverseFunctionNames: Map<String, String> = buildMap {
  listOf<Pair<Token, Token>>(
      Token.Sin.WithBracket to Token.ArSin.WithBracket,
      Token.Cos.WithBracket to Token.ArCos.WithBracket,
      Token.Tan.WithBracket to Token.ArTan.WithBracket,
      Token.Sinh.WithBracket to Token.ArSinh.WithBracket,
      Token.Cosh.WithBracket to Token.ArCosh.WithBracket,
      Token.Tanh.WithBracket to Token.ArTanh.WithBracket,
    )
    .forEach { (function, inverse) ->
      listOf("arc", "ar", "a").forEach { put(it + function.symbol, inverse.symbol) }
    }
  put("actan(", Token.ArTan.WithBracket.symbol)
}

private val numberWithSeparators = Regex("[0-9.,]+")

/**
 * A number inserted at once can use the separators of another format. With both of them in it, like
 * 1,234.56 or 1.234,56, the last one is the decimal separator and gets replaced with [fractional].
 */
@OptIn(ExperimentalFoundationApi::class)
private fun TextFieldBuffer.fixInsertedSeparators(fractional: String) {
  // from the end, so the positions in front stay valid
  List(changes.changeCount) { changes.getRange(it) }
    .asReversed()
    .forEach { range ->
      val inserted = asCharSequence().substring(range.min, range.max)
      numberWithSeparators.findAll(inserted).toList().asReversed().forEach { match ->
        val number = match.value
        if ('.' !in number || ',' !in number) return@forEach
        val decimal = number.lastIndexOfAny(charArrayOf('.', ','))
        val fixed =
          number.take(decimal).filter(Char::isDigit) + fractional + number.drop(decimal + 1)
        val start = range.min + match.range.first
        replace(start, start + number.length, fixed)
      }
    }
}

/**
 * - Allow only [Token.Digit] and [Token.Letter]. No fractional symbols
 * - Replaces lowercase letters with uppercase
 *
 * @see TextFieldBuffer.transformInputWithReplacements
 */
@Stable
data object NumberBaseInputTransformation : InputTransformationWithReplacement {
  override fun TextFieldBuffer.transformInput() =
    transformInputWithReplacements(longTokens = emptyList())

  override val legalTokens = Token.Digit.allSymbols + Token.Letter.allSymbols

  override val replacementMap = Token.Letter.allSymbols.associateBy { it.lowercase() }
}

/**
 * - Allow any digit
 * - Allow using any fractional symbol as input ([Token.Comma.symbol] and [Token.Period.symbol]),
 *   but only if [allowFraction] is True
 * - Limit using [maxValue]
 */
@Stable
data class UnexpectedDigitsInputTransformation(
  private val maxValue: Double,
  private val allowFraction: Boolean,
) : InputTransformation {
  override fun TextFieldBuffer.transformInput() {
    if (length == 0) return
    var cursor = 0
    // a number has one decimal separator at most
    var hasFraction = false
    while (cursor < length) {
      val char = charAt(cursor).toString()

      val legalToken =
        when (char) {
          in Token.Digit.allSymbols -> true
          Token.Period.symbol,
          Token.Comma.symbol -> {
            val legal = allowFraction && !hasFraction
            if (legal) {
              // both separators are typed as a period
              replace(cursor, cursor + 1, Token.Period.symbol)
              hasFraction = true
            }
            legal
          }
          else -> false
        }

      if (legalToken) {
        cursor++
      } else {
        delete(cursor, cursor + 1)
      }
    }

    val value = this.toString().toDoubleOrNull() ?: return
    if (value > maxValue) {
      val maxValueBD = KBigDecimal(maxValue)
      replace(0, length, maxValueBD.trimZeros().toPlainString())
    }
  }
}

interface InputTransformationWithReplacement : InputTransformation {
  /** Allowed tokens. Order matters, longest first. */
  val legalTokens: List<String>
  /** Ugly tokens and their replacements. Order matters, prefer longest first. */
  val replacementMap: Map<String, String>
  /** Tokens to remove before processing anything */
  val illegalTokens: List<String>
    get() = emptyList()

  /** @param longTokens Tokens that are longer than one character */
  fun TextFieldBuffer.transformInputWithReplacements(longTokens: List<String>) {
    if (length == 0) return

    val isTextChanged = this.toString() != originalText.toString()
    if (isTextChanged) {
      var cursor = 0
      while (cursor < length) {
        val remove = tokenAt(cursor, illegalTokens)
        if (remove != null) {
          delete(cursor, cursor + remove.length)
          continue
        }

        // a token that is not legal can still have a legal replacement
        val matched = tokenAt(cursor, legalTokens) ?: replaceTokenAt(cursor, replacementMap)
        if (matched == null) {
          delete(cursor, cursor + 1)
        } else {
          cursor += matched.length
        }
      }
    }

    selection = fixTextRange(longTokens)
  }
}

private fun TextFieldBuffer.tokenAt(cursor: Int, tokens: Collection<String>): String? =
  tokens.firstOrNull { asCharSequence().startsWith(it, cursor) }

private fun TextFieldBuffer.replaceTokenAt(
  cursor: Int,
  replacementMap: Map<String, String>,
): String? {
  val ugly = tokenAt(cursor, replacementMap.keys) ?: return null
  val replacement = replacementMap.getValue(ugly)
  replace(cursor, cursor + ugly.length, replacement)
  return replacement
}
