/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter

import calculator.core.common.generated.resources.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.data.converter.collections.allUnits
import xyz.serenitty.calculator.core.database.UnitsEntity
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.UnitsListSorting
import xyz.serenitty.calculator.core.model.converter.unit.NormalUnit

class UnitsRepositoryTest {
  private val unitsDao = UnitsDaoInMemory()
  private val unitsRepository = UnitsRepository(unitsDao)

  @Test
  fun getById() {
    val expected =
      NormalUnit(
        UnitID.attometer,
        KBigDecimal("1"),
        UnitGroup.LENGTH,
        Res.string.unit_attometer,
        Res.string.unit_attometer_short,
      )

    assertEquals(expected, unitsRepository.getById(UnitID.attometer))
    assertEquals(null, unitsRepository.getByIdOrNull(""))
    assertThrows(NoSuchElementException::class.java) { unitsRepository.getById("") }
  }

  @Test
  fun getPairId() = runTest {
    // other groups are ignored
    unitsDao.insertUnit(UnitsEntity(UnitID.binary, isFavorite = true, frequency = 1_000))
    unitsDao.insertUnit(UnitsEntity(UnitID.kelvin, isFavorite = true, frequency = 60_000))
    assertEquals("first unit", UnitID.attometer, unitsRepository.getPairId(UnitID.kilometer))

    unitsDao.insertUnit(UnitsEntity(UnitID.meter, frequency = 100))
    unitsDao.insertUnit(UnitsEntity(UnitID.kilometer, frequency = 200))
    unitsDao.insertUnit(UnitsEntity(UnitID.mile, frequency = 0))
    unitsDao.insertUnit(UnitsEntity(UnitID.inch, frequency = 50))
    assertEquals("most used", UnitID.kilometer, unitsRepository.getPairId(UnitID.attometer))

    unitsDao.insertUnit(UnitsEntity(UnitID.mile, isFavorite = true, frequency = 0))
    unitsDao.insertUnit(UnitsEntity(UnitID.inch, isFavorite = true, frequency = 50))
    assertEquals("most used favorite", UnitID.inch, unitsRepository.getPairId(UnitID.attometer))

    unitsDao.insertUnit(UnitsEntity(UnitID.attometer, pairedUnitId = UnitID.yard))
    assertEquals("saved pair", UnitID.yard, unitsRepository.getPairId(UnitID.attometer))
  }

  @Test
  fun setPair() = runTest {
    listOf(UnitID.inch, UnitID.mile).forEach { pairId ->
      unitsRepository.setPair(UnitID.kilometer, pairId)

      val expected = UnitsEntity(UnitID.kilometer, pairedUnitId = pairId)
      assertEquals(expected, unitsDao.getById(UnitID.kilometer))
    }
  }

  @Test
  fun changesAtOnceAreAllSaved() = runTest {
    withContext(Dispatchers.Default) {
      repeat(CHANGES) { launch { unitsRepository.incrementCounter(UnitID.kilometer) } }
      launch { unitsRepository.favorite(UnitID.kilometer) }
    }

    val expected = UnitsEntity(UnitID.kilometer, isFavorite = true, frequency = CHANGES)
    assertEquals(expected, unitsDao.getById(UnitID.kilometer))
  }

  @Test
  fun filter_getAll() = runTest {
    val expected = allUnits.map { UnitSearchResultItem(it, UnitStats(it.id), null) }

    assertEquals(expected, filter(unitGroups = UnitGroup.entries))
  }

  @Test
  fun filter_favorites() = runTest {
    unitsRepository.favorite(UnitID.meter)

    val meter =
      UnitSearchResultItem(
        unitsRepository.getById(UnitID.meter),
        UnitStats(UnitID.meter, isFavorite = true),
        null,
      )
    assertEquals(meter, filter(query = " ").first())
    assertEquals(listOf(meter), filter(favoritesOnly = true))
  }

  // Compose resources are not loaded in host tests, so the names are given here
  @Test
  fun filterBySearch() = runTest {
    val names =
      mapOf(
        UnitID.grain to UnitNames("Grain", "gr"),
        UnitID.gram to UnitNames("Gram", "g"),
        UnitID.square_meter to UnitNames("Square Meter", "m²"),
        UnitID.kilometer_per_hour to UnitNames("Kilometer per hour", "km/h"),
      )
    val units =
      names.keys.map { UnitSearchResultItem(unitsRepository.getById(it), UnitStats(it), null) }

    mapOf(
        "g" to listOf(UnitID.gram, UnitID.grain),
        "Kelometer" to listOf(UnitID.kilometer_per_hour),
        "m2" to listOf(UnitID.square_meter),
        "m²" to listOf(UnitID.square_meter),
      )
      .forEach { (query, expected) ->
        val found = units.filterBySearch(query) { names.getValue(it.id) }
        assertEquals(query, expected, found.map { it.basicUnit.id })
      }
  }

  private suspend fun filter(
    query: String = "",
    unitGroups: List<UnitGroup> = listOf(UnitGroup.LENGTH),
    favoritesOnly: Boolean = false,
  ) = unitsRepository.filter(query, unitGroups, favoritesOnly, UnitsListSorting.USAGE).toList()

  private companion object {
    const val CHANGES = 100
  }
}
