/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// navigation 3 parses deep links with android.net.Uri
@RunWith(RobolectricTestRunner::class)
class ExtractRouteFromDeepLinkTest {
  @Test
  fun extractRouteFromDeeplink_test() {
    val base = "app://xyz.serenitty.calculator/"
    listOf(
        "" to null,
        "test" to null,
        base to null,
        "${base}calculator_route" to CalculatorStartRoute,
        "${base}converter_route" to ConverterStartRoute(),
        Pair(
          "${base}converter_route?unitFromId=value1&unitToId=value2",
          ConverterStartRoute("value1", "value2"),
        ),
        "${base}converter_route?unitFromId=&unitToId=value2" to ConverterStartRoute("", "value2"),
        "${base}converter_route?unitFromId=value1&unitToId=" to ConverterStartRoute("value1", ""),
      )
      .plus(graphRoutes.map { deepLink(it) to it })
      .forEach { (uriString, expected) ->
        assertEquals(uriString, expected, Route.extractRouteFromDeeplink(uriString))
      }
  }
}
