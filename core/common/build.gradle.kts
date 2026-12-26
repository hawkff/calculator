/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

import com.codingfeline.buildkonfig.compiler.FieldSpec

plugins {
  id("calculator.multiplatform.library")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.com.codingfeline.buildkonfig)
}

buildkonfig {
  packageName = "xyz.serenitty.calculator.core.common"
  defaultConfigs {
    buildConfigField(FieldSpec.Type.STRING, "VERSION_CODE", libs.versions.versionCode.get())
    buildConfigField(FieldSpec.Type.STRING, "VERSION_NAME", libs.versions.versionName.get())
  }
}

kotlin {
  android.namespace = "xyz.serenitty.calculator.core.common"
  sourceSets.commonMain.dependencies {
    implementation(libs.org.jetbrains.compose.foundation.foundation)
    implementation(libs.org.jetbrains.compose.components.components.resources)
  }
  sourceSets.commonTest.dependencies { implementation(libs.org.jetbrains.kotlin.kotlin.test) }
}

// Android 15 renamed Indonesian from "in" to "id", older versions still look for "in"
val localizedResources =
  tasks.register<Sync>("localizedResources") {
    from("src/commonMain/composeResources")
    from("src/commonMain/composeResources/values-in") { into("values-id") }
    into(layout.buildDirectory.dir("localizedResources"))
  }

compose.resources {
  publicResClass = true
  customDirectory(
    sourceSetName = "commonMain",
    directoryProvider = layout.dir(localizedResources.map { it.destinationDir }),
  )
}
