/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.designsystem.LocalHapticFeedbackManager
import xyz.serenitty.calculator.core.designsystem.theme.IosKeys

/** Rows of equal height that fill the keypad, with gaps in proportion to its size. */
@Composable
fun KeypadFlow(
  modifier: Modifier,
  iconHeight: Float = 1f,
  content: @Composable KeypadFlowScope.() -> Unit,
) {
  BoxWithConstraints(modifier) {
    val keySpacing = maxWidth * SPACING_FRACTION
    val rowSpacing = maxHeight * SPACING_FRACTION
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(rowSpacing)) {
      val scope = remember(iconHeight, keySpacing) { KeypadFlowScope(iconHeight, keySpacing, this) }
      scope.content()
    }
  }
}

class KeypadFlowScope
internal constructor(
  private val iconHeight: Float,
  private val keySpacing: Dp,
  private val column: ColumnScope,
) {

  @Composable
  fun KeypadRow(content: @Composable RowScope.() -> Unit) =
    Row(
      modifier = with(column) { Modifier.weight(1f).fillMaxWidth() },
      horizontalArrangement = Arrangement.spacedBy(keySpacing),
      content = content,
    )

  @Composable
  fun RowScope.ButtonTransparent(button: KeypadButton.KeypadButtonAdd, onClick: (String) -> Unit) =
    TransparentButton(button) { onClick(button.token) }

  @Composable
  fun RowScope.ButtonTransparent(button: KeypadButton.KeypadButtonSimple, onClick: () -> Unit) =
    TransparentButton(button, onClick)

  /** The four operators are orange and the other filled keys are function keys. */
  @Composable
  fun RowScope.ButtonFilled(button: KeypadButton.KeypadButtonAdd, onClick: (String) -> Unit) =
    if (button.token in operatorSymbols) {
      BasicKeyboardButton(button, IosKeys.operator, IosKeys.onOperator) { onClick(button.token) }
    } else {
      BasicKeyboardButton(button, IosKeys.function, IosKeys.onFunction) { onClick(button.token) }
    }

  @Composable
  fun RowScope.ButtonFilled(button: KeypadButton.KeypadButtonSimple, onClick: () -> Unit) =
    BasicKeyboardButton(button, IosKeys.function, IosKeys.onFunction, onClick = onClick)

  @Composable
  fun RowScope.ButtonLight(
    button: KeypadButton.KeypadButtonAdd,
    onClick: (String) -> Unit,
    enabled: Boolean = true,
  ) =
    BasicKeyboardButton(button, IosKeys.digit, IosKeys.onDigit, enabled = enabled) {
      onClick(button.token)
    }

  @Composable
  fun RowScope.ButtonLight(
    button: KeypadButton.KeypadButtonSimple,
    onLongClick: (() -> Unit)?,
    onClick: () -> Unit,
    weight: Float = 1f,
  ) =
    BasicKeyboardButton(
      button = button,
      containerColor = IosKeys.digit,
      contentColor = IosKeys.onDigit,
      defaultWeight = weight,
      onLongClick = onLongClick,
      onClick = onClick,
    )

  @Composable
  fun RowScope.ButtonFilledPrimary(button: KeypadButton.KeypadButtonSimple, onClick: () -> Unit) =
    BasicKeyboardButton(button, IosKeys.operator, IosKeys.onOperator, onClick = onClick)

  @Composable
  private fun RowScope.TransparentButton(button: KeypadButton, onClick: () -> Unit) =
    BasicKeyboardButton(
      button = button,
      containerColor = Color.Transparent,
      contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      onClick = onClick,
    )

  @Composable
  private fun RowScope.BasicKeyboardButton(
    button: KeypadButton,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean = true,
    defaultWeight: Float = 1f,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
  ) {
    val colors = ButtonDefaults.filledTonalButtonColors(containerColor, contentColor)
    val haptics = LocalHapticFeedbackManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    LaunchedEffect(isPressed) { if (isPressed) haptics.vibrateKeyboardPress() }
    val weight by
      animateFloatAsState(
        targetValue = if (isPressed) PRESSED_WEIGHT_FACTOR * defaultWeight else defaultWeight,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
      )
    val cornerPercent by
      animateIntAsState(
        targetValue = if (isPressed) PRESSED_CORNER_PERCENT else CORNER_PERCENT,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
      )

    Box(
      modifier =
        Modifier.fillMaxHeight()
          .weight(weight)
          .clip(RoundedCornerShape(cornerPercent))
          .combinedClickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            role = Role.Button,
            onLongClickLabel =
              onLongClick?.let { stringResource(Res.string.common_clear_input_description) },
            onLongClick =
              onLongClick?.let {
                {
                  haptics.vibrateLongPress()
                  it()
                }
              },
            // the default ignores the vibration setting of the app
            hapticFeedbackEnabled = false,
            onClick = onClick,
          )
          .background(if (enabled) colors.containerColor else colors.disabledContainerColor),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = button.icon,
        contentDescription =
          button.description?.let { stringResource(it) }
            ?: (button as? KeypadButton.KeypadButtonAdd)?.token,
        // all icons are square
        modifier = Modifier.aspectRatio(1f).fillMaxWidth().scale(iconHeight),
        tint = if (enabled) colors.contentColor else colors.disabledContentColor,
      )
    }
  }
}

