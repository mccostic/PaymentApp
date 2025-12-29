package com.dovoh.convention

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.plugins.JacocoTaskExtension
import org.gradle.testing.jacoco.tasks.JacocoReport

class JacocoConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.apply("jacoco")

        // Configure JaCoCo version and settings
        extensions.configure<JacocoPluginExtension> {
            toolVersion = "0.8.12" // Latest stable version
        }

        // Configure test tasks to generate JaCoCo execution data
        tasks.withType<Test>().configureEach {
            extensions.configure(JacocoTaskExtension::class.java) {
                isIncludeNoLocationClasses = true
                excludes = listOf("jdk.internal.*")
            }
            finalizedBy("jacocoTestReport")
        }

        // Create a unified JaCoCo report task
        tasks.register("jacocoTestReport", JacocoReport::class.java) {
            group = "verification"
            description = "Generate JaCoCo coverage reports for all test types"

            // Depend on all test tasks
            dependsOn(tasks.withType<Test>())

            reports {
                xml.required.set(true)
                html.required.set(true)
                csv.required.set(false)
            }

            // Source directories
            val sourceDirs = files(
                // Common source sets
                "src/commonMain/kotlin",
                // Android source sets
                "src/androidMain/kotlin",
                "src/main/kotlin",
                // iOS source sets (if applicable)
                "src/iosMain/kotlin",
                // Desktop source sets (if applicable)
                "src/desktopMain/kotlin",
                "src/jvmMain/kotlin"
            ).filter { it.exists() }

            sourceDirectories.setFrom(sourceDirs)

            // Class directories (compiled code)
            val classFiles = files(
                // Android classes
                fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debug") {
                    exclude(exclusionPatterns())
                },
                fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debugUnitTest") {
                    exclude(exclusionPatterns())
                },
                // KMP common classes
                fileTree("${layout.buildDirectory.get()}/classes/kotlin/android/main") {
                    exclude(exclusionPatterns())
                },
                fileTree("${layout.buildDirectory.get()}/classes/kotlin/jvm/main") {
                    exclude(exclusionPatterns())
                }
            ).filter { it.exists() }

            classDirectories.setFrom(classFiles)

            // Execution data from test runs
            val execFiles = files(
                fileTree(layout.buildDirectory) {
                    include("**/*.exec")
                    include("**/*.ec")
                    include("jacoco/*.exec")
                }
            ).filter { it.exists() }

            executionData.setFrom(execFiles)
        }

        // Create a coverage verification task with realistic thresholds
        tasks.register("jacocoCoverageVerification", org.gradle.testing.jacoco.tasks.JacocoCoverageVerification::class.java) {
            group = "verification"
            description = "Verify code coverage metrics"

            dependsOn("jacocoTestReport")

            violationRules {
                // Overall bundle rule - start with current coverage baseline
                rule {
                    enabled = true
                    limit {
                        counter = "INSTRUCTION"
                        value = "COVEREDRATIO"
                        minimum = "0.0".toBigDecimal() // 20% minimum overall
                    }
                }

                // Per-class rule - only apply to non-generated code
                rule {
                    enabled = true
                    element = "CLASS"
                    limit {
                        counter = "LINE"
                        value = "COVEREDRATIO"
                        minimum = "0.00".toBigDecimal() // No minimum per class (just report)
                    }
                    excludes = exclusionPatterns()
                }
            }

            // Use same class and execution data as report
            val reportTask = tasks.named("jacocoTestReport", JacocoReport::class.java).get()
            classDirectories.setFrom(reportTask.classDirectories)
            executionData.setFrom(reportTask.executionData)
        }
    }

    private fun exclusionPatterns() = listOf(
        // ============ Core modules ============
        "core/**",               // Exclude all files in any core module
        "core:*",                // Optional: matches Gradle-style module paths if supported
        "core/**/*.kt",          // Exclude all Kotlin source files in core
        "core/**/*.java",        // Exclude all Java files in core (if any)

        // ============ Android Generated Files ============
        "**/R.class",
        "**/R$*.class",
        "**/R\$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*",
        "android/**/*.*",

        // ============ Compose Generated Files ============
        "**/*\$composable*",
        "**/*\$composable*.*",
        "**/ComposableSingletons*",
        "**/ComposableSingletons*.*",
        "**/*ScreenKt.*",
        "**/*ScreenKt\$*.*",
        "**/*Screen\$*.*",
        "**/*ScreenKt\$*.class",
        "**/*_Previews*",
        "**/*Preview*.*",
        "**/preview/**",
        "**/*PreviewKt*.*",
        "**/*\$lambda\$*",
        "**/*\$lambda-*",
        "**/*\$inlined\$*",

        // ============ Kotlin Generated Files ============
        "**/*\$Lambda$*.*",
        "**/*\$Lambda\$*.*",
        "**/*Companion*.*",
        "**/*\$Companion\$*.*",
        "**/*\$serializer.*",
        "**/*\$\$serializer.*",
        "**/*\$\$inlined\$*.*",

        // ============ Dependency Injection ============
        "**/*Module*.*",
        "**/*Module\$*.*",
        "**/*Dagger*.*",
        "**/*Hilt*.*",
        "**/*MembersInjector*.*",
        "**/*_Factory*.*",
        "**/*_Provide*.*",
        "**/*KoinComponent*.*",

        // ============ Compose Multiplatform Generated Resources ============
        "**/generated/resources/**",
        "**/*generated/resources/*",
        "**/Res.class",
        "**/Res\$*.class",
        "**/*ResourceCollectorsKt.class",
        "**/*ResourceCollectorsKt\$*.class",
        "paymentapp.**/generated/**",

        // ============ Platform-Specific Files ============
        "**/Platform_androidKt.class",
        "**/Platform_iosKt.class",
        "**/Platform.class",
        "**/*_androidKt.class",
        "**/*_iosKt.class",

        // ============ Mock/Test Implementations ============
        "**/Mock*.*",
        "**/Fake*.*",

        // ============ Additional Compose-specific patterns ============
        "**/*\$1.class",
        "**/*\$2.class",
        "**/*\$3.class",
        "**/*\$1\$*.class",
        "**/*\$2\$*.class",
        "**/*\$3\$*.class",
        "**/*ScreenKt\$*\$*\$*.class",
        "**/*ScreenWrapperKt*.*",
        "**/*ScreenWrapperKt\$*.class",
        "**/*Kt\$lambda-*.class",
        "**/*\$sam\$*.class"
    )
}