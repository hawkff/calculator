/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.bodymass

import android.icu.util.LocaleData
import android.icu.util.ULocale
import android.os.Build
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class BodyMassViewModel(formatterPrefsRepository: FormatterPrefsRepository) : ViewModel() {
  internal val height1 = TextFieldState()
  internal val height2 = TextFieldState()
  internal val weight = TextFieldState()
  private val isMetric = MutableStateFlow(getInitialIsMetric())
  private val numbers = snapshotFlow {
    Triple(height1.toNumber(), height2.toNumber(), weight.toNumber())
  }

  internal val uiState =
    combine(isMetric, numbers, formatterPrefsRepository.prefs) {
        isMetric,
        (height1, height2, weight),
        prefs ->
        BodyMassUIState(
          isMetric = isMetric,
          result =
            if (isMetric) calculateMetric(height1, weight)
            else calculateImperial(height1, height2, weight),
          normalWeightRange =
            if (isMetric) calculateNormalWeightMetric(height1)
            else calculateNormalWeightImperial(height1, height2),
          formatterSymbols = prefs.formatterSymbols,
        )
      }
      .flowOn(Dispatchers.Default)
      .stateIn(viewModelScope, null)

  internal fun updateIsMetric(newValue: Boolean) {
    isMetric.value = newValue
  }
}

/** The numbers and their unit system change together, so a label never shows another system. */
internal data class BodyMassUIState(
  val isMetric: Boolean,
  val result: KBigDecimal,
  val normalWeightRange: Pair<KBigDecimal, KBigDecimal>,
  val formatterSymbols: FormatterSymbols,
)

/** Zero while the text isn't a number yet: empty or a lone dot. */
private fun TextFieldState.toNumber(): KBigDecimal =
  text.toString().toBigDecimalOrNull() ?: KBigDecimal.ZERO

private fun getInitialIsMetric(): Boolean {
  if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return true
  return LocaleData.getMeasurementSystem(ULocale.getDefault()) != LocaleData.MeasurementSystem.US
}
