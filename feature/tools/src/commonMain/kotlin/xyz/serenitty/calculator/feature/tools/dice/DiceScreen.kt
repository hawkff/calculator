/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.tools.dice

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.OutputFormat
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.ui.TextFieldBox
import xyz.serenitty.calculator.core.ui.TextFieldRow
import xyz.serenitty.calculator.core.ui.textfield.NumberField
import xyz.serenitty.calculator.core.ui.textfield.formatExpression
import xyz.serenitty.calculator.feature.tools.ResultBlock
import xyz.serenitty.calculator.feature.tools.ToolScaffold
import xyz.serenitty.calculator.feature.tools.format

@Composable
internal fun DiceScreen(prefs: FormatterPreferences, openDrawer: () -> Unit) {
  val dice = rememberTextFieldState("2")
  val sides = rememberTextFieldState("6")
  val target = rememberTextFieldState()
  val diceValue by remember {
    derivedStateOf { dice.text.toString().toIntOrNull()?.takeIf { it >= 1 } }
  }
  val sidesValue by remember {
    derivedStateOf { sides.text.toString().toIntOrNull()?.takeIf { it >= 2 } }
  }
  val targetValue by remember { derivedStateOf { target.text.toString().toIntOrNull() } }

  ToolScaffold(title = stringResource(Res.string.dice_title), openDrawer = openDrawer) {
    TextFieldBox(modifier = Modifier.fillMaxWidth()) {
      TextFieldRow {
        NumberField(
          Modifier.weight(1f),
          dice,
          stringResource(Res.string.dice_count),
          prefs.formatterSymbols,
          maxValue = MAX_DICE,
          allowFraction = false,
        )
        NumberField(
          Modifier.weight(1f),
          sides,
          stringResource(Res.string.dice_sides),
          prefs.formatterSymbols,
          maxValue = MAX_SIDES,
          allowFraction = false,
        )
      }
      TextFieldRow {
        NumberField(
          Modifier.fillMaxWidth(),
          target,
          stringResource(Res.string.dice_target),
          prefs.formatterSymbols,
          maxValue = MAX_DICE * MAX_SIDES,
          allowFraction = false,
          imeAction = ImeAction.Done,
        )
      }
    }

    val count = diceValue ?: return@ToolScaffold
    val faces = sidesValue ?: return@ToolScaffold
    val lowest = KBigDecimal.valueOf(count.toLong()).format(prefs)
    val highest = KBigDecimal.valueOf(count.toLong() * faces).format(prefs)
    ResultBlock(value = "$lowest – $highest", label = stringResource(Res.string.dice_range))
    ResultBlock(
      // n × (sides + 1) ÷ 2 has at most one decimal place
      value =
        KBigDecimal.valueOf(count * (faces + 1L))
          .divide(TWO, 1, KRoundingMode.HALF_EVEN)
          .format(prefs),
      label = stringResource(Res.string.dice_average),
    )

    val sum = targetValue ?: return@ToolScaffold
    val distribution = remember(count, faces) { diceSumDistribution(count, faces) }
    val probability = remember(distribution, sum) { diceProbability(distribution, sum) }
    ResultBlock(
      value = probability.exactly.toPercent(prefs),
      label = stringResource(Res.string.dice_exactly, sum.toString()),
    )
    ResultBlock(
      value = probability.atLeast.toPercent(prefs),
      label = stringResource(Res.string.dice_at_least, sum.toString()),
    )
    ResultBlock(
      value = probability.atMost.toPercent(prefs),
      label = stringResource(Res.string.dice_at_most, sum.toString()),
    )
  }
}

// tiny chances get an exponent instead of a long row of zeros
private fun Double.toPercent(prefs: FormatterPreferences): String =
  percentOf(this)
    .toFormattedString(prefs.digitsPrecision, OutputFormat.ALLOW_ENGINEERING)
    .formatExpression(prefs.formatterSymbols) + "%"

private const val MAX_DICE = 100.0
private const val MAX_SIDES = 100.0
private val TWO = KBigDecimal("2")
