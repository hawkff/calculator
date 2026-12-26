/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.mathnotes

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode

class NoteEvaluatorTest {
  @Test
  fun variablesCarryDown() = runTest {
    val results =
      evaluateNote(
        """
        price = 12
        tip = 15%
        Dinner for two
        price × 2 + tip =
        """
          .trimIndent(),
        radianMode = true,
      )
    assertNull(results[0])
    assertNull(results[1])
    assertNull(results[2])
    assertValue("24.15", results[3])
  }

  @Test
  fun asciiOperatorsAndImplicitMultiplication() = runTest {
    val results = evaluateNote("r = 2\npi * r^2 - 1 =\n2r/4 =", radianMode = true)
    assertValue("11.5663706144", results[1], scale = 10)
    assertValue("1", results[2])
  }

  @Test
  fun assignmentWithEqualShowsItsValue() = runTest {
    assertValue("8", evaluateNote("a = 5 + 3 =", radianMode = true)[0])
  }

  @Test
  fun unknownWordsShowNothing() = runTest {
    val results = evaluateNote("apples × 3 =\n2 # 3 =", radianMode = true)
    assertNull(results[0])
    assertNull(results[1])
  }

  @Test
  fun functionsNeedBrackets() = runTest {
    assertNull(evaluateNote("sin 5 + 3 =", radianMode = true)[0])
  }

  @Test
  fun linesKeepTheirPositionsInPastedText() = runTest {
    val results = evaluateNote("1 + 1 =\r\n2 + 2 =", radianMode = true)
    assertEquals("1 + 1 =\r", assertIs<LineResult.Value>(results[0]).line)
    assertValue("4", results[1])
  }

  @Test
  fun graphLines() = runTest {
    val results = evaluateNote("y = 2x + 1\nf(x) = sin(x)\ny = 5\ny × 2 =", radianMode = true)
    val graph = assertIs<LineResult.Graph>(results[0])
    assertEquals(7.0, evaluateGraph(graph.expression, 3.0, radianMode = true))
    assertIs<LineResult.Graph>(results[1])
    // without x it is a variable
    assertNull(results[2])
    assertValue("10", results[3])
  }

  @Test
  fun graphKeepsSmallIntermediateValues() = runTest {
    val note = evaluateNote("y = (x / 10^40) × 10^40", radianMode = true)
    val graph = assertIs<LineResult.Graph>(note[0])
    assertEquals(3.0, evaluateGraph(graph.expression, 3.0, radianMode = true))
  }

  @Test
  fun graphIsUndefinedOutsideItsDomain() = runTest {
    val graph = assertIs<LineResult.Graph>(evaluateNote("y = ln(x)", radianMode = true)[0])
    assertNull(evaluateGraph(graph.expression, -1.0, radianMode = true))
  }

  @Test
  fun scientificNotation() = runTest {
    val results = evaluateNote("2E5 =\n2E+5 =\n2E-5 =\nE = 3", radianMode = true)
    assertValue("200000", results[0])
    assertValue("200000", results[1])
    assertValue("0.00002", results[2])
  }

  @Test
  fun commaAsDecimalSeparator() = runTest {
    assertValue("3", evaluateNote("1,5 × 2 =", radianMode = true, fractional = ',')[0])
  }

  @Test
  fun groupingSeparatorIsSkipped() = runTest {
    val periods =
      evaluateNote(
        "1.500 × 2 =\n1.500.000 × 2 =\n1.5 × 2 =",
        radianMode = true,
        fractional = ',',
        grouping = '.',
      )
    assertValue("3000", periods[0])
    assertValue("3000000", periods[1])
    assertValue("3", periods[2])
    val commas = evaluateNote("1,500.5 × 2 =\n3, 4 =", radianMode = true, grouping = ',')
    assertValue("3001", commas[0])
    assertNull(commas[1])
    val spaces = evaluateNote("two words = 3\n1 500 × 2 =", radianMode = true)
    assertNull(spaces[0])
    assertValue("3000", spaces[1])
  }

  private fun assertValue(expected: String, result: LineResult?, scale: Int? = null) {
    val value = assertIs<LineResult.Value>(assertNotNull(result)).value
    val shown = if (scale == null) value else value.setScale(scale, KRoundingMode.HALF_EVEN)
    assertEquals(0, shown.compareTo(KBigDecimal(expected)), "$shown")
  }
}
