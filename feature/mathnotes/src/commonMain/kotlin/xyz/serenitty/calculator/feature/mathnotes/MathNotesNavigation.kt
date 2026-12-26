/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.mathnotes

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.serialization.Serializable
import xyz.serenitty.calculator.core.designsystem.stackedTransition
import xyz.serenitty.calculator.core.navigation.LocalNavigator
import xyz.serenitty.calculator.core.navigation.MathNotesStartRoute
import xyz.serenitty.calculator.core.navigation.Route

fun EntryProviderScope<NavKey>.mathNotesNavigation() {
  entry<MathNotesStartRoute> {
    val navigator = LocalNavigator.current
    MathNotesRoute(
      openDrawer = navigator::openDrawer,
      openNote = { navigator.goTo(MathNoteRoute(it)) },
    )
  }
  entry<MathNoteRoute>(metadata = NavDisplay.stackedTransition()) { route ->
    val navigator = LocalNavigator.current
    val viewModel =
      assistedMetroViewModel<MathNoteViewModel, MathNoteViewModel.Factory> { create(route.noteId) }
    MathNoteScreen(viewModel = viewModel, navigateUp = navigator::goBack)
  }
}

@Serializable
internal data class MathNoteRoute(val noteId: Long) : Route {
  override val routeId = "math_note_route"
}
