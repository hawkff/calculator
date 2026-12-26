/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.converter

import xyz.serenitty.calculator.core.common.Logger
import xyz.serenitty.calculator.core.data.converter.UnitsRepository
import xyz.serenitty.calculator.core.database.ConverterWidgetUnitPairEntity
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit

internal data class SelectedUnitPair(val id: Int = 0, val from: BasicUnit, val to: BasicUnit)

internal fun entityListToDomainList(
  unitsRepo: UnitsRepository,
  entities: List<ConverterWidgetUnitPairEntity>,
): List<SelectedUnitPair> =
  entities.mapNotNull { entity ->
    val from = unitsRepo.getByIdOrNull(entity.unitFromId)
    val to = unitsRepo.getByIdOrNull(entity.unitToId)
    if (from == null || to == null) {
      Logger.w(tag = ConverterWidget.LOG_TAG) { "Skipped a pair with an unknown unit" }
      return@mapNotNull null
    }
    SelectedUnitPair(id = entity.entityId, from = from, to = to)
  }
