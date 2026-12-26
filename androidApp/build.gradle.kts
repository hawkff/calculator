/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

plugins {
  alias(libs.plugins.android.application)
}

android {
  namespace = "xyz.serenitty.calculator"
  compileSdk { version = release(37) { minorApiLevel = 2 } }

  defaultConfig {
    // shortcut: temporary id until the final name is picked
    applicationId = "xyz.serenitty.calculator"
    minSdk = 24
    targetSdk = 37
    versionCode = libs.versions.versionCode.get().toInt()
    versionName = libs.versions.versionName.get()
    androidResources.localeFilters +=
      setOf(
        "en",
        "en-rGB",
        "de",
        "es",
        "fr",
        "hu",
        "in",
        "it",
        "nl",
        "pt-rBR",
        "hi",
        "ru",
        "tr",
        "zh-rCN",
      )
  }

  // release builds use the key from the environment, other builds keep the debug key
  val signing =
    listOf(
        "RELEASE_KEYSTORE_FILE",
        "RELEASE_KEYSTORE_PASSWORD",
        "RELEASE_KEY_ALIAS",
        "RELEASE_KEY_PASSWORD",
      )
      .associateWith { providers.environmentVariable(it).orNull }
  val missingSigning = signing.filterValues { it == null }.keys
  val releaseSigned = missingSigning.isEmpty()
  // a half set environment fails release packaging only, never signs with the debug key
  val partialSigning = !releaseSigned && signing.values.any { it != null }
  if (releaseSigned) {
    signingConfigs.create("release") {
      storeFile = file(signing.getValue("RELEASE_KEYSTORE_FILE")!!)
      storeType = "pkcs12"
      storePassword = signing.getValue("RELEASE_KEYSTORE_PASSWORD")
      keyAlias = signing.getValue("RELEASE_KEY_ALIAS")
      keyPassword = signing.getValue("RELEASE_KEY_PASSWORD")
    }
  }
  if (partialSigning) {
    val missing = missingSigning.joinToString()
    tasks.configureEach {
      // package*Release builds APKs, packageReleaseBundle the app bundle
      val packaging = name.startsWith("package") && name.endsWith("Release")
      if (packaging || name == "packageReleaseBundle") {
        doFirst { error("Release signing needs: $missing") }
      }
    }
  }

  buildTypes {
    debug {
      isMinifyEnabled = false
      isShrinkResources = false
      applicationIdSuffix = ".debug"
    }
    release {
      initWith(getByName("debug"))
      isDebuggable = false
      isMinifyEnabled = true
      isShrinkResources = true
      applicationIdSuffix = ""
      if (releaseSigned) signingConfig = signingConfigs.getByName("release")
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
    isCoreLibraryDesugaringEnabled = true
  }
  packaging.resources.excludes.add("/META-INF/{AL2.0,LGPL2.1}")
}

dependencies {
  implementation(project(":sharedApp"))
  // the manifest declares its language service
  implementation(libs.androidx.appcompat.appcompat)
  coreLibraryDesugaring(libs.com.android.tools.desugar.jdk.libs)
}
