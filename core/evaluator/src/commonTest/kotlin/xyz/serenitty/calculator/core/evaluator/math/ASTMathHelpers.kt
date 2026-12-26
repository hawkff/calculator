/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import kotlin.test.assertEquals
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode

internal suspend fun assertCalculateExpressionMath(
  input: String,
  expected: String,
  scale: Int = 10,
  radianMode: Boolean = true,
) {
  val result = calculateExpression(input, radianMode = radianMode)
  assertEquals(
    KBigDecimal(expected).setScale(scale, KRoundingMode.HALF_EVEN),
    result.setScale(scale, KRoundingMode.HALF_EVEN),
    "$input, radianMode=$radianMode",
  )
}
