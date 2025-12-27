plugins {
    alias(libs.plugins.kmpFeature)
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                api(compose.components.resources)
                implementation(libs.kotlinx.datetime)
            }
        }
        androidMain.dependencies {
            implementation(libs.ktor.okhttp)
        }

        iosMain.dependencies {
            implementation(libs.ktor.darwin)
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21 // Changed from VERSION_11
        targetCompatibility = JavaVersion.VERSION_21
    }
}*/
