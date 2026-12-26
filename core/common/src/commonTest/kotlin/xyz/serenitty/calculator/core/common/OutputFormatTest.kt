/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * This test makes sure that values stored in datastore match with current codebase. If fails,
 * setting in user data that uses this object will be invalid - migration step is required.
 */
class OutputFormatTest {
  @Test
  fun storedValues() {
    assertEquals(0, OutputFormat.PLAIN)
    assertEquals(1, OutputFormat.ALLOW_ENGINEERING)
    assertEquals(2, OutputFormat.FORCE_ENGINEERING)
    assertEquals(3, OutputFormat.STANDARD)
  }
}
