/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import kotlin.test.Test
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsMath.addBracket
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsMath.addTokens

class TextFieldStateTokenExtensionsMathTest {

  @Test
  fun addTokens_binaryOperator() {
    listOf("+", "*", "/", "^").forEach { new ->
      fun addAndCompare(expected: String, input: String) =
        compareTextStates(expected, input) { it.addTokens(textStateInitialText(new)) }

      // can't start an expression
      addAndCompare("[]123+456", "[]123+456")
      addAndCompare("[]+456", "[123]+456")
      addAndCompare("[]", "[123+456]")

      // replaces the operator in front of it
      listOf("+", "-", "*", "/", "√", "^").forEach { old ->
        addAndCompare("123$new[]", "123$old[]")
        addAndCompare("123$new[]", "123[$old]")
        addAndCompare("123$new[]56", "123$old[4]56")
        addAndCompare("123$new[]", "123$old[456]")
      }
    }
  }

  @Test
  fun addTokens_addMinus() {
    fun addAndCompare(expected: String, input: String) =
      compareTextStates(expected, input) { it.addTokens(Token.Minus.symbol) }

    addAndCompare("-[]123+456", "[]123+456")
    addAndCompare("-[]+456", "[123]+456")
    addAndCompare("-[]", "[123+456]")

    listOf("+", "-", "*", "/", "√", "^").forEach { old ->
      // replaces plus and minus, after any other operator it is a sign
      val kept = if (old in "+-") "" else old
      addAndCompare("123$kept-[]", "123$old[]")
      addAndCompare("123-[]", "123[$old]")
      addAndCompare("123$kept-[]56", "123$old[4]56")
      addAndCompare("123$kept-[]", "123$old[456]")
    }
  }

  @Test
  fun addTokens_addDot() {
    // EMPTY
    compareTextStates(".[]123+456", "[]123+456") { it.addTokens(Token.Dot.symbol) }
    compareTextStates(".[]+456", "[123]+456") { it.addTokens(Token.Dot.symbol) }
    compareTextStates(".[]", "[123+456]") { it.addTokens(Token.Dot.symbol) }

    compareTextStates("123+456.[]78", "123+456.[]78") { it.addTokens(Token.Dot.symbol) }
    compareTextStates("123+456.[]78", "123+456[.]78") { it.addTokens(Token.Dot.symbol) }
    compareTextStates("123+456.[]8", "123+456[.7]8") { it.addTokens(Token.Dot.symbol) }
    compareTextStates("123+45.[]78", "123+45[6.]78") { it.addTokens(Token.Dot.symbol) }
  }

  @Test
  fun addBracket_test() {
    // Open on empty in front
    compareTextStates("([]", "[]") { it.addBracket() }
    compareTextStates("([]123(", "[]123(") { it.addBracket() }
    compareTextStates("([](", "[123](") { it.addBracket() }
    compareTextStates("([]", "[123(]") { it.addBracket() }

    // Close before multiply
    compareTextStates("123)[]*456", "123[]*456") { it.addBracket() }
    compareTextStates("(123)[]*456", "(123[]*456") { it.addBracket() }
    compareTextStates(")123)[]*456", ")123[]*456") { it.addBracket() }
    // Close before divide
    compareTextStates("123)[]/456", "123[]/456") { it.addBracket() }
    compareTextStates("(123)[]/456", "(123[]/456") { it.addBracket() }
    compareTextStates(")123)[]/456", ")123[]/456") { it.addBracket() }
    // Close before plus
    compareTextStates("123)[]+456", "123[]+456") { it.addBracket() }
    compareTextStates("(123)[]+456", "(123[]+456") { it.addBracket() }
    compareTextStates(")123)[]+456", ")123[]+456") { it.addBracket() }
    // Close before minus
    compareTextStates("123)[]-456", "123[]-456") { it.addBracket() }
    compareTextStates("(123)[]-456", "(123[]-456") { it.addBracket() }
    compareTextStates(")123)[]-456", ")123[]-456") { it.addBracket() }
    // Close before power
    compareTextStates("123)[]^456", "123[]^456") { it.addBracket() }
    compareTextStates("(123)[]^456", "(123[]^456") { it.addBracket() }
    compareTextStates(")123)[]^456", ")123[]^456") { it.addBracket() }

    // Open on balanced in front
    compareTextStates("123([]", "123[]") { it.addBracket() }
    compareTextStates("123([]((((", "123[]((((") { it.addBracket() }

    // Open after multiply
    compareTextStates("123*([]456", "123*[]456") { it.addBracket() }
    compareTextStates("123*([]", "123*[456]") { it.addBracket() }
    // Open after divide
    compareTextStates("123/([]456", "123/[]456") { it.addBracket() }
    compareTextStates("123/([]", "123/[456]") { it.addBracket() }
    // Open after plus
    compareTextStates("123+([]456", "123+[]456") { it.addBracket() }
    compareTextStates("123+([]", "123+[456]") { it.addBracket() }
    // Open after minus
    compareTextStates("123-([]456", "123-[]456") { it.addBracket() }
    compareTextStates("123-([]", "123-[456]") { it.addBracket() }
    // Open after power
    compareTextStates("123^([]456", "123^[]456") { it.addBracket() }
    compareTextStates("123^([]", "123^[456]") { it.addBracket() }

    // Default
    compareTextStates("123([]", "123[]") { it.addBracket() }
    compareTextStates("123(456+789)[]", "123(456+789[]") { it.addBracket() }

    // Never close after open
    compareTextStates("123(([]", "123([]") { it.addBracket() }
    compareTextStates("123cos(([]", "123cos([]") { it.addBracket() }
    compareTextStates("123)cos(([]", "123)cos([]") { it.addBracket() }
    compareTextStates("123(cos(([]", "123(cos([]") { it.addBracket() }
  }
}
