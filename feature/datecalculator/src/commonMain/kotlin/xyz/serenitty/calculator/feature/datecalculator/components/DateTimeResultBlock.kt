/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.ui.PagedIsland
import xyz.serenitty.calculator.core.ui.textfield.formatExpression
import xyz.serenitty.calculator.feature.datecalculator.difference.InstantDifference

/** The difference first, then one page per unit with the whole span in it. */
@Composable
internal fun DateTimeResultBlock(diff: InstantDifference, prefs: FormatterPreferences) {
  val totals =
    listOf(
      Res.string.date_calculator_years to diff.sumYears,
      Res.string.date_calculator_months to diff.sumMonths,
      Res.string.date_calculator_weeks to diff.sumWeeks,
      Res.string.date_calculator_days to diff.sumDays,
      Res.string.date_calculator_hours to diff.sumHours,
      Res.string.date_calculator_minutes to diff.sumMinutes,
    )

  PagedIsland(
    pageCount = totals.size + 1,
    backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
  ) { currentPage ->
    if (currentPage == 0) {
      ResultPage(Res.string.date_calculator_difference) { DifferenceParts(diff, prefs) }
    } else {
      val (unit, total) = totals[currentPage - 1]
      ResultPage(unit) {
        val text = remember(total, prefs) { total.format(prefs) }
        Text(text = text, style = MaterialTheme.typography.displaySmall)
      }
    }
  }
}

@Composable
private fun ResultPage(title: StringResource, content: @Composable () -> Unit) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(text = stringResource(title), style = MaterialTheme.typography.labelMedium)
    SelectionContainer(content = content)
  }
}

@Composable
private fun DifferenceParts(diff: InstantDifference, prefs: FormatterPreferences) {
  val parts =
    listOf(
      Res.string.date_calculator_years to diff.years,
      Res.string.date_calculator_months to diff.months,
      Res.string.date_calculator_days to diff.days,
      Res.string.date_calculator_hours to diff.hours,
      Res.string.date_calculator_minutes to diff.minutes,
    )
  Column {
    parts
      .filter { (_, value) -> value > 0 }
      .forEach { (unit, value) ->
        Text(
          text = "${stringResource(unit)}: ${KBigDecimal.valueOf(value).format(prefs)}",
          style = MaterialTheme.typography.displaySmall,
        )
      }
  }
}

private fun KBigDecimal.format(prefs: FormatterPreferences): String =
  toFormattedString(prefs.digitsPrecision, prefs.outputFormat)
    .formatExpression(prefs.formatterSymbols)
