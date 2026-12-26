/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.duration

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import xyz.serenitty.calculator.core.common.KBigDecimal

class DurationExpressionTest {
  @Test
  fun neighboringTermsAddUp() {
    assertEquals("(8×3600+14×60)÷2", durationToSecondsExpression("8h 14m / 2"))
    assertEquals("(1.5×0.001)", durationToSecondsExpression("1.5ms"))
    assertEquals("2((1×3600+30×60))", durationToSecondsExpression("2(1h 30m)"))
  }

  @Test
  fun unknownLettersAndSymbolsAreRejected() {
    listOf("5min", "1h : 30m", "1h # 2", "8h 30", "30 8h").forEach {
      assertNull(durationToSecondsExpression(it), it)
    }
  }

  @Test
  fun inputTextKeepsTheWholeValue() = runTest {
    assertEquals("10d 0h 12m 42s", durationInputText(KBigDecimal("864762")))
    // a tenth of a microsecond is below what the day to millisecond text shows
    val tiny = KBigDecimal("0.0000001")
    assertEquals("0.0000001s", durationInputText(tiny))
    assertEquals(0, evaluateDuration(durationInputText(tiny))!!.compareTo(tiny))
  }

  @Test
  fun logbookSumDaysOverflowAndPercent() = runTest {
    listOf(
        "(8h 14m ÷ 2) + (33m × 7)" to "7h 58m",
        "1w + 3d + 762s" to "10d 0h 12m 42s",
        "8h + 10%" to "8h 48m",
        "10s / 3 * 3" to "10s",
      )
      .forEach { (input, expected) ->
        assertEquals(expected, formatDuration(evaluateDuration(input)!!), input)
      }
  }

  @Test
  fun format() {
    assertEquals("0s", formatDuration(KBigDecimal.ZERO))
    assertEquals("1s 500ms", formatDuration(KBigDecimal("1.5")))
    assertEquals("−1m 30s", formatDuration(KBigDecimal("-90")))
    assertEquals("1h 0m 1s", formatDuration(KBigDecimal("3601")))
  }

  @Test fun emptyInputHasNoResult() = runTest { assertNull(evaluateDuration("  ")) }
}
