/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.duration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import calculator.core.common.generated.resources.*
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.MAX_SCALE
import xyz.serenitty.calculator.core.common.OutputFormat
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.textfield.formatExpression

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class DurationViewModel(formatterPrefsRepository: FormatterPrefsRepository) : ViewModel() {
  private val input = TextFieldState()

  internal val uiState =
    combine(
        snapshotFlow { input.text.toString() }.mapLatest(::evaluateDuration),
        formatterPrefsRepository.prefs,
      ) { seconds, prefs ->
        DurationUIState(input, seconds, prefs.digitsPrecision, prefs.formatterSymbols)
      }
      .stateIn(viewModelScope, null)

  /** Continue from the result, like pressing equals in the calculator */
  internal fun useResult() {
    val seconds = uiState.value?.seconds ?: return
    input.setTextAndPlaceCursorAtEnd(durationInputText(seconds))
  }
}

internal data class DurationUIState(
  val input: TextFieldState,
  val seconds: KBigDecimal?,
  val precision: Int,
  val formatterSymbols: FormatterSymbols,
)

@Composable
internal fun DurationPage() {
  val viewModel: DurationViewModel = metroViewModel()
  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value ?: return EmptyScreen()

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Sizes.large),
    verticalArrangement = Arrangement.spacedBy(Sizes.large),
  ) {
    OutlinedTextField(
      state = uiState.input,
      modifier = Modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.large,
      label = { Text(stringResource(Res.string.duration_input)) },
      supportingText = { Text(stringResource(Res.string.duration_hint)) },
      lineLimits = TextFieldLineLimits.SingleLine,
      // letters are needed for units
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
    )

    val seconds = uiState.seconds ?: return@Column
    val totals =
      remember(seconds, uiState.precision, uiState.formatterSymbols) {
        listOf(HOUR, MINUTE, KBigDecimal.ONE).map { unitSeconds ->
          seconds
            .divide(unitSeconds, MAX_SCALE, KRoundingMode.HALF_EVEN)
            .toFormattedString(uiState.precision, OutputFormat.PLAIN)
            .formatExpression(uiState.formatterSymbols)
        }
      }
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(MaterialTheme.shapes.extraLarge)
          .background(MaterialTheme.colorScheme.tertiaryContainer)
          .padding(Sizes.large),
      verticalArrangement = Arrangement.spacedBy(Sizes.small),
    ) {
      val color = MaterialTheme.colorScheme.onTertiaryContainer
      Text(
        text = remember(seconds) { formatDuration(seconds) },
        style = MaterialTheme.typography.displaySmall,
        color = color,
      )
      listOf(
          Res.string.date_calculator_hours,
          Res.string.date_calculator_minutes,
          Res.string.duration_seconds,
        )
        .zip(totals)
        .forEach { (label, value) ->
          Text(
            text = "${stringResource(label)}: $value",
            style = MaterialTheme.typography.bodyLarge,
            color = color,
          )
        }
    }
    TextButton(onClick = viewModel::useResult, shapes = ButtonDefaults.shapes()) {
      Text(stringResource(Res.string.duration_use_result))
    }
  }
}

private val HOUR = KBigDecimal("3600")
private val MINUTE = KBigDecimal("60")
