/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter.collections

import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit
import xyz.serenitty.calculator.core.model.converter.unit.NumberBaseUnit

private fun base(id: String, radix: String, name: StringResource, shortName: StringResource) =
  NumberBaseUnit(id, KBigDecimal(radix), UnitGroup.NUMBER_BASE, name, shortName)

internal val numberBaseCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        base(binary, "2.0", unit_binary, unit_binary_short),
        base(ternary, "3.0", unit_ternary, unit_ternary_short),
        base(quaternary, "4.0", unit_quaternary, unit_quaternary_short),
        base(quinary, "5.0", unit_quinary, unit_quinary_short),
        base(senary, "6.0", unit_senary, unit_senary_short),
        base(septenary, "7.0", unit_septenary, unit_septenary_short),
        base(octal, "8.0", unit_octal, unit_octal_short),
        base(nonary, "9.0", unit_nonary, unit_nonary_short),
        base(decimal, "10.0", unit_decimal, unit_decimal_short),
        base(undecimal, "11.0", unit_undecimal, unit_undecimal_short),
        base(duodecimal, "12.0", unit_duodecimal, unit_duodecimal_short),
        base(tridecimal, "13.0", unit_tridecimal, unit_tridecimal_short),
        base(tetradecimal, "14.0", unit_tetradecimal, unit_tetradecimal_short),
        base(pentadecimal, "15.0", unit_pentadecimal, unit_pentadecimal_short),
        base(hexadecimal, "16.0", unit_hexadecimal, unit_hexadecimal_short),
      )
    }
  }
}
