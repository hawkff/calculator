/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.runtime.Composable

@Composable expect fun BackHandler(enabled: Boolean, onBack: () -> Unit)
