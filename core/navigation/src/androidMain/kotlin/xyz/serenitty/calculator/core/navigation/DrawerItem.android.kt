/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.navigation

import android.app.PendingIntent
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import xyz.serenitty.calculator.core.common.Logger

/** Tries to push a dynamic shortcut. Does nothing when there is no [shortcutIcon]. */
suspend fun DrawerItem.pushDynamicShortcut(context: Context) {
  withContext(Dispatchers.IO) {
    val shortcutCompat = shortcutInfoCompat(context) ?: return@withContext
    runCatching { ShortcutManagerCompat.pushDynamicShortcut(context, shortcutCompat) }
  }
}

/** Tries to pin shortcut. Does nothing when there is no [shortcutIcon]. */
@RequiresApi(Build.VERSION_CODES.N_MR1)
suspend fun DrawerItem.addShortcut(context: Context) {
  val shortcutCompat = shortcutInfoCompat(context) ?: return
  val shortCutIntent = ShortcutManagerCompat.createShortcutResultIntent(context, shortcutCompat)

  try {
    ShortcutManagerCompat.requestPinShortcut(
      context,
      shortcutCompat,
      PendingIntent.getBroadcast(context, 0, shortCutIntent, FLAG_IMMUTABLE).intentSender,
    )
  } catch (e: Exception) {
    Logger.e(e, TAG) { "addShortcut: Failed to pin shortcut" }
  }
}

fun shortcutIcon(drawerItem: DrawerItem): Int? =
  when (drawerItem) {
    BodyMassDrawerItem -> R.drawable.ic_shortcut_body_mass
    CalculatorDrawerItem -> R.drawable.ic_shortcut_calculator
    ConverterDrawerItem -> R.drawable.ic_shortcut_unit_converter
    DateCalculatorDrawerItem -> R.drawable.ic_shortcut_date_calculator
    TimeZonesDrawerItem -> R.drawable.ic_shortcut_time_zone
    else -> null
  }

private suspend fun DrawerItem.shortcutInfoCompat(context: Context): ShortcutInfoCompat? {
  val icon = shortcutIcon(this) ?: return null
  val label = getString(name)
  return ShortcutInfoCompat.Builder(context, topLevelRoute.routeId)
    .setShortLabel(label)
    .setLongLabel(label)
    .setIcon(IconCompat.createWithResource(context, icon))
    .setIntent(
      Intent(Intent.ACTION_VIEW, deepLink(topLevelRoute).toUri(), context, context.javaClass)
    )
    .build()
}

private const val TAG = "DrawerItem"
