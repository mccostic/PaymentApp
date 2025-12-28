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
        csv.required.set(false)
    }
}

fun exclusionPatterns() = listOf(
    "**/R.class",
    "**/R$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/*Test*.*",
    "android/**/*.*",
    "**/*\$composable*",
    "**/ComposableSingletons*",
    "**/*_Previews*",
    "**/*\$Lambda$*.*",
    "**/*Companion*.*",
    "**/*Module*.*",
    "**/*Dagger*.*",
    "**/*Hilt*.*",
    "**/*MembersInjector*.*",
    "**/*_Factory*.*",
    "**/*_Provide*.*",
    "**/*KoinComponent*.*",
    "**/*\$serializer.*",
    "**/preview/**",
    "**/*Preview*.*"
)