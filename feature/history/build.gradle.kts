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
                implementation(project(":feature:request"))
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
