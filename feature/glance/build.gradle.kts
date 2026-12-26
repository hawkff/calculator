/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

plugins {
  id("calculator.library")

  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.compose)
  alias(libs.plugins.serialization)
  alias(libs.plugins.metro)
}

android {
  namespace = "xyz.serenitty.calculator.feature.glance"
  buildFeatures.compose = true
}

dependencies {
  implementation(project(":core:common"))
  implementation(project(":core:data"))
  implementation(project(":core:database"))
  implementation(project(":core:datastore"))
  implementation(project(":core:designsystem"))
  implementation(project(":core:evaluator"))
  implementation(project(":core:model"))
  implementation(project(":core:navigation"))
  implementation(project(":core:ui"))
  implementation(libs.dev.zacsweers.metro.metrox.viewmodel.compose)
  implementation(libs.org.jetbrains.compose.components.components.resources)
  implementation(libs.androidx.appcompat.appcompat)
  implementation(libs.org.jetbrains.compose.foundation.foundation)
  implementation(libs.org.jetbrains.compose.ui.ui)
  implementation(libs.org.jetbrains.compose.material3.material3)
  implementation(libs.org.jetbrains.androidx.navigation3.navigation3.ui)
  implementation(libs.androidx.navigation3.navigation3.runtime)
  implementation(libs.org.jetbrains.kotlinx.kotlinx.serialization.json)
  implementation(libs.org.jetbrains.androidx.lifecycle.lifecycle.viewmodel.navigation3)
  implementation(libs.androidx.glance.glance)
  implementation(libs.androidx.glance.glance.appwidget)
}
