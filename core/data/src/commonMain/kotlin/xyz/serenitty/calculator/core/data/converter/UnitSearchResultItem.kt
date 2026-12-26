/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter

import xyz.serenitty.calculator.core.common.normalizeSuperscript
import xyz.serenitty.calculator.core.data.searchRank
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit

data class UnitSearchResultItem(
  val basicUnit: BasicUnit,
  val stats: UnitStats,
  val conversion: ConverterResult?,
)

/** Localized names of a unit, also in the form that is compared with a search query. */
internal class UnitNames(val displayName: String, shortName: String) {
  val searchedDisplayName = displayName.toSearched()
  val searchedShortName = shortName.toSearched()
}

/** Units with a name like [query], the best match first. */
internal suspend fun List<UnitSearchResultItem>.filterBySearch(
  query: String,
  getNames: suspend (BasicUnit) -> UnitNames,
): List<UnitSearchResultItem> {
  val searched = query.trim().toSearched()
  return mapNotNull { item ->
      val names = getNames(item.basicUnit)
      val rank =
        if (searched == names.searchedShortName) SHORT_NAME_RANK
        else searchRank(names.searchedDisplayName, searched)
      rank?.let { item to it }
    }
    .sortedBy { (_, rank) -> rank }
    .map { (item, _) -> item }
}

private fun String.toSearched() = lowercase().normalizeSuperscript()

/** Before every match of the full name: "g" finds the gram first. */
private const val SHORT_NAME_RANK = -1
