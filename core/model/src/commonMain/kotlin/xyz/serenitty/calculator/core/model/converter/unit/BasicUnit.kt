/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.model.converter.unit

import org.jetbrains.compose.resources.StringResource
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.model.converter.UnitGroup

sealed interface BasicUnit {
  val id: String
  val group: UnitGroup
  val displayName: StringResource
  val shortName: StringResource
  val factor: KBigDecimal

  interface NumberBase : BasicUnit {
    fun convert(unitTo: NumberBase, value: String): String
  }

  interface Default : BasicUnit {
    val backward: Boolean

    fun convert(unitTo: Default, value: KBigDecimal): KBigDecimal
  }
}
