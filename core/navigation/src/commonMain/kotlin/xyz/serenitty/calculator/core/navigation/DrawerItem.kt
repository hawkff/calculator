/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.AccessibilityNew
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Calculate
import xyz.serenitty.calculator.core.designsystem.icons.symbols.CalculateFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Casino
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Code
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Edit
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Event
import xyz.serenitty.calculator.core.designsystem.icons.symbols.EventFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Savings
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Schedule
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ScheduleFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Sell
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Settings
import xyz.serenitty.calculator.core.designsystem.icons.symbols.SettingsFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.SwapHoriz
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols

sealed class DrawerItem(
  val topLevelRoute: TopLevelRoute,
  val name: StringResource,
  val defaultIcon: ImageVector,
  val selectedIcon: ImageVector = defaultIcon,
)

data object CalculatorDrawerItem :
  DrawerItem(
    CalculatorStartRoute,
    Res.string.calculator_title,
    Symbols.Calculate,
    Symbols.CalculateFill,
  )

data object ConverterDrawerItem :
  DrawerItem(ConverterStartRoute(), Res.string.converter_title, Symbols.SwapHoriz)

data object ProgrammerDrawerItem :
  DrawerItem(ProgrammerStartRoute, Res.string.programmer_title, Symbols.Code)

data object DateCalculatorDrawerItem :
  DrawerItem(
    DateCalculatorStartRoute,
    Res.string.date_calculator_title,
    Symbols.Event,
    Symbols.EventFill,
  )

data object TimeZonesDrawerItem :
  DrawerItem(TimeZoneStartRoute, Res.string.time_zone_title, Symbols.Schedule, Symbols.ScheduleFill)

data object BodyMassDrawerItem :
  DrawerItem(BodyMassStartRoute, Res.string.body_mass_title, Symbols.AccessibilityNew)

data object PriceComparisonDrawerItem :
  DrawerItem(PriceComparisonStartRoute, Res.string.price_comparison_title, Symbols.Sell)

data object CompoundInterestDrawerItem :
  DrawerItem(CompoundInterestStartRoute, Res.string.compound_interest_title, Symbols.Savings)

data object DiceDrawerItem : DrawerItem(DiceStartRoute, Res.string.dice_title, Symbols.Casino)

data object MathNotesDrawerItem :
  DrawerItem(MathNotesStartRoute, Res.string.math_notes_title, Symbols.Edit)

data object SettingsDrawerItem :
  DrawerItem(SettingsStartRoute, Res.string.settings_title, Symbols.Settings, Symbols.SettingsFill)

val mainDrawerItems: List<DrawerItem> =
  listOf(
    CalculatorDrawerItem,
    MathNotesDrawerItem,
    ConverterDrawerItem,
    ProgrammerDrawerItem,
    DateCalculatorDrawerItem,
    TimeZonesDrawerItem,
    BodyMassDrawerItem,
    PriceComparisonDrawerItem,
    CompoundInterestDrawerItem,
    DiceDrawerItem,
  )

val additionalDrawerItems: List<DrawerItem> = listOf(SettingsDrawerItem)
