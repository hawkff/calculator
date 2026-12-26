/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.thirdparty

import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import calculator.core.common.generated.resources.*
import xyz.serenitty.calculator.core.licenses.ThirdParty
import xyz.serenitty.calculator.core.ui.listedShapes
import xyz.serenitty.calculator.feature.settings.InfoItem
import xyz.serenitty.calculator.feature.settings.SettingsLazyColumn

@Composable
internal fun ThirdPartyLicensesScreen(navigateUp: () -> Unit) {
  val allThirdParty = remember { ThirdParty.allThirdParty() }
  SettingsLazyColumn(Res.string.settings_third_party_licenses, navigateUp) {
    itemsIndexed(allThirdParty) { index, item ->
      InfoItem(
        title = "${item.name} (${item.license})",
        shape = ListItemDefaults.listedShapes(index, allThirdParty.size).shape,
        support = "${item.dev}\n${item.description}",
        note = item.notice,
      )
    }
  }
}
