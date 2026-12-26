/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

plugins {
  id("calculator.multiplatform.library")
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.compose)
  alias(libs.plugins.metro)
}

kotlin {
  android.namespace = "xyz.serenitty.calculator.feature.calculator"
  sourceSets.commonMain.dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:ui"))
    implementation(project(":core:navigation"))
    implementation(project(":core:evaluator"))
    implementation(project(":core:datastore"))
    implementation(project(":core:data"))
    implementation(libs.org.jetbrains.compose.components.components.resources)
    implementation(libs.dev.zacsweers.metro.metrox.viewmodel.compose)
    implementation(libs.org.jetbrains.compose.foundation.foundation)
    implementation(libs.org.jetbrains.compose.material3.material3)
    implementation(libs.org.jetbrains.compose.material3.material3.window.size)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines)
    implementation(libs.org.jetbrains.androidx.navigation3.navigation3.ui)
    implementation(libs.androidx.paging.paging.compose)
    implementation(libs.io.github.kyant0.backdrop)
  }
  sourceSets.commonTest.dependencies {
    implementation(libs.org.jetbrains.kotlin.kotlin.test)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.test)
    implementation(libs.androidx.datastore.datastore.core)
    implementation(libs.androidx.datastore.datastore.preferences.core)
  }
  sourceSets.androidDeviceTest.dependencies {
    implementation(libs.androidx.compose.ui.test.junit4)
    // declares the activity that hosts the composables under test
    implementation(libs.androidx.compose.ui.test.manifest)
  }
}
