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

private val unit = UnitRows(UnitGroup.PREFIX)

val prefixCollection: List<BasicUnit> by lazy {
  with(Res.string) {
    with(UnitID) {
      listOf(
        unit(prefix_quetta, "1000000000000000000000000000000", unit_prefix_quetta, unit_prefix_quetta_short),
        unit(prefix_ronna, "1000000000000000000000000000", unit_prefix_ronna, unit_prefix_ronna_short),
        unit(prefix_yotta, "1000000000000000000000000", unit_prefix_yotta, unit_prefix_yotta_short),
        unit(prefix_zetta, "1000000000000000000000", unit_prefix_zetta, unit_prefix_zetta_short),
        unit(prefix_exa, "1000000000000000000", unit_prefix_exa, unit_prefix_exa_short),
        unit(prefix_peta, "1000000000000000", unit_prefix_peta, unit_prefix_peta_short),
        unit(prefix_tera, "1000000000000", unit_prefix_tera, unit_prefix_tera_short),
        unit(prefix_giga, "1000000000", unit_prefix_giga, unit_prefix_giga_short),
        unit(prefix_mega, "1000000", unit_prefix_mega, unit_prefix_mega_short),
        unit(prefix_kilo, "1000", unit_prefix_kilo, unit_prefix_kilo_short),
        unit(prefix_hecto, "100", unit_prefix_hecto, unit_prefix_hecto_short),
        unit(prefix_deca, "10", unit_prefix_deca, unit_prefix_deca_short),
        unit(prefix_base, "1", unit_prefix_base, unit_prefix_base_short),
        unit(prefix_deci, "0.1", unit_prefix_deci, unit_prefix_deci_short),
        unit(prefix_centi, "0.01", unit_prefix_centi, unit_prefix_centi_short),
        unit(prefix_milli, "0.001", unit_prefix_milli, unit_prefix_milli_short),
        unit(prefix_micro, "0.000001", unit_prefix_micro, unit_prefix_micro_short),
        unit(prefix_nano, "0.000000001", unit_prefix_nano, unit_prefix_nano_short),
        unit(prefix_pico, "0.000000000001", unit_prefix_pico, unit_prefix_pico_short),
        unit(prefix_femto, "0.000000000000001", unit_prefix_femto, unit_prefix_femto_short),
        unit(prefix_atto, "0.000000000000000001", unit_prefix_atto, unit_prefix_atto_short),
        unit(prefix_zepto, "0.000000000000000000001", unit_prefix_zepto, unit_prefix_zepto_short),
        unit(prefix_yocto, "0.000000000000000000000001", unit_prefix_yocto, unit_prefix_yocto_short),
        unit(prefix_ronto, "0.000000000000000000000000001", unit_prefix_ronto, unit_prefix_ronto_short),
        unit(prefix_quecto, "0.000000000000000000000000000001", unit_prefix_quecto, unit_prefix_quecto_short),
      )
    }
  }
}
