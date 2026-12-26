/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.addsubtract

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Add
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Event
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Remove
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.TextFieldBox
import xyz.serenitty.calculator.core.ui.TextFieldRow
import xyz.serenitty.calculator.core.ui.ToggleRow
import xyz.serenitty.calculator.core.ui.textfield.NumberField
import xyz.serenitty.calculator.feature.datecalculator.components.DateTimeBlock

@Composable
internal fun AddSubtractPage() {
  val viewModel: AddSubtractViewModel = metroViewModel()
  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value ?: return EmptyScreen()

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Sizes.large),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    val isStartResultEqual = uiState.start == uiState.result
    AnimatedContent(
      targetState = isStartResultEqual,
      label = "Reveal result",
      transitionSpec = { fadeIn() togetherWith fadeOut() using SizeTransform() },
    ) { startResultEqual ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Sizes.small),
      ) {
        DateTimeBlock(
          modifier = Modifier.weight(1f),
          title = stringResource(Res.string.date_calculator_start),
          onUpdate = viewModel::updateStart,
          dateTime = uiState.start,
        )

        if (!startResultEqual) {
          DateTimeBlock(
            modifier = Modifier.weight(1f),
            title = stringResource(Res.string.date_calculator_end),
            dateTime = uiState.result,
          )
        }
      }
    }

    ToggleRow(
      options = listOf(true, false),
      selected = uiState.addition,
      onSelect = viewModel::updateAddition,
      spacing = Sizes.large,
    ) { addition ->
      if (addition) Icon(Symbols.Add, stringResource(Res.string.date_calculator_add))
      else Icon(Symbols.Remove, stringResource(Res.string.date_calculator_subtract))
    }

    PeriodInput(viewModel.fields, uiState.formatterSymbols)

    val context = LocalContext.current
    Button(
      onClick = { createEvent(context, uiState.start, uiState.result) },
      shapes = ButtonDefaults.shapes(),
      modifier = Modifier.fillMaxWidth().heightIn(ButtonDefaults.MediumContainerHeight),
      contentPadding = ButtonDefaults.TextButtonWithIconContentPadding,
      enabled = !isStartResultEqual,
    ) {
      Icon(
        imageVector = Symbols.Event,
        contentDescription = null,
        modifier = Modifier.size(ButtonDefaults.MediumIconSize),
      )
      Spacer(Modifier.size(ButtonDefaults.MediumIconSpacing))
      Text(
        text = stringResource(Res.string.date_calculator_create_event),
        style = ButtonDefaults.textStyleFor(ButtonDefaults.MediumContainerHeight),
      )
    }
  }
}

@Composable
private fun PeriodInput(fields: PeriodFields, symbols: FormatterSymbols) {
  TextFieldBox(modifier = Modifier.fillMaxWidth()) {
    TextFieldRow {
      PeriodField(fields.years, Res.string.date_calculator_years, maxValue = 9_999.0, symbols)
      PeriodField(fields.months, Res.string.date_calculator_months, maxValue = 9_999.0, symbols)
    }
    TextFieldRow {
      PeriodField(fields.weeks, Res.string.date_calculator_weeks, maxValue = 99_999.0, symbols)
      PeriodField(fields.days, Res.string.date_calculator_days, maxValue = 99_999.0, symbols)
    }
    TextFieldRow {
      PeriodField(fields.hours, Res.string.date_calculator_hours, maxValue = 9_999_999.0, symbols)
      PeriodField(
        state = fields.minutes,
        label = Res.string.date_calculator_minutes,
        maxValue = 99_999_999.0,
        formatterSymbols = symbols,
        imeAction = ImeAction.Done,
      )
    }
  }
}

@Composable
private fun RowScope.PeriodField(
  state: TextFieldState,
  label: StringResource,
  maxValue: Double,
  formatterSymbols: FormatterSymbols,
  imeAction: ImeAction = ImeAction.Next,
) {
  NumberField(
    modifier = Modifier.weight(1f),
    state = state,
    label = stringResource(label),
    formatterSymbols = formatterSymbols,
    maxValue = maxValue,
    allowFraction = false,
    imeAction = imeAction,
  )
}
