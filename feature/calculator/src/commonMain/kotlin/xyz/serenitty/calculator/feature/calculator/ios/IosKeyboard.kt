/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator.ios

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calculator.core.common.generated.resources.*
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.designsystem.LocalHapticFeedbackManager
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Backspace
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Divide
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Equal
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.IconPack
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Minus
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Multiply
import xyz.serenitty.calculator.core.designsystem.icons.iconpack.Plus
import xyz.serenitty.calculator.core.designsystem.theme.IosKeys
import xyz.serenitty.calculator.core.designsystem.theme.LocalLiquidGlass

/**
 * Keypad laid out like the iOS calculator. Scientific rows sit above the basic ones in portrait and
 * to their left in landscape, where they are always shown.
 */
@Composable
internal fun IosKeyboard(modifier: Modifier, state: IosKeypadState, onKey: (IosKey) -> Unit) {
  val glass = LocalLiquidGlass.current
  val backdrop = rememberLayerBackdrop()
  val landscape = LocalWindowSize.current.heightSizeClass < WindowHeightSizeClass.Medium
  // the same instance while nothing changes, so a new result on the display recomposes no key
  val keys =
    remember(glass, backdrop, state, onKey) {
      KeyContext(if (glass) backdrop else null, state, onKey)
    }

  Box(modifier) {
    if (glass) {
      // what the glass keys refract: the color of the screen with a faint light from the top
      Box(
        Modifier.matchParentSize()
          .layerBackdrop(backdrop)
          .background(MaterialTheme.colorScheme.surfaceContainer)
          .background(
            Brush.radialGradient(
              listOf(IosKeys.onDigit.copy(alpha = GLOW_ALPHA), Color.Transparent),
              radius = Float.POSITIVE_INFINITY,
            )
          )
      )
    }
    if (landscape) {
      // wide landscape cells get pills like on iOS, round keys would leave wide gaps
      Row(Modifier.fillMaxSize()) {
        KeyGrid(
          modifier = Modifier.weight(SCIENTIFIC_COLUMNS),
          rows = IosKey.scientificRows,
          keys = keys,
          gap = SMALL_GAP,
          round = false,
        )
        KeyGrid(
          modifier = Modifier.weight(BASIC_COLUMNS),
          rows = IosKey.basicRows,
          keys = keys,
          gap = SMALL_GAP,
          round = false,
        )
      }
    } else {
      val scientific = state.scientific
      Column(Modifier.fillMaxSize()) {
        if (scientific) {
          KeyGrid(Modifier.weight(ROWS), IosKey.scientificRows, keys, SMALL_GAP, round = true)
        }
        // under the scientific rows the basic keys flatten into pills, like on iOS
        KeyGrid(
          modifier = Modifier.weight(ROWS),
          rows = IosKey.basicRows,
          keys = keys,
          gap = if (scientific) SMALL_GAP else GAP,
          round = !scientific,
        )
      }
    }
  }
}

/**
 * Height at which the portrait keypad has square cells at [width], for round keys with even gaps.
 * Scientific rows are as tall as their keys are wide, and the basic rows under them match.
 */
internal fun iosKeypadHeight(width: Dp, scientific: Boolean): Dp =
  if (scientific) width / SCIENTIFIC_COLUMNS * ROWS * 2 else width / BASIC_COLUMNS * ROWS

private class KeyContext(
  val backdrop: LayerBackdrop?,
  val state: IosKeypadState,
  val onKey: (IosKey) -> Unit,
)

@Composable
private fun KeyGrid(
  modifier: Modifier,
  rows: List<List<IosKey>>,
  keys: KeyContext,
  gap: Dp,
  round: Boolean,
) {
  BoxWithConstraints(modifier.fillMaxWidth()) {
    // every key of a grid has the same size: labels are sized once here, not measured in each key
    val cell = minOf(maxWidth / rows.first().size, maxHeight / rows.size)
    val side = (cell - gap * 2).coerceAtLeast(MIN_SIDE)
    Column(Modifier.fillMaxSize()) {
      rows.forEach { row ->
        Row(Modifier.weight(1f).fillMaxWidth()) {
          row.forEach { key ->
            val keyModifier = Modifier.weight(1f).fillMaxHeight().padding(gap)
            KeyButton(if (round) keyModifier.circle() else keyModifier, key, keys, side, round)
          }
        }
      }
    }
  }
}

