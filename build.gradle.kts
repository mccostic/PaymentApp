import org.gradle.kotlin.dsl.support.serviceOf

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.kotlinAndroid) apply false
    alias(libs.plugins.googleServices) apply false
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
    alias(libs.plugins.sonarqube)
    alias(libs.plugins.owaspDepCheck)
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

// Filter out core modules and capture needed info immediately
val nonCoreSubprojectInfo = subprojects
    .filter {
        !it.name.startsWith("core") &&
                !it.path.contains(":core") &&
                it.buildFile.exists()
    }
    .map { subproject ->
        Triple(
            subproject.path,
            subproject.name,
            subproject.layout.buildDirectory.get().asFile
        )
    }

// Source files that declare @Composable functions, in any module. Unit tests cannot run those, so
// the files are left out of coverage. Found by their content, so new UI files need no list.
val composableSources: List<File> = subprojects.flatMap { subproject ->
    subproject.file("src").walk()
        .filter { it.extension == "kt" && "@Composable" in it.readText() }
        .toList()
}

// A file's top-level functions and their lambdas compile into <package>/<FileName>Kt. Classes the
// file declares (an enum, a data class) keep their own class files and are still measured.
val composableClassPatterns: List<String> = composableSources.flatMap { source ->
    val packageLine = source.useLines { lines -> lines.firstOrNull { it.startsWith("package ") } }
    val directory = packageLine?.removePrefix("package ")?.trim()?.replace('.', '/').orEmpty()
    val name = source.nameWithoutExtension.replace('.', '_') + "Kt"
    listOf("**/$directory/$name.class", "**/$directory/$name\$*.class")
}

// Line coverage the build requires. Raise it as coverage grows; override with -PcoverageMinimum=0.5
val coverageMinimum: String = providers.gradleProperty("coverageMinimum").getOrElse("0.85")

// Task to aggregate coverage reports from all subprojects
tasks.register("jacocoAggregatedReport", JacocoReport::class.java) {
    group = "verification"
    description = "Generate aggregated JaCoCo coverage report for all modules (excluding core)"

    // Run the tests first when both are requested. It does not start them, so that one failing
    // test does not stop the report from being written.
    mustRunAfter(subprojects.map {
        it.tasks.matching { task ->
            task.name.startsWith("test") || task.name.startsWith("compile") || task.name == "jacocoTestReport"
        }
    })

    // Collect source directories from non-core subprojects
    val sourceDirs = files(
        nonCoreSubprojectInfo.flatMap { (path, _, _) ->
            val subproject = project(path)
            listOf(
                subproject.file("src/commonMain/kotlin"),
                subproject.file("src/androidMain/kotlin"),
                subproject.file("src/main/kotlin")
            ).filter { it.exists() }
        }
    )
    sourceDirectories.setFrom(sourceDirs)

    // Class files and test results do not exist yet when the build is configured, so these file
    // trees are only read when the task runs.
    classDirectories.setFrom(
        nonCoreSubprojectInfo.flatMap { (_, _, buildDir) ->
            listOf("tmp/kotlin-classes/debug", "classes/kotlin/android/main", "classes/kotlin/jvm/main")
                .map { fileTree(File(buildDir, it)) { exclude(exclusionPatterns() + composableClassPatterns) } }
        }
    )
    executionData.setFrom(
        nonCoreSubprojectInfo.map { (_, _, buildDir) ->
            fileTree(buildDir) { include("**/*.exec", "**/*.ec") }
        }
    )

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
    // Core module exclusions
    "core/**",
    "core/**/*",
    "core/**/*.kt",
    "core/**/*.java",
    "**/core/**",
    "**/core/**/*",
    "core:*",

    // Android generated files
    "**/R.class",
    "**/R$*.class",
    "**/R\$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",

    // Test files
    "**/*Test*.*",

    // Android resources
    "android/**/*.*",

    // Composable-related exclusions
    "**/*\$composable*",
    "**/*\$composable*.*",
    "**/ComposableSingletons*",
    "**/ComposableSingletons*.*",

    // Screen-related exclusions
    "**/*ScreenKt.*",
    "**/*ScreenKt\$*.*",
    "**/*Screen\$*.*",
    "**/*ScreenKt\$*.class",

    // Preview-related exclusions
    "**/*_Previews*",
    "**/*Preview*.*",
    "**/preview/**",
    "**/*PreviewKt*.*",

    // Lambda and inline exclusions
    "**/*\$lambda\$*",
    "**/*\$lambda-*",
    "**/*\$inlined\$*",
    "**/*\$Lambda$*.*",
    "**/*\$Lambda\$*.*",

    // Companion and serializer exclusions
    "**/*Companion*.*",
    "**/*\$Companion\$*.*",
    "**/*\$serializer.*",
    "**/*\$\$serializer.*",
    "**/*\$\$inlined\$*.*",

    // Dependency injection exclusions
    "**/*Module*.*",
    "**/*Module\$*.*",
    "**/*Dagger*.*",
    "**/*Hilt*.*",
    "**/*MembersInjector*.*",
    "**/*_Factory*.*",
    "**/*_Provide*.*",
    "**/*KoinComponent*.*",

    // Generated resources
    "**/generated/resources/**",
    "**/*generated/resources/*",
    "**/Res.class",
    "**/Res\$*.class",
    "**/*ResourceCollectorsKt.class",
    "**/*ResourceCollectorsKt\$*.class",
    "paymentapp.**/generated/**",

    // Platform-specific exclusions
    "**/Platform_androidKt.class",
    "**/Platform_iosKt.class",
    "**/Platform.class",
    "**/*_androidKt.class",
    "**/*_iosKt.class",

    // Mock and Fake exclusions
    "**/Mock*.*",
    "**/Fake*.*",

    // Anonymous class exclusions
    "**/*\$1.class",
    "**/*\$2.class",
    "**/*\$3.class",
    "**/*\$1\$*.class",
    "**/*\$2\$*.class",
    "**/*\$3\$*.class",

    // Screen wrapper exclusions
    "**/*ScreenKt\$*\$*\$*.class",
    "**/*ScreenWrapperKt*.*",
    "**/*ScreenWrapperKt\$*.class",

    // Kotlin-generated code exclusions
    "**/*Kt\$lambda-*.class",
    "**/*\$sam\$*.class"
)

