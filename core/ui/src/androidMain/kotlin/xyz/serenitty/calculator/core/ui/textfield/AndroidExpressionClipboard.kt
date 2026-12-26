/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.ui.platform.AndroidClipboard
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.nativeClipboardManager
import xyz.serenitty.calculator.core.common.FormatterSymbols

@Suppress("DELEGATED_MEMBER_HIDES_SUPERTYPE_OVERRIDE")
@SuppressLint("VisibleForTests")
internal class AndroidExpressionClipboard(
  private val formatterSymbols: FormatterSymbols,
  private val systemClipboard: Clipboard,
) : AndroidClipboard, Clipboard by systemClipboard {
  override suspend fun setClipEntry(clipEntry: ClipEntry?) {
    if (clipEntry == null) {
      systemClipboard.setClipEntry(null)
      return
    }
    if (clipEntry.clipData.itemCount < 1) return
    val firstClipDataItem = clipEntry.clipData.getItemAt(0)
    // clips without text (uri, intent) pass through untouched instead of becoming "null"
    val firstClipDataItemText =
      firstClipDataItem.text?.toString() ?: return systemClipboard.setClipEntry(clipEntry)
    val clearedClipDataItem = firstClipDataItemText.replace(formatterSymbols.grouping.symbol, "")
    systemClipboard.setClipEntry(
      ClipEntry(ClipData.newPlainText(PLAIN_TEXT_LABEL, clearedClipDataItem))
    )
  }

  override val clipboardManager: ClipboardManager
    get() = systemClipboard.nativeClipboardManager
}

private const val PLAIN_TEXT_LABEL = "Expression"

internal actual fun createExpressionClipboard(
  formatterSymbols: FormatterSymbols,
  systemClipboard: Clipboard,
): Clipboard = AndroidExpressionClipboard(formatterSymbols, systemClipboard)
