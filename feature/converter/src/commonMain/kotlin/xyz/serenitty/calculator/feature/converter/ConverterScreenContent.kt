/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.converter

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.text.style.TextAlign
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.OutputFormat
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.isExpression
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.data.converter.ConverterResult
import xyz.serenitty.calculator.core.designsystem.icons.symbols.SwapHoriz
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.model.converter.UnitGroup
import xyz.serenitty.calculator.core.model.converter.UnitID
import xyz.serenitty.calculator.core.model.converter.unit.BasicUnit
import xyz.serenitty.calculator.core.navigation.Route
import xyz.serenitty.calculator.core.ui.textfield.ExpressionTextField
import xyz.serenitty.calculator.core.ui.textfield.NumberBaseTextField
import xyz.serenitty.calculator.core.ui.textfield.SimpleTextField
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsMath.addBracket
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsMath.addTokens
import xyz.serenitty.calculator.core.ui.textfield.TextFieldStateTokenExtensionsMath.deleteTokens
import xyz.serenitty.calculator.feature.converter.components.DefaultKeyboard
import xyz.serenitty.calculator.feature.converter.components.NumberBaseKeyboard
import xyz.serenitty.calculator.feature.converter.components.PortraitLandscape
import xyz.serenitty.calculator.feature.converter.components.UnitSelectionButton
import xyz.serenitty.calculator.feature.converter.navigation.UnitFromRoute
import xyz.serenitty.calculator.feature.converter.navigation.UnitToRoute

@Composable
internal fun ConverterScreenContent(
  modifier: Modifier,
  uiState: ConverterUIState,
  navigateTo: (Route) -> Unit,
  swapUnits: () -> Unit,
) {
  var secondInputFocused by rememberSaveable { mutableStateOf(false) }

  PortraitLandscape(
    modifier = modifier.fillMaxSize(),
    content1 = {
      Column {
        val halfModifier = Modifier.fillMaxWidth().weight(1f)

        ConverterInput(halfModifier, uiState, onSecondInputFocus = { secondInputFocused = it })

        Column(halfModifier) {
          ConverterResultTextField(
            modifier = Modifier.fillMaxWidth().weight(1f),
            result = uiState.result,
            scale = uiState.formatterPrefs.digitsPrecision,
            formatterSymbols = uiState.formatterPrefs.formatterSymbols,
          )
          AnimatedUnitShortName(uiState.unitTo.shortName)
        }

        Spacer(Modifier.fillMaxHeight(SPACER_HEIGHT_FACTOR))

        UnitSelectionButtons(uiState, navigateTo, swapUnits)
      }
    },
    content2 = {
      // the second input keeps its focus state while another unit hides it
      val hasSecondInput = uiState.unitFrom.smallerUnitName != null
      val input = if (hasSecondInput && secondInputFocused) uiState.input2 else uiState.input1
      val clearInputs = {
        uiState.input1.clearText()
        uiState.input2.clearText()
      }

      if (uiState.unitFrom is BasicUnit.NumberBase) {
        NumberBaseKeyboard(
          onAddTokenClick = { input.addTokens(it) },
          onClearClick = clearInputs,
          onDeleteClick = { input.deleteTokens() },
          topToBottom = uiState.keypadPrefs.topToBottom,
          base = uiState.unitFrom.factor.toInt(),
        )
      } else {
        DefaultKeyboard(
          onAddTokenClick = { input.addTokens(it) },
          onClearClick = clearInputs,
          onDeleteClick = { input.deleteTokens() },
          onBracketsClick = { input.addBracket() },
          fractional = uiState.formatterPrefs.formatterSymbols.fractional,
          keypadPrefs = uiState.keypadPrefs,
          colonKey = uiState.unitFrom.group == UnitGroup.TIME,
        )
      }
    },
  )
}

/** Feet and pounds take two inputs, with inches and ounces, other units one. */
private val BasicUnit.smallerUnitName: StringResource?
  get() =
    when (id) {
      UnitID.foot -> Res.string.unit_inch_short
      UnitID.pound -> Res.string.unit_ounce_short
      else -> null
    }

@Composable
private fun ConverterInput(
  modifier: Modifier,
  uiState: ConverterUIState,
  onSecondInputFocus: (Boolean) -> Unit,
) {
  val formatterSymbols = uiState.formatterPrefs.formatterSymbols
  val unitName = uiState.unitFrom.shortName
  val smallerUnitName = uiState.unitFrom.smallerUnitName
  when {
    uiState.unitFrom is BasicUnit.NumberBase ->
      Column(modifier) {
        NumberBaseTextField(
          modifier = Modifier.fillMaxWidth().weight(1f),
          state = uiState.input1,
          minRatio = TEXT_FIELD_MIN_RATIO,
          textColor = MaterialTheme.colorScheme.onSurface,
          placeholder = Token.Digit0.symbol,
        )
        AnimatedUnitShortName(unitName)
      }

    smallerUnitName != null ->
      Row(modifier, horizontalArrangement = Arrangement.spacedBy(Sizes.small)) {
        Column(Modifier.weight(1f)) {
          InputTextField(Modifier.weight(1f), uiState.input1, formatterSymbols)
          AnimatedUnitShortName(unitName)
        }

        VerticalDivider()

        Column(Modifier.weight(1f)) {
          InputTextField(
            modifier = Modifier.weight(1f).onFocusEvent { onSecondInputFocus(it.hasFocus) },
            state = uiState.input2,
            formatterSymbols = formatterSymbols,
          )
          AnimatedUnitShortName(smallerUnitName)
        }
      }

    else ->
      Column(modifier) {
        InputTextField(Modifier.weight(2f), uiState.input1, formatterSymbols)
        CalculationTextField(
          modifier = Modifier.fillMaxWidth().weight(1f),
          input = uiState.input1.text,
          result = uiState.result,
          scale = uiState.formatterPrefs.digitsPrecision,
          formatterSymbols = formatterSymbols,
        )
        AnimatedUnitShortName(unitName)
      }
  }
}

