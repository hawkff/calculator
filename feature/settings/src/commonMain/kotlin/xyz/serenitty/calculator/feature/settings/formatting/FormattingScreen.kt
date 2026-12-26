/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.formatting

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlin.math.ceil
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.MAX_SCALE
import xyz.serenitty.calculator.core.common.OutputFormat
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.designsystem.icons.symbols.DecimalIncrease
import xyz.serenitty.calculator.core.designsystem.icons.symbols.EMobileData
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.icons.symbols._123
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.designsystem.theme.LocalNumberTypography
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.NavigateUpButton
import xyz.serenitty.calculator.core.ui.PagedIsland
import xyz.serenitty.calculator.core.ui.Slider
import xyz.serenitty.calculator.core.ui.ToggleRow
import xyz.serenitty.calculator.core.ui.firstShapes
import xyz.serenitty.calculator.core.ui.lastShapes
import xyz.serenitty.calculator.core.ui.middleShapes
import xyz.serenitty.calculator.core.ui.textfield.formatExpression
import xyz.serenitty.calculator.feature.settings.SettingsColumn

@Composable
internal fun FormattingScreen(navigateUp: () -> Unit) {
  val viewModel: FormattingViewModel = metroViewModel()
  val prefs = viewModel.prefs.collectAsStateWithLifecycle().value ?: return EmptyScreen()

  SettingsColumn(Res.string.settings_formatting, { NavigateUpButton(navigateUp) }) {
    var scale by
      rememberSaveable(prefs.digitsPrecision) { mutableIntStateOf(prefs.digitsPrecision) }

    PreviewBox(scale, prefs.outputFormat, prefs.formatterSymbols)
    PrecisionItem(
      scale = scale,
      formatterSymbols = prefs.formatterSymbols,
      onScaleChange = { scale = it },
      onScaleChangeFinished = { viewModel.updatePrecision(scale) },
    )
    SeparatorItems(prefs.formatterSymbols, viewModel::updateFormatterSymbols)
    ListItemExpressive(
      shapes = ListItemDefaults.lastShapes,
      leadingContent = { Icon(Symbols.EMobileData, contentDescription = null) },
      headlineContent = { Text(stringResource(Res.string.settings_exponential_notation)) },
      supportingContent = {
        Text(stringResource(Res.string.settings_exponential_notation_support))
      },
      secondaryContent = {
        ToggleRow(
          options = outputFormatLabels.keys,
          selected = prefs.outputFormat,
          onSelect = viewModel::updateOutputFormat,
        ) { outputFormat ->
          Text(stringResource(outputFormatLabels.getValue(outputFormat)))
        }
      },
    )
  }
}

@Composable
private fun PrecisionItem(
  scale: Int,
  formatterSymbols: FormatterSymbols,
  onScaleChange: (Int) -> Unit,
  onScaleChangeFinished: () -> Unit,
) {
  val title = stringResource(Res.string.settings_precision)
  val maxPrecision =
    remember(formatterSymbols) { MAX_SCALE.toString().formatExpression(formatterSymbols) }
  val precision =
    if (scale >= MAX_SCALE_ALIAS) stringResource(Res.string.settings_precision_max, maxPrecision)
    else scale.toString()
  ListItemExpressive(
    shapes = ListItemDefaults.firstShapes,
    leadingContent = { Icon(Symbols.DecimalIncrease, contentDescription = null) },
    headlineContent = {
      Row(
        horizontalArrangement = Arrangement.spacedBy(Sizes.small),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(title, Modifier.weight(1f))
        Text(precision)
      }
    },
    supportingContent = { Text(stringResource(Res.string.settings_precision_support)) },
    secondaryContent = {
      Slider(
        modifier =
          Modifier.fillMaxWidth().semantics {
            contentDescription = title
            stateDescription = precision
          },
        value = scale.toFloat(),
        valueRange = 0f..MAX_SCALE_ALIAS,
        onValueChange = { onScaleChange(it.roundToInt()) },
        onValueChangeFinished = onScaleChangeFinished,
        steps = SCALE_STEPS,
      )
    },
  )
}

