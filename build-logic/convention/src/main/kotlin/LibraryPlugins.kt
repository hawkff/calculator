/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.LibraryExtension
import kotlin.jvm.optionals.getOrNull
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinCommonCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

@Suppress("UNUSED")
class MultiplatformLibraryPlugin : Plugin<Project> {
  override fun apply(target: Project) {
    with(target) {
      apply(plugin = libs.getPlugin("multiplatform"))
      apply(plugin = libs.getPlugin("android.multiplatform.library"))
      extensions.configure<KotlinMultiplatformExtension> {
        configure<KotlinMultiplatformAndroidLibraryTarget> {
          compileSdk { version = release(37) { minorApiLevel = 2 } }
          minSdk = 24
          @OptIn(ExperimentalKotlinGradlePluginApi::class)
          compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
            enableCoreLibraryDesugaring = true
          }
          androidResources { enable = true }
          withDeviceTest { this.instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" }
          withHostTest {}
        }
        compilerOptions.optInExperimental()
      }
      dependencies {
        "coreLibraryDesugaring"(libs.findLibrary("com.android.tools.desugar.jdk.libs").get())
      }
    }
  }
}

@Suppress("UNUSED")
class AndroidLibraryPlugin : Plugin<Project> {
  override fun apply(target: Project) {
    with(target) {
      apply(plugin = libs.getPlugin("android.library"))

      extensions.configure<LibraryExtension> {
        compileSdk { version = release(37) { minorApiLevel = 2 } }
        defaultConfig.minSdk = 24

        buildFeatures {
          compose = false
          aidl = false
          shaders = false
          buildConfig = false
          resValues = false
        }

        packaging.resources.excludes.add("/META-INF/{AL2.0,LGPL2.1}")

        compileOptions {
          sourceCompatibility = JavaVersion.VERSION_21
          targetCompatibility = JavaVersion.VERSION_21
          isCoreLibraryDesugaringEnabled = true
        }

        defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        defaultConfig.consumerProguardFiles("consumer-rules.pro")
      }

      extensions.configure<KotlinAndroidProjectExtension> {
        compilerOptions.jvmTarget = JvmTarget.JVM_21
        compilerOptions.optInExperimental()
      }

      dependencies {
        "implementation"(libs.findLibrary("androidx.core.core").get())
        "coreLibraryDesugaring"(libs.findLibrary("com.android.tools.desugar.jdk.libs").get())

        "testImplementation"(libs.findLibrary("junit.junit").get())

        "androidTestImplementation"(libs.findLibrary("androidx.test.core").get())
        "androidTestImplementation"(libs.findLibrary("androidx.test.ext.junit.ktx").get())
        "androidTestImplementation"(libs.findLibrary("androidx.test.runner").get())
      }
    }
  }
}

private val Project.libs
  get(): VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

private fun VersionCatalog.getPlugin(name: String) =
  findPlugin(name).getOrNull()?.get()?.pluginId ?: error("$name not found")

private fun KotlinCommonCompilerOptions.optInExperimental() {
  optIn.addAll(
    "androidx.compose.material3.ExperimentalMaterial3Api",
    "androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
    "androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi",
    "kotlinx.coroutines.ExperimentalCoroutinesApi",
  )
}
