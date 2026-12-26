/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ActivityZone
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ActivityZoneFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Airwave
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Asterisk
import xyz.serenitty.calculator.core.designsystem.icons.symbols.BacklightHigh
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Close
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Code
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Compress
import xyz.serenitty.calculator.core.designsystem.icons.symbols.DeviceThermostat
import xyz.serenitty.calculator.core.designsystem.icons.symbols.DiagonalLine
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Download
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ElectricBolt
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ElectricBoltFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ElectricRickshaw
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ElectricRickshawFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Energy
import xyz.serenitty.calculator.core.designsystem.icons.symbols.FastForward
import xyz.serenitty.calculator.core.designsystem.icons.symbols.FastForwardFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.FitnessCenter
import xyz.serenitty.calculator.core.designsystem.icons.symbols.HardDrive2
import xyz.serenitty.calculator.core.designsystem.icons.symbols.HardDrive2Fill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.KeyboardArrowDown
import xyz.serenitty.calculator.core.designsystem.icons.symbols.KeyboardArrowUp
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Lightbulb
import xyz.serenitty.calculator.core.designsystem.icons.symbols.LightbulbFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.LocalGasStation
import xyz.serenitty.calculator.core.designsystem.icons.symbols.LocalGasStationFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Power
import xyz.serenitty.calculator.core.designsystem.icons.symbols.PowerFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Schedule
import xyz.serenitty.calculator.core.designsystem.icons.symbols.ScheduleFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Settings
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Speed
import xyz.serenitty.calculator.core.designsystem.icons.symbols.SpeedFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Straighten
import xyz.serenitty.calculator.core.designsystem.icons.symbols.StraightenFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.icons.symbols.WaterMedium
import xyz.serenitty.calculator.core.designsystem.icons.symbols.WaterMediumFill
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Weight
import xyz.serenitty.calculator.core.designsystem.icons.symbols.WeightFill
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.ui.AssistChip
import xyz.serenitty.calculator.core.ui.FilterChip

/**
 * Two rows of chips, all of them after a tap on the arrow. The first chip clears the filter, the
 * last one opens the settings of the groups.
 */
@Composable
internal fun UnitGroupFilter(
  modifier: Modifier,
  items: List<UnitGroup>,
  chosenUnitGroup: UnitGroup?,
  selectAction: (UnitGroup?) -> Unit,
  navigateToSettingsAction: () -> Unit,
  showIcons: Boolean,
) {
  var expanded by remember { mutableStateOf(false) }
  val chipModifier = Modifier.padding(horizontal = Sizes.extraSmall)

  AnimatedContent(
    targetState = expanded,
    transitionSpec = {
      expandVertically(expandFrom = Alignment.Top) { it } + fadeIn() togetherWith
        shrinkVertically(shrinkTowards = Alignment.Top) { it } + fadeOut()
    },
    label = "Expand chips row",
  ) { isExpanded ->
    FlexRow(
      modifier = modifier,
      maxRows = if (isExpanded) Int.MAX_VALUE else 2,
      mainContent = {
        AssistChip(
          modifier = chipModifier,
          onClick = { selectAction(null) },
          imageVector = Symbols.Close,
          contentDescription = stringResource(Res.string.common_clear),
        )

        items.forEach { item ->
          val selected = item == chosenUnitGroup
          val icons = if (showIcons) item.icons else null
          FilterChip(
            modifier = chipModifier,
            isSelected = selected,
            onClick = {
              selectAction(if (selected) null else item)
              expanded = false
            },
            label = stringResource(item.res),
            unselectedIcon = icons?.first,
            selectedIcon = icons?.second,
          )
        }

        AssistChip(
          modifier = chipModifier,
          onClick = navigateToSettingsAction,
          imageVector = Symbols.Settings,
          contentDescription = stringResource(Res.string.common_open_settings),
        )

        if (isExpanded) {
          AssistChip(
            modifier = chipModifier,
            onClick = { expanded = false },
            imageVector = Symbols.KeyboardArrowUp,
            contentDescription = stringResource(Res.string.common_expand_less_description),
          )
        }
      },
      expandContent = {
        AssistChip(
          modifier = chipModifier,
          onClick = { expanded = true },
          imageVector = Symbols.KeyboardArrowDown,
          contentDescription = stringResource(Res.string.common_expand_more_description),
        )
      },
    )
  }
}

