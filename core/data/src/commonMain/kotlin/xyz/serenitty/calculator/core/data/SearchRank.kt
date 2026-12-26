/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data

import xyz.serenitty.calculator.core.common.lev

/** How far [name] is from [query], 0 is best. Null when half of the letters are different. */
internal fun searchRank(name: String, query: String): Int? {
  if (name.startsWith(query, ignoreCase = true)) return 0
  if (name.contains(query, ignoreCase = true)) return 1
  // only the start of a longer name, so that "kelometer" finds "kilometer per hour"
  return name.take(query.length).lev(query).takeIf { it < query.length / 2 }
}
