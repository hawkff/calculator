/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

/** Output format here means whether or not use engineering notation */
object OutputFormat {
  // Never use engineering notation
  const val PLAIN = 0

  // Use toFormattedString that a lower API returns
  const val ALLOW_ENGINEERING = 1

  // App will try it's best to use engineering notation
  const val FORCE_ENGINEERING = 2

  // Nine significant digits, scientific notation when they don't fit; ignores the precision
  const val STANDARD = 3
}
