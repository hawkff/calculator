/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.delete
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.TextRange
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import xyz.serenitty.calculator.core.common.Token

interface TextFieldStateTokenExtensions {
  val closeBeforeOperators: List<String>
  val openAfterOperators: List<String>
  val longTokens: List<String>

  /** Operators that can't start an expression or follow another operator. */
  val binaryOperators: Set<String>
  /** Tokens that a new one of the [binaryOperators] replaces. */
  val replacedByBinary: Set<String>

  fun TextFieldState.addTokens(tokens: String) {
    val tokenAhead = text.toString().tokenAhead(selection.min, longTokens)
    val binary = tokens in binaryOperators
    when {
      // a new operator replaces the one in front of it
      binary && tokenAhead in replacedByBinary -> deleteAheadAndAdd(tokens)
      binary && tokenAhead.isEmpty() -> deleteTokens()
      tokens == Token.Minus.symbol && tokenAhead in replacedByMinus -> deleteAheadAndAdd(tokens)
      tokens == Token.Dot.symbol && tokenAhead == Token.Dot.symbol -> deleteAheadAndAdd(tokens)
      else ->
        this.edit {
          replace(selection.min, selection.max, tokens)
          selection = TextRange(selection.max)
        }
    }
  }

  fun TextFieldState.addBracket() {
    val subStringBeforeCursor = text.substring(0..<selection.min)
    val opened = subStringBeforeCursor.count { it.toString() == Token.LeftBracket.symbol }
    val closed = subStringBeforeCursor.count { it.toString() == Token.RightBracket.symbol }
    val bracket =
      when {
        // Always open when empty in front
        subStringBeforeCursor.isEmpty() -> Token.LeftBracket
        // Always close before some operators
        text.toString().tokenAfter(selection.min, longTokens) in closeBeforeOperators ->
          Token.RightBracket
        // Always open when balanced in front
        opened == closed -> Token.LeftBracket
        // Always open after some operators
        text.toString().tokenAhead(selection.min, longTokens) in openAfterOperators ->
          Token.LeftBracket
        else -> Token.RightBracket
      }
    addTokens(bracket.symbol)
  }

  fun TextFieldState.deleteTokens() {
    val deleteRangeStart =
      when (selection.max) {
        // Don't delete if at the start of the text field
        0 -> return
        // We don't have anything selected (cursor in one position)
        // like this 1234|56 => after deleting will be like this 123|56
        // Cursor moved one symbol left
        selection.min ->
          selection.min - text.toString().tokenAhead(selection.max, longTokens).length
        // We have multiple symbols selected
        // like this 123[45]6 => after deleting will be like this 123|6
        // Cursor will be placed where selection start was
        else -> selection.min
      }

    this.edit { delete(deleteRangeStart, selection.max) }
  }

  /** <b>!!! Recursive !!!</b> (one wrong step and you are dead 💀) */
  fun TextFieldState.deleteAheadAndAdd(tokens: String) {
    // For cases like: "12+[34]" and "*" symbol is being added. Will delete selected tokens
    if (!selection.collapsed) {
      this.edit { delete(this.selection.min, this.selection.max) }
    }
    this.deleteTokens()
    this.addTokens(tokens)
  }
}

@OptIn(FlowPreview::class)
fun TextFieldState.observe() = snapshotFlow { this.text }.debounce(TEXT_FIELD_STATE_DEBOUNCE_MS)

private val replacedByMinus = setOf(Token.Plus.symbol, Token.Minus.symbol)
private const val TEXT_FIELD_STATE_DEBOUNCE_MS = 50L
