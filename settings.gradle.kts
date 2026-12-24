rootProject.name = "PaymentApp"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
includeBuild("build-logic")
include(":androidApp")
include(":composeApp")
include(":core:designsystem")
include(":core:mvi")
include(":core:network")
include(":feature:auth")
include(":feature:verification")
include(":feature:dashboard")
include(":feature:account")
include(":feature:history")
include(":feature:profile")
include(":feature:share")
include(":feature:request")
