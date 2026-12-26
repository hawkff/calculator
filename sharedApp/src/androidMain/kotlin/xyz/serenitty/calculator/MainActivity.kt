/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.format.DateFormat
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalCursorBlinkEnabled
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.intl.Locale
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import kotlinx.datetime.TimeZoneContext
import xyz.serenitty.calculator.core.designsystem.HapticFeedbackManagerImpl
import xyz.serenitty.calculator.core.designsystem.LocalHapticFeedbackManager
import xyz.serenitty.calculator.core.designsystem.LocalWindowSize
import xyz.serenitty.calculator.core.designsystem.theme.LocalNumberTypography
import xyz.serenitty.calculator.core.designsystem.theme.appNumberTypography
import xyz.serenitty.calculator.core.navigation.Route
import xyz.serenitty.calculator.core.ui.datetime.LocalPlatformDateFormatSettings
import xyz.serenitty.calculator.core.ui.datetime.PlatformDateFormatSettings
import xyz.serenitty.calculator.core.ui.enableDarkEdgeToEdge

internal class MainActivity : AppCompatActivity() {
  /** Tool of a widget or shortcut tapped while the app was already open. */
  private var newRoute by mutableStateOf<Route?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    enableDarkEdgeToEdge()
    super.onCreate(savedInstanceState)
    val deepLinkRoute = intent.route()
    val appGraph = getApplicationGraph(this.application)
    val appPrefs = appGraph.appPrefsRepository.prefs
    val themePrefs = appGraph.themePrefsRepository.prefs

    setContent {
      CompositionLocalProvider(LocalMetroViewModelFactory provides appGraph.metroViewModelFactory) {
        val appPrefsValue =
          appPrefs.collectAsStateWithLifecycle(null).value ?: return@CompositionLocalProvider
        val themePrefsValue =
          themePrefs.collectAsStateWithLifecycle(null).value ?: return@CompositionLocalProvider

        LaunchedEffect(appPrefsValue.enableKeepScreenOn) {
          if (appPrefsValue.enableKeepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
          } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
          }
        }
        LaunchedEffect(appPrefsValue.showWhenLocked) {
          // keeps the app on top of the lock screen when the screen turns off while it is open
          setShowWhenLockedCompat(appPrefsValue.showWhenLocked)
        }
        val view = LocalView.current
        val hapticFeedbackManager =
          remember(appPrefsValue.enableVibrations) {
            HapticFeedbackManagerImpl(view, appPrefsValue.enableVibrations)
          }

        var platformDateFormatSettings by remember { mutableStateOf(readDateFormatSettings()) }
        // the system settings can change while the app is in the background
        LifecycleResumeEffect(Unit) {
          platformDateFormatSettings = readDateFormatSettings()
          onPauseOrDispose {}
        }

        val numberTypography = appNumberTypography()
        CompositionLocalProvider(
          LocalNumberTypography provides numberTypography,
          LocalWindowSize provides calculateWindowSizeClass(this@MainActivity),
          LocalHapticFeedbackManager provides hapticFeedbackManager,
          LocalPlatformDateFormatSettings provides platformDateFormatSettings,
          LocalCursorBlinkEnabled provides appPrefsValue.enableCursorBlink,
        ) {
          App(deepLinkRoute, newRoute, { newRoute = null }, appPrefsValue, themePrefsValue)
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    newRoute = intent.route()
  }

  private fun Intent.route() = data?.let { Route.extractRouteFromDeeplink(it.toString()) }

  override fun onStop() {
    super.onStop()
    getApplicationGraph(application).backupManager.autoBackupIfDue()
  }

  private fun readDateFormatSettings() =
    PlatformDateFormatSettings(
      is24Hour = DateFormat.is24HourFormat(this),
      timeZone = TimeZoneContext.System.currentTimeZone(),
      locale = Locale.current,
    )

  private fun setShowWhenLockedCompat(enabled: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(enabled)
    } else if (enabled) {
      @Suppress("DEPRECATION") window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
    } else {
      @Suppress("DEPRECATION") window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
    }
  }
}
