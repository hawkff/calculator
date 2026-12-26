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
  android { namespace = "xyz.serenitty.calculator.shared" }
  sourceSets.commonMain.dependencies {
    implementation(libs.dev.zacsweers.metro.metrox.viewmodel.compose)
    implementation(libs.org.jetbrains.compose.material3.material3)
    implementation(libs.org.jetbrains.compose.material3.material3.window.size)
    implementation(libs.org.jetbrains.androidx.navigation3.navigation3.ui)
    implementation(libs.org.jetbrains.androidx.lifecycle.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.datastore.datastore.core)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.datetime)
    implementation(project(":core:navigation"))
    implementation(project(":core:database"))
    implementation(project(":core:datastore"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(project(":feature:calculator"))
    implementation(project(":feature:converter"))
    implementation(project(":feature:bodymass"))
    implementation(project(":feature:datecalculator"))
    implementation(project(":feature:timezone"))
    implementation(project(":feature:programmer"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:tools"))
    implementation(project(":feature:mathnotes"))
  }
  sourceSets.androidMain.dependencies {
    implementation(libs.androidx.appcompat.appcompat)
    implementation(project(":feature:glance"))
    implementation(project(":core:backup"))
  }
}
