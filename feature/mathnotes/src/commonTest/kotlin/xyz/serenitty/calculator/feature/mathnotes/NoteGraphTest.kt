/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.mathnotes

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class NoteGraphTest {
  @Test
  fun clipKeepsTheVisiblePartOfASteepLine() {
    // from far below to far above a 100 by 100 box, straight through its middle
    val (from, to) = clip(50.0, 1e6, 50.0, -1e6, 0.0, 100.0, 0.0, 100.0)!!
    assertEquals(50.0 to 100.0, from)
    assertEquals(50.0 to 0.0, to)
  }

  @Test
  fun clipDropsSegmentsOutside() {
    assertNull(clip(-10.0, -10.0, -5.0, 200.0, 0.0, 100.0, 0.0, 100.0))
  }

  @Test
  fun splitAtPolesBreaksOneOverX() = runTest {
    val samples = listOf(GraphPoint(-0.05, -20.0), GraphPoint(0.05, 20.0))
    val split = splitAtPoles(samples, viewHeight = 13.0) { 1 / it }
    assertEquals(listOf(samples[0], null, samples[1]), split)
  }

  @Test
  fun splitAtPolesKeepsSteepLines() = runTest {
    val samples = listOf(GraphPoint(-0.05, -500.0), GraphPoint(0.05, 500.0))
    assertEquals(samples, splitAtPoles(samples, viewHeight = 13.0) { 10_000 * it })
  }

  @Test
  fun splitAtPolesKeepsAMinimumBetweenSamples() = runTest {
    // continuous, with its lowest point between the two samples
    val f = { x: Double -> 3200 * x * x - 180 * x - 5 }
    val samples = listOf(GraphPoint(0.0, f(0.0)), GraphPoint(0.1, f(0.1)))
    assertEquals(samples, splitAtPoles(samples, viewHeight = 13.0) { f(it) })
  }

  @Test
  fun splitAtPolesKeepsVerySteepLines() = runTest {
    // still steeper than the view after every halving, but shrinking each time
    val samples = listOf(GraphPoint(0.0, 0.0), GraphPoint(0.1, 100_000.0))
    assertEquals(samples, splitAtPoles(samples, viewHeight = 13.0) { 1_000_000 * it })
  }

  @Test
  fun labelsAreRounded() {
    // the product is a little below 1.025
    assertEquals("1.025", label(205 * 0.005))
    assertEquals("-2.05", label(-205 * 0.01))
    assertEquals("3", label(3.0))
  }

  @Test
  fun niceSteps() {
    assertEquals(0.2, niceStep(0.15), 1e-12)
    assertEquals(5.0, niceStep(3.0), 1e-12)
    assertEquals(10.0, niceStep(10.0), 1e-12)
  }
}
