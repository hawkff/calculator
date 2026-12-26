/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.mathnotes

import xyz.serenitty.calculator.core.common.KBigDecimal

/** What one line of a note shows. */
internal sealed interface LineResult {
  /** Value shown after the "=" that ends [line]. */
  data class Value(val line: String, val value: KBigDecimal) : LineResult

  /** "y = …" or "f(x) = …": [expression] has [VARIABLE] where x goes. */
  data class Graph(val label: String, val expression: String) : LineResult
}
