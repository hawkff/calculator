/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.awaitCancellation
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.designsystem.theme.LocalNumberTypography
import xyz.serenitty.calculator.core.ui.autosize.AutoSizeTextStyleBox

@Composable
fun ExpressionTextField(
  modifier: Modifier,
  state: TextFieldState,
  minRatio: Float = 1f,
  textColor: Color,
  formatterSymbols: FormatterSymbols,
  readOnly: Boolean = false,
  placeholder: String = "",
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  onKeyboardAction: KeyboardActionHandler? = null,
  onHardwareInput: ((TextFieldBuffer) -> Unit)? = null,
) {
  CompositionLocalProvider(LocalClipboard provides rememberExpressionClipboard(formatterSymbols)) {
    val displayedText =
      remember(state.text, formatterSymbols) {
        AnnotatedString(state.text.toString().formatExpression(formatterSymbols))
      }

    val currentOnHardwareInput by rememberUpdatedState(onHardwareInput)
    val inputTransformation =
      remember(formatterSymbols) {
        ExpressionInputTransformation(formatterSymbols).then {
          currentOnHardwareInput?.invoke(this)
        }
      }

    AutoSizeTextField(
      state = state,
      modifier = modifier,
      readOnly = readOnly,
      inputTransformation = inputTransformation,
      textStyle = LocalNumberTypography.current.displayLarge.copy(textColor),
      cursorBrush = SolidColor(textColor),
      outputTransformation =
        remember(formatterSymbols) { ExpressionOutputTransformation(formatterSymbols) },
      minRatio = minRatio,
      placeholder = placeholder,
      displayedText = displayedText,
      keyboardOptions = keyboardOptions,
      onKeyboardAction = onKeyboardAction,
    )
  }
}

@Composable
fun NumberBaseTextField(
  modifier: Modifier,
  state: TextFieldState,
  minRatio: Float = 1f,
  textColor: Color,
  readOnly: Boolean = false,
  placeholder: String = "",
) {
  AutoSizeTextField(
    state = state,
    modifier = modifier,
    readOnly = readOnly,
    inputTransformation = NumberBaseInputTransformation,
    outputTransformation = NumberBaseOutputTransformation,
    textStyle = LocalNumberTypography.current.displayLarge.copy(textColor),
    cursorBrush = SolidColor(textColor),
    minRatio = minRatio,
    placeholder = placeholder,
  )
}

@Composable
fun SimpleTextField(
  modifier: Modifier,
  state: TextFieldState,
  minRatio: Float = 1f,
  textColor: Color,
  readOnly: Boolean = false,
) {
  AutoSizeTextField(
    state = state,
    modifier = modifier,
    readOnly = readOnly,
    textStyle = LocalNumberTypography.current.displayLarge.copy(textColor),
    cursorBrush = SolidColor(textColor),
    minRatio = minRatio,
  )
}

/**
 * Single line [BasicTextField] with a font size that fits its container. Never opens the software
 * keyboard.
 *
 * @author https://gist.github.com/inidamleader/b594d35362ebcf3cedf81055df519300
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AutoSizeTextField(
  state: TextFieldState,
  modifier: Modifier = Modifier,
  readOnly: Boolean = false,
  inputTransformation: InputTransformation? = null,
  textStyle: TextStyle = TextStyle.Default,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  onKeyboardAction: KeyboardActionHandler? = null,
  cursorBrush: Brush,
  outputTransformation: OutputTransformation? = null,
  minRatio: Float = 1f,
  placeholder: String? = null,
  displayedText: AnnotatedString = remember(state.text) { AnnotatedString(state.text.toString()) },
) =
  AutoSizeTextStyleBox(
    modifier = modifier,
    text = displayedText,
    style = textStyle,
    minRatio = minRatio,
  ) {
    InterceptPlatformTextInput(interceptor = { _, _ -> awaitCancellation() }) {
      val currentTextToolbar = LocalTextToolbar.current
      val style = LocalTextStyle.current
      val focusRequester = remember { FocusRequester() }

      // Request focus so text field can scroll on user input
      LaunchedEffect(state.text, readOnly) { if (!readOnly) focusRequester.requestFocus() }

      BasicTextField(
        state = state,
        modifier =
          Modifier.fillMaxWidth()
            .clickable(
              interactionSource = null,
              indication = null,
              onClick = {
                currentTextToolbar.hide()
                focusRequester.requestFocus()
                state.edit { selection = TextRange.Zero }
                currentTextToolbar.showMenu(Rect(Offset.Zero, 0f))
              },
            )
            .focusRequester(focusRequester),
        readOnly = readOnly,
        inputTransformation = inputTransformation,
        textStyle = style,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = cursorBrush,
        outputTransformation = outputTransformation,
        decorator = { innerTextField ->
          if (state.text.isEmpty() && !placeholder.isNullOrEmpty()) {
            Text(
              text = placeholder,
              style =
                style.copy(
                  textAlign = TextAlign.End,
                  color = MaterialTheme.colorScheme.onSurface.copy(TEXT_FIELD_PLACEHOLDER_ALPHA),
                ),
            )
          }
          innerTextField()
        },
      )
    }
  }

private const val TEXT_FIELD_PLACEHOLDER_ALPHA = 0.5f
