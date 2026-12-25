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

// Modules whose code and test results make up the coverage report.
val measuredSubprojects = subprojects
    .filter { it.buildFile.exists() }
    .map { subproject ->
        Triple(
            subproject.path,
            subproject.name,
            subproject.layout.buildDirectory.get().asFile
        )
    }

fun sourceFiles(matches: (File) -> Boolean): List<File> = subprojects.flatMap { subproject ->
    subproject.file("src").walk()
        .filter { it.extension == "kt" && matches(it) }
        .toList()
}

// Source files that declare @Composable functions, in any module. Unit tests cannot run those, so
// the files are left out of coverage. Found by their content, so new UI files need no list.
val composableSources = sourceFiles { "@Composable" in it.readText() }

// Colours, type and spacing of the design system: UI values with no logic to test.
val themeSources = sourceFiles { it.name.startsWith("MLink") }

// Android framework code, which needs a device. iOS code is not compiled here at all.
val platformSources = sourceFiles { file ->
    listOf("/src/androidMain/", "/src/main/").any { it in file.invariantSeparatorsPath }
}

// Code unit tests cannot or need not cover, as Sonar sees it: it counts every file it analyses,
// so a file the JaCoCo report leaves out shows as uncovered unless it is excluded here too.
val sonarCoverageExclusions = listOf(
    "**/src/androidMain/**", // platform code
    "**/src/iosMain/**",
    "**/src/main/**",
    "**/di/**",              // dependency wiring
    "**/data/model/**",      // data classes and serializers
    "**/domain/model/**",
    "**/Mock*.kt",           // stand-ins for the backend
    "**/MLink*.kt"           // theme values
) + composableSources.map { "**/src/" + it.invariantSeparatorsPath.substringAfter("/src/") }

// The classes a source file compiles into: <package>/<FileName>Kt for its top-level code, and,
// when allDeclarations is set, the classes it declares too.
fun classPatterns(source: File, allDeclarations: Boolean): List<String> {
    val text = source.readText()
    val directory = Regex("(?m)^package ([\\w.]+)").find(text)?.groupValues?.get(1)?.replace('.', '/').orEmpty()
    val declarations = if (allDeclarations) {
        Regex("(?m)^(?:[a-z]+ )*(?:class|object|interface) (\\w+)").findAll(text).map { it.groupValues[1] }.toList()
    } else {
        emptyList()
    }
    return (declarations + (source.nameWithoutExtension.replace('.', '_') + "Kt")).flatMap { name ->
        listOf("**/$directory/$name.class", "**/$directory/$name\$*.class")
    }
}

// The same exclusions for the compiled classes. A composable file keeps the classes it declares
// (an enum, a data class), so those are still measured.
val excludedClassPatterns: List<String> =
    composableSources.flatMap { classPatterns(it, allDeclarations = false) } +
        (platformSources + themeSources).flatMap { classPatterns(it, allDeclarations = true) } +
        listOf("**/di/**", "**/data/model/**", "**/domain/model/**")

// Line coverage the build requires. Raise it as coverage grows; override with -PcoverageMinimum=0.5
val coverageMinimum: String = providers.gradleProperty("coverageMinimum").getOrElse("0.85")

// Task to aggregate coverage reports from all modules
tasks.register("jacocoAggregatedReport", JacocoReport::class.java) {
    group = "verification"
    description = "Generate aggregated JaCoCo coverage report for all modules"

    // Run the tests first when both are requested. It does not start them, so that one failing
    // test does not stop the report from being written.
    mustRunAfter(subprojects.map {
        it.tasks.matching { task ->
            task.name.startsWith("test") || task.name.startsWith("compile") || task.name == "jacocoTestReport"
        }
    })

    // Collect source directories from the measured subprojects
    val sourceDirs = files(
        measuredSubprojects.flatMap { (path, _, _) ->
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
        measuredSubprojects.flatMap { (_, _, buildDir) ->
            listOf("tmp/kotlin-classes/debug", "classes/kotlin/android/main", "classes/kotlin/jvm/main")
                .map { fileTree(File(buildDir, it)) { exclude(exclusionPatterns() + excludedClassPatterns) } }
        }
    )
    executionData.setFrom(
        measuredSubprojects.map { (_, _, buildDir) ->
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
    description = "Generate coverage reports for all modules  without verification"

    // Capture report paths for output
    val reportPaths = measuredSubprojects.map { (_, name, buildDir) ->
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
    description = "Print coverage summary for all modules"

    dependsOn("jacocoAggregatedReport")

    // Capture file paths and names as strings to avoid project serialization
    val reportData = measuredSubprojects.map { (_, name, buildDir) ->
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
        property("sonar.coverage.exclusions", sonarCoverageExclusions.joinToString(","))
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
    // Only what ships in the app. Build and test tools (netty, gRPC, protobuf, lint, JaCoCo) are not
    // part of it. iOS dependencies cannot be resolved as JARs, so they are not scanned either.
    scanConfigurations = listOf("releaseRuntimeClasspath", "androidRuntimeClasspath")
    // Gradle already gives each dependency's coordinates. Looking jars up by hash as well matched
    // some Android classes.jar files to unrelated server products.
    analyzers.centralEnabled = false
    // Sonatype OSS Index refuses anonymous requests, and each refusal fails the whole analysis.
    // It runs only when a (free) account is configured; the NVD analysis runs either way.
    val ossIndexUser = System.getenv("OSSINDEX_USERNAME").orEmpty()
    val ossIndexToken = System.getenv("OSSINDEX_TOKEN").orEmpty()
    analyzers.ossIndex.enabled = ossIndexUser.isNotEmpty() && ossIndexToken.isNotEmpty()
    analyzers.ossIndex.username = ossIndexUser
    analyzers.ossIndex.password = ossIndexToken
    // An outage of that service should not fail the check.
    analyzers.ossIndex.warnOnlyOnRemoteErrors = true
}

// The plugin reads the project while its tasks run, which the configuration cache forbids.
tasks.matching { it.name.startsWith("dependencyCheck") }.configureEach {
    notCompatibleWithConfigurationCache("The OWASP plugin reads the project at execution time")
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
