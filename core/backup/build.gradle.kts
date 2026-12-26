/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

plugins {
  id("calculator.library")
  alias(libs.plugins.metro)
}

android.namespace = "xyz.serenitty.calculator.core.backup"

dependencies {
  implementation(project(":core:common"))
  implementation(project(":core:database"))
  implementation(project(":core:datastore"))
  implementation(libs.androidx.room.ktx)
  implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines)
}
