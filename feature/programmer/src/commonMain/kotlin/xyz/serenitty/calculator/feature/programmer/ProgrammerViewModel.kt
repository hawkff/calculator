/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.programmer

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.map
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.DataUnit
import xyz.serenitty.calculator.core.common.Logger
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.data.CalculatorHistoryRepository
import xyz.serenitty.calculator.core.data.programmer.Programmer
import xyz.serenitty.calculator.core.datastore.CalculatorHistoryPrefsRepository
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository
import xyz.serenitty.calculator.core.datastore.KeypadPrefsRepository
import xyz.serenitty.calculator.core.datastore.ProgrammerPrefsRepository
import xyz.serenitty.calculator.core.evaluator.ExpressionException
import xyz.serenitty.calculator.core.evaluator.programmer.programmerCalculateExpression
import xyz.serenitty.calculator.core.model.calculator.CalculatorHistoryModel
import xyz.serenitty.calculator.core.ui.calculators.CalculationResult
import xyz.serenitty.calculator.core.ui.calculators.CalculatorHistoryListItem
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsProgrammer
import xyz.serenitty.calculator.core.ui.textfield.observe

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class ProgrammerViewModel(
  private val programmerPrefsRepository: ProgrammerPrefsRepository,
  @Programmer private val programmerHistoryRepository: CalculatorHistoryRepository,
  formatterPrefsRepository: FormatterPrefsRepository,
  keypadPrefsRepository: KeypadPrefsRepository,
  calculatorHistoryPrefsRepository: CalculatorHistoryPrefsRepository,
) : ViewModel() {
  private val textFieldExtension = TextFieldStateTokenExtensionsProgrammer()

  /** The calculation whose equal failed, its error stays until the next one. */
  private var failedCalculation: Calculation? = null
  private val _input = TextFieldState()
  private val _result = MutableStateFlow<CalculationResult>(CalculationResult.Empty)
  private val _programmerPrefs = programmerPrefsRepository.prefs.stateIn(viewModelScope, null)
  private val _formatterPrefs = formatterPrefsRepository.prefs.stateIn(viewModelScope, null)
  private val historyFlow =
    programmerHistoryRepository.historyFlow
      .map { pagingData ->
        pagingData.map { item ->
          when (item) {
            is CalculatorHistoryModel.Header -> CalculatorHistoryListItem.Header(item.instant)
            is CalculatorHistoryModel.Item ->
              CalculatorHistoryListItem.Item(
                id = item.id,
                timestamp = item.timestamp,
                expression = item.expression,
                result = item.result,
                isFavorite = item.isFavorite,
                label = item.label,
              )
          }
        }
      }
      .cachedIn(viewModelScope)

  internal val uiState =
    combine(
        _formatterPrefs,
        keypadPrefsRepository.prefs,
        _programmerPrefs,
        calculatorHistoryPrefsRepository.prefs,
        _result,
      ) { formatterPrefs, keypadPrefs, programmerPrefs, calculatorHistoryPrefs, result ->
        formatterPrefs ?: return@combine ProgrammerScreenUIState.Loading
        programmerPrefs ?: return@combine ProgrammerScreenUIState.Loading

        ProgrammerScreenUIState.Ready(
          input = _input,
          output = result,
          showAcButton = keypadPrefs.acButton,
          formatterSymbols = formatterPrefs.formatterSymbols,
          middleZero = keypadPrefs.middleZero,
          dataUnit = programmerPrefs.dataUnit,
          base = programmerPrefs.base,
          shiftType = programmerPrefs.shiftType,
          partialHistoryView = calculatorHistoryPrefs.partialHistoryView,
          steppedPartialHistoryView = calculatorHistoryPrefs.steppedPartialHistoryView,
          initialPartialHistoryView = programmerPrefs.initialPartialHistoryView,
          openHistoryViewButton = calculatorHistoryPrefs.openHistoryViewButton,
          history = historyFlow,
          topToBottom = keypadPrefs.topToBottom,
        )
      }
      .stateIn(viewModelScope, ProgrammerScreenUIState.Loading)

  internal suspend fun observeInput() {
    // also after a change of base or word size: it is stored a little later than the input changes
    combine(_input.observe(), _programmerPrefs) { _, _ -> currentCalculation() }
      .collectLatest { if (it != null && it != failedCalculation) showPreview(it) }
  }

  internal fun addTokens(token: String) {
    with(textFieldExtension) { _input.addTokens(token) }
  }

  internal fun addBracket() {
    with(textFieldExtension) { _input.addBracket() }
  }

  internal fun deleteTokens() {
    with(textFieldExtension) { _input.deleteTokens() }
  }

  internal fun cleanInput() {
    _input.clearText()
    _result.update { CalculationResult.Empty }
  }

  internal fun toggleSize() {
    val newSize = _programmerPrefs.value?.dataUnit?.next() ?: return
    savePrefs { updateDataUnit(newSize) }
  }

  internal fun toggleBase() {
    val programmerPrefs = _programmerPrefs.value ?: return
    val newBase = bases[(bases.indexOf(programmerPrefs.base) + 1) % bases.size]
    if (_input.text.isNotEmpty()) {
      val convertedExpression =
        convertExpressionBase(
          expression = _input.text.toString(),
          fromRadix = programmerPrefs.base,
          toRadix = newBase,
          dataUnit = programmerPrefs.dataUnit,
        )
      _input.setTextAndPlaceCursorAtEnd(convertedExpression)
    }
    savePrefs { updateBase(newBase) }
  }

  internal fun toggleShiftType() {
    val newShiftType = _programmerPrefs.value?.shiftType?.next() ?: return
    savePrefs { updateShiftType(newShiftType) }
  }

  internal fun updateInitialPartialHistoryView(newValue: Boolean) {
    savePrefs { updateInitialPartialHistoryView(newValue) }
  }

  internal fun clearHistory() = viewModelScope.launch { programmerHistoryRepository.clear() }

  internal fun deleteHistoryItem(item: CalculatorHistoryListItem.Item) =
    viewModelScope.launch { programmerHistoryRepository.delete(item.id) }

  internal fun updateHistoryItemLabel(item: CalculatorHistoryListItem.Item, label: String) =
    viewModelScope.launch { programmerHistoryRepository.updateLabel(item.id, label) }

  internal fun onEqual() =
    viewModelScope.launch {
      val calculation = currentCalculation() ?: return@launch
      // nothing to calculate in an empty input or a plain number
      if (calculation.input.all { it.isDigit() || it in 'A'..'F' }) return@launch
      val result =
        try {
          CalculationResult.Success(calculation.calculate())
        } catch (_: ExpressionException.DivideByZero) {
          CalculationResult.DivideByZeroError
        } catch (_: Exception) {
          CalculationResult.Error
        }
      // typing during the calculation wins, this answer is for an older input
      if (currentCalculation() != calculation) return@launch

      if (result is CalculationResult.Success) {
        programmerHistoryRepository.add(expression = calculation.input, result = result.text)
      } else {
        failedCalculation = calculation
      }
      _result.update { result }
    }

  private suspend fun showPreview(calculation: Calculation) {
    failedCalculation = null
    val newResult =
      try {
        CalculationResult.Success(calculation.calculate())
      } catch (e: Exception) {
        Logger.e(e, TAG) { "Failed to calculate" }
        CalculationResult.Empty
      }
    // the calculation runs to its end when cancelled, a newer result must stay
    currentCoroutineContext().ensureActive()
    // so must the error of an equal pressed meanwhile
    if (calculation != failedCalculation) _result.update { newResult }
  }

  private fun currentCalculation(): Calculation? =
    _programmerPrefs.value?.let { Calculation(_input.text.toString(), it.base, it.dataUnit) }

  private fun savePrefs(save: suspend ProgrammerPrefsRepository.() -> Unit) {
    viewModelScope.launch {
      try {
        programmerPrefsRepository.save()
      } catch (e: Exception) {
        Logger.e(e, TAG) { "Failed to save preferences" }
      }
    }
  }
}

/** The same digits mean something else in another base or word size. */
private data class Calculation(val input: String, val base: Int, val dataUnit: DataUnit) {
  suspend fun calculate(): String = programmerCalculateExpression(input, base, dataUnit)
}

private inline fun <reified T : Enum<T>> T.next(): T {
  val entries = enumValues<T>()
  return entries[(ordinal + 1) % entries.size]
}

private val bases = listOf(2, 8, 10, 16)
private const val TAG = "ProgrammerViewModel"
