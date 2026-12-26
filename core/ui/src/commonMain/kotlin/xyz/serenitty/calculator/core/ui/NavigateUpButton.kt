/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ArrowBack
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols

/** Top bar button that goes back. */
@Composable
fun NavigateUpButton(onClick: () -> Unit) {
  IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
    Icon(Symbols.ArrowBack, stringResource(Res.string.common_navigate_up_description))
  }
}
