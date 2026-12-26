/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

plugins {
  id("calculator.multiplatform.library")
  alias(libs.plugins.ksp)
  alias(libs.plugins.room)
  alias(libs.plugins.metro)
}

kotlin {
  android.namespace = "xyz.serenitty.calculator.core.database"
  sourceSets.commonMain.dependencies {
    implementation(libs.androidx.room.common)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines)
    implementation(libs.androidx.paging.paging.common)
  }
  sourceSets.androidMain.dependencies {
    implementation(libs.androidx.room.paging)
    implementation(libs.androidx.paging.paging.runtime)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
  }
}

room { schemaDirectory("$projectDir/schemas") }

dependencies { kspAndroid(libs.androidx.room.compiler) }
