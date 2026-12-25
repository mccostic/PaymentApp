plugins {
    alias(libs.plugins.kmpFeature)
}

kotlin {
    compilerOptions {
        // This module uses expect/actual classes, which the compiler still flags as Beta.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        // QRCodeGenerator is a final class backed by Android APIs, so only MockK can stand in for it.
        getByName("androidHostTest").dependencies {
            implementation(libs.mockk)
        }

        commonMain {
            dependencies {
                api(compose.components.resources)
                implementation(libs.kotlinx.datetime)
                implementation(project(":feature:account"))
            }
        }
        androidMain.dependencies {
            implementation(libs.ktor.okhttp)
            implementation(libs.zxing.core)
        }

        iosMain.dependencies {
            implementation(libs.ktor.darwin)
            implementation(libs.skiko)
        }
    }
}

/*
android {
    buildFeatures.buildConfig = true
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            merges += "META-INF/LICENSE.md"
            merges += "META-INF/LICENSE-notice.md"
        }
    }
}*/
