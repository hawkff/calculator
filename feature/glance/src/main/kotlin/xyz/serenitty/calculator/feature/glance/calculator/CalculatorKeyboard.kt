/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.glance.calculator

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.size
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.feature.glance.R
import xyz.serenitty.calculator.feature.glance.common.AppGlanceTheme
import xyz.serenitty.calculator.feature.glance.common.KeyColors
import xyz.serenitty.calculator.feature.glance.common.cornerRadiusWithBackground

/** Widget keypad, laid out like the iOS calculator with round keys of [keySize]. */
@Composable
internal fun CalculatorKeyboard(
  modifier: GlanceModifier,
  keySize: DpSize,
  textScale: Float,
  useDot: Boolean,
) {
  Column(modifier) {
    iosRows(useDot).forEach { row ->
      Row(GlanceModifier.fillMaxWidth()) {
        row.forEach { key -> RoundKey(GlanceModifier.defaultWeight(), key, keySize, textScale) }
      }
    }
  }
}

private enum class KeyRole {
  DIGIT,
  FUNCTION,
  OPERATOR,
}

/** Shows [icon], or [label] when there is no icon. */
private class Key(
  val role: KeyRole,
  val action: Action,
  val description: String,
  val label: String = "",
  @param:DrawableRes val icon: Int? = null,
)

private fun Key.colors(): KeyColors =
  when (role) {
    KeyRole.DIGIT -> AppGlanceTheme.digitKey
    KeyRole.FUNCTION -> AppGlanceTheme.functionKey
    KeyRole.OPERATOR -> AppGlanceTheme.operatorKey
  }

/** A round key, or a pill where the cell is wider than tall, like the app in landscape. */
@Composable
private fun RoundKey(modifier: GlanceModifier, key: Key, size: DpSize, textScale: Float) {
  val colors = key.colors()
  Box(modifier.height(size.height + KEY_GAP), contentAlignment = Alignment.Center) {
    Box(
      GlanceModifier.size(size.width, size.height)
        .cornerRadiusWithBackground(LocalContext.current, size.height / 2, colors.container)
        .clickable(key.action)
        .semantics { contentDescription = key.description },
      contentAlignment = Alignment.Center,
    ) {
      if (key.icon != null) {
        Image(
          provider = ImageProvider(key.icon),
          contentDescription = null,
          modifier = GlanceModifier.size(size.height * minOf(1f, ICON_FACTOR * textScale)),
          colorFilter = ColorFilter.tint(colors.content),
        )
      } else {
        Text(
          text = key.label,
          maxLines = 1,
          // sized for the key, a large system font would cut the label
          style =
            TextStyle(
              color = colors.content,
              fontSize =
                with(LocalDensity.current) { (size.height * TEXT_FACTOR * textScale).toSp() },
            ),
        )
      }
    }
  }
}

@Composable
private fun iosRows(useDot: Boolean): List<List<Key>> {
  val delete =
    Key(
      KeyRole.FUNCTION,
      actionRunCallback<DeleteTokenAction>(),
      stringResource(Res.string.common_delete),
      icon = R.drawable.backspace,
    )
  val clear =
    Key(
      KeyRole.FUNCTION,
      actionRunCallback<ClearInputAction>(),
      stringResource(Res.string.common_clear_input_description),
      "AC",
    )
  val percent =
    Key(KeyRole.FUNCTION, typing(Token.Percent), stringResource(Res.string.keyboard_percent), "%")
  val brackets =
    Key(
      KeyRole.DIGIT,
      actionRunCallback<AddBracketAction>(),
      stringResource(Res.string.keyboard_brackets),
      "( )",
    )
  val fractionalSymbol = if (useDot) "." else ","
  val fractional = Key(KeyRole.DIGIT, typing(Token.Dot), fractionalSymbol, fractionalSymbol)
  val divide = operator(R.drawable.divide, typing(Token.Divide), Res.string.keyboard_divide)
  val multiply = operator(R.drawable.multiply, typing(Token.Multiply), Res.string.keyboard_multiply)
  val minus = operator(R.drawable.minus, typing(Token.Minus), Res.string.keyboard_minus)
  val plus = operator(R.drawable.plus, typing(Token.Plus), Res.string.keyboard_plus)
  val equal =
    operator(R.drawable.equal, actionRunCallback<EqualAction>(), Res.string.keyboard_equal)
  return listOf(
    listOf(delete, clear, percent, divide),
    "789".map(::digit) + multiply,
    "456".map(::digit) + minus,
    "123".map(::digit) + plus,
    listOf(brackets, digit('0'), fractional, equal),
  )
}

private fun typing(token: Token) = AddTokenAction.create(token.symbol)

@Composable
private fun operator(@DrawableRes icon: Int, action: Action, description: StringResource) =
  Key(KeyRole.OPERATOR, action, stringResource(description), icon = icon)

private fun digit(value: Char): Key {
  val symbol = value.toString()
  return Key(KeyRole.DIGIT, AddTokenAction.create(symbol), symbol, symbol)
}

/** Between two keys, in both directions. */
internal val KEY_GAP = 8.dp
private const val ICON_FACTOR = 0.85f
private const val TEXT_FACTOR = 0.45f
