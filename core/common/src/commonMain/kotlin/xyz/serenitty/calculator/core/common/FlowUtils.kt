/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

fun <T> Flow<T>.stateIn(scope: CoroutineScope, initialValue: T): StateFlow<T> =
  stateIn(scope, SharingStarted.WhileSubscribed(DEFAULT_STATE_IN_STOP_TIME_MS), initialValue)

val defaultIODispatcher: CoroutineDispatcher = Dispatchers.IO

private const val DEFAULT_STATE_IN_STOP_TIME_MS = 5_000L
