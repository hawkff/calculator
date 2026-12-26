/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.licenses

data class ThirdParty(
  val name: String,
  val dev: String,
  val license: String,
  val description: String,
  /** Full license text, for licenses that ask to ship it with the app. */
  val notice: String = "",
) {
  companion object {
    fun allThirdParty(): List<ThirdParty> =
      listOf(
        ThirdParty(
          name = "Backdrop",
          dev = "Kyant",
          license = "Apache-2.0",
          description = "Liquid glass effects for the iOS style calculator keys",
        ),
        ThirdParty(
          name = "big-math",
          dev = "eobermuhlner (Eric Obermühlner)",
          license = "MIT",
          description =
            "Advanced Java BigDecimal math functions (pow, sqrt, log, sin, …) using arbitrary precision",
        ),
        ThirdParty(
          name = "Compose Multiplatform",
          dev = "JetBrains",
          license = "Apache-2.0",
          description = "Declarative UI framework, including Material 3 components and resources",
        ),
        ThirdParty(
          name = "Inter",
          dev = "Rasmus Andersson",
          license = "Open Font License",
          description = "Typeface of the numbers on the displays",
        ),
        ThirdParty(
          name = "Jetpack libraries",
          dev = "The Android Open Source Project",
          license = "Apache-2.0",
          description =
            "AppCompat, Activity, Core, DataStore, Glance, Lifecycle, Navigation 3, Paging and Room",
        ),
        ThirdParty(
          name = "JetBrains Java Annotations",
          dev = "JetBrains",
          license = "Apache-2.0",
          description = "Annotations used by Backdrop",
        ),
        ThirdParty(
          name = "Kyant Shapes",
          dev = "Kyant",
          license = "Apache-2.0",
          description = "Smooth rounded shapes used by Backdrop",
        ),
        ThirdParty(
          name = "kotlinx.coroutines",
          dev = "JetBrains",
          license = "Apache-2.0",
          description = "Library support for Kotlin coroutines",
        ),
        ThirdParty(
          name = "kotlinx-datetime",
          dev = "JetBrains",
          license = "Apache-2.0",
          description = "Multiplatform date and time library",
        ),
        ThirdParty(
          name = "kotlinx.serialization",
          dev = "JetBrains",
          license = "Apache-2.0",
          description = "Multiplatform serialization",
        ),
        ThirdParty(
          name = "Metro",
          dev = "Zac Sweers (ZacSweers)",
          license = "Apache-2.0",
          description = "Compile-time dependency injection for Kotlin Multiplatform",
        ),
        ThirdParty(
          name = "Phosphor Icons",
          dev = "Phosphor Icons",
          license = "MIT",
          description = "Icons",
          notice = PHOSPHOR_NOTICE,
        ),
        ThirdParty(
          name = "Reorderable",
          dev = "Calvin Liang (Calvin-LL)",
          license = "Apache-2.0",
          description =
            "Reorder items in Lists and Grids in Jetpack Compose and Compose Multiplatform with drag and drop",
        ),
      )
  }
}

private const val PHOSPHOR_NOTICE =
  "Copyright (c) 2023 Phosphor Icons\n\nPermission " +
    "is hereby granted, free of charge, to any person obtaining a copy of this " +
    "software and associated documentation files (the \"Software\"), to deal in " +
    "the Software without restriction, including without limitation the rights " +
    "to use, copy, modify, merge, publish, distribute, sublicense, and/or sell " +
    "copies of the Software, and to permit persons to whom the Software is " +
    "furnished to do so, subject to the following conditions:\n\nThe " +
    "above copyright notice and this permission notice shall be included in " +
    "all copies or substantial portions of the Software.\n\nTHE " +
    "SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR " +
    "IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, " +
    "FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL " +
    "THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR " +
    "OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, " +
    "ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR " +
    "OTHER DEALINGS IN THE SOFTWARE."
