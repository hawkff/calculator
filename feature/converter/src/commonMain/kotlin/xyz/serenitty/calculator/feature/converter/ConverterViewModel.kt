/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.Logger
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.data.converter.ConverterResult
import xyz.serenitty.calculator.core.data.converter.UnitConverterRepository
import xyz.serenitty.calculator.core.data.converter.UnitsRepository
import xyz.serenitty.calculator.core.datastore.ConverterPrefsRepository
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository
import xyz.serenitty.calculator.core.datastore.KeypadPrefsRepository
import xyz.serenitty.calculator.core.evaluator.ExpressionException
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit
import xyz.serenitty.calculator.core.navigation.ConverterStartRoute
import xyz.serenitty.calculator.core.ui.textfield.observe

@AssistedInject
class ConverterViewModel(
  @Assisted private val args: ConverterStartRoute,
  private val converterPrefsRepository: ConverterPrefsRepository,
  private val unitsRepo: UnitsRepository,
  private val unitConverterRepo: UnitConverterRepository,
  formatterPrefsRepository: FormatterPrefsRepository,
  keypadPrefsRepository: KeypadPrefsRepository,
) : ViewModel() {
  @AssistedFactory
  @ManualViewModelAssistedFactoryKey
  @ContributesIntoMap(AppScope::class)
  fun interface Factory : ManualViewModelAssistedFactory {
    fun create(args: ConverterStartRoute): ConverterViewModel
  }

  private var _conversionJob: Job? = null
  private val _input1 = TextFieldState()
  private val _input2 = TextFieldState()
  private val _output = MutableStateFlow<ConverterResult>(ConverterResult.Loading)

  /** Units to convert from and to, null until they are loaded. */
  private val _units = MutableStateFlow<Pair<BasicUnit, BasicUnit>?>(null)

  /** Units that [_output] was converted between. */
  private var _outputUnits: Pair<BasicUnit, BasicUnit>? = null

  private val _loadUnitsJob = viewModelScope.launch { _units.value = initialUnits() }

  internal val uiState: StateFlow<ConverterUIState?> =
    combine(_output, _units, formatterPrefsRepository.prefs, keypadPrefsRepository.prefs) {
        result,
        units,
        formatterPrefs,
        keypadPrefs ->
        units?.let { (unitFrom, unitTo) ->
          ConverterUIState(
            input1 = _input1,
            input2 = _input2,
            result = result,
            unitFrom = unitFrom,
            unitTo = unitTo,
            formatterPrefs = formatterPrefs,
            keypadPrefs = keypadPrefs,
          )
        }
      }
      .stateIn(viewModelScope, null)

  internal suspend fun observeInput() {
    // other settings, like the last units, don't change the result
    val formatTimeFlow = converterPrefsRepository.prefs.map { it.formatTime }.distinctUntilChanged()

    combine(_input1.observe(), _input2.observe(), _units, formatTimeFlow) {
        input1,
        input2,
        units,
        formatTime ->
        if (units != null) convert(input1.toString(), input2.toString(), units, formatTime)
      }
      .collect()
  }

  internal fun updateUnitFrom(id: String) =
    viewModelScope.launch {
      val units = unitsRepo.getById(id) to unitsRepo.getById(unitsRepo.getPairId(id))
      // the saved units must not replace the new ones
      _loadUnitsJob.join()
      _units.value = units
      unitsRepo.incrementCounter(id)
      updateLatestUnits(units)
    }

  internal fun updateUnitTo(id: String) =
    viewModelScope.launch {
      _loadUnitsJob.join()
      val unitTo = unitsRepo.getById(id)
      val units = _units.updateAndGet { it?.copy(second = unitTo) } ?: return@launch
      unitsRepo.incrementCounter(id)
      updatePair(units)
    }

  internal fun swapUnits() {
    val units = _units.updateAndGet { it?.run { second to first } } ?: return
    viewModelScope.launch { updatePair(units) }
  }

  private fun convert(
    input1: String,
    input2: String,
    units: Pair<BasicUnit, BasicUnit>,
    formatTime: Boolean,
  ) {
    _conversionJob?.cancel()
    _conversionJob =
      viewModelScope.launch {
        val result =
          try {
            unitConverterRepo.convert(
              unitFromId = units.first.id,
              unitToId = units.second.id,
              value1 = input1.ifEmpty { "0" },
              value2 = input2.ifEmpty { "0" },
              formatTime = formatTime,
            )
          } catch (_: ExpressionException.DivideByZero) {
            ConverterResult.DivideByZeroError
          } catch (e: Exception) {
            Logger.w(e, TAG) { "Failed to convert" }
            // while an expression is typed the last result stays, but not an error or other units
            if (units == _outputUnits && _output.value != ConverterResult.DivideByZeroError) {
              return@launch
            }
            blankResult
          }
        // a cancelled conversion must not replace a newer result
        ensureActive()
        _outputUnits = units
        _output.value = result
      }
  }

  /** The units of a link or the last ones. Saved units may no longer exist after an update. */
  private suspend fun initialUnits(): Pair<BasicUnit, BasicUnit> {
    val prefs = converterPrefsRepository.prefs.first()
    return findUnits(args.unitFromId, args.unitToId)
      ?: findUnits(prefs.latestLeftSideUnit, prefs.latestRightSideUnit)
      ?: (unitsRepo.getById(UnitID.kilometer) to unitsRepo.getById(UnitID.mile))
  }

  private fun findUnits(unitFromId: String, unitToId: String): Pair<BasicUnit, BasicUnit>? {
    val unitFrom = unitsRepo.getByIdOrNull(unitFromId) ?: return null
    val unitTo = unitsRepo.getByIdOrNull(unitToId) ?: return null
    return if (unitFrom.group == unitTo.group) unitFrom to unitTo else null
  }

  private suspend fun updatePair(units: Pair<BasicUnit, BasicUnit>) {
    unitsRepo.setPair(id = units.first.id, pairId = units.second.id)
    updateLatestUnits(units)
  }

  private suspend fun updateLatestUnits(units: Pair<BasicUnit, BasicUnit>) =
    converterPrefsRepository.updateLatestPairOfUnits(
      unitFrom = units.first.id,
      unitTo = units.second.id,
    )
}

private const val TAG = "ConverterViewModel"

/** Draws as an empty result field, for every kind of unit. */
private val blankResult = ConverterResult.NumberBase("")