@Composable
private fun KeyButton(modifier: Modifier, key: IosKey, keys: KeyContext, side: Dp, round: Boolean) {
  val state = keys.state
  val shown = key.shownIn(state)
  val label = shown.labelIn(state)
  val description = shown.descriptionIn(state)?.let { stringResource(it) } ?: label
  // holding the delete or clear key clears everything, as on iOS
  val clearsOnHold = shown == IosKey.DELETE || shown == IosKey.CLEAR
  KeySurface(
    modifier =
      modifier.semantics {
        contentDescription = description
        if (shown == IosKey.SECOND) selected = state.inverse
      },
    kind = shown.kind,
    keys = keys,
    // 2nd stays lit while second functions are on
    active = shown == IosKey.SECOND && state.inverse,
    onClick = { keys.onKey(shown) },
    onLongClick = if (clearsOnHold) ({ keys.onKey(IosKey.ALL_CLEAR) }) else null,
  ) { contentColor ->
    val icon = shown.icon
    if (icon == null) {
      val factor = if (shown.kind == IosKey.Kind.SCIENTIFIC) SCIENTIFIC_TEXT_FACTOR else TEXT_FACTOR
      // drawn stacked like the iOS key
      val text = if (shown == IosKey.SIGN) SIGN_GLYPHS else label
      KeyLabel(text, contentColor, side * factor)
    } else {
      // the drawing fills a third of its canvas, which may overhang a pill: only the size counts
      val size = side * if (round) ICON_FACTOR else PILL_ICON_FACTOR
      Icon(icon, null, Modifier.requiredSize(size), contentColor)
    }
  }
}

/** The key a cell shows now: AC when C has nothing to clear, the second function under 2nd. */
private fun IosKey.shownIn(state: IosKeypadState): IosKey =
  when {
    this == IosKey.CLEAR && state.acMode -> IosKey.ALL_CLEAR
    state.inverse -> second
    else -> this
  }

private fun IosKey.labelIn(state: IosKeypadState): String =
  when (this) {
    IosKey.ANGLE -> if (state.radian) "Deg" else "Rad"
    IosKey.DOT -> state.fractional.symbol
    else -> label
  }

/** A round key, solid or glass. The content gets the text color of the key. */
@Composable
private fun KeySurface(
  modifier: Modifier,
  kind: IosKey.Kind,
  keys: KeyContext,
  active: Boolean,
  onClick: () -> Unit,
  onLongClick: (() -> Unit)?,
  content: @Composable (Color) -> Unit,
) {
  val (container, contentColor) =
    when (kind) {
      IosKey.Kind.DIGIT -> IosKeys.digit to IosKeys.onDigit
      IosKey.Kind.FUNCTION -> IosKeys.function to IosKeys.onFunction
      IosKey.Kind.OPERATOR -> IosKeys.operator to IosKeys.onOperator
      // a lit key swaps its colors
      IosKey.Kind.SCIENTIFIC ->
        if (active) IosKeys.onScientific to IosKeys.scientific
        else IosKeys.scientific to IosKeys.onScientific
    }
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val haptics = LocalHapticFeedbackManager.current
  LaunchedEffect(pressed) { if (pressed) haptics.vibrateKeyboardPress() }
  // lights up at once under the finger and fades back after it, like the iOS keys
  val color by
    animateColorAsState(
      targetValue = if (pressed) lerp(container, contentColor, PRESSED_BLEND) else container,
      animationSpec = if (pressed) snap() else tween(RELEASE_FADE_MILLIS),
    )
  val backdrop = keys.backdrop
  // glass keys swell under the finger like the iOS 26 ones
  val scale by animateFloatAsState(if (pressed && backdrop != null) PRESSED_SCALE else 1f)
  val surface =
    if (backdrop == null) {
      // the color is read while drawing, so a fading key redraws without recomposing
      Modifier.clip(KeyShape).drawBehind { drawRect(color) }
    } else {
      Modifier.graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .drawBackdrop(
          backdrop = backdrop,
          shape = { KeyShape },
          effects = {
            vibrancy()
            blur(GLASS_BLUR.toPx())
            lens(GLASS_REFRACTION_HEIGHT.toPx(), GLASS_REFRACTION_AMOUNT.toPx())
          },
          // colored keys stay bright like on iOS, gray ones let more of the glass through
          onDrawSurface = { drawRect(color.copy(alpha = tintAlpha(kind))) },
        )
    }
  Box(
    modifier =
      modifier
        .then(surface)
        .combinedClickable(
          interactionSource = interactionSource,
          indication = null,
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
        ),
    contentAlignment = Alignment.Center,
  ) {
    content(contentColor)
  }
}

