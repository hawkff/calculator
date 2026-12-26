/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.ui.textfield

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.toClipEntry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import xyz.serenitty.calculator.core.common.FormatterSymbols
import xyz.serenitty.calculator.core.common.Token

@RunWith(RobolectricTestRunner::class)
class ExpressionClipboardManagerTest {
  private val formatterSymbols = FormatterSymbols(Token.Period, Token.Comma, false)
  private val fakeSystemClipboard =
    object : Clipboard {
      private var _clipEntry: ClipEntry? = null

      override suspend fun getClipEntry(): ClipEntry? = _clipEntry

      override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        _clipEntry = clipEntry
      }
    }
  private val clipboardManager = createExpressionClipboard(formatterSymbols, fakeSystemClipboard)

  @Test
  fun setTextGetText_test() = runBlocking {
    // will be formatted to 123.456,789
    val textToCopy = "123456.789".formatExpression(formatterSymbols)
    clipboardManager.setClipEntry(ClipData.newPlainText("label", textToCopy).toClipEntry())

    // when copying grouping symbol should be deleted
    assertEquals("123456,789", clipboardManager.getClipEntry()?.clipData?.getItemAt(0)?.text)
  }
}
