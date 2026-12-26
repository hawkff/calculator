/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

plugins {
  id("calculator.multiplatform.library")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.metro)
}

kotlin {
  android.namespace = "xyz.serenitty.calculator.core.data"
  sourceSets.commonMain.dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:common"))
    implementation(project(":core:evaluator"))
    implementation(project(":core:database"))
    implementation(libs.org.jetbrains.compose.runtime.runtime)
    implementation(libs.org.jetbrains.compose.components.components.resources)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.datetime)
    implementation(libs.androidx.paging.paging.common)
  }
  sourceSets.androidMain.dependencies { implementation(libs.androidx.paging.paging.runtime) }
  sourceSets.commonTest.dependencies {
    implementation(libs.org.jetbrains.kotlin.kotlin.test)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.test)
    implementation(libs.androidx.paging.paging.testing)
  }
}
