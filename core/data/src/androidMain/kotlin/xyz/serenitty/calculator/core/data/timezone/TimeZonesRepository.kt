/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.timezone

import android.icu.text.LocaleDisplayNames
import android.icu.text.TimeZoneNames
import android.icu.util.TimeZone
import android.icu.util.ULocale
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import xyz.serenitty.calculator.core.common.displayName
import xyz.serenitty.calculator.core.common.regionName
import xyz.serenitty.calculator.core.data.searchRank
import xyz.serenitty.calculator.core.database.TimeZoneDao
import xyz.serenitty.calculator.core.model.timezone.FavoriteZone
import xyz.serenitty.calculator.core.model.timezone.SearchResultZone

@Inject
@SingleIn(AppScope::class)
class TimeZonesRepository(private val dao: TimeZoneDao) {
  // looking up the names of every zone is slow, typing in the search only needs it once
  @Volatile private var allZones: Pair<ULocale, List<SearchResultZone>>? = null

  val favoriteTimeZones: Flow<List<FavoriteZone>> =
    dao.getFavorites().map { entities ->
      entities
        .map { FavoriteZone(TimeZone.getTimeZone(it.id), it.label) }
        .filter { it.timeZone.id != TimeZone.UNKNOWN_ZONE_ID }
    }

  suspend fun updateOrder(timeZones: List<FavoriteZone>) =
    dao.updateOrder(timeZones.map { it.timeZone.id })

  suspend fun addToFavorites(timeZone: TimeZone) = dao.addToFavorites(timeZone.id)

  suspend fun removeFromFavorites(timeZone: FavoriteZone) =
    dao.removeFromFavorites(timeZone.timeZone.id)

  suspend fun updateLabel(timeZone: FavoriteZone, label: String) =
    dao.updateLabel(timeZone.timeZone.id, label)

  suspend fun filter(searchQuery: String, locale: ULocale): List<SearchResultZone> =
    withContext(Dispatchers.IO) {
      val favorites = dao.getFavorites().first().map { it.id }
      val timezones = getAllZones(locale).filter { it.timeZone.id !in favorites }
      if (searchQuery.isBlank()) return@withContext timezones.sortedBy { it.name }

      val query = searchQuery.trim()
      timezones
        .mapNotNull { zone ->
          ensureActive()
          val rank = searchRank(zone.name, query) ?: searchRank(zone.region, query)
          rank?.let { zone.copy(rank = it) }
        }
        .sortedBy { it.rank }
    }

  private fun CoroutineScope.getAllZones(locale: ULocale): List<SearchResultZone> {
    allZones?.let { (cachedLocale, zones) -> if (cachedLocale == locale) return zones }

    val timeZoneNames = TimeZoneNames.getInstance(locale)
    val localeDisplayNames = LocaleDisplayNames.getInstance(locale)
    val zones =
      TimeZone.getAvailableIDs().map { id ->
        // a newer query cancels this one, don't finish the list for it
        ensureActive()
        val timeZone = TimeZone.getTimeZone(id)
        val regionName = timeZone.regionName(timeZoneNames, localeDisplayNames)
        SearchResultZone(timeZone, timeZone.displayName(locale), regionName, 0)
      }
    allZones = locale to zones
    return zones
  }
}
