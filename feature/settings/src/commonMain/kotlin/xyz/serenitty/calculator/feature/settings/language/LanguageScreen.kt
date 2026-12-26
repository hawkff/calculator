/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.language

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.os.LocaleListCompat
import calculator.core.common.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Info
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.ui.listedShapes
import xyz.serenitty.calculator.feature.settings.RadioItem
import xyz.serenitty.calculator.feature.settings.SettingsLazyColumn

@Composable
internal fun LanguageScreen(navigateUp: () -> Unit) {
  val currentTag = remember { AppCompatDelegate.getApplicationLocales().toLanguageTags() }
  var showExperimentalLanguagesWarning by rememberSaveable { mutableStateOf(true) }

  SettingsLazyColumn(Res.string.settings_language, navigateUp) {
    itemsIndexed(languages, { _, (tag, _) -> tag }) { index, (tag, name) ->
      RadioItem(
        text = stringResource(name),
        selected = currentTag == tag,
        onClick = {
          // no tag gives an empty list, which follows the system language
          AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
          navigateUp()
        },
        shapes = ListItemDefaults.listedShapes(index, languages.size),
      )
    }
  }

  if (showExperimentalLanguagesWarning) {
    AlertDialog(
      icon = { Icon(Symbols.Info, contentDescription = null) },
      onDismissRequest = { showExperimentalLanguagesWarning = false },
      title = { Text(stringResource(Res.string.settings_language_llm)) },
      text = { Text(stringResource(Res.string.settings_language_llm_support)) },
      confirmButton = {
        TextButton(onClick = { showExperimentalLanguagesWarning = false }) {
          Text(stringResource(Res.string.common_ok))
        }
      },
    )
  }
}
