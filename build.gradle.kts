import org.gradle.kotlin.dsl.support.serviceOf

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.composeHotReload) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.androidKotlinMultiplatformLibrary) apply false
    alias(libs.plugins.androidLint) apply false
    alias(libs.plugins.kotlinxSerialization) apply false
    alias(libs.plugins.detekt) apply false
    id("jacoco")
    alias(libs.plugins.benManesVersions) apply false
}


val execOps = project.serviceOf<ExecOperations>()
// Configure dependency updates plugin
tasks.withType<com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask> {
    rejectVersionIf {
        isNonStable(candidate.version)
    }

    // Optional: Format output
    outputFormatter = "json,html,xml"
    outputDir = "build/dependencyUpdates"
    reportfileName = "report"
}

fun isNonStable(version: String): Boolean {
    val stableKeyword = listOf("RELEASE", "FINAL", "GA").any { version.uppercase().contains(it) }
    val regex = "^[0-9,.v-]+(-r)?$".toRegex()
    val isStable = stableKeyword || regex.matches(version)
    return isStable.not()
}

// Task to aggregate coverage reports from all subprojects
tasks.register("jacocoAggregatedReport", JacocoReport::class.java) {
    group = "verification"
    description = "Generate aggregated JaCoCo coverage report for all modules"

    // Depend on all subproject test tasks
    dependsOn(subprojects.map { it.tasks.withType<Test>() })

    // Collect source directories from all subprojects
    val sourceDirs = subprojects.flatMap { subproject ->
        listOf(
            subproject.file("src/commonMain/kotlin"),
            subproject.file("src/androidMain/kotlin"),
            subproject.file("src/main/kotlin")
        ).filter { it.exists() }
    }
    sourceDirectories.setFrom(files(sourceDirs))

    // Collect class directories from all subprojects
    val classFiles = subprojects.flatMap { subproject ->
        listOf(
            subproject.layout.buildDirectory.dir("tmp/kotlin-classes/debug").get().asFile,
            subproject.layout.buildDirectory.dir("classes/kotlin/android/main").get().asFile,
            subproject.layout.buildDirectory.dir("classes/kotlin/jvm/main").get().asFile
        ).filter { it.exists() }
    }.map { fileTree(it) { exclude(exclusionPatterns()) } }
    classDirectories.setFrom(files(classFiles))

    // Collect execution data from all subprojects
    val execFiles = subprojects.flatMap { subproject ->
        fileTree(subproject.layout.buildDirectory) {
            include("**/*.exec")
            include("**/*.ec")
            include("jacoco/*.exec")
        }.files
    }.filter { it.exists() }
    executionData.setFrom(files(execFiles))

    reports {
        xml.required.set(true)
        xml.outputLocation.set(layout.buildDirectory.file("reports/jacoco/aggregated/jacocoAggregated.xml"))
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/jacoco/aggregated/html"))
        csv.required.set(true)
        csv.outputLocation.set(layout.buildDirectory.file("reports/jacoco/aggregated/jacocoAggregated.csv"))
    }
}

