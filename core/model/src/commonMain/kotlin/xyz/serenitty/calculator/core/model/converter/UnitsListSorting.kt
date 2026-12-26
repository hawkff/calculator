/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.model.converter

import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource

enum class UnitsListSorting(val res: StringResource) {
  USAGE(Res.string.settings_sort_by_usage),
  ALPHABETICAL(Res.string.settings_sort_by_alphabetical),
  SCALE_DESC(Res.string.settings_sort_by_scale_desc),
  SCALE_ASC(Res.string.settings_sort_by_scale_asc),
}