/** Places [mainContent] in up to [maxRows] rows. What doesn't fit gives way to [expandContent]. */
@Composable
private fun FlexRow(
  modifier: Modifier,
  maxRows: Int,
  mainContent: @Composable () -> Unit,
  expandContent: @Composable () -> Unit,
) {
  SubcomposeLayout(modifier = modifier) { constraints ->
    val itemConstraints = constraints.copy(minWidth = 0, minHeight = 0)
    val rowWidth = constraints.maxWidth

    val measurables = subcompose(FlexRowSlots.Main, mainContent)
    val expandItems =
      subcompose(FlexRowSlots.Expand, expandContent).map { it.measure(itemConstraints) }
    val expandWidth = expandItems.sumOf { it.width }

    val rows = mutableListOf(mutableListOf<Placeable>())
    var widthLeft = rowWidth
    for ((index, measurable) in measurables.withIndex()) {
      val item = measurable.measure(itemConstraints)
      val isLastRow = rows.size >= maxRows
      // the last row keeps room for the arrow, unless this is the last item
      val reserved = if (isLastRow && index < measurables.lastIndex) expandWidth else 0
      if (widthLeft <= item.width + reserved) {
        if (isLastRow) {
          rows.last().addAll(expandItems)
          break
        }
        rows.add(mutableListOf())
        widthLeft = rowWidth
      }
      rows.last().add(item)
      widthLeft -= item.width
    }

    val rowHeights = rows.map { row -> row.maxOfOrNull { it.height } ?: 0 }
    layout(rowWidth, rowHeights.sum()) {
      var y = 0
      rows.forEachIndexed { index, row ->
        var x = 0
        row.forEach { item ->
          item.placeRelative(x, y)
          x += item.width
        }
        y += rowHeights[index]
      }
    }
  }
}

private enum class FlexRowSlots {
  Main,
  Expand,
}

/** Pair of unselected and selected icons */
private val UnitGroup.icons: Pair<ImageVector, ImageVector>
  get() =
    when (this) {
      UnitGroup.LENGTH -> Symbols.Straighten to Symbols.StraightenFill
      UnitGroup.MASS -> Symbols.Weight to Symbols.WeightFill
      UnitGroup.SPEED -> Symbols.Speed to Symbols.SpeedFill
      UnitGroup.TEMPERATURE -> Symbols.DeviceThermostat to Symbols.DeviceThermostat
      UnitGroup.AREA -> Symbols.ActivityZone to Symbols.ActivityZoneFill
      UnitGroup.TIME -> Symbols.Schedule to Symbols.ScheduleFill
      UnitGroup.VOLUME -> Symbols.WaterMedium to Symbols.WaterMediumFill
      UnitGroup.DATA -> Symbols.HardDrive2 to Symbols.HardDrive2Fill
      UnitGroup.PRESSURE -> Symbols.Compress to Symbols.Compress
      UnitGroup.ACCELERATION -> Symbols.FastForward to Symbols.FastForwardFill
      UnitGroup.ENERGY -> Symbols.Energy to Symbols.Energy
      UnitGroup.POWER -> Symbols.Power to Symbols.PowerFill
      UnitGroup.ANGLE -> Symbols.DiagonalLine to Symbols.DiagonalLine
      UnitGroup.DATA_TRANSFER -> Symbols.Download to Symbols.Download
      UnitGroup.FLUX -> Symbols.Lightbulb to Symbols.LightbulbFill
      UnitGroup.NUMBER_BASE -> Symbols.Code to Symbols.Code
      UnitGroup.ELECTROSTATIC_CAPACITANCE -> Symbols.ElectricBolt to Symbols.ElectricBoltFill
      UnitGroup.PREFIX -> Symbols.Asterisk to Symbols.Asterisk
      UnitGroup.FORCE -> Symbols.FitnessCenter to Symbols.FitnessCenter
      UnitGroup.TORQUE -> Symbols.ElectricRickshaw to Symbols.ElectricRickshawFill
      UnitGroup.FLOW_RATE -> Symbols.Airwave to Symbols.Airwave
      UnitGroup.LUMINANCE -> Symbols.BacklightHigh to Symbols.BacklightHigh
      UnitGroup.FUEL_CONSUMPTION -> Symbols.LocalGasStation to Symbols.LocalGasStationFill
    }
