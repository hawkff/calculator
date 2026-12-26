/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.calculator

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontFamily
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import calculator.core.common.generated.resources.*
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.Logger
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.ui.textfield.formatExpression
import xyz.serenitty.calculator.feature.glance.GraphProvider
import xyz.serenitty.calculator.feature.glance.R
import xyz.serenitty.calculator.feature.glance.common.AppGlanceTheme
import xyz.serenitty.calculator.feature.glance.common.BUTTON_HEIGHT
import xyz.serenitty.calculator.feature.glance.common.IconButton
import xyz.serenitty.calculator.feature.glance.common.LoadingUI
import xyz.serenitty.calculator.feature.glance.common.WidgetAppearance
import xyz.serenitty.calculator.feature.glance.common.WidgetEnvironment
import xyz.serenitty.calculator.feature.glance.common.WidgetTextColors
import xyz.serenitty.calculator.feature.glance.common.fitText
import xyz.serenitty.calculator.feature.glance.common.hasLightWallpaper
import xyz.serenitty.calculator.feature.glance.common.widgetAppearance

class CalculatorWidget : GlanceAppWidget() {
  // round keys need the real size of the widget to stay round
  override val sizeMode = SizeMode.Exact

  companion object {
    internal val inputStateKey = stringPreferencesKey("GLANCE_INPUT")
    internal val outputStateKey = stringPreferencesKey("GLANCE_OUTPUT")
    internal val equalClickedStateKey = booleanPreferencesKey("GLANCE_EQUAL_CLICKED")

    // the rounded answer of the last equal as shown, and its full value
    internal val shownAnswerStateKey = stringPreferencesKey("GLANCE_SHOWN_ANSWER")
    internal val exactAnswerStateKey = stringPreferencesKey("GLANCE_EXACT_ANSWER")

    // why the last equal failed, shown until the next key
    internal val errorStateKey = stringPreferencesKey("GLANCE_ERROR")

    // heights from which the widget shows the result line and the action buttons
    internal val RESULT_HEIGHT = 350.dp
    internal val ACTIONS_HEIGHT = 400.dp
  }

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val prefsFlow = GraphProvider.widgetDependencies.formatterPrefsRepository.prefs
    // a session starts on the first tap after a quiet spell. A loading frame then would take
    // the place of the keys and swallow the next tap
    val initialPrefs =
      try {
        prefsFlow.first()
      } catch (e: Exception) {
        Logger.e(e, "CalculatorWidget") { "Failed to read the settings" }
        null
      }
    provideContent {
      WidgetEnvironment(context) {
        if (initialPrefs == null) {
          LoadingUI(actionRunCallback<RestartCalculatorWidget>())
          return@WidgetEnvironment
        }
        val state = currentState<Preferences>()
        ReadyUI(
          appearance = state.widgetAppearance(),
          formatterPrefs = prefsFlow.collectAsState(initialPrefs).value,
          input = state[inputStateKey] ?: "",
          output = state[outputStateKey] ?: "",
          error = state[errorStateKey],
          equalClicked = state[equalClickedStateKey] ?: false,
        )
      }
    }
  }
}

@Composable
private fun ReadyUI(
  appearance: WidgetAppearance,
  formatterPrefs: FormatterPreferences,
  input: String,
  output: String,
  error: String?,
  equalClicked: Boolean,
) {
  val textColors = appearance.textColors(LocalContext.current.hasLightWallpaper())
  Column(
    modifier =
      GlanceModifier.appWidgetBackground().background(appearance.backgroundColor).fillMaxSize()
  ) {
    val formatterSymbols = formatterPrefs.formatterSymbols
    val uiSectionModifier = GlanceModifier.fillMaxWidth()
    val size = LocalSize.current

    val keypadHeight = keypadHeight(size.height)
    val showsActions = size.height >= CalculatorWidget.ACTIONS_HEIGHT
    val actionsHeight = if (showsActions) BUTTON_HEIGHT else 0.dp
    if (showsActions) {
      ActionButtons(
        modifier = uiSectionModifier,
        color = ColorProvider(textColors.primary),
        // after equal the answer is in the input and the gray line holds the expression
        result = if (equalClicked) input else output,
        fractional = formatterSymbols.fractional,
      )
    }

    TextFields(
      modifier = uiSectionModifier.defaultWeight(),
      size =
        DpSize(
          size.width - DISPLAY_PADDING * 2,
          size.height - keypadHeight - KEYPAD_PADDING * 2 - actionsHeight,
        ),
      textScale = appearance.textSize.scale,
      colors = textColors,
      input = input,
      formatterSymbols = formatterSymbols,
      output = output,
      error = error,
    )

    CalculatorKeyboard(
      modifier = uiSectionModifier.padding(KEYPAD_PADDING),
      keySize = keySize(size.width, keypadHeight),
      textScale = appearance.textSize.scale,
      useDot = formatterSymbols.fractional == Token.Period,
    )
  }
}

