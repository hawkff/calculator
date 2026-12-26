/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

plugins {
  id("calculator.multiplatform.library")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
}

kotlin {
  android.namespace = "xyz.serenitty.calculator.core.model"
  sourceSets.commonMain.dependencies {
    implementation(project(":core:common"))
    implementation(libs.org.jetbrains.compose.runtime.runtime)
    implementation(libs.org.jetbrains.compose.components.components.resources)
  }
}

compose.resources.generateResClass = compose.resources.never
