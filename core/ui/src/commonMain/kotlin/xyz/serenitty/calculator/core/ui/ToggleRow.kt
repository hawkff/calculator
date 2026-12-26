/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes

/**
 * Buttons of equal width in one row, the [selected] option is checked. Four labels too long for one
 * row take two rows.
 */
@Composable
fun <T> ToggleRow(
  options: Collection<T>,
  selected: T,
  onSelect: (T) -> Unit,
  spacing: Dp = Sizes.small,
  label: @Composable (T) -> Unit,
) {
  Layout(
    modifier = Modifier.fillMaxWidth().selectableGroup(),
    content = {
      options.forEach { option ->
        ToggleButton(
          checked = option == selected,
          onCheckedChange = { onSelect(option) },
          modifier = Modifier.semantics { role = Role.RadioButton },
          // the default padding leaves no room for labels when four buttons share the row
          contentPadding = PaddingValues(Sizes.small),
        ) {
          label(option)
        }
      }
    },
  ) { buttons, constraints ->
    val gap = spacing.roundToPx()
    fun widthIn(columns: Int) = (constraints.maxWidth - gap * (columns - 1)) / columns
    val fits = buttons.all { it.maxIntrinsicWidth(Constraints.Infinity) <= widthIn(buttons.size) }
    val columns = if (fits || buttons.size < 4) buttons.size else 2
    val width = widthIn(columns)
    val rows = buttons.map { it.measure(Constraints.fixedWidth(width)) }.chunked(columns)
    val heights = rows.map { row -> row.maxOf { it.height } }
    layout(constraints.maxWidth, heights.sum() + gap * (rows.size - 1)) {
      var y = 0
      rows.forEachIndexed { index, row ->
        row.forEachIndexed { column, button -> button.placeRelative(column * (width + gap), y) }
        y += heights[index] + gap
      }
    }
  }
}
