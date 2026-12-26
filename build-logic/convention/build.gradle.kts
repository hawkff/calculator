/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  `kotlin-dsl`
}

group = "xyz.serenitty.calculator.buildlogic"
java.sourceCompatibility = JavaVersion.VERSION_21
java.targetCompatibility = JavaVersion.VERSION_21
kotlin.compilerOptions.jvmTarget = JvmTarget.JVM_21

tasks {
  validatePlugins {
    enableStricterValidation = true
    failOnWarning = true
  }
}

dependencies {
  compileOnly(libs.android.gradlePlugin)
  compileOnly(libs.kotlin.gradlePlugin)
}

gradlePlugin {
  plugins {
    register("androidLibraryPlugin") {
      id = "calculator.library"
      implementationClass = "AndroidLibraryPlugin"
    }
    register("multiplatformLibraryPlugin") {
      id = "calculator.multiplatform.library"
      implementationClass = "MultiplatformLibraryPlugin"
    }
  }
}
