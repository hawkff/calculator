/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator

import dev.zacsweers.metrox.viewmodel.MetroViewModelFactory
import xyz.serenitty.calculator.feature.glance.converter.AbstractConverterWidgetConfigureActivity

internal class ConverterWidgetConfigureActivity : AbstractConverterWidgetConfigureActivity() {
  override fun provideMetroViewModelFactory(): MetroViewModelFactory =
    getApplicationGraph(this.application).metroViewModelFactory
}
