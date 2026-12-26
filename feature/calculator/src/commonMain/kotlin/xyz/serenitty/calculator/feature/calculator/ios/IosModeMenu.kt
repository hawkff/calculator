/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */
package xyz.serenitty.calculator.feature.calculator.ios

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Calculate
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Check
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols

/**
 * Top bar button that picks the keypad, basic or scientific, and opens Math Notes. It sits in the
 * corner like the mode button of the iOS calculator.
 */
@Composable
internal fun IosModeButton(
  scientific: Boolean,
  onScientificChange: (Boolean) -> Unit,
  openMathNotes: () -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  Box {
    IconButton(onClick = { expanded = true }, shapes = IconButtonDefaults.shapes()) {
      Icon(Symbols.Calculate, stringResource(Res.string.calculator_mode))
    }
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      shape = MaterialTheme.shapes.large,
      // the default container is the color of the screen in this style
      containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
      ModeItem(Res.string.calculator_basic, selected = !scientific) {
        expanded = false
        onScientificChange(false)
      }
      ModeItem(Res.string.calculator_scientific, selected = scientific) {
        expanded = false
        onScientificChange(true)
      }
      ModeItem(Res.string.math_notes_title, selected = null) {
        expanded = false
        openMathNotes()
      }
    }
  }
}

/**
 * A check marks the keypad in use. Other items keep its width free so the labels line up.
 *
 * @param selected Null for an item that is no choice.
 */
@Composable
private fun ModeItem(label: StringResource, selected: Boolean?, onClick: () -> Unit) {
  DropdownMenuItem(
    text = { Text(stringResource(label)) },
    onClick = onClick,
    modifier = Modifier.semantics { if (selected != null) this.selected = selected },
    leadingIcon = {
      if (selected == true) Icon(Symbols.Check, contentDescription = null)
      else Spacer(Modifier.size(IconButtonDefaults.smallIconSize))
    },
  )
}
