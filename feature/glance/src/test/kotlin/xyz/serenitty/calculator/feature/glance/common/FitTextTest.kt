/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.common

import org.junit.Assert.assertEquals
import org.junit.Test

class FitTextTest {
  // every character is half as wide as the font size
  private fun fit(text: String, maxWidth: Float) = fitText(text, 40f, maxWidth) { it.length / 2f }

  @Test fun shortTextKeepsItsSize() = assertEquals(FittedText("12345", 40f), fit("12345", 100f))

  @Test
  fun longerTextShrinksToHalf() {
    assertEquals(FittedText("12345678", 25f), fit("12345678", 100f))
    assertEquals(FittedText("1234567890", 20f), fit("1234567890", 100f))
  }

  @Test
  fun evenLongerTextLosesItsStart() {
    assertEquals(FittedText("…345678901", 20f), fit("12345678901", 100f))
    assertEquals(FittedText("…999999999", 20f), fit("9".repeat(5_000), 100f))
  }

  @Test
  fun noRoomLeavesNoText() {
    assertEquals(FittedText("", 40f), fit("", 0f))
    assertEquals("…", fit("123", 1f).text)
    assertEquals("…", fit("123", -20f).text)
  }
}
