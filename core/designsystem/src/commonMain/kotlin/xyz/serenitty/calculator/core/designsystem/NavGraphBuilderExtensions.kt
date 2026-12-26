/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.designsystem

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.navigation3.ui.NavDisplay

fun enterTransitionDefault(): EnterTransition = fadeIn(tween(ENTER_DURATION))

fun exitTransitionDefault(): ExitTransition = fadeOut(tween(EXIT_DURATION))

@Suppress("UnusedReceiverParameter")
fun NavDisplay.stackedTransition(): Map<String, Any> {
  val screenFraction = 4
  val enterTransition =
    slideInHorizontally(initialOffsetX = { it / screenFraction }) + enterTransitionDefault()
  val exitTransition =
    slideOutHorizontally(targetOffsetX = { -it / screenFraction }) + exitTransitionDefault()
  val popEnterTransition =
    slideInHorizontally(initialOffsetX = { -it / screenFraction }) + enterTransitionDefault()
  val popExitTransition =
    slideOutHorizontally(targetOffsetX = { it / screenFraction }) + exitTransitionDefault()

  return NavDisplay.transitionSpec { enterTransition togetherWith exitTransition } +
    NavDisplay.popTransitionSpec { popEnterTransition togetherWith popExitTransition } +
    NavDisplay.predictivePopTransitionSpec { popEnterTransition togetherWith popExitTransition }
}

private const val ENTER_DURATION = 350
private const val EXIT_DURATION = 200
