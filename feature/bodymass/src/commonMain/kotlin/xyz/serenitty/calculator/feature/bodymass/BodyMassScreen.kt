/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.bodymass

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.isEqualTo
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.DrawerButton
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ScaffoldWithTopBar
import xyz.serenitty.calculator.core.ui.TextFieldBox
import xyz.serenitty.calculator.core.ui.TextFieldRow
import xyz.serenitty.calculator.core.ui.ToggleRow
import xyz.serenitty.calculator.core.ui.textfield.NumberField
import xyz.serenitty.calculator.feature.bodymass.components.BodyMassResult

@Composable
internal fun BodyMassScreen(openDrawer: () -> Unit) {
  val viewModel: BodyMassViewModel = metroViewModel()
  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value ?: return EmptyScreen()
  val weightUnit =
    stringResource(
      if (uiState.isMetric) Res.string.unit_kilogram_short else Res.string.unit_pound_short
    )

  ScaffoldWithTopBar(
    title = { Text(stringResource(Res.string.body_mass_title)) },
    navigationIcon = { DrawerButton(openDrawer) },
  ) { paddingValues ->
    Column(
      modifier =
        Modifier.verticalScroll(rememberScrollState())
          .padding(paddingValues)
          .consumeWindowInsets(paddingValues)
          .padding(Sizes.large)
          .fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(Sizes.large),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      ToggleRow(
        options = listOf(true, false),
        selected = uiState.isMetric,
        onSelect = viewModel::updateIsMetric,
        spacing = Sizes.large,
      ) { isMetric ->
        Text(
          stringResource(
            if (isMetric) Res.string.body_mass_metric else Res.string.body_mass_imperial
          )
        )
      }

      BodyMassInput(viewModel, uiState, weightUnit)

      AnimatedContent(
        modifier = Modifier.fillMaxWidth(),
        targetState = uiState.result,
        transitionSpec = { (fadeIn() togetherWith fadeOut()) using SizeTransform(false) },
        label = "Body mass value visibility",
      ) { result ->
        if (result.isEqualTo(KBigDecimal.ZERO)) return@AnimatedContent

        BodyMassResult(
          value = result,
          range = uiState.normalWeightRange,
          rangeSuffix = weightUnit,
          formatterSymbols = uiState.formatterSymbols,
        )
      }
    }
  }
}

@Composable
private fun BodyMassInput(
  viewModel: BodyMassViewModel,
  uiState: BodyMassUIState,
  weightUnit: String,
) {
  val height = stringResource(Res.string.body_mass_height)
  val weight = stringResource(Res.string.body_mass_weight)
  val symbols = uiState.formatterSymbols
  TextFieldBox(modifier = Modifier.fillMaxWidth()) {
    Crossfade(targetState = uiState.isMetric, label = "Measurement system change") { isMetric ->
      TextFieldRow {
        if (isMetric) {
          val centimeter = stringResource(Res.string.unit_centimeter_short)
          BodyMassField(viewModel.height1, "$height, $centimeter", symbols)
        } else {
          val foot = stringResource(Res.string.unit_foot_short)
          val inch = stringResource(Res.string.unit_inch_short)
          BodyMassField(viewModel.height1, "$height, $foot", symbols)
          BodyMassField(viewModel.height2, "$height, $inch", symbols)
        }
      }
    }
    TextFieldRow {
      BodyMassField(viewModel.weight, "$weight, $weightUnit", symbols, ImeAction.Done)
    }
  }
}

@Composable
private fun RowScope.BodyMassField(
  state: TextFieldState,
  label: String,
  formatterSymbols: FormatterSymbols,
  imeAction: ImeAction = ImeAction.Next,
) {
  NumberField(
    modifier = Modifier.weight(1f),
    state = state,
    label = label,
    formatterSymbols = formatterSymbols,
    maxValue = MAX_BODY_MASS_INPUT_VALUE,
    imeAction = imeAction,
  )
}

private const val MAX_BODY_MASS_INPUT_VALUE = 999.0
