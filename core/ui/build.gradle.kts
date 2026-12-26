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
  android.namespace = "xyz.serenitty.calculator.core.ui"
  sourceSets.commonMain.dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:navigation"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:datastore"))
    implementation(libs.org.jetbrains.compose.foundation.foundation)
    implementation(libs.org.jetbrains.compose.components.components.resources)
    implementation(libs.org.jetbrains.compose.material3.material3)
    implementation(libs.org.jetbrains.compose.material3.material3.window.size)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.datetime)
    implementation(libs.androidx.paging.paging.compose)
  }
  sourceSets.androidMain.dependencies {
    implementation(libs.androidx.activity.activity.compose)
  }
  sourceSets.androidHostTest.dependencies { implementation(libs.org.robolectric.robolectric) }
  sourceSets.commonTest.dependencies {
    implementation(libs.org.jetbrains.kotlin.kotlin.test)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.test)
  }
}
