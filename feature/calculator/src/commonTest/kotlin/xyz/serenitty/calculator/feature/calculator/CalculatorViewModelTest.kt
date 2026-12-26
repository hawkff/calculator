/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import xyz.serenitty.calculator.core.data.CalculatorHistoryRepository
import xyz.serenitty.calculator.core.datastore.CalculatorHistoryPrefsRepository
import xyz.serenitty.calculator.core.datastore.CalculatorPrefsRepository
import xyz.serenitty.calculator.core.datastore.FormatterPrefsRepository
import xyz.serenitty.calculator.core.datastore.UserPrefDataSource
import xyz.serenitty.calculator.core.model.calculator.CalculatorHistoryModel
import xyz.serenitty.calculator.core.ui.calculators.CalculationResult
import xyz.serenitty.calculator.feature.calculator.ios.IosKey

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelTest {
  @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

  private val viewModels = mutableListOf<CalculatorViewModel>()

  /** A view model still at work would fail whatever test runs next. */
  @AfterTest
  fun tearDown() {
    runBlocking { viewModels.forEach { it.viewModelScope.coroutineContext.job.cancelAndJoin() } }
    Dispatchers.resetMain()
  }

  /**
   * Keys typed in order and the input they leave: labels of [IosKey], tokens, or "⌨" and text from
   * a hardware keyboard. The memory holds −12.
   */
  private class Case(val keys: String, val input: String, val equalClicked: Boolean)

  @Test
  fun keysAfterEqual() =
    runTest(timeout = 20.seconds) {
      listOf(
          // after equal a digit starts a new number, an operator works on the result
          Case("2 + 3 =", "5", true),
          Case("2 + 3 = 7", "7", false),
          Case("2 + 3 = + 1", "5+1", false),
          Case("2 + 3 = ⌫", "", false),
          // a failed equal keeps its expression for fixing, a new number replaces it
          Case("7 ÷ 0 =", "7÷0", true),
          Case("7 ÷ 0 = 9 8", "98", false),
          Case("7 ÷ 0 = ⌫ 2", "7÷2", false),
          Case("7 ÷ 0 = + 1", "7÷0+1", false),
          // the next calculation uses the full answer, not the rounded one shown
          Case("1 ÷ 3 = × 3 =", "1", true),
          Case("1 ÷ 3 = 0 . 3 3 3 × 3 =", "0.999", true),
          // an edit that changes the answer ends it, retyped digits are a new number
          Case("1 ÷ 3 = ⌫ 0 . 3 3 3 × 3 =", "0.999", true),
          Case("1 ÷ 3 = + ⌫ ⌫ 3 × 3 =", "0.999999999", true),
          Case("1 ÷ 3 = C 0 . 3 3 3 × 3 =", "0.999", true),
          // digits typed after the answer make another number
          Case("1 0 0 0 0 0 0 0 0 0 1 ÷ 1 0 0 0 0 0 0 0 0 0 0 = + ⌫ 2 × 1 =", "12", true),
          // the full answer also counts behind what a key puts in front of it
          Case("1 2 3 4 5 6 7 log₁₀ = 10ˣ =", "1234567", true),
          Case("1 ÷ 3 = +/− × 3 =", "−1", true),
          Case("− 1 ÷ 3 = +/− × 3 =", "1", true),
          Case("1 ÷ 3 = xʸ 1 × 3 =", "1", true),
          // the angle unit is no edit, the answer stays an answer
          Case("2 + 3 = Rad 7", "7", false),
          // an operator goes after the whole power, not into its base
          Case("3 yˣ 2 + 1 =", "9", true),
          // the next operator ends the operand of ʸ√x and logᵧ
          Case("8 ʸ√x 3 + 1 =", "3", true),
          Case("8 ʸ√x 3 − 2 =", "0", true),
          Case("2 xʸ 2 + 8 ʸ√x 3 =", "6", true),
          Case("1 + 8 ʸ√x 3 × 4 =", "9", true),
          Case("6 4 ʸ√x 3 ʸ√x 2 =", "2", true),
          Case("8 ʸ√x 3 xʸ 2 + 1 =", "5", true),
          Case("8 ʸ√x 3 x² =", "1.25992105", true),
          Case("8 ʸ√x 3 +/− + 1 =", "1.5", true),
          Case("8 ʸ√x − 3 + 1 =", "1.5", true),
          Case("− 8 ʸ√x 3 + 1 =", "−1", true),
          Case("8 ʸ√x ( 1 + 2 ) + 1 =", "3", true),
          Case("8 ʸ√x 3 ) + 1 =", "3", true),
          Case("8 ʸ√x 3 + ⌫ ⌫ × 2 =", "4", true),
          Case("8 ʸ√x + 1 =", "9", true),
          Case("8 ʸ√x × 2 =", "16", true),
          Case("8 logᵧ 2 + 1 =", "4", true),
          Case("8 logᵧ 2 ) xʸ 2 =", "9", true),
          Case("8 logᵧ 2 ʸ√x 3 =", "1.44224957", true),
          Case("8 logᵧ × 2 =", "16", true),
          Case("8 ʸ√x 3 ⌨+ 1 =", "3", true),
          Case("8 ʸ√x 3 ⌨^ 2 =", "4", true),
          Case("8 ʸ√x ⌨^ 2 =", "64", true),
          Case("2 ⌨^ 3 ⌨^ 2 =", "512", true),
          // a bracket typed by hand stays open, also where the key had typed the same before
          Case("8 xʸ ( 1 ÷ 3 + 1 =", "16", true),
          Case("8 ʸ√x AC 8 xʸ ( 1 ÷ 3 + 1 =", "16", true),
          // a second recall doesn't multiply
          Case("5 mr mr", "(−12)", false),
          // a hardware keyboard works like the keys
          Case("2 + 3 = ⌨7", "7", false),
          Case("2 + 3 = ⌨.", ".", false),
          Case("2 + 3 = ⌨+ 1", "5+1", false),
          Case("7 ÷ 0 = ⌨9", "9", false),
          Case("1 ÷ 3 = ⌨× 3 =", "1", true),
          Case("1 ÷ 3 = ⌨0.333 × 3 =", "0.999", true),
        )
        .forEach { case ->
          val viewModel = viewModel(backgroundScope)
          case.keys.split(" ").forEach { viewModel.press(it) }
          val state = viewModel.uiState.value as CalculatorUIState.Ready
          assertEquals(case.input, state.input.text.toString(), case.keys)
          // the state catches up with an equal in the background, a wrong value times out
          if (case.keys.endsWith("=")) {
            viewModel.uiState.first {
              (it as CalculatorUIState.Ready).equalClicked == case.equalClicked
            }
          }
        }
    }

  @Test
  fun constantCalculationRepeatsTheLastOperation() = runTest {
    val viewModel = viewModel(backgroundScope, constantCalculation = true)
    "2 + 3 = =".split(" ").forEach { viewModel.press(it) }
    val state = viewModel.uiState.value as CalculatorUIState.Ready
    assertEquals("8", state.input.text.toString())
  }

  @Test
  fun randomReplacesTheTypedNumber() = runTest {
    val viewModel = viewModel(backgroundScope)
    "5 Rand Rand".split(" ").forEach { viewModel.press(it) }
    val input = (viewModel.uiState.value as CalculatorUIState.Ready).input.text.toString()
    assertTrue(input.toDouble() < 1, input)
  }

  @Test
  fun previewKeepsTheErrorOfEqual() = runTest {
    listOf("before", "after").forEach { order ->
      val viewModel = viewModel(backgroundScope)
      "7 ÷ 0".split(" ").forEach { viewModel.press(it) }
      // the preview starts with the first collected input
      if (order == "before") backgroundScope.launch { viewModel.observeInput() }
      viewModel.press("=")
      if (order == "after") backgroundScope.launch { viewModel.observeInput() }
      // real time, the preview is calculated on another dispatcher
      withContext(Dispatchers.Default) { delay(PREVIEW_MILLIS) }
      val state = viewModel.uiState.value as CalculatorUIState.Ready
      assertEquals(CalculationResult.DivideByZeroError, state.output, order)
    }
  }

  private suspend fun viewModel(
    scope: CoroutineScope,
    constantCalculation: Boolean = false,
  ): CalculatorViewModel {
    val source = UserPrefDataSource(MemoryDataStore())
    val calculatorPrefs = CalculatorPrefsRepository(source)
    calculatorPrefs.updateConstantCalculation(constantCalculation)
    calculatorPrefs.updateMemory("-12")
    val viewModel =
      CalculatorViewModel(
        formatterPrefsRepository = FormatterPrefsRepository(source),
        calculatorPrefsRepository = calculatorPrefs,
        calculatorHistoryRepository = NoHistory,
        calculatorHistoryPrefsRepository = CalculatorHistoryPrefsRepository(source),
      )
    viewModels += viewModel
    // the preferences only load while someone watches the state, like the screen does
    scope.launch { viewModel.uiState.collect {} }
    viewModel.uiState.first { it is CalculatorUIState.Ready }
    return viewModel
  }

  private suspend fun CalculatorViewModel.press(key: String) {
    val iosKey = IosKey.entries.firstOrNull { it.label == key }
    when {
      key == "=" -> onEqualClick().join()
      iosKey != null -> onIosKey(iosKey)
      key.startsWith("⌨") -> {
        val input = (uiState.value as CalculatorUIState.Ready).input
        input.edit {
          append(key.drop(1))
          onHardwareInput(this)
        }
      }
      else -> addTokens(key)
    }
  }

  private class MemoryDataStore : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())
    override val data = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences) =
      transform(state.value).also { state.value = it }
  }

  private companion object {
    const val PREVIEW_MILLIS = 300L
  }

  private object NoHistory : CalculatorHistoryRepository {
    override val historyFlow = flowOf(PagingData.empty<CalculatorHistoryModel>())

    override suspend fun add(expression: String, result: String) = Unit

    override suspend fun delete(itemId: Int) = Unit

    override suspend fun updateLabel(itemId: Int, label: String) = Unit

    override suspend fun clear() = Unit
  }
}
