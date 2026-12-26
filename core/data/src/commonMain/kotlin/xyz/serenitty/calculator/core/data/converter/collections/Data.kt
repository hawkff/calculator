/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.data.converter.collections

import calculator.core.common.generated.resources.*
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit

private val unit = UnitRows(UnitGroup.DATA)

internal val dataCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(bit, "1", unit_bit, unit_bit_short),
        unit(kibibit, "1024", unit_kibibit, unit_kibibit_short),
        unit(kilobit, "1000", unit_kilobit, unit_kilobit_short),
        unit(megabit, "1000000", unit_megabit, unit_megabit_short),
        unit(mebibit, "1048576", unit_mebibit, unit_mebibit_short),
        unit(gigabit, "1000000000", unit_gigabit, unit_gigabit_short),
        unit(gibibit, "1073741824", unit_gibibit, unit_gibibit_short),
        unit(terabit, "1000000000000", unit_terabit, unit_terabit_short),
        unit(petabit, "1000000000000000", unit_petabit, unit_petabit_short),
        unit(exabit, "1000000000000000000", unit_exabit, unit_exabit_short),
        unit(byte, "8", unit_byte, unit_byte_short),
        unit(kibibyte, "8192", unit_kibibyte, unit_kibibyte_short),
        unit(kilobyte, "8000", unit_kilobyte, unit_kilobyte_short),
        unit(megabyte, "8000000", unit_megabyte, unit_megabyte_short),
        unit(mebibyte, "8388608", unit_mebibyte, unit_mebibyte_short),
        unit(gigabyte, "8000000000", unit_gigabyte, unit_gigabyte_short),
        unit(gibibyte, "8589934592", unit_gibibyte, unit_gibibyte_short),
        unit(terabyte, "8000000000000", unit_terabyte, unit_terabyte_short),
        unit(petabyte, "8000000000000000", unit_petabyte, unit_petabyte_short),
        unit(exabyte, "8000000000000000000", unit_exabyte, unit_exabyte_short),
      )
    }
  }
}
