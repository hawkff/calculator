/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.model.converter

import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource

enum class UnitGroup(val res: StringResource) {
  // NOTE: This order is used as default for new users
  LENGTH(res = Res.string.unit_group_length),
  MASS(res = Res.string.unit_group_mass),
  SPEED(res = Res.string.unit_group_speed),
  TEMPERATURE(res = Res.string.unit_group_temperature),
  AREA(res = Res.string.unit_group_area),
  TIME(res = Res.string.unit_group_time),
  VOLUME(res = Res.string.unit_group_volume),
  DATA(res = Res.string.unit_group_data),
  PRESSURE(res = Res.string.unit_group_pressure),
  ACCELERATION(res = Res.string.unit_group_acceleration),
  ENERGY(res = Res.string.unit_group_energy),
  POWER(res = Res.string.unit_group_power),
  ANGLE(res = Res.string.unit_group_angle),
  DATA_TRANSFER(res = Res.string.unit_group_data_transfer),
  FLUX(res = Res.string.unit_group_flux),
  NUMBER_BASE(res = Res.string.unit_group_number_base),
  ELECTROSTATIC_CAPACITANCE(res = Res.string.unit_group_electrostatic_capacitance),
  PREFIX(res = Res.string.unit_group_prefix),
  FORCE(res = Res.string.unit_group_force),
  TORQUE(res = Res.string.unit_group_torque),
  FLOW_RATE(res = Res.string.unit_group_flow_rate),
  LUMINANCE(res = Res.string.unit_group_luminance),
  FUEL_CONSUMPTION(res = Res.string.unit_group_fuel_consumption),
}