@Composable
private fun ActionButtons(
  modifier: GlanceModifier,
  color: ColorProvider,
  result: String,
  fractional: Token.Formatter,
) {
  Row(modifier = modifier) {
    val buttonModifier = GlanceModifier.fillMaxWidth().defaultWeight()
    // plain icons like the top bar of the app
    val container = ColorProvider(Color.Transparent)
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = container,
      contentColor = color,
      iconRes = R.drawable.content_copy,
      contentDescription = stringResource(Res.string.common_copy),
      onClick = CopyResultAction.create(result, fractional),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = container,
      contentColor = color,
      iconRes = R.drawable.open_in_new,
      contentDescription = stringResource(Res.string.calculator_title),
      onClick = launchAction(LocalContext.current),
    )
  }
}

@Composable
private fun TextFields(
  modifier: GlanceModifier,
  size: DpSize,
  textScale: Float,
  colors: WidgetTextColors,
  input: String,
  formatterSymbols: FormatterSymbols,
  output: String,
  error: String?,
) {
  val showsResultLine = LocalSize.current.height >= CalculatorWidget.RESULT_HEIGHT
  val density = LocalDensity.current
  val resultFont = with(density) { RESULT_FONT.toDp() } * textScale
  val inputFont = with(density) { INPUT_FONT.toDp() } * textScale
  // a large system font must not push the number out of the widget
  val linesHeight = (inputFont + if (showsResultLine) resultFont else 0.dp) * LINE_HEIGHT
  val shrink = (size.height / linesHeight).coerceIn(0f, 1f)
  Column(
    modifier = modifier.padding(horizontal = DISPLAY_PADDING),
    verticalAlignment = Alignment.Bottom,
  ) {
    // like the app: the result in gray, over the number being typed
    if (showsResultLine) {
      DisplayLine(
        text = error ?: output.formatExpression(formatterSymbols),
        fontSize = resultFont * shrink,
        maxWidth = size.width,
        color = if (error != null) AppGlanceTheme.error else ColorProvider(colors.secondary),
      )
    }
    // without the result line the error takes the place of the number
    val inputError = error.takeUnless { showsResultLine }
    // an empty display shows a gray 0, like the app
    DisplayLine(
      text = inputError ?: input.formatExpression(formatterSymbols).ifEmpty { Token.Digit0.symbol },
      fontSize = (if (inputError != null) resultFont else inputFont) * shrink,
      maxWidth = size.width,
      color =
        when {
          inputError != null -> AppGlanceTheme.error
          input.isEmpty() -> ColorProvider(colors.secondary)
          else -> ColorProvider(colors.primary)
        },
    )
  }
}

/** One line at the end of the display that keeps its last characters in view. */
@Composable
private fun DisplayLine(text: String, fontSize: Dp, maxWidth: Dp, color: ColorProvider) {
  val density = LocalDensity.current
  val fitted =
    with(density) {
      // text that fills the line to the last pixel can get cut at its end
      fitText(text, fontSize.toPx(), maxWidth.toPx() * FILLED_WIDTH) {
        displayPaint.measureText(it) / PAINT_SIZE
      }
    }
  Text(
    text = fitted.text,
    // a cut number is still read out whole
    modifier = GlanceModifier.fillMaxWidth().semantics { contentDescription = text },
    maxLines = 1,
    style =
      TextStyle(
        fontSize = with(density) { fitted.fontSize.toSp() },
        textAlign = TextAlign.End,
        color = color,
        fontFamily = LightFont,
      ),
  )
}

/**
 * Four columns and five rows, 48 dp for a row when the display still fits above them. Taller
 * widgets give the keys [KEYPAD_SHARE] of the height.
 */
private fun keypadHeight(height: Dp): Dp =
  maxOf(height * KEYPAD_SHARE, minOf(MIN_KEY_CELL * KEYPAD_ROWS, height - MIN_DISPLAY_HEIGHT))

/** Wider cells than tall get pills, so the keys use the width like the app in landscape. */
private fun keySize(widgetWidth: Dp, keypadHeight: Dp): DpSize {
  val cellWidth = (widgetWidth - KEYPAD_PADDING * 2) / KEYPAD_COLUMNS
  val height = minOf(cellWidth, keypadHeight / KEYPAD_ROWS) - KEY_GAP
  val width = cellWidth - KEY_GAP
  return DpSize(if (width > height * PILL_RATIO) width else height, height)
}

// widgets can't load the app's font, the light system font comes closest
private const val LIGHT_FONT = "sans-serif-light"
private val LightFont = FontFamily(LIGHT_FONT)
private const val PAINT_SIZE = 100f
private val displayPaint by lazy {
  Paint().apply {
    typeface = Typeface.create(LIGHT_FONT, Typeface.NORMAL)
    textSize = PAINT_SIZE
  }
}
private val RESULT_FONT = 24.sp
private val INPUT_FONT = 40.sp
private const val LINE_HEIGHT = 1.33f
private const val FILLED_WIDTH = 0.98f
private val MIN_KEY_CELL = 48.dp
private val MIN_DISPLAY_HEIGHT = 76.dp
private val KEYPAD_PADDING = 6.dp
private val DISPLAY_PADDING = 16.dp
private const val KEYPAD_SHARE = 0.68f
private const val KEYPAD_COLUMNS = 4
private const val KEYPAD_ROWS = 5
private const val PILL_RATIO = 1.15f
