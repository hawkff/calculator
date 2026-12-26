/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.timezone.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.serialization.Serializable
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.core.navigation.Route
import xyz.serenitty.calculator.core.navigation.TimeZoneStartRoute
import xyz.serenitty.calculator.feature.timezone.AddTimeZoneScreen
import xyz.serenitty.calculator.feature.timezone.TimeZoneScreen

fun EntryProviderScope<NavKey>.timeZoneNavigation() {
  entry<TimeZoneStartRoute> {
    val navigator = LocalNavigator.current
    TimeZoneScreen(
      openDrawer = navigator::openDrawer,
      navigateToAddTimeZone = { userTime ->
        navigator.goTo(AddTimeZoneRoute(userTime.format(DateTimeFormatter.ISO_ZONED_DATE_TIME)))
      },
    )
  }
  entry<AddTimeZoneRoute> { route ->
    val navigator = LocalNavigator.current
    val userTime = ZonedDateTime.parse(route.userTimeIso, DateTimeFormatter.ISO_ZONED_DATE_TIME)
    AddTimeZoneScreen(navigateUp = navigator::goBack, userTime = userTime)
  }
}

@Serializable
internal data class AddTimeZoneRoute(val userTimeIso: String) : Route {
  override val routeId = "add_time_zone_route"
}