fun exclusionPatterns() = listOf(
    "**/R.class",
    "**/R$*.class",
    "**/R\$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/*Test*.*",
    "android/**/*.*",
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
    "**/*\$Lambda$*.*",
    "**/*\$Lambda\$*.*",
    "**/*Companion*.*",
    "**/*\$Companion\$*.*",
    "**/*\$serializer.*",
    "**/*\$\$serializer.*",
    "**/*\$\$inlined\$*.*",
    "**/*Module*.*",
    "**/*Module\$*.*",
    "**/*Dagger*.*",
    "**/*Hilt*.*",
    "**/*MembersInjector*.*",
    "**/*_Factory*.*",
    "**/*_Provide*.*",
    "**/*KoinComponent*.*",
    "**/generated/resources/**",
    "**/*generated/resources/*",
    "**/Res.class",
    "**/Res\$*.class",
    "**/*ResourceCollectorsKt.class",
    "**/*ResourceCollectorsKt\$*.class",
    "paymentapp.**/generated/**",
    "**/Platform_androidKt.class",
    "**/Platform_iosKt.class",
    "**/Platform.class",
    "**/*_androidKt.class",
    "**/*_iosKt.class",
    "**/Mock*.*",
    "**/Fake*.*",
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

// Task to run tests and generate reports without enforcing coverage thresholds
tasks.register("coverageReport") {
    group = "verification"
    description = "Generate coverage reports for all modules without verification"

    dependsOn(subprojects.map { "${it.path}:test" })
    dependsOn(subprojects.map { "${it.path}:jacocoTestReport" })

    doLast {
        println("\n" + "=".repeat(80))
        println("Coverage reports generated!")
        println("=".repeat(80))
        println("\nView individual module reports:")
        subprojects.forEach { subproject ->
            val htmlReport = subproject.layout.buildDirectory
                .file("reports/jacoco/test/html/index.html").get().asFile
            if (htmlReport.exists()) {
                println("  - ${subproject.name}: file://${htmlReport.absolutePath}")
            }
        }

        println("\nView aggregated report:")
        val aggregatedReport = layout.buildDirectory
            .file("reports/jacoco/aggregated/html/index.html").get().asFile
        if (aggregatedReport.exists()) {
            println("  - file://${aggregatedReport.absolutePath}")
        } else {
            println("  - Run './gradlew jacocoAggregatedReport' to generate")
        }
        println("=".repeat(80) + "\n")
    }
}

// Task to print current coverage summary
tasks.register("coverageSummary") {
    group = "verification"
    description = "Print coverage summary for all modules"

    dependsOn("jacocoAggregatedReport")

    doLast {
        println("\n" + "=".repeat(80))
        println("COVERAGE SUMMARY")
        println("=".repeat(80))

        subprojects.forEach { subproject ->
            val xmlReport = subproject.layout.buildDirectory
                .file("reports/jacoco/test/jacocoTestReport.xml").get().asFile

            if (xmlReport.exists()) {
                val coverage = parseJacocoXml(xmlReport)
                val percentage = String.format("%.1f%%", coverage * 100)
                val status = when {
                    coverage >= 0.80 -> "✅ Excellent"
                    coverage >= 0.60 -> "✓ Good"
                    coverage >= 0.40 -> "⚠ Fair"
                    coverage >= 0.20 -> "⚠ Low"
                    else -> "❌ Very Low"
                }
                println("${subproject.name.padEnd(25)}: $percentage $status")
            }
        }
        println("=".repeat(80) + "\n")
    }
}

fun parseJacocoXml(xmlFile: File): Double {
    val content = xmlFile.readText()
    val instructionRegex = """<counter type="INSTRUCTION" missed="(\d+)" covered="(\d+)"/>""".toRegex()
    val match = instructionRegex.find(content) ?: return 0.0

    val missed = match.groupValues[1].toDouble()
    val covered = match.groupValues[2].toDouble()
    val total = missed + covered

    return if (total > 0) covered / total else 0.0
}

// Task to open coverage report in browser
tasks.register("openCoverage") {
    group = "verification"
    description = "Open aggregated coverage report in browser"

    doLast {
        val reportFile = layout.buildDirectory
            .file("reports/jacoco/aggregated/html/index.html").get().asFile

        if (reportFile.exists()) {
            val os = System.getProperty("os.name").lowercase()
            when {
                os.contains("mac") -> {
                    execOps.exec { commandLine("open", reportFile.absolutePath) }
                }
                os.contains("nix") || os.contains("nux") -> {
                    execOps.exec { commandLine("xdg-open", reportFile.absolutePath) }
                }
                os.contains("win") -> {
                    execOps.exec { commandLine("cmd", "/c", "start", reportFile.absolutePath) }
                }
            }
            println("Opening coverage report in browser...")
        } else {
            println("Coverage report not found. Run './gradlew jacocoAggregatedReport' first.")
        }
    }
}

// Task to check if coverage meets threshold
tasks.register("checkCoverage") {
    group = "verification"
    description = "Check if coverage meets minimum threshold (20%)"

    dependsOn("jacocoAggregatedReport")

    doLast {
        val xmlReport = layout.buildDirectory
            .file("reports/jacoco/aggregated/jacocoAggregated.xml").get().asFile

        if (xmlReport.exists()) {
            val coverage = parseJacocoXml(xmlReport)
            val percentage = coverage * 100
            val threshold = 20.0

            println("\n" + "=".repeat(80))
            println("COVERAGE CHECK")
            println("=".repeat(80))
            println("Current Coverage: ${String.format("%.1f%%", percentage)}")
            println("Minimum Required: ${String.format("%.1f%%", threshold)}")

            if (percentage >= threshold) {
                println("Status: ✅ PASSED")
            } else {
                println("Status: ❌ BELOW THRESHOLD")
                println("Tip: Add tests to increase coverage")
                throw GradleException("Coverage is below minimum threshold of ${threshold}%")
            }
            println("=".repeat(80) + "\n")
        }
    }
}