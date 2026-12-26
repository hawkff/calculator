/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

plugins {
  id("calculator.multiplatform.library")
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.compose)
  alias(libs.plugins.serialization)
  alias(libs.plugins.metro)
}

kotlin {
  android.namespace = "xyz.serenitty.calculator.feature.converter"
  sourceSets.commonMain.dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:ui"))
    implementation(project(":core:navigation"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:datastore"))
    implementation(project(":core:evaluator"))
    implementation(project(":core:data"))
    implementation(project(":core:model"))
    implementation(libs.org.jetbrains.compose.components.components.resources)
    implementation(libs.org.jetbrains.androidx.navigation3.navigation3.ui)
    implementation(libs.androidx.navigation3.navigation3.runtime)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.serialization.json)
    implementation(libs.org.jetbrains.compose.material3.material3)
    implementation(libs.org.jetbrains.compose.material3.material3.window.size)
    implementation(libs.dev.zacsweers.metro.metrox.viewmodel.compose)
  }
  sourceSets.commonTest.dependencies {
    implementation(libs.org.jetbrains.kotlin.kotlin.test)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.test)
  }
}
