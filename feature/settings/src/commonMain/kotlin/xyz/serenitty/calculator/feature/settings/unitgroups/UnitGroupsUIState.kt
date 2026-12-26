/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.unitgroups

import xyz.serenitty.calculator.core.model.converter.UnitGroup

internal data class UnitGroupsUIState(
  val shownUnitGroups: List<UnitGroup>,
  val isAutoSortEnabled: Boolean,
  val autoSortDialogState: AutoSortDialogState,
)

internal enum class AutoSortDialogState {
  NONE,
  SHOW,
  IN_PROGRESS,
}
