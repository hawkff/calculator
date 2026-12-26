/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import xyz.serenitty.calculator.core.data.converter.collections.allUnits
import xyz.serenitty.calculator.core.database.UnitsDao
import xyz.serenitty.calculator.core.database.UnitsEntity
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitsListSorting
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit

@Inject
@SingleIn(AppScope::class)
class UnitsRepository(private val unitsDao: UnitsDao) {
  private val unitsById = allUnits.associateBy { it.id }

  // reading string resources for every typed letter is slow, the language can change at runtime
  private val names = mutableMapOf<Pair<Locale, String>, UnitNames>()
  private val namesLock = Mutex()

  // changes of a unit read its row first, two at once would lose one of them
  private val updateLock = Mutex()

  fun getById(id: String): BasicUnit =
    unitsById[id] ?: throw NoSuchElementException("Unknown unit: $id")

  fun getByIdOrNull(id: String): BasicUnit? = unitsById[id]

  /** The last pair of the unit, else the most used favorite, most used or first of its group. */
  suspend fun getPairId(id: String): String {
    unitsDao.getById(id)?.pairedUnitId?.let {
      return it
    }
    val group = getById(id).group
    val unitIds = allUnits.filter { it.group == group && it.id != id }.map { it.id }
    return unitsDao.getByIdsSortedByFavoriteAndFrequencyDesc(unitIds)?.unitId ?: unitIds.first()
  }

  suspend fun setPair(id: String, pairId: String) =
    updateUnit(id) { it.copy(pairedUnitId = pairId) }

  suspend fun favorite(id: String) = updateUnit(id) { it.copy(isFavorite = !it.isFavorite) }

  suspend fun incrementCounter(id: String) =
    updateUnit(id) { it.copy(frequency = it.frequency + 1) }

  suspend fun filter(
    query: String,
    unitGroups: List<UnitGroup>,
    favoritesOnly: Boolean,
    sorting: UnitsListSorting,
  ): Sequence<UnitSearchResultItem> =
    withContext(Dispatchers.Default) {
      val units = allUnits.filter { it.group in unitGroups }
      val stats = unitsDao.getByIds(units.map { it.id }).associate { it.unitId to it.toUnitStats() }
      val items =
        units
          .map { UnitSearchResultItem(it, stats[it.id] ?: UnitStats(it.id), null) }
          .filter { !favoritesOnly || it.stats.isFavorite }
      val sorted =
        when (sorting) {
          UnitsListSorting.USAGE -> items.sortedByDescending { it.stats.frequency }
          UnitsListSorting.ALPHABETICAL ->
            items
              .map { it to getNames(it.basicUnit).displayName }
              .sortedBy { (_, name) -> name }
              .map { (item, _) -> item }
          UnitsListSorting.SCALE_ASC -> items.sortedBy { it.basicUnit.factor }
          UnitsListSorting.SCALE_DESC -> items.sortedByDescending { it.basicUnit.factor }
        }
      val found =
        if (query.isBlank()) sorted.sortedByDescending { it.stats.isFavorite }
        else sorted.filterBySearch(query) { getNames(it) }
      found.asSequence()
    }

  private suspend fun updateUnit(id: String, transform: (UnitsEntity) -> UnitsEntity) =
    updateLock.withLock { unitsDao.insertUnit(transform(unitsDao.getById(id) ?: UnitsEntity(id))) }

  private suspend fun getNames(unit: BasicUnit): UnitNames =
    namesLock.withLock {
      names.getOrPut(Locale.getDefault() to unit.id) {
        UnitNames(getString(unit.displayName), getString(unit.shortName))
      }
    }

  private fun UnitsEntity.toUnitStats() = UnitStats(unitId, isFavorite, pairedUnitId, frequency)
}