object KeyboardButtonToken {

  /** Height factor for icons. Mostly for main button in portrait mode. */
  const val ICON_HEIGHT_TALL = 1.1f

  /** Height factor for icons. Mostly for main button in landscape mode. */
  const val ICON_HEIGHT_SHORT = 1.3f
}

/**
 * Zero, decimal separator and backspace keys of the bottom row.
 *
 * @param middleZero Zero goes after the decimal separator.
 * @param swapFractionalBackspace Decimal separator and backspace trade places.
 */
@Composable
fun KeypadFlowScope.ZeroFractionalBackspace(
  rowScope: RowScope,
  fractional: Token.Formatter,
  middleZero: Boolean,
  swapFractionalBackspace: Boolean,
  onAddTokenClick: (String) -> Unit,
  onClearClick: () -> Unit,
  onDeleteClick: () -> Unit,
) =
  with(rowScope) {
    val fractionalKey =
      if (fractional == Token.Period) KeypadButton.DotKey else KeypadButton.CommaKey
    val fractionalButton: @Composable () -> Unit = { ButtonLight(fractionalKey, onAddTokenClick) }
    val backspaceButton: @Composable () -> Unit = {
      ButtonLight(KeypadButton.BackspaceKey, onClearClick, onDeleteClick)
    }
    val sideButton = if (swapFractionalBackspace) backspaceButton else fractionalButton
    val lastButton = if (swapFractionalBackspace) fractionalButton else backspaceButton
    if (middleZero) {
      sideButton()
      ButtonLight(KeypadButton.Key0, onAddTokenClick)
    } else {
      ButtonLight(KeypadButton.Key0, onAddTokenClick)
      sideButton()
    }
    lastButton()
  }

/**
 * Weight for a key that spans [span] columns of a [columns] wide row. Its edges line up with the
 * keys above, a plain weight of [span] would leave out the spacing between the spanned columns.
 */
fun keySpanWeight(span: Int, columns: Int): Float {
  val keyWidth = (1f - (columns - 1) * SPACING_FRACTION) / columns
  return span + (span - 1) * SPACING_FRACTION / keyWidth
}

private const val SPACING_FRACTION = 0.02f
private const val PRESSED_WEIGHT_FACTOR = 1.5f
private const val CORNER_PERCENT = 50
private const val PRESSED_CORNER_PERCENT = 30
private val operatorSymbols =
  setOf(Token.Divide.symbol, Token.Multiply.symbol, Token.Minus.symbol, Token.Plus.symbol)
