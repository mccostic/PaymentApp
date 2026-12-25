package com.dovoh.convention

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.androidLibrary
import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

class KmpFeatureConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

        // Required plugins
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        // NEW: Use the new KMP Android plugin instead of com.android.library
        pluginManager.apply("com.android.kotlin.multiplatform.library")
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
        pluginManager.apply("org.jetbrains.compose")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        pluginManager.apply(libs.findPlugin("detekt").get().get().pluginId)

        pluginManager.apply("com.dovoh.convention.jacoco")

        // ---------------- KMP targets + source sets ----------------
        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(21)

            // NEW: Configure Android target using the new API
            androidLibrary {
                namespace = "org.mypayment.gh" + project.path.replace(':', '.').removePrefix(".")
                compileSdk = libs.findVersion("android-compileSdk").get().requiredVersion.toInt()
                minSdk = libs.findVersion("android-minSdk").get().requiredVersion.toInt()

                // Compiler options
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_21)
                }

                // Host tests (unit tests)
                withHostTestBuilder {
                }

                // Device tests (instrumentation tests)
                withDeviceTestBuilder {
                    sourceSetTreeName = "test"
                }.configure {
                    instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }

                // Lint configuration
                lint {
                    sarifReport = true
                    htmlReport = true
                    xmlReport = true
                    checkReleaseBuilds = false
                    abortOnError = false
                }
            }

            val xcfName = project.path.removePrefix(":").replace(':', '_') + "Kit"
            iosX64 { binaries.framework { baseName = xcfName } }
            iosArm64 { binaries.framework { baseName = xcfName } }
            iosSimulatorArm64 { binaries.framework { baseName = xcfName } }

            // ---- commonMain deps
            sourceSets.named("commonMain").configure {
                dependencies {
                    implementation(libs.findLibrary("compose-runtime").get())
                    implementation(libs.findLibrary("compose-foundation").get())
                    implementation(libs.findLibrary("compose-material3").get())
                    implementation(libs.findLibrary("navigation-compose").get())

                    implementation(libs.findLibrary("koin-compose-viewmodel").get())
                    implementation(libs.findLibrary("koin-core").get())
                    implementation(libs.findLibrary("coroutines-core").get())

                    implementation(libs.findLibrary("ktor-core").get())
                    implementation(libs.findLibrary("ktor-serialization-kotlinx-json").get())

                    implementation(project(":core:mvi"))
                    implementation(project(":core:network"))
                    implementation(project(":core:designsystem"))
                }
            }

            // ---- commonTest deps
            sourceSets.named("commonTest").configure {
                dependencies {
                    implementation(libs.findLibrary("kotlin-test").get())
                    implementation(libs.findLibrary("kotlin-test-annotations-common").get())
                    implementation(libs.findLibrary("coroutines-test").get())
                    implementation(libs.findLibrary("koin-test").get())
                    implementation(libs.findLibrary("turbine").get())
                    implementation(libs.findLibrary("ktor-mock").get())
                    implementation(libs.findLibrary("ktor-content").get())
                }
            }
        }

        // Optional: app modules (if applicable)
        extensions.findByType(ApplicationExtension::class.java)?.apply {
            lint {
                sarifReport = true
                htmlReport = true
                xmlReport = true
                checkReleaseBuilds = false
                abortOnError = false
            }
        }

        // Force Kotlin JVM target for all tasks to avoid mismatch
        tasks.withType<KotlinCompile>().configureEach {
            compilerOptions.jvmTarget.set(JvmTarget.JVM_21)
        }

        dependencies.add("detektPlugins", libs.findLibrary("detekt-formatting").get())

        extensions.configure<DetektExtension>("detekt") {
            buildUponDefaultConfig = true
            parallel = true
            config.setFrom(files(rootProject.file("config/detekt/detekt.yml")))
            baseline = rootProject.file("config/detekt/baseline.xml").takeIf { it.exists() }
            source.setFrom(
                files(
                    "src/commonMain/kotlin",
                    "src/commonTest/kotlin",
                    "src/androidMain/kotlin",
                    "src/main/kotlin",
                    "src/test/kotlin"
                )
            )
            basePath = rootProject.projectDir.absolutePath
        }

        tasks.withType<Detekt>().configureEach {
            reports {
                html.required.set(true)
                xml.required.set(true)
                sarif.required.set(true)
                md.required.set(false)
            }
        }
    }
}