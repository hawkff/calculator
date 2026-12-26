/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.language

import calculator.core.common.generated.resources.*

internal val languages by lazy {
  listOf(
    "" to Res.string.settings_system,
    "en" to Res.string.locale_en,
    "en-GB" to Res.string.locale_en_rGB,
    "de" to Res.string.locale_de,
    "es" to Res.string.locale_es,
    "fr" to Res.string.locale_fr,
    "hi" to Res.string.locale_hi,
    "hu" to Res.string.locale_hu,
    "id" to Res.string.locale_in,
    "it" to Res.string.locale_it,
    "nl" to Res.string.locale_nl,
    "pt-BR" to Res.string.locale_pt_rBR,
    "ru" to Res.string.locale_ru,
    "tr" to Res.string.locale_tr,
    "zh-CN" to Res.string.locale_zh_rCN,
  )
}
