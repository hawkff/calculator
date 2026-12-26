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
  android.namespace = "xyz.serenitty.calculator.feature.timezone"
  sourceSets.commonMain.dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:ui"))
    implementation(project(":core:navigation"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:data"))
    implementation(project(":core:model"))
    implementation(libs.dev.zacsweers.metro.metrox.viewmodel.compose)
    implementation(libs.org.jetbrains.compose.components.components.resources)
    implementation(libs.org.jetbrains.compose.foundation.foundation)
    implementation(libs.org.jetbrains.compose.material3.material3)
    implementation(libs.org.jetbrains.androidx.navigation3.navigation3.ui)
    implementation(libs.sh.calvin.reorderable.reorderable)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.serialization.json)
  }
  sourceSets.androidMain.dependencies {
    implementation(libs.androidx.appcompat.appcompat)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.datetime)
  }
  sourceSets.androidHostTest.dependencies {
    implementation(libs.org.jetbrains.kotlin.kotlin.test)
    implementation(libs.junit.junit)
  }
  sourceSets.androidDeviceTest.dependencies {
    implementation(libs.androidx.compose.ui.test.junit4)
    // declares the activity that hosts the composables under test
    implementation(libs.androidx.compose.ui.test.manifest)
  }
}
