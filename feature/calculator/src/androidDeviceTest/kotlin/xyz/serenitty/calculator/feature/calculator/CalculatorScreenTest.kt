/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.paging.PagingData
import calculator.core.common.generated.resources.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.junit.Rule
import org.junit.Test
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.ui.calculators.CalculationResult

class CalculatorScreenTest {
  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun ready(): Unit =
    with(composeTestRule) {
      setReadyContent(partialHistoryView = true)

      onNodeWithTag("loading").assertDoesNotExist()
      onNodeWithTag("ready").assertExists()
    }

  @Test
  fun ready_swipeForHistory(): Unit =
    with(composeTestRule) {
      val expectedLabel = runBlocking { getString(Res.string.calculator_clear_history_support) }
      // one swipe opens the whole history
      setReadyContent(partialHistoryView = false)

      onNodeWithTag("inputBox").performTouchInput { swipeDown() }
      onNodeWithTag("historyButton").performClick()
      onNodeWithText(expectedLabel).assertExists()
    }

  private fun setReadyContent(partialHistoryView: Boolean) =
    composeTestRule.setContent {
      Ready(
        uiState =
          CalculatorUIState.Ready(
            input = TextFieldState(),
            output = CalculationResult.Empty,
            radianMode = false,
            formatterSymbols = FormatterSymbols(Token.Space, Token.Period, false),
            history = flowOf(PagingData.empty()),
            additionalButtons = false,
            inverseMode = false,
            partialHistoryView = partialHistoryView,
            steppedPartialHistoryView = partialHistoryView,
            initialPartialHistoryView = false,
            openHistoryViewButton = false,
          ),
        openDrawer = {},
        onAddTokenClick = {},
        onEqualClick = {},
        onClearHistoryClick = {},
        onDeleteHistoryItemClick = {},
        onUpdateHistoryItemLabel = { _, _ -> },
        updateInitialPartialHistoryView = {},
        onHardwareInput = {},
        onSwipeDelete = {},
        topBarAction = {},
        keyboard = { modifier -> Box(modifier) },
      )
    }
}
