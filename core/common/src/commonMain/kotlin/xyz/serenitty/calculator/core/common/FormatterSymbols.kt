/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

/**
 * Formatter symbols for expressions.
 *
 * @property grouping Symbol for thousands separator.
 * @property fractional Symbol for decimal separator.
 * @property indian controls group sizes
 * - `true` - 1,23,45,678
 * - `false` - 12,345,678
 */
data class FormatterSymbols(
  val grouping: Token.Formatter,
  val fractional: Token.Formatter,
  val indian: Boolean,
)
