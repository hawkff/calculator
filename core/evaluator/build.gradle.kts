/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

plugins { id("calculator.multiplatform.library") }

kotlin {
  android.namespace = "xyz.serenitty.calculator.core.evaluator"
  sourceSets.commonMain.dependencies {
    implementation(project(":core:common"))
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines)
    implementation(libs.big.math)
  }
  sourceSets.commonTest.dependencies {
    implementation(libs.org.jetbrains.kotlin.kotlin.test)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.test)
  }
}
