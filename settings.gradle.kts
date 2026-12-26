/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

pluginManagement {
  includeBuild("build-logic")
  repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
  }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "Calculator"

include(":sharedApp")
include(":androidApp")
include(":core:backup")
include(":core:common")
include(":core:model")
include(":core:navigation")
include(":core:designsystem")
include(":core:ui")
include(":core:database")
include(":core:data")
include(":core:evaluator")
include(":core:licenses")
include(":core:datastore")
include(":feature:bodymass")
include(":feature:calculator")
include(":feature:converter")
include(":feature:datecalculator")
include(":feature:glance")
include(":feature:programmer")
include(":feature:settings")
include(":feature:timezone")
include(":feature:tools")
include(":feature:mathnotes")
