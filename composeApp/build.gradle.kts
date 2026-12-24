import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    jvmToolchain(21)
    androidLibrary {
        // The app's own namespace, org.mypayment.gh.app, belongs to :androidApp.
        namespace = "org.mypayment.gh.app.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }

        // Needed for the Compose resources to be packaged into the app.
        androidResources {
            enable = true
        }

        withHostTestBuilder {
        }
    }
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.ktor.okhttp)
            implementation(libs.datastore.preferences)
            implementation(libs.okio)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation.compose)
            // Ktor - Add these
            implementation(libs.ktor.core)
            implementation(libs.ktor.logging)
            implementation(libs.ktor.content)
            implementation(libs.ktor.auth)
            implementation(libs.ktor.serialization.kotlinx.json)

            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.androidx.compose)
            implementation(libs.koin.compose.viewmodel)

            // Add these core module dependencies
            implementation(project(":core:designsystem"))
            implementation(project(":core:mvi"))
            implementation(project(":core:network"))
            implementation(project(":feature:auth"))
            implementation(project(":feature:verification"))
            implementation(project(":feature:dashboard"))
            implementation(project(":feature:account"))
            implementation(project(":feature:share"))
            implementation(project(":feature:request"))
            implementation(project(":feature:history"))
            implementation(project(":feature:profile"))
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        iosMain.dependencies {
            implementation(libs.ktor.darwin)
            implementation(libs.datastore.preferences)
            implementation(libs.okio)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)
        }
    }
}

compose.desktop {
    application {
        mainClass = "org.mypayment.gh.app.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "org.mypayment.gh.app"
            packageVersion = "1.0.0"
        }
    }
}
