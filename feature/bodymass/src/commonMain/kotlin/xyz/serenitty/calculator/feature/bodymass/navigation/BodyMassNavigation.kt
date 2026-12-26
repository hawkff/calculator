/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.bodymass.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import xyz.serenitty.calculator.core.navigation.BodyMassStartRoute
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.feature.bodymass.BodyMassScreen

fun EntryProviderScope<NavKey>.bodyMassNavigation() {
  entry<BodyMassStartRoute> {
    val navigator = LocalNavigator.current
    BodyMassScreen(openDrawer = navigator::openDrawer)
  }
}
