/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

@Composable
fun ProvideStyle(color: Color, textStyle: TextStyle, content: @Composable () -> Unit) =
  ProvideColor(color) { ProvideTextStyle(textStyle, content) }

@Composable
fun ProvideColor(color: Color, content: @Composable () -> Unit) =
  CompositionLocalProvider(LocalContentColor provides color, content = content)
