/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

import io.gitlab.arturbosch.detekt.Detekt

plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.android.library) apply false
  alias(libs.plugins.multiplatform) apply false
  alias(libs.plugins.android.multiplatform.library) apply false
  alias(libs.plugins.ksp) apply false
  alias(libs.plugins.room) apply false
  alias(libs.plugins.compose.compiler) apply false
  alias(libs.plugins.serialization) apply false

  alias(libs.plugins.detekt) apply true
}

tasks.register("detektProjectReport", Detekt::class) {
  description = "Generate detekt report"

  buildUponDefaultConfig = true
  ignoreFailures = false
  parallel = false
  config = rootProject.files("config/detekt.yml")
  setupDetektSources()

  reports {
    xml.required = false
    txt.required = false
    md.required = false
    sarif.required = false
    html.required = true
    html.outputLocation = layout.buildDirectory.file("reports/detekt.html")
  }
}

fun SourceTask.setupDetektSources() {
  setSource(files(rootDir))
  include("**/*.kt")
  exclude(
    "**/*.kts",
    "**/resources/**",
    "**/build/**",
    "**/build-logic/**",
    "**/icons/**",
  )
}
