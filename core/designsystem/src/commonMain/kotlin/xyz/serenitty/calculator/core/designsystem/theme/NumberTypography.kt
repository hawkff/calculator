/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import calculator.core.designsystem.generated.resources.Res
import calculator.core.designsystem.generated.resources.inter_display_light
import org.jetbrains.compose.resources.Font

val LocalNumberTypography = staticCompositionLocalOf { appNumberTypographyImpl(FontFamily.Default) }

/** Branded typography */
@Composable
fun appNumberTypography(): Typography {
  // light like the numbers of the iOS calculator
  val font = Font(resource = Res.font.inter_display_light, weight = FontWeight.Light)
  return remember(font) { appNumberTypographyImpl(FontFamily(font)) }
}

private fun appNumberTypographyImpl(fontFamily: FontFamily): Typography {
  fun numberStyle(fontSize: TextUnit, lineHeight: TextUnit, letterSpacing: TextUnit = 0.sp) =
    TextStyle(
      fontFamily = fontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = fontSize,
      lineHeight = lineHeight,
      letterSpacing = letterSpacing,
    )
  return Typography(
    displayLarge = numberStyle(fontSize = 55.sp, lineHeight = 64.sp, letterSpacing = (-0.2).sp),
    displayMedium = numberStyle(fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall = numberStyle(fontSize = 36.sp, lineHeight = 44.sp),
    titleLarge = numberStyle(fontSize = 22.sp, lineHeight = 28.sp),
  )
}
