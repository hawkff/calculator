/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator.ios

import xyz.serenitty.calculator.core.common.Token

/** State the keys show: second functions, angle unit, AC or C, open scientific rows. */
internal data class IosKeypadState(
  val inverse: Boolean,
  val radian: Boolean,
  val scientific: Boolean,
  val acMode: Boolean,
  val fractional: Token.Formatter,
)