private fun tintAlpha(kind: IosKey.Kind): Float =
  if (kind == IosKey.Kind.OPERATOR || kind == IosKey.Kind.FUNCTION) SOLID_TINT_ALPHA
  else GLASS_TINT_ALPHA

/** The largest circle that fits the cell, centered in it. */
private fun Modifier.circle(): Modifier = layout { measurable, constraints ->
  val side = minOf(constraints.maxWidth, constraints.maxHeight)
  val placeable = measurable.measure(Constraints.fixed(side, side))
  layout(constraints.maxWidth, constraints.maxHeight) {
    placeable.place((constraints.maxWidth - side) / 2, (constraints.maxHeight - side) / 2)
  }
}

/** [size] is the font size in dp: key labels keep their place at any system font scale. */
@Composable
private fun KeyLabel(label: String, color: Color, size: Dp) {
  val fontSize = with(LocalDensity.current) { size.toSp() }
  BasicText(
    text = label,
    modifier = Modifier.padding(horizontal = SMALL_GAP),
    // Chinese fonts would draw the slash of the sign key at double width
    style = TextStyle(color = color, fontSize = fontSize, localeList = LocaleList("en")),
    maxLines = 1,
    autoSize =
      TextAutoSize.StepBased(
        minFontSize = if (fontSize < MIN_TEXT) fontSize else MIN_TEXT,
        maxFontSize = fontSize,
      ),
  )
}

/** Keys drawn as an icon: the operators and delete. Their strokes match at any key size. */
private val IosKey.icon: ImageVector?
  get() =
    when (this) {
      IosKey.DELETE -> IconPack.Backspace
      IosKey.DIVIDE -> IconPack.Divide
      IosKey.MULTIPLY -> IconPack.Multiply
      IosKey.MINUS -> IconPack.Minus
      IosKey.PLUS -> IconPack.Plus
      IosKey.EQUAL -> IconPack.Equal
      else -> null
    }

/** What a screen reader says for keys whose label is a symbol. */
private fun IosKey.descriptionIn(state: IosKeypadState): StringResource? =
  when (this) {
    IosKey.DELETE -> Res.string.common_delete
    IosKey.CLEAR -> Res.string.common_clear
    IosKey.ALL_CLEAR -> Res.string.common_clear_input_description
    IosKey.PERCENT -> Res.string.keyboard_percent
    IosKey.DIVIDE -> Res.string.keyboard_divide
    IosKey.MULTIPLY -> Res.string.keyboard_multiply
    IosKey.MINUS -> Res.string.keyboard_minus
    IosKey.PLUS -> Res.string.keyboard_plus
    IosKey.EQUAL -> Res.string.keyboard_equal
    IosKey.SIGN -> Res.string.keyboard_sign
    IosKey.DOT ->
      if (state.fractional == Token.Comma) Res.string.common_comma else Res.string.keyboard_dot
    IosKey.LEFT_BRACKET -> Res.string.keyboard_left_bracket
    IosKey.RIGHT_BRACKET -> Res.string.keyboard_right_bracket
    IosKey.POWER -> Res.string.keyboard_power
    IosKey.SQRT -> Res.string.keyboard_root
    else -> null
  }

private val KeyShape = RoundedCornerShape(percent = 50)
private const val SIGN_GLYPHS = "⁺∕₋"
private val GAP = 5.dp
private val SMALL_GAP = 3.dp
private val MIN_SIDE = 1.dp
private val GLASS_BLUR = 2.dp
private val GLASS_REFRACTION_HEIGHT = 12.dp
private val GLASS_REFRACTION_AMOUNT = 24.dp
private val MIN_TEXT = 8.sp
private const val TEXT_FACTOR = 0.42f
private const val SCIENTIFIC_TEXT_FACTOR = 0.34f
private const val ICON_FACTOR = 0.95f
private const val PILL_ICON_FACTOR = 1.1f
private const val GLASS_TINT_ALPHA = 0.7f
private const val SOLID_TINT_ALPHA = 0.92f
private const val GLOW_ALPHA = 0.06f
private const val PRESSED_BLEND = 0.3f
private const val PRESSED_SCALE = 1.08f
private const val RELEASE_FADE_MILLIS = 350
// both grids have five rows; landscape splits the width by column count
private const val ROWS = 5f
private const val SCIENTIFIC_COLUMNS = 6f
private const val BASIC_COLUMNS = 4f