// Pre-compute paths for configuration cache compatibility
val aggregatedReportPath = layout.buildDirectory.file("reports/jacoco/aggregated/html/index.html")
val aggregatedXmlReportPath = layout.buildDirectory.file("reports/jacoco/aggregated/jacocoAggregated.xml")

// Task to run tests and generate reports without enforcing coverage thresholds
tasks.register("coverageReport") {
    group = "verification"
    description = "Generate coverage reports for all modules (excluding core) without verification"

    // Capture report paths for output
    val reportPaths = nonCoreSubprojectInfo.map { (_, name, buildDir) ->
        name to File(buildDir, "reports/jacoco/test/html/index.html")
    }
    val aggregatedPath = aggregatedReportPath.get().asFile

    // Conditionally depend on tasks that exist
    subprojects.forEach { subproject ->
        if (!subproject.name.startsWith("core") &&
            !subproject.path.contains(":core") &&
            subproject.buildFile.exists()) {
            subproject.plugins.withId("jacoco") {
                val testTask = subproject.tasks.findByName("test")
                val jacocoTask = subproject.tasks.findByName("jacocoTestReport")
                if (testTask != null) dependsOn(testTask)
                if (jacocoTask != null) dependsOn(jacocoTask)
            }
        }
    }

    inputs.files(reportPaths.map { it.second })
    inputs.file(aggregatedPath)

    doLast {
        println("\n" + "=".repeat(80))
        println("Coverage reports generated!")
        println("=".repeat(80))
        println("\nView individual module reports:")

        reportPaths.forEach { (name, htmlReport) ->
            if (htmlReport.exists()) {
                println("  - $name: file://${htmlReport.absolutePath}")
            }
        }

        println("\nView aggregated report:")
        if (aggregatedPath.exists()) {
            println("  - file://${aggregatedPath.absolutePath}")
        } else {
            println("  - Run './gradlew jacocoAggregatedReport' to generate")
        }
        println("=".repeat(80) + "\n")
    }
}

