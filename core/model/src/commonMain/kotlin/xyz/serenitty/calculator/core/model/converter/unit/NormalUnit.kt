/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.model.converter.unit

import org.jetbrains.compose.resources.StringResource
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.isEqualTo
import xyz.serenitty.calculator.core.common.setMaxScale
import xyz.serenitty.calculator.core.model.converter.UnitGroup

data class NormalUnit(
  override val id: String,
  override val factor: KBigDecimal,
  override val group: UnitGroup,
  override val displayName: StringResource,
  override val shortName: StringResource,
  override val backward: Boolean = false,
) : BasicUnit.Default {
  override fun convert(unitTo: BasicUnit.Default, value: KBigDecimal): KBigDecimal {
    if (value.isEqualTo(KBigDecimal.ZERO)) return KBigDecimal.ZERO
    return when {
      // BACKWARD -> BACKWARD
      backward and unitTo.backward -> unitTo.factor.setMaxScale().multiply(value).div(this.factor)

      // BACKWARD -> FORWARD
      backward and !unitTo.backward -> this.factor.setMaxScale().div(unitTo.factor).div(value)

      // FORWARD -> BACKWARD
      !backward and unitTo.backward -> unitTo.factor.setMaxScale().div(this.factor).div(value)

      // FORWARD -> FORWARD
      else -> this.factor.setMaxScale().multiply(value).div(unitTo.factor)
    }
    // multiplication increases scale
    .setMaxScale()
  }
}
