/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

/**
 * Compute Levenshtein Distance between this string and [secondString]. Doesn't matter which string
 * is first.
 *
 * @return The amount of changes that are needed to transform one string into another
 */
fun String.lev(secondString: String): Int {
  if (this.isEmpty()) return secondString.length
  if (secondString.isEmpty()) return this.length

  val stringA = this.lowercase()
  val stringB = secondString.lowercase()
  if (stringA == stringB) return 0

  var cost = IntArray(stringA.length + 1) { it }
  var newCost = IntArray(stringA.length + 1)

  for (i in 1..stringB.length) {
    // basically shifting this to the right by 1 each time
    newCost[0] = i

    for (j in 1..stringA.length) {
      newCost[j] =
        minOf(
          // Adding 1 if they don't match, i.e. need to replace
          cost[j - 1] + if (stringA[j - 1] == stringB[i - 1]) 0 else 1,
          // Insert
          cost[j] + 1,
          // Delete
          newCost[j - 1] + 1,
        )
    }

    // Swapping costs
    cost = newCost.also { newCost = cost }
  }

  // lowercase can change length, index with the compared string
  return cost[stringA.length]
}

/** False for an empty text and for a number with any minus signs in front. */
fun String.isExpression(): Boolean =
  trimStart(Token.Minus.symbol.single()).any { it !in '0'..'9' && it != '.' }

/**
 * Swaps the rounded answer [shown] at the start for its full value [exact]: 1÷3=, ×3= gives 1. With
 * a digit or dot right after it the text is another number and stays as typed.
 */
fun String.withExactAnswer(shown: String, exact: String): String {
  val rest = removePrefix(shown)
  val isAnswer = startsWith(shown) && rest.take(1) !in Token.digitsWithDotSymbols
  return if (isAnswer) exact + rest else this
}

fun String.normalizeSuperscript(): String =
  buildString(length) {
    this@normalizeSuperscript.forEach { char ->
      val digit = SUPERSCRIPT_DIGITS.indexOf(char)
      append(if (digit == -1) char else '0' + digit)
    }
  }

private const val SUPERSCRIPT_DIGITS = "⁰¹²³⁴⁵⁶⁷⁸⁹"
