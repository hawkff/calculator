/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.model.timezone

import android.icu.util.TimeZone

data class FavoriteZone(val timeZone: TimeZone, val label: String)
