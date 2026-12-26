/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.model.converter.unit

import org.jetbrains.compose.resources.StringResource
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KBigInteger
import xyz.serenitty.calculator.core.model.converter.UnitGroup

data class NumberBaseUnit(
  override val id: String,
  override val factor: KBigDecimal,
  override val group: UnitGroup,
  override val displayName: StringResource,
  override val shortName: StringResource,
) : BasicUnit.NumberBase {
  override fun convert(unitTo: BasicUnit.NumberBase, value: String): String =
    KBigInteger(value, factor.intValueExact()).toString(unitTo.factor.intValueExact())
}
