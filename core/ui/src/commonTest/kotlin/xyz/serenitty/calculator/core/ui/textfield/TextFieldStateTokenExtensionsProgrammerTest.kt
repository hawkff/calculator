/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import kotlin.test.Test
import xyz.serenitty.calculator.core.common.Token

class TextFieldStateTokenExtensionsProgrammerTest {
  private val extensions = TextFieldStateTokenExtensionsProgrammer()

  @Test
  fun addTokens_test() {
    // token to add, expected, input
    listOf(
        // EMPTY
        Triple(Token.Plus, "[]123+456", "[]123+456"),
        Triple(Token.Plus, "[]+456", "[123]+456"),
        Triple(Token.Plus, "[]", "[123+456]"),
        Triple(Token.Plus, "123+[]", "123+[]"),
        Triple(Token.Plus, "123+[]", "123-[]"),
        Triple(Token.Plus, "123+[]", "123/[]"),
        Triple(Token.Plus, "123+[]", "123*[]"),
        Triple(Token.Minus, "123-[]", "123-[]"),
        Triple(Token.Minus, "123-[]", "123+[]"),
        Triple(Token.Minus, "123/-[]", "123/[]"),
        Triple(Token.Minus, "123*-[]", "123*[]"),
        Triple(Token.Multiply, "123*[]", "123-[]"),
        Triple(Token.Multiply, "123*[]", "123+[]"),
        Triple(Token.Multiply, "123*[]", "123/[]"),
        Triple(Token.Multiply, "123*[]", "123*[]"),
        Triple(Token.Divide, "123/[]", "123-[]"),
        Triple(Token.Divide, "123/[]", "123+[]"),
        Triple(Token.Divide, "123/[]", "123/[]"),
        Triple(Token.Divide, "123/[]", "123*[]"),
      )
      .forEach { (token, expected, input) ->
        compareTextStates(expected, input) { with(extensions) { it.addTokens(token.symbol) } }
      }
  }

  @Test
  fun addBracket_test() {
    // expected, input
    listOf(
        "([]" to "[]",
        "(5)[]" to "(5[]",
        "(5+([]" to "(5+[]",
        "(5)[]and6" to "(5[]and6",
        // open after word operators
        "(5and([]" to "(5and[]",
        "(5or([]" to "(5or[]",
        "(5xor([]" to "(5xor[]",
        "(5nand([]" to "(5nand[]",
        "(5nor([]" to "(5nor[]",
        "(5lsh([]" to "(5lsh[]",
        "(5rsh([]" to "(5rsh[]",
        "(5mod([]" to "(5mod[]",
      )
      .forEach { (expected, input) ->
        compareTextStates(expected, input) { with(extensions) { it.addBracket() } }
      }
  }
}
