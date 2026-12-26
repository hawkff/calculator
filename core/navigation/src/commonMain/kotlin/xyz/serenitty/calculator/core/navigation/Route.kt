/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.navigation

import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import kotlinx.serialization.Serializable

interface Route : NavKey {
  /** Don't touch, users have "..._route" in their settings as initial route and in shortcuts */
  val routeId: String

  companion object {
    /**
     * Extract [Route] from [uriString]
     *
     * @return matched [Route] (using [DeepLinkRequest]) or null if no matches
     * @author https://github.com/android/nav3-recipes
     */
    fun extractRouteFromDeeplink(uriString: String): Route? =
      UriDeepLinkMatcher(
          DeepLinkUri(ConverterStartRoute.DEEP_LINK_PATTERN),
          ConverterStartRoute.serializer(),
        )
        .match(DeepLinkRequest(uriString))
        ?.key ?: graphRoutes.firstOrNull { deepLink(it) == uriString }
  }
}

/** Special marker for top level routes */
interface TopLevelRoute : Route

@Serializable
data object CalculatorStartRoute : TopLevelRoute {
  override val routeId = "calculator_route"
}

@Serializable
data class ConverterStartRoute(val unitFromId: String = "", val unitToId: String = "") :
  TopLevelRoute {
  companion object {
    private const val ROUTE_ID = "converter_route"

    // parameter names must match with constructor
    fun generateRoute(unitFromId: String?, unitToId: String?) =
      "$NAVIGATION_BASE_URI/$ROUTE_ID?unitFromId=$unitFromId&unitToId=$unitToId"

    val DEEP_LINK_PATTERN =
      "$NAVIGATION_BASE_URI/$ROUTE_ID" +
        "?${ConverterStartRoute::unitFromId.name}={${ConverterStartRoute::unitFromId.name}}" +
        "&${ConverterStartRoute::unitToId.name}={${ConverterStartRoute::unitToId.name}}"
  }

  override val routeId = ROUTE_ID
}

@Serializable
data object DateCalculatorStartRoute : TopLevelRoute {
  override val routeId = "date_calculator_route"
}

@Serializable
data object TimeZoneStartRoute : TopLevelRoute {
  override val routeId = "time_zone_route"
}

@Serializable
data object BodyMassStartRoute : TopLevelRoute {
  override val routeId = "body_mass_route"
}

@Serializable
data object SettingsStartRoute : TopLevelRoute {
  override val routeId = "settings_route"
}

@Serializable
data object ProgrammerStartRoute : TopLevelRoute {
  override val routeId = "programmer_route"
}

@Serializable
data object PriceComparisonStartRoute : TopLevelRoute {
  override val routeId = "price_comparison_route"
}

@Serializable
data object CompoundInterestStartRoute : TopLevelRoute {
  override val routeId = "compound_interest_route"
}

@Serializable
data object MathNotesStartRoute : TopLevelRoute {
  override val routeId = "math_notes_route"
}

@Serializable
data object DiceStartRoute : TopLevelRoute {
  override val routeId = "dice_route"
}

val graphRoutes = (mainDrawerItems + additionalDrawerItems).map { it.topLevelRoute }

fun deepLink(graphRoute: TopLevelRoute): String = "$NAVIGATION_BASE_URI/${graphRoute.routeId}"

private const val NAVIGATION_BASE_URI = "app://xyz.serenitty.calculator"
