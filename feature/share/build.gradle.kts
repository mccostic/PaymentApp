plugins {
    alias(libs.plugins.kmpFeature)
}

kotlin {
    sourceSets {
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
