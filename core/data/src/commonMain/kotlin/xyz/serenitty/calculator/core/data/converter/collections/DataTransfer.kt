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

private val unit = UnitRows(UnitGroup.DATA_TRANSFER)

internal val dataTransferCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(bit_per_second, "1", unit_bit_per_second, unit_bit_per_second_short),
        unit(kibibit_per_second, "1024", unit_kibibit_per_second, unit_kibibit_per_second_short),
        unit(kilobit_per_second, "1000", unit_kilobit_per_second, unit_kilobit_per_second_short),
        unit(megabit_per_second, "1000000", unit_megabit_per_second, unit_megabit_per_second_short),
        unit(mebibit_per_second, "1048576", unit_mebibit_per_second, unit_mebibit_per_second_short),
        unit(gigabit_per_second, "1000000000", unit_gigabit_per_second, unit_gigabit_per_second_short),
        unit(gibibit_per_second, "1073741824", unit_gibibit_per_second, unit_gibibit_per_second_short),
        unit(terabit_per_second, "1000000000000", unit_terabit_per_second, unit_terabit_per_second_short),
        unit(petabit_per_second, "1000000000000000", unit_petabit_per_second, unit_petabit_per_second_short),
        unit(exabit_per_second, "1000000000000000000", unit_exabit_per_second, unit_exabit_per_second_short),
        unit(byte_per_second, "8", unit_byte_per_second, unit_byte_per_second_short),
        unit(kibibyte_per_second, "8192", unit_kibibyte_per_second, unit_kibibyte_per_second_short),
        unit(kilobyte_per_second, "8000", unit_kilobyte_per_second, unit_kilobyte_per_second_short),
        unit(megabyte_per_second, "8000000", unit_megabyte_per_second, unit_megabyte_per_second_short),
        unit(mebibyte_per_second, "8388608", unit_mebibyte_per_second, unit_mebibyte_per_second_short),
        unit(gigabyte_per_second, "8000000000", unit_gigabyte_per_second, unit_gigabyte_per_second_short),
        unit(gibibyte_per_second, "8589934592", unit_gibibyte_per_second, unit_gibibyte_per_second_short),
        unit(terabyte_per_second, "8000000000000", unit_terabyte_per_second, unit_terabyte_per_second_short),
        unit(petabyte_per_second, "8000000000000000", unit_petabyte_per_second, unit_petabyte_per_second_short),
        unit(exabyte_per_second, "8000000000000000000", unit_exabyte_per_second, unit_exabyte_per_second_short),
      )
    }
  }
}
