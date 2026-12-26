/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

plugins {
  id("calculator.multiplatform.library")
  alias(libs.plugins.metro)
}

kotlin {
  android.namespace = "xyz.serenitty.calculator.core.datastore"
  sourceSets.commonMain.dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:navigation"))
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines)
    implementation(libs.androidx.navigation3.navigation3.runtime)
    implementation(libs.androidx.datastore.datastore.preferences.core)
    implementation(libs.androidx.datastore.datastore.core)
  }
  sourceSets.androidMain.dependencies {
    implementation(libs.androidx.datastore.datastore.preferences)
  }
}
