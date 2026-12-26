/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.zacsweers.metro.Inject
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.OutputFormat
import xyz.serenitty.calculator.core.common.Token

@Inject
class FormatterPrefsRepository(private val source: UserPrefDataSource) {
  val prefs =
    source.observe {
      FormatterPreferences(
        formatterSymbols =
          FormatterSymbols(
            Token.Formatter.from(it[formatterGroupingKey] ?: Token.Space.symbol),
            Token.Formatter.from(it[formatterFractionKey] ?: Token.Period.symbol),
            it[formatterIndianKey] ?: false,
          ),
        digitsPrecision = it[digitsPrecisionKey] ?: DEFAULT_PRECISION,
        outputFormat = it[outputFormatKey] ?: OutputFormat.STANDARD,
      )
    }

  suspend fun updateDigitsPrecision(precision: Int) = source.set(digitsPrecisionKey, precision)

  suspend fun updateFormatterSymbols(
    grouping: Token.Formatter,
    fractional: Token.Formatter,
    indian: Boolean,
  ) {
    // Grouping and fractional symbols are always different
    if (grouping == fractional) return
    source.edit { preferences ->
      preferences[formatterGroupingKey] = grouping.symbol
      preferences[formatterFractionKey] = fractional.symbol
      preferences[formatterIndianKey] = indian
    }
  }

  suspend fun updateOutputFormat(outputFormat: Int) = source.set(outputFormatKey, outputFormat)

  private val digitsPrecisionKey = intPreferencesKey(PrefKeys.DIGITS_PRECISION_PREF_KEY)
  private val formatterGroupingKey = stringPreferencesKey(PrefKeys.FORMATTER_GROUPING_PREF_KEY)
  private val formatterFractionKey = stringPreferencesKey(PrefKeys.FORMATTER_FRACTIONAL_PREF_KEY)
  private val formatterIndianKey = booleanPreferencesKey(PrefKeys.FORMATTER_INDIAN_PREF_KEY)
  private val outputFormatKey = intPreferencesKey(PrefKeys.OUTPUT_FORMAT_PREF_KEY)
}

private const val DEFAULT_PRECISION = 3

data class FormatterPreferences(
  val formatterSymbols: FormatterSymbols,
  val digitsPrecision: Int,
  val outputFormat: Int,
)
