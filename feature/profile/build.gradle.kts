plugins {
    alias(libs.plugins.kmpFeature)
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                api(compose.components.resources)
                implementation(project(":feature:auth"))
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
