/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.tools.compoundinterest

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.ui.TextFieldBox
import xyz.serenitty.calculator.core.ui.TextFieldRow
import xyz.serenitty.calculator.core.ui.ToggleRow
import xyz.serenitty.calculator.core.ui.textfield.NumberField
import xyz.serenitty.calculator.feature.tools.ResultBlock
import xyz.serenitty.calculator.feature.tools.ToolScaffold
import xyz.serenitty.calculator.feature.tools.format
import xyz.serenitty.calculator.feature.tools.toNumber

@Composable
internal fun CompoundInterestScreen(prefs: FormatterPreferences, openDrawer: () -> Unit) {
  val deposit = rememberTextFieldState()
  val rate = rememberTextFieldState()
  val years = rememberTextFieldState()
  var frequency by rememberSaveable { mutableStateOf(DepositFrequency.ONCE) }
  val result by
    remember(frequency) {
      derivedStateOf {
        val depositValue = deposit.toNumber() ?: return@derivedStateOf null
        val rateValue = rate.toNumber() ?: return@derivedStateOf null
        val yearsValue = years.text.toString().toIntOrNull()?.takeIf { it > 0 }
        yearsValue ?: return@derivedStateOf null
        compoundInterest(depositValue, rateValue, yearsValue, frequency)
      }
    }

  ToolScaffold(
    title = stringResource(Res.string.compound_interest_title),
    openDrawer = openDrawer,
  ) {
    TextFieldBox(modifier = Modifier.fillMaxWidth()) {
      TextFieldRow {
        NumberField(
          Modifier.fillMaxWidth(),
          deposit,
          stringResource(Res.string.compound_interest_deposit),
          prefs.formatterSymbols,
        )
      }
      TextFieldRow {
        NumberField(
          Modifier.weight(1f),
          rate,
          stringResource(Res.string.compound_interest_rate),
          prefs.formatterSymbols,
          maxValue = MAX_RATE,
        )
        NumberField(
          Modifier.weight(1f),
          years,
          stringResource(Res.string.compound_interest_years),
          prefs.formatterSymbols,
          maxValue = MAX_YEARS,
          allowFraction = false,
          imeAction = ImeAction.Done,
        )
      }
    }

    ToggleRow(
      options = DepositFrequency.entries,
      selected = frequency,
      onSelect = { frequency = it },
    ) { option ->
      Text(stringResource(option.label))
    }

    val value = result ?: return@ToolScaffold
    ResultBlock(
      value = value.balance.format(prefs),
      label = stringResource(Res.string.compound_interest_total),
    )
    ResultBlock(
      value = value.deposited.format(prefs),
      label = stringResource(Res.string.compound_interest_deposited),
    )
    ResultBlock(
      value = value.interest.format(prefs),
      label = stringResource(Res.string.compound_interest_interest),
    )
    value.gainPercent?.let {
      ResultBlock(
        value = "${it.format(prefs)}%",
        label = stringResource(Res.string.compound_interest_gain),
      )
    }
  }
}

private val DepositFrequency.label: StringResource
  get() =
    when (this) {
      DepositFrequency.ONCE -> Res.string.compound_interest_once
      DepositFrequency.MONTHLY -> Res.string.compound_interest_monthly
      DepositFrequency.YEARLY -> Res.string.compound_interest_yearly
    }

private const val MAX_RATE = 1_000.0
private const val MAX_YEARS = 100.0
