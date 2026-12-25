plugins {
    alias(libs.plugins.kmpFeature)
}

kotlin {
    sourceSets {
        // LogoutUseCase is a final class, so only MockK can make it fail with a business error.
        getByName("androidHostTest").dependencies {
            implementation(libs.mockk)
        }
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
