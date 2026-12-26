/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.common

/** A line of text and the font size it fits with. */
internal data class FittedText(val text: String, val fontSize: Float)

/**
 * Fits [text] into one line of [maxWidth]: smaller down to half of [fontSize], then without its
 * start. Widgets can't scroll, and the end is where the next digit appears.
 *
 * @param widthOf Width of a text with a font size of 1.
 */
internal fun fitText(
  text: String,
  fontSize: Float,
  maxWidth: Float,
  widthOf: (String) -> Float,
): FittedText {
  val width = widthOf(text)
  val smallest = fontSize / 2
  return when {
    width * fontSize <= maxWidth -> FittedText(text, fontSize)
    width * smallest <= maxWidth -> FittedText(text, maxWidth / width)
    else -> {
      var kept = (text.length * maxWidth / (width * smallest)).toInt().coerceAtLeast(0)
      while (kept > 0 && widthOf(ELLIPSIS + text.takeLast(kept)) * smallest > maxWidth) kept--
      FittedText(ELLIPSIS + text.takeLast(kept), smallest)
    }
  }
}

private const val ELLIPSIS = "…"
