/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

class StringUtilsTest {

  @Test
  fun lev_test() {
    // a, b, expected distance
    listOf(
        Triple("popcorn and bananas", "popcorn and bananas", 0), // identical
        Triple("popcorn and bananas", "popcorn and bananan", 1), // one replace
        Triple("popcorn and bananas", "popcorn and banana", 1), // one add
        Triple("popcorn and bananas", "popcorn and bananasa", 1), // one delete
        Triple("red truck", "tinny kitty", 10), // completely different
        Triple("", "tinny kitty", 11), // empty a
        Triple("red truck", "", 9), // empty b
        Triple("red truck", "red TRUCK", 0), // different cases
      )
      .forEach { (a, b, expected) -> assertEquals(expected, a.lev(b), "'$a' lev '$b'") }
  }

  @Test
  fun isExpression_test() {
    listOf(
        "" to false,
        "123" to false,
        "123.123" to false,
        "−123" to false,
        "−123.123" to false,
        "−−123.123" to false,
        "123.123+456" to true,
        "−123.123+456" to true,
      )
      .forEach { (input, expected) -> assertEquals(expected, input.isExpression(), "'$input'") }
  }

  @Test
  fun withExactAnswer_test() {
    listOf(
        "0.333" to "0.33333",
        "0.333×3" to "0.33333×3",
        // a digit or dot makes it another number
        "0.3335" to "0.3335",
        "0.333." to "0.333.",
        "0.33×3" to "0.33×3",
      )
      .forEach { (input, expected) ->
        assertEquals(expected, input.withExactAnswer(shown = "0.333", exact = "0.33333"))
      }
  }

  @Test
  fun normalizeSuperscript_test() = assertEquals("0123456789", "⁰¹²³⁴⁵⁶⁷⁸⁹".normalizeSuperscript())
}
