/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.bodymass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.OutputFormat
import xyz.serenitty.calculator.core.common.toFormattedString
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.textfield.formatExpression

@Composable
internal fun BodyMassResult(
  value: KBigDecimal,
  range: Pair<KBigDecimal, KBigDecimal>,
  rangeSuffix: String,
  formatterSymbols: FormatterSymbols,
) {
  fun KBigDecimal.format(scale: Int) =
    toFormattedString(scale, OutputFormat.PLAIN).formatExpression(formatterSymbols)

  val bodyMassClass = bodyMassClasses.first { value >= it.minValue }
  val (low, high) = range
  Column(verticalArrangement = Arrangement.spacedBy(Sizes.large)) {
    ResultBlock(
      title = stringResource(bodyMassClass.label),
      text = value.format(BODY_MASS_VALUE_SCALE),
      backgroundColor = bodyMassClass.backgroundColor,
      contentColor = Color.White,
    )
    ResultBlock(
      title =
        "${low.format(BODY_MASS_RANGE_SCALE)} – ${high.format(BODY_MASS_RANGE_SCALE)} $rangeSuffix",
      text = stringResource(Res.string.body_mass_normal_weight),
      backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
      contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )
  }
}

@Composable
private fun ResultBlock(title: String, text: String, backgroundColor: Color, contentColor: Color) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.extraLarge)
        .background(backgroundColor)
        .semantics(mergeDescendants = true) {}
        .padding(Sizes.large)
  ) {
    Text(text = title, style = MaterialTheme.typography.displaySmall, color = contentColor)
    Text(text = text, style = MaterialTheme.typography.bodyLarge, color = contentColor)
  }
}

private class BodyMassClass(
  val minValue: KBigDecimal,
  val label: StringResource,
  val backgroundColor: Color,
)

/** From the highest index down, every background keeps white text readable. */
private val bodyMassClasses =
  listOf(
    BodyMassClass(KBigDecimal("40"), Res.string.body_mass_obese_3, Color(0xFF8C1D18)),
    BodyMassClass(KBigDecimal("35"), Res.string.body_mass_obese_2, Color(0xFF8A3312)),
    BodyMassClass(KBigDecimal("30"), Res.string.body_mass_obese_1, Color(0xFF92400E)),
    BodyMassClass(KBigDecimal("25"), Res.string.body_mass_overweight, Color(0xFF665D08)),
    BodyMassClass(KBigDecimal("18.5"), Res.string.body_mass_normal, Color(0xFF166534)),
    BodyMassClass(KBigDecimal.ZERO, Res.string.body_mass_underweight, Color(0xFF075985)),
  )

private const val BODY_MASS_VALUE_SCALE = 3
private const val BODY_MASS_RANGE_SCALE = 0