/** Thousands and decimal separators, and the Indian grouping switch. */
@Composable
private fun SeparatorItems(
  formatterSymbols: FormatterSymbols,
  updateFormatterSymbols:
    (grouping: Token.Formatter, fractional: Token.Formatter, indian: Boolean) -> Unit,
) {
  ListItemExpressive(
    shapes = ListItemDefaults.middleShapes,
    leadingContent = { Icon(Symbols._123, contentDescription = null) },
    headlineContent = { Text(stringResource(Res.string.settings_thousands_separator)) },
    secondaryContent = {
      ToggleRow(
        options = separatorLabels.keys,
        selected = formatterSymbols.grouping,
        onSelect = { grouping ->
          val fractional =
            when (grouping) {
              Token.Period -> Token.Comma
              Token.Comma -> Token.Period
              else -> formatterSymbols.fractional
            }
          updateFormatterSymbols(grouping, fractional, formatterSymbols.indian)
        },
      ) { grouping ->
        Text(stringResource(separatorLabels.getValue(grouping)))
      }
    },
  )

  // both period and comma work with these grouping symbols
  AnimatedVisibility(
    visible =
      formatterSymbols.grouping == Token.Space || formatterSymbols.grouping == Token.Apostrophe,
    enter = expandVertically() + fadeIn(),
    exit = shrinkVertically() + fadeOut(),
  ) {
    ListItemExpressive(
      shapes = ListItemDefaults.middleShapes,
      leadingContent = { Icon(emptyIcon, contentDescription = null) },
      headlineContent = { Text(stringResource(Res.string.settings_decimal_separator)) },
      secondaryContent = {
        ToggleRow(
          options = listOf(Token.Period, Token.Comma),
          selected = formatterSymbols.fractional,
          onSelect = { fractional ->
            updateFormatterSymbols(formatterSymbols.grouping, fractional, formatterSymbols.indian)
          },
        ) { fractional ->
          Text(stringResource(separatorLabels.getValue(fractional)))
        }
      },
    )
  }

  ListItemExpressive(
    shapes = ListItemDefaults.middleShapes,
    headlineText = stringResource(Res.string.settings_indian_numbering_system),
    icon = emptyIcon,
    onSwitchChange = { indian ->
      updateFormatterSymbols(formatterSymbols.grouping, formatterSymbols.fractional, indian)
    },
    switchState = formatterSymbols.indian,
  )
}

@Composable
private fun PreviewBox(scale: Int, outputFormat: Int, formatterSymbols: FormatterSymbols) {
  PagedIsland(modifier = Modifier.fillMaxWidth().padding(vertical = Sizes.large), pageCount = 2) {
    currentPage ->
    val preview =
      remember(currentPage, scale, outputFormat, formatterSymbols) {
        val number =
          if (currentPage == 0) "123456.${"789123456".repeat(ceil(scale / 9.0).toInt())}"
          else "0.${"1".padStart(scale, '0')}"
        KBigDecimal(number)
          .toFormattedString(scale, outputFormat)
          .formatExpression(formatterSymbols)
      }

    Text(
      text = preview,
      style = LocalNumberTypography.current.displayMedium,
      maxLines = 1,
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      textAlign = TextAlign.End,
      color = MaterialTheme.colorScheme.onSecondaryContainer,
    )
  }
}

private val separatorLabels: Map<Token.Formatter, StringResource> =
  mapOf(
    Token.Space to Res.string.settings_space,
    Token.Period to Res.string.settings_period,
    Token.Comma to Res.string.common_comma,
    Token.Apostrophe to Res.string.settings_apostrophe,
  )

private val outputFormatLabels =
  mapOf(
    OutputFormat.STANDARD to Res.string.settings_standard,
    OutputFormat.ALLOW_ENGINEERING to Res.string.settings_auto,
    OutputFormat.FORCE_ENGINEERING to Res.string.common_enabled,
    OutputFormat.PLAIN to Res.string.common_disabled,
  )

// When setting scale to this number it will be treated as MAX_SCALE
internal const val MAX_SCALE_ALIAS = 16f
private const val SCALE_STEPS = MAX_SCALE_ALIAS.toInt() - 1

/** Keeps the text of an item without an icon in line with the others. */
private val emptyIcon = ImageVector.Builder("Empty", 24.dp, 24.dp, 24f, 24f).build()