// Task to print current coverage summary
tasks.register("coverageSummary") {
    group = "verification"
    description = "Print coverage summary for all modules (excluding core)"

    dependsOn("jacocoAggregatedReport")

    // Capture file paths and names as strings to avoid project serialization
    val reportData = nonCoreSubprojectInfo.map { (_, name, buildDir) ->
        name to File(buildDir, "reports/jacoco/test/jacocoTestReport.xml")
    }

    inputs.files(reportData.map { it.second })

    doLast {
        println("\n" + "=".repeat(80))
        println("COVERAGE SUMMARY")
        println("=".repeat(80))

        reportData.forEach { (name, xmlReport) ->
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
                println("${name.padEnd(25)}: $percentage $status")
            }
        }
        println("=".repeat(80) + "\n")
    }
}

// ── SonarQube / SonarCloud ─────────────────────────────────────────────────────
sonar {
    properties {
        property("sonar.projectKey", System.getenv("SONAR_PROJECT_KEY") ?: "mccostic_PaymentApp")
        property("sonar.organization", System.getenv("SONAR_ORGANIZATION") ?: "mccostic")
        // US region (sonarqube.us). Tokens and projects are not shared with the EU one (sonarcloud.io).
        property("sonar.region", "us")
        property("sonar.sourceEncoding", "UTF-8")
        property("sonar.exclusions", "**/build/**,**/generated/**,**/composeResources/**,**/*.xml,**/res/**")
        // Sonar counts a file that the JaCoCo report leaves out as uncovered, so leave these out here too.
        property("sonar.coverage.exclusions",
            composableSources.joinToString(",") { "**/src/" + it.invariantSeparatorsPath.substringAfter("/src/") })
        property("sonar.coverage.jacoco.xmlReportPaths",
            "${layout.buildDirectory.get().asFile}/reports/jacoco/aggregated/jacocoAggregated.xml")
        property("sonar.kotlin.detekt.reportPaths",
            // Only the reports that exist: not every project runs Detekt.
            subprojects.map { File(it.layout.buildDirectory.get().asFile, "reports/detekt/detekt.xml") }
                .filter { it.exists() }
                .joinToString(",") { it.absolutePath })
    }
}

// ── OWASP Dependency-Check ─────────────────────────────────────────────────────
dependencyCheck {
    failBuildOnCVSS = 7.0f
    format = "ALL"
    outputDirectory = "${layout.buildDirectory.get().asFile}/reports/dependency-check"
    suppressionFile = rootProject.file("config/owasp/suppression.xml").absolutePath
    nvd.apiKey = System.getenv("NVD_API_KEY") ?: ""
    analyzers.assemblyEnabled = false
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

    val reportFile = aggregatedReportPath.get().asFile

    inputs.file(reportFile)

    doLast {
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

// Fails the build when line coverage drops below coverageMinimum. Measures what the report measures.
tasks.register("checkCoverage", JacocoCoverageVerification::class.java) {
    group = "verification"
    description = "Verify that aggregated line coverage is at least the required minimum"

    val report = tasks.named("jacocoAggregatedReport", JacocoReport::class.java)
    dependsOn(report)
    classDirectories.setFrom(report.map { it.classDirectories })
    sourceDirectories.setFrom(report.map { it.sourceDirectories })
    executionData.setFrom(report.map { it.executionData })

    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = coverageMinimum.toBigDecimal()
            }
        }
    }
}

// ── Dependency locking ─────────────────────────────────────────────────────────
// Each module's gradle.lockfile pins every resolved version. After changing a dependency, run:
//   ./gradlew resolveAndLockAll --write-locks
allprojects {
    dependencyLocking {
        lockAllConfigurations()
    }
    // Resolves every configuration of every module, so that all of them get locked.
    tasks.register("resolveAndLockAll") {
        notCompatibleWithConfigurationCache("Resolves configurations while the task runs")
        doLast {
            configurations.filter { it.isCanBeResolved }.forEach { it.incoming.resolutionResult.root }
        }
    }
}
