/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator

import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.map
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.Logger
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.isExpression
import xyz.serenitty.calculator.core.common.isGreaterThan
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.common.trimZeros
import xyz.serenitty.calculator.core.common.withExactAnswer
import xyz.serenitty.calculator.core.data.CalculatorHistoryRepository
import xyz.serenitty.calculator.core.data.calculator.Calculator
import xyz.serenitty.calculator.core.datastore.CalculatorHistoryPrefsRepository
import xyz.serenitty.calculator.core.datastore.CalculatorPrefsRepository
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository
import xyz.serenitty.calculator.core.evaluator.ExpressionException
import xyz.serenitty.calculator.core.evaluator.math.Operation
import xyz.serenitty.calculator.core.evaluator.math.calculateExpressionAndExtractRepeatableOperation
import xyz.serenitty.calculator.core.model.calculator.CalculatorHistoryModel
import xyz.serenitty.calculator.core.ui.calculators.CalculationResult
import xyz.serenitty.calculator.core.ui.calculators.CalculatorHistoryListItem
import xyz.serenitty.calculator.core.ui.calculators.errorMessage
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsMath.addTokens
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsMath.deleteTokens
import xyz.serenitty.calculator.core.ui.textfield.observe
import xyz.serenitty.calculator.feature.calculator.ios.InputEdit
import xyz.serenitty.calculator.feature.calculator.ios.IosKey
import xyz.serenitty.calculator.feature.calculator.ios.OpenOperand
import xyz.serenitty.calculator.feature.calculator.ios.appendPower
import xyz.serenitty.calculator.feature.calculator.ios.clearEntry
import xyz.serenitty.calculator.feature.calculator.ios.closeOperand
import xyz.serenitty.calculator.feature.calculator.ios.logBase
import xyz.serenitty.calculator.feature.calculator.ios.power
import xyz.serenitty.calculator.feature.calculator.ios.powerEnd
import xyz.serenitty.calculator.feature.calculator.ios.replaceNumber
import xyz.serenitty.calculator.feature.calculator.ios.reversePower
import xyz.serenitty.calculator.feature.calculator.ios.toggleSign
import xyz.serenitty.calculator.feature.calculator.ios.typed
import xyz.serenitty.calculator.feature.calculator.ios.wrapOperand
import xyz.serenitty.calculator.feature.calculator.ios.wrapping

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CalculatorViewModel(
  formatterPrefsRepository: FormatterPrefsRepository,
  private val calculatorPrefsRepository: CalculatorPrefsRepository,
  @Calculator private val calculatorHistoryRepository: CalculatorHistoryRepository,
  calculatorHistoryPrefsRepository: CalculatorHistoryPrefsRepository,
) : ViewModel() {
  private var _calculationJob: Job? = null
  private val iosKeys = Channel<IosKey>(Channel.UNLIMITED)
  private val _input = TextFieldState()
  private val _result = MutableStateFlow<CalculationResult>(CalculationResult.Empty)
  private val _calculatorPrefs = calculatorPrefsRepository.prefs.stateIn(viewModelScope, null)
  private val _formatterPrefs = formatterPrefsRepository.prefs.stateIn(viewModelScope, null)

  /** The last equal while its result is the input, null once that is edited. */
  private val _lastEqual = MutableStateFlow<Equal?>(null)
  private var lastRepeatableOperation: Operation? = null

  /** Equal failed and its expression is still the input, set and read on the main thread. */
  private var equalFailed = false

  /**
   * The rounded result of the last equal and its full value. While the input starts with the
   * rounded text, calculations use the full value: 1÷3=, ×3= gives 1, like on iOS. Both include
   * what a key typed in front of the answer, like 10^( or a minus.
   */
  private var exactAnswer: Pair<String, String>? = null

  /** Set by ʸ√x and logᵧ until an edit removes what they typed. */
  private var openOperand: OpenOperand? = null
  private val historyFlow =
    calculatorHistoryRepository.historyFlow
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

  internal val uiState: StateFlow<CalculatorUIState> =
    combine(
        _result,
        _lastEqual,
        _calculatorPrefs,
        _formatterPrefs,
        calculatorHistoryPrefsRepository.prefs,
      ) { result, lastEqual, calculatorPrefs, formatterPrefs, calculatorHistoryPrefs ->
        calculatorPrefs ?: return@combine CalculatorUIState.Loading
        formatterPrefs ?: return@combine CalculatorUIState.Loading

        return@combine CalculatorUIState.Ready(
          input = _input,
          output = result,
          radianMode = calculatorPrefs.radianMode,
          formatterSymbols = formatterPrefs.formatterSymbols,
          history = historyFlow,
          additionalButtons = calculatorPrefs.additionalButtons,
          inverseMode = calculatorPrefs.inverseMode,
          partialHistoryView = calculatorHistoryPrefs.partialHistoryView,
          steppedPartialHistoryView = calculatorHistoryPrefs.steppedPartialHistoryView,
          initialPartialHistoryView = calculatorPrefs.initialPartialHistoryView,
          openHistoryViewButton = calculatorHistoryPrefs.openHistoryViewButton,
          memory = calculatorPrefs.memory != null,
          equalClicked = lastEqual != null || result.errorMessage != null,
          expression = lastEqual?.expression.orEmpty(),
        )
      }
      .stateIn(viewModelScope, CalculatorUIState.Loading)

  init {
    viewModelScope.launch {
      for (key in iosKeys) {
        // one failing key, like a memory write, must not stop the keys after it
        try {
          handleIosKey(key)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Logger.e(e, TAG) { "Key failed" }
        }
      }
    }
  }

  internal suspend fun observeInput() {
    _input.observe().collectLatest {
      // do not process last result (do not clear fractional in result field)
      if (_lastEqual.value?.result == it.toString()) return@collectLatest
      // the shown error stays until the next edit
      if (equalFailed) return@collectLatest
      calculateInput()
    }
  }

  /**
   * Called with the edit of a hardware keyboard or paste before it lands in [_input]. After equal
   * it works like the keys: a digit or dot starts a new number, anything else edits the answer.
   */
  internal fun onHardwareInput(buffer: TextFieldBuffer) {
    val before = buffer.originalText.toString()
    val after = buffer.asCharSequence().toString()
    val typed = after.removePrefix(before)
    val afterEqual = isEqualClicked() || equalFailed
    if (afterEqual && after.startsWith(before) && typed.take(1) in Token.digitsWithDotSymbols) {
      buffer.replace(0, buffer.length, typed)
      buffer.placeCursorAtEnd()
      exactAnswer = null
    } else if (after.startsWith(before) && (typed in operators || typed == Token.Power.symbol)) {
      val closed = closeOperandBefore(typed, before, before.length).text
      if (closed != before) {
        // the root is the base of a power, as with the xʸ key
        val edited =
          if (typed in operators) closed + typed else appendPower(closed, closed.length, typed).text
        buffer.replace(0, buffer.length, edited)
        buffer.placeCursorAtEnd()
      }
    }
    equalFailed = false
    _lastEqual.value = null
    dropEdited(buffer.asCharSequence())
  }

  internal fun addTokens(tokens: String) {
    val newNumber = tokens in Token.digitsWithDotSymbols
    if (isEqualClicked()) {
      // after equal a digit starts a new number, anything else works on the result
      if (newNumber) startNewNumber() else _input.edit { placeCursorAtEnd() }
      _lastEqual.value = null
    } else if (newNumber && equalFailed) {
      // a failed equal keeps its expression for fixing, a new number replaces it
      startNewNumber()
    }
    equalFailed = false
    if (tokens in operators && _input.selection.collapsed) {
      _input.edit {
        val (closed, cursor) = closeOperandBefore(tokens, toString(), selection.min)
        if (closed != toString()) replace(0, length, closed)
        selection = TextRange(powerEnd(closed, cursor))
      }
    }
    _input.addTokens(tokens)
    dropEdited(_input.text)
  }

  internal fun deleteTokens() {
    if (isEqualClicked()) return clearInput()
    equalFailed = false
    _input.deleteTokens()
    dropEdited(_input.text)
  }

  private fun clearInput() {
    equalFailed = false
    startNewNumber()
    _lastEqual.value = null
  }

  /**
   * Once an edit changes the shown answer or what ʸ√x typed, retyping the same characters is new
   * input.
   */
  private fun dropEdited(input: CharSequence) {
    exactAnswer = exactAnswer?.takeIf { (shown, _) -> input.startsWith(shown) }
    openOperand = openOperand?.takeIf { input.startsWith(it.opened) }
  }

  /** A minus right after ʸ√x is the sign of the operand, any other operator ends or replaces it. */
  private fun closeOperandBefore(operator: String, text: String, cursor: Int): InputEdit =
    if (operator == Token.Minus.symbol && cursor == openOperand?.opened?.length) {
      InputEdit(text, cursor)
    } else {
      closeOperand(text, cursor, openOperand)
    }

  /** Clears the input. Digits typed after this are a new number, not the last answer. */
  private fun startNewNumber() {
    _input.clearText()
    exactAnswer = null
    openOperand = null
  }

  internal fun updateAdditionalButtons(newValue: Boolean) = viewModelScope.launch {
    calculatorPrefsRepository.updateAdditionalButtons(newValue)
  }

  internal fun updateInitialPartialHistoryView(newValue: Boolean) = viewModelScope.launch {
    calculatorPrefsRepository.updateInitialPartialHistoryView(newValue)
  }

  /** Keys of the iOS keypad, handled one after another in the order pressed. */
  internal fun onIosKey(key: IosKey) {
    iosKeys.trySend(key)
  }

  private suspend fun handleIosKey(key: IosKey) {
    val prefs = _calculatorPrefs.value
    when (key) {
      IosKey.ALL_CLEAR -> clearInput()
      // without a number to clear, C clears everything like the AC it is shown as
      IosKey.CLEAR -> applyEdit { text, cursor -> clearEntry(text, cursor) ?: InputEdit("", 0) }
      IosKey.DELETE -> deleteTokens()
      // the next key sees the result, not the expression
      IosKey.EQUAL -> onEqualClick().join()
      IosKey.SIGN -> applyEdit(::toggleSign)
      IosKey.POWER,
      IosKey.REVERSE_POWER,
      IosKey.ROOT_Y,
      IosKey.LOG_Y -> onBinaryKey(key)
      IosKey.SECOND -> prefs?.let { calculatorPrefsRepository.updateInverseMode(!it.inverseMode) }
      IosKey.ANGLE -> prefs?.let { updateRadianMode(!it.radianMode) }
      IosKey.MEMORY_CLEAR,
      IosKey.MEMORY_ADD,
      IosKey.MEMORY_SUBTRACT,
      IosKey.MEMORY_RECALL -> onMemoryKey(key)
      IosKey.RAND -> insertRandom()
      else -> onTypingKey(key)
    }
  }

  /** Keys that type at the cursor or edit around the operand before it. */
  private fun onTypingKey(key: IosKey) {
    key.typed?.let(::addTokens)
    key.power?.let { suffix -> applyEdit { text, cursor -> appendPower(text, cursor, suffix) } }
    key.wrapping?.let { (prefix, suffix) ->
      applyEdit { text, cursor -> wrapOperand(text, cursor, prefix, suffix) }
    }
  }

  private fun onBinaryKey(key: IosKey) =
    when (key) {
      IosKey.REVERSE_POWER -> applyBinary(closing = null, ::reversePower)
      IosKey.LOG_Y -> applyBinary(closing = "))", ::logBase)
      else -> {
        val suffix = key.power.orEmpty()
        // only ʸ√x leaves a bracket open, xʸ types nothing but the sign
        applyBinary(")".takeIf { key == IosKey.ROOT_Y }) { text, cursor ->
          appendPower(text, cursor, suffix)
        }
      }
    }

  /** Keys that take a second operand end an open one first. [closing] ends their own. */
  private fun applyBinary(closing: String?, edit: (text: String, cursor: Int) -> InputEdit) {
    var before = ""
    applyEdit { text, cursor ->
      val closed = closeOperand(text, cursor, openOperand)
      before = closed.text.take(closed.cursor)
      edit(closed.text, closed.cursor)
    }
    val opened = _input.text.take(_input.selection.min).toString()
    // without a first operand logᵧ types nothing
    if (closing != null && opened != before) openOperand = OpenOperand(before, opened, closing)
  }

  private fun insertRandom() {
    // a new number, not digits added to a shown answer or a failed expression
    if (isEqualClicked() || equalFailed) clearInput()
    applyEdit { text, cursor -> replaceNumber(text, cursor, randomNumber()) }
  }

  /** Edits the whole input. After equal the result is the operand, with the cursor at its end. */
  private fun applyEdit(edit: (text: String, cursor: Int) -> InputEdit) {
    equalFailed = false
    if (isEqualClicked()) {
      _input.edit { placeCursorAtEnd() }
      _lastEqual.value = null
      exactAnswer = exactAnswer?.let { (shown, exact) ->
        // the same edit around π tells what the key types in front of the answer
        val sign = if (shown.startsWith(Token.Minus.symbol)) Token.Minus.symbol else ""
        val operand = sign + Token.Pi.symbol
        val probe = edit(operand, operand.length).text
        // +/− takes the minus of a negative answer away
        val removed = if (operand in probe) "" else sign
        val prefix = probe.substringBefore(operand.removePrefix(removed))
        prefix + shown.removePrefix(removed) to prefix + exact.removePrefix(removed)
      }
    }
    val edited = edit(_input.text.toString(), _input.selection.min)
    _input.edit {
      replace(0, length, edited.text)
      selection = TextRange(edited.cursor)
    }
    dropEdited(_input.text)
  }

  private suspend fun updateRadianMode(newValue: Boolean) {
    calculatorPrefsRepository.updateRadianMode(newValue)
    // a shown answer stays an answer, a digit after it starts a new number
    if (!isEqualClicked()) calculateInput(radian = newValue)
  }

  /** Runs inside the key queue, so no later key can overtake a memory change or recall. */
  private suspend fun onMemoryKey(key: IosKey) {
    when (key) {
      IosKey.MEMORY_CLEAR -> calculatorPrefsRepository.updateMemory(null)
      IosKey.MEMORY_ADD -> addToMemory(subtract = false)
      IosKey.MEMORY_SUBTRACT -> addToMemory(subtract = true)
      else -> recallMemory()
    }
  }

  /** Adds or subtracts the result, or the input when there is no result, to the memory. */
  private suspend fun addToMemory(subtract: Boolean) {
    val prefs = _calculatorPrefs.value ?: return
    val source = _lastEqual.value?.result ?: _input.text.toString()
    if (source.isEmpty()) return
    val value =
      try {
        calculate(withExactAnswer(source), prefs.radianMode).first
      } catch (e: Exception) {
        Logger.w(e, TAG) { "Nothing to keep in memory" }
        return
      }
    calculatorPrefsRepository.updateMemory { stored ->
      val current = stored?.let { KBigDecimal(it) } ?: KBigDecimal.ZERO
      (if (subtract) current - value else current + value).trimZeros().toPlainString()
    }
  }

  /** Inserts the stored value, every earlier memory change is already saved. */
  private suspend fun recallMemory() {
    val memory = calculatorPrefsRepository.prefs.first().memory ?: return
    val number = memory.removePrefix("-")
    // brackets keep a negative value whole after another operand
    val tokens =
      if (number == memory) number
      else Token.LeftBracket.symbol + Token.Minus.symbol + number + Token.RightBracket.symbol
    // a recalled value replaces a shown answer, or the number being typed, like on iOS
    if (isEqualClicked() || equalFailed) clearInput()
    applyEdit { text, cursor ->
      // a second recall changes nothing, next to a bracketed value it would multiply
      if (tokens != number && text.take(cursor).endsWith(tokens)) InputEdit(text, cursor)
      else replaceNumber(text, cursor, tokens)
    }
  }

  internal fun clearHistory() = viewModelScope.launch { calculatorHistoryRepository.clear() }

  internal fun deleteHistoryItem(item: CalculatorHistoryListItem.Item) = viewModelScope.launch {
    calculatorHistoryRepository.delete(item.id)
  }

  internal fun updateHistoryItemLabel(item: CalculatorHistoryListItem.Item, label: String) =
    viewModelScope.launch {
      calculatorHistoryRepository.updateLabel(item.id, label)
    }

  internal fun onEqualClick() = viewModelScope.launch {
    val calculatorPrefs = _calculatorPrefs.value ?: return@launch
    val formatterPrefs = _formatterPrefs.value ?: return@launch
    val typed = _input.text.toString()
    // another equal repeats the last operation on its result
    val repeated = lastRepeatableOperation.takeIf {
      calculatorPrefs.constantCalculation && isEqualClicked()
    }
    val inputValue = repeated?.generateExpression(typed) ?: typed
    if (!inputValue.isExpression()) return@launch
    // the full previous answer, read now: it is replaced by this result before the fraction
    val expression = withExactAnswer(inputValue)

    val (result, operation) =
      try {
        calculate(
          expression,
          calculatorPrefs.radianMode,
          KRoundingMode.HALF_EVEN,
          calculatorPrefs.constantCalculation,
        )
      } catch (_: ExpressionException.DivideByZero) {
        showEqualError(typed, CalculationResult.DivideByZeroError)
        return@launch
      } catch (_: Exception) {
        showEqualError(typed, CalculationResult.Error)
        return@launch
      }
    // typing during a slow calculation wins, this answer is for an older input
    if (_input.text.toString() != typed) return@launch
    lastRepeatableOperation = operation

    val formattedResult =
      result
        .toFormattedString(formatterPrefs.digitsPrecision, formatterPrefs.outputFormat)
        .replace("-", Token.Minus.symbol) // minus is not recognized by evaluator

    // _input processing will not recalculate and invalidate _result for this value
    _lastEqual.value = Equal(inputValue, formattedResult)
    _calculationJob?.cancel()
    // the preview is no fraction of the answer, it would flash next to the expression
    _result.value = CalculationResult.Empty
    _input.setTextAndPlaceCursorAtEnd(formattedResult)
    // toString keeps 1E-999999 short, plain digits would be a million zeros
    exactAnswer = formattedResult to result.trimZeros().toString().replace("-", Token.Minus.symbol)
    calculatorHistoryRepository.add(expression = inputValue, result = formattedResult)
    if (!calculatorPrefs.fractionalOutput) return@launch
    val fractional =
      try {
        // Different rounding mode to properly calculate fractional
        calculate(expression, calculatorPrefs.radianMode, KRoundingMode.DOWN)
          .first
          .toFractionalString()
      } catch (e: Exception) {
        Logger.e(e, TAG) { "Failed to find fractional" }
        return@launch
      }
    if (_input.text.toString() == formattedResult) {
      _result.value = CalculationResult.Success(fractional)
    }
  }

  /** Shows the error of an equal unless the input changed while it was calculating. */
  private fun showEqualError(typed: String, error: CalculationResult) {
    if (_input.text.toString() != typed) return
    equalFailed = true
    // a preview still being calculated would replace the error
    _calculationJob?.cancel()
    _result.value = error
  }

  private fun calculateInput(radian: Boolean? = null) {
    _calculationJob?.cancel()
    _calculationJob = viewModelScope.launch {
      if (!_input.text.toString().isExpression()) {
        _result.value = CalculationResult.Empty
        return@launch
      }

      val calculatorPrefs = _calculatorPrefs.value ?: return@launch
      val formatterPrefs = _formatterPrefs.value ?: return@launch
      val newResult =
        try {
          val (calculated, _) =
            calculate(
              input = withExactAnswer(_input.text.toString()),
              radianMode = radian ?: calculatorPrefs.radianMode,
              roundingMode = KRoundingMode.HALF_EVEN,
            )
          CalculationResult.Success(
            calculated.toFormattedString(
              formatterPrefs.digitsPrecision,
              formatterPrefs.outputFormat,
            )
          )
        } catch (_: Exception) {
          CalculationResult.Empty
        }
      // the calculation runs to its end when cancelled, a newer result must stay
      ensureActive()
      _result.value = newResult
    }
  }

  private suspend fun calculate(
    input: String,
    radianMode: Boolean,
    roundingMode: KRoundingMode = KRoundingMode.HALF_EVEN,
    extractRepeating: Boolean = false,
  ): Pair<KBigDecimal, Operation?> {
    val result =
      calculateExpressionAndExtractRepeatableOperation(
        input = input,
        radianMode = radianMode,
        roundingMode = roundingMode,
        extractRepeatable = extractRepeating,
      )
    if (result.first.abs().isGreaterThan(maxCalculationResult)) throw ExpressionException.TooBig()
    return result
  }

  private fun withExactAnswer(input: String): String {
    val (shown, exact) = exactAnswer ?: return input
    return input.withExactAnswer(shown, exact)
  }

  private fun isEqualClicked() = _lastEqual.value != null

  private fun randomNumber(): String =
    KBigDecimal.valueOf(Random.nextDouble())
      .setScale(RANDOM_SCALE, KRoundingMode.DOWN)
      .trimZeros()
      .toPlainString()

  private val maxCalculationResult = KBigDecimal.valueOf(Double.MAX_VALUE)

  private data class Equal(val expression: String, val result: String)
}

private const val TAG = "CalculatorViewModel"
private const val RANDOM_SCALE = 10
private val operators =
  listOf(Token.Plus, Token.Minus, Token.Multiply, Token.Divide).map { it.symbol }
