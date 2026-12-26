/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

/**
 * Debug-only log. R8 removes every call in release builds (see androidApp/proguard-rules.pro), so
 * nothing reaches logcat there. Never put user input into messages.
 */
object Logger {
  fun w(throwable: Throwable? = null, tag: String = DEFAULT_TAG, message: () -> String) =
    log("W", tag, throwable, message)

  fun e(throwable: Throwable? = null, tag: String = DEFAULT_TAG, message: () -> String) =
    log("E", tag, throwable, message)

  private fun log(level: String, tag: String, throwable: Throwable?, message: () -> String) {
    println("$level/$tag: ${message()}")
    throwable?.printStackTrace()
  }
}

private const val DEFAULT_TAG = "Calculator"
