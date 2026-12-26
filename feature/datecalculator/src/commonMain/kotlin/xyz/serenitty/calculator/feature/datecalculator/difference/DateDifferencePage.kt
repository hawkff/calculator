/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.difference

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.feature.datecalculator.components.DateTimeBlock
import xyz.serenitty.calculator.feature.datecalculator.components.DateTimeResultBlock

@Composable
internal fun DateDifferencePage() {
  val viewModel: DateDifferenceViewModel = metroViewModel()
  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value ?: return EmptyScreen()

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Sizes.large),
    verticalArrangement = Arrangement.spacedBy(Sizes.small),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(Sizes.small),
    ) {
      DateTimeBlock(
        modifier = Modifier.weight(1f),
        title = stringResource(Res.string.date_calculator_start),
        onUpdate = viewModel::setStartDate,
        dateTime = uiState.start,
      )
      DateTimeBlock(
        modifier = Modifier.weight(1f),
        title = stringResource(Res.string.date_calculator_end),
        onUpdate = viewModel::setEndDate,
        dateTime = uiState.end,
      )
    }

    AnimatedContent(
      targetState = uiState.result,
      label = "Result reveal",
      modifier = Modifier.fillMaxWidth(),
    ) { result ->
      if (result != null) DateTimeResultBlock(result, uiState.prefs)
    }
  }
}