@Composable
private fun InputTextField(
  modifier: Modifier,
  state: TextFieldState,
  formatterSymbols: FormatterSymbols,
) =
  ExpressionTextField(
    modifier = modifier.fillMaxWidth(),
    state = state,
    minRatio = TEXT_FIELD_MIN_RATIO,
    textColor = MaterialTheme.colorScheme.onSurface,
    formatterSymbols = formatterSymbols,
    placeholder = Token.Digit0.symbol,
  )

/** The number that is converted, while [input] is an expression. */
@Composable
private fun CalculationTextField(
  modifier: Modifier,
  input: CharSequence,
  result: ConverterResult,
  scale: Int,
  formatterSymbols: FormatterSymbols,
) {
  val calculation = (result as? ConverterResult.Default)?.calculation

  AnimatedVisibility(
    visible = calculation != null && calculation.signum() != 0 && input.toString().isExpression(),
    modifier = modifier,
    enter = expandVertically(clip = false),
    exit = shrinkVertically(clip = false),
  ) {
    val state =
      remember(calculation, scale) {
        TextFieldState(calculation?.toFormattedString(scale, OutputFormat.PLAIN).orEmpty())
      }
    ExpressionTextField(
      modifier = Modifier,
      state = state,
      minRatio = TEXT_FIELD_MIN_RATIO,
      textColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
      formatterSymbols = formatterSymbols,
      readOnly = true,
    )
  }
}

@Composable
private fun ConverterResultTextField(
  modifier: Modifier,
  result: ConverterResult,
  scale: Int,
  formatterSymbols: FormatterSymbols,
) {
  val text =
    when (result) {
      is ConverterResult.Default -> result.value.toFormattedString(scale, OutputFormat.PLAIN)
      is ConverterResult.NumberBase -> result.value.uppercase()
      is ConverterResult.Time -> {
        val labels = result.parts.map { (unit, _) -> stringResource(unit.shortName) }
        result.format(labels, scale, formatterSymbols)
      }
      is ConverterResult.Split ->
        result.format(
          wholeLabel = stringResource(result.wholeUnit.shortName),
          restLabel = stringResource(result.restUnit.shortName),
          scale = scale,
          formatterSymbols = formatterSymbols,
        )
      ConverterResult.Loading -> stringResource(Res.string.common_loading)
      ConverterResult.DivideByZeroError ->
        stringResource(Res.string.calculator_divide_by_zero_error)
    }
  val state = remember(text) { TextFieldState(text) }
  val textColor =
    if (result == ConverterResult.DivideByZeroError) MaterialTheme.colorScheme.error
    else MaterialTheme.colorScheme.onSurface

  when (result) {
    is ConverterResult.Default ->
      ExpressionTextField(
        modifier = modifier,
        state = state,
        minRatio = TEXT_FIELD_MIN_RATIO,
        textColor = textColor,
        formatterSymbols = formatterSymbols,
        readOnly = true,
      )
    is ConverterResult.NumberBase ->
      NumberBaseTextField(modifier, state, TEXT_FIELD_MIN_RATIO, textColor, readOnly = true)
    else -> SimpleTextField(modifier, state, TEXT_FIELD_MIN_RATIO, textColor, readOnly = true)
  }
}

@Composable
private fun AnimatedUnitShortName(name: StringResource) {
  AnimatedContent(
    modifier = Modifier.fillMaxWidth(),
    targetState = stringResource(name),
    transitionSpec = {
      (expandHorizontally(clip = false, expandFrom = Alignment.Start) + fadeIn() togetherWith
        fadeOut()) using SizeTransform(clip = false)
    },
    label = "Animated short name from",
  ) { value ->
    Text(value, textAlign = TextAlign.End, style = MaterialTheme.typography.bodyMedium)
  }
}

@Composable
private fun UnitSelectionButtons(
  uiState: ConverterUIState,
  navigateTo: (Route) -> Unit,
  swapUnits: () -> Unit,
) {
  var swapped by remember { mutableStateOf(false) }
  val swapButtonRotation: Float by
    animateFloatAsState(
      targetValue = if (swapped) 0f else 180f,
      animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
      label = "Swap button rotation",
    )
  val unitFrom = uiState.unitFrom
  val unitTo = uiState.unitTo

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(Sizes.extraSmall),
  ) {
    UnitSelectionButton(
      modifier = Modifier.weight(1f),
      description = stringResource(Res.string.converter_widget_configure_left_unit),
      label = stringResource(unitFrom.displayName),
      onClick = { navigateTo(UnitFromRoute(unitFrom.id, unitFrom.group)) },
    )
    IconButton(
      onClick = {
        swapUnits()
        swapped = !swapped
      },
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(
        modifier = Modifier.rotate(swapButtonRotation),
        imageVector = Symbols.SwapHoriz,
        contentDescription = stringResource(Res.string.converter_swap_units_description),
      )
    }
    UnitSelectionButton(
      modifier = Modifier.weight(1f),
      description = stringResource(Res.string.converter_widget_configure_right_unit),
      label = stringResource(unitTo.displayName),
      onClick = {
        navigateTo(
          UnitToRoute(
            unitFromId = unitFrom.id,
            unitToId = unitTo.id,
            unitGroup = unitFrom.group,
            input1 = uiState.input1.text.toString(),
            input2 = uiState.input2.text.toString(),
          )
        )
      },
    )
  }
}

private const val SPACER_HEIGHT_FACTOR = 0.03f
private const val TEXT_FIELD_MIN_RATIO = 0.25f
