/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.tools.pricecomparison

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.datastore.FormatterPreferences
import xyz.serenitty.calculator.core.ui.TextFieldBox
import xyz.serenitty.calculator.core.ui.TextFieldRow
import xyz.serenitty.calculator.core.ui.textfield.NumberField
import xyz.serenitty.calculator.feature.tools.ResultBlock
import xyz.serenitty.calculator.feature.tools.ToolScaffold
import xyz.serenitty.calculator.feature.tools.format
import xyz.serenitty.calculator.feature.tools.toNumber

@Composable
internal fun PriceComparisonScreen(prefs: FormatterPreferences, openDrawer: () -> Unit) {
  val priceA = rememberTextFieldState()
  val quantityA = rememberTextFieldState()
  val priceB = rememberTextFieldState()
  val quantityB = rememberTextFieldState()
  val unitPriceA by remember {
    derivedStateOf { unitPrice(priceA.toNumber(), quantityA.toNumber()) }
  }
  val unitPriceB by remember {
    derivedStateOf { unitPrice(priceB.toNumber(), quantityB.toNumber()) }
  }
  val productA = stringResource(Res.string.price_comparison_product_a)
  val productB = stringResource(Res.string.price_comparison_product_b)
  val unitPriceLabel = stringResource(Res.string.price_comparison_unit_price)

  ToolScaffold(title = stringResource(Res.string.price_comparison_title), openDrawer = openDrawer) {
    ProductFields(productA, priceA, quantityA, prefs, ImeAction.Next)
    ProductFields(productB, priceB, quantityB, prefs, ImeAction.Done)

    // each product shows its own unit price as soon as it can be computed
    unitPriceA?.let { ResultBlock(value = it.format(prefs), label = "$productA, $unitPriceLabel") }
    unitPriceB?.let { ResultBlock(value = it.format(prefs), label = "$productB, $unitPriceLabel") }

    val first = unitPriceA ?: return@ToolScaffold
    val second = unitPriceB ?: return@ToolScaffold
    val verdict =
      when (val result = compareUnitPrices(first, second)) {
        PriceComparisonResult.Same -> stringResource(Res.string.price_comparison_same)
        is PriceComparisonResult.Cheaper ->
          stringResource(
            Res.string.price_comparison_cheaper,
            if (result.firstIsCheaper) productA else productB,
            "${result.savingPercent.format(prefs)}%",
          )
      }
    ResultBlock(value = verdict, label = unitPriceLabel)
  }
}

@Composable
private fun ProductFields(
  title: String,
  price: TextFieldState,
  quantity: TextFieldState,
  prefs: FormatterPreferences,
  lastImeAction: ImeAction,
) {
  Text(
    text = title,
    modifier = Modifier.semantics { heading() },
    style = MaterialTheme.typography.titleMedium,
  )
  TextFieldBox(modifier = Modifier.fillMaxWidth()) {
    TextFieldRow {
      NumberField(
        Modifier.weight(1f),
        price,
        stringResource(Res.string.price_comparison_price),
        prefs.formatterSymbols,
      )
      NumberField(
        Modifier.weight(1f),
        quantity,
        stringResource(Res.string.price_comparison_quantity),
        prefs.formatterSymbols,
        imeAction = lastImeAction,
      )
    }
  }
}
