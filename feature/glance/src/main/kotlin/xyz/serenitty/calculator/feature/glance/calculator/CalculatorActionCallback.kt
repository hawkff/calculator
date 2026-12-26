/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.text.TextRange
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.state.updateAppWidgetState
import calculator.core.common.generated.resources.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.isExpression
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.common.trimZeros
import xyz.serenitty.calculator.core.common.withExactAnswer
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.evaluator.ExpressionException
import xyz.serenitty.calculator.core.evaluator.math.calculateExpression
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsMath.addBracket
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsMath.addTokens
import xyz.serenitty.calculator.feature.glance.GraphProvider

/** A key of the widget: changes its state and draws it again. */
internal abstract class KeyAction : ActionCallback {
  abstract suspend fun edit(state: MutablePreferences, parameters: ActionParameters)

  final override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    updateAppWidgetState(context, glanceId) { state -> edit(state, parameters) }
    CalculatorWidget().update(context, glanceId)
  }
}

internal class AddTokenAction : KeyAction() {
  companion object {
    val tokenToAddParam = ActionParameters.Key<String>("tokenToAdd")

    fun create(tokenToAdd: String) =
      actionRunCallback<AddTokenAction>(actionParametersOf(tokenToAddParam to tokenToAdd))
  }

  override suspend fun edit(state: MutablePreferences, parameters: ActionParameters) {
    val tokenToAdd = parameters[tokenToAddParam] ?: ""
    val afterEqual =
      state[CalculatorWidget.equalClickedStateKey] == true ||
        CalculatorWidget.errorStateKey in state
    // after equal a digit starts a new number, anything else edits the answer or fixes the error
    if (afterEqual && tokenToAdd in Token.digitsWithDotSymbols) {
      state[CalculatorWidget.inputStateKey] = ""
      state.dropAnswer()
    }
    state.setInput(state.input.edited { addTokens(tokenToAdd) })
  }
}

internal class AddBracketAction : KeyAction() {
  override suspend fun edit(state: MutablePreferences, parameters: ActionParameters) =
    state.setInput(state.input.edited { addBracket() })
}

internal class DeleteTokenAction : KeyAction() {
  override suspend fun edit(state: MutablePreferences, parameters: ActionParameters) =
    state.setInput(state.input.dropLast(1))
}

internal class EqualAction : KeyAction() {
  override suspend fun edit(state: MutablePreferences, parameters: ActionParameters) {
    val currentInput = state.input
    val result =
      try {
        evaluate(state.withExactAnswer(currentInput))
      } catch (_: ExpressionException.DivideByZero) {
        state[CalculatorWidget.errorStateKey] =
          getString(Res.string.calculator_divide_by_zero_error)
        null
      } catch (_: Exception) {
        state[CalculatorWidget.errorStateKey] = getString(Res.string.common_error)
        null
      }
    // nothing to calculate or an error: a shown answer stays an answer
    if (result == null) return

    val shown = result.format(formatterPrefs())
    state[CalculatorWidget.inputStateKey] = shown
    // the gray line shows what was calculated, like the app
    state[CalculatorWidget.outputStateKey] = currentInput
    state[CalculatorWidget.equalClickedStateKey] = true
    state[CalculatorWidget.shownAnswerStateKey] = shown
    // toString keeps 1E-999999 short, plain digits would be a million zeros
    state[CalculatorWidget.exactAnswerStateKey] =
      result.trimZeros().toString().replace("-", Token.Minus.symbol)
  }
}

internal class ClearInputAction : KeyAction() {
  override suspend fun edit(state: MutablePreferences, parameters: ActionParameters) {
    state[CalculatorWidget.inputStateKey] = ""
    state[CalculatorWidget.outputStateKey] = ""
    state[CalculatorWidget.equalClickedStateKey] = false
    state.remove(CalculatorWidget.errorStateKey)
    state.dropAnswer()
  }
}

internal class CopyResultAction : ActionCallback {
  companion object {
    internal val outputParamKey = ActionParameters.Key<String>("outputParam")

    /** [output] always has a dot, the copy gets the [fractional] symbol like a copy in the app. */
    fun create(output: String, fractional: Token.Formatter): Action =
      actionRunCallback<CopyResultAction>(
        actionParametersOf(outputParamKey to output.replace(Token.Dot.symbol, fractional.symbol))
      )
  }

  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    val output = parameters[outputParamKey]
    if (output.isNullOrEmpty()) return

    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Calculator", output))
  }
}

internal class RestartCalculatorWidget : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    CalculatorWidget().update(context, glanceId)
  }
}

internal fun launchAction(mContext: Context): Action =
  actionStartActivity(ComponentName(mContext, "xyz.serenitty.calculator.MainActivity"))

private val Preferences.input: String
  get() = this[CalculatorWidget.inputStateKey] ?: ""

private suspend fun formatterPrefs(): FormatterPreferences =
  GraphProvider.widgetDependencies.formatterPrefsRepository.prefs.first()

/**
 * Shows [input] with the result so far. The full answer of the last equal stays while [input]
 * starts with its shown, rounded text: 1÷3=, ×3= gives 1, like the app.
 */
private suspend fun MutablePreferences.setInput(input: String) {
  val shown = this[CalculatorWidget.shownAnswerStateKey]
  if (shown != null && !input.startsWith(shown)) dropAnswer()
  this[CalculatorWidget.inputStateKey] = input
  this[CalculatorWidget.outputStateKey] =
    calculate(withExactAnswer(input))?.format(formatterPrefs()) ?: ""
  this[CalculatorWidget.equalClickedStateKey] = false
  remove(CalculatorWidget.errorStateKey)
}

private fun MutablePreferences.dropAnswer() {
  remove(CalculatorWidget.shownAnswerStateKey)
  remove(CalculatorWidget.exactAnswerStateKey)
}

private fun MutablePreferences.withExactAnswer(input: String): String {
  val shown = this[CalculatorWidget.shownAnswerStateKey] ?: return input
  val exact = this[CalculatorWidget.exactAnswerStateKey] ?: return input
  return input.withExactAnswer(shown, exact)
}

/** Null when [input] is no expression or fails to calculate. */
private suspend fun calculate(input: String): KBigDecimal? =
  try {
    evaluate(input)
  } catch (_: Exception) {
    null
  }

/** Null when [input] is no expression, throws when it fails to calculate. */
private suspend fun evaluate(input: String): KBigDecimal? =
  withContext(Dispatchers.Default) {
    if (input.isExpression()) calculateExpression(input) else null
  }

// the evaluator reads only its own minus sign
private fun KBigDecimal.format(prefs: FormatterPreferences): String =
  toFormattedString(prefs.digitsPrecision, prefs.outputFormat).replace("-", Token.Minus.symbol)

/** The rules of the text field in the app, with the cursor at the end. */
private fun String.edited(edit: TextFieldState.() -> Unit): String =
  TextFieldState(this, TextRange(length)).apply(edit).text.toString()
