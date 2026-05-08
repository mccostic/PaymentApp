# WORKSPACE — Android SDK configuration
#
# Bzlmod (MODULE.bazel) handles all external library dependencies.
# The WORKSPACE file is kept for android_sdk_repository, which configures
# the local Android SDK — equivalent to sdk.dir in local.properties for Gradle.
#
# android_sdk_repository reads the ANDROID_HOME environment variable.
# Make sure it is exported in your shell, e.g. in ~/.zshrc:
#   export ANDROID_HOME=$HOME/Library/Android/sdk
#
# Then verify Bazel can see it:
#   bazel info | grep ANDROID

android_sdk_repository(
    name = "androidsdk",
    # api_level matches compileSdk in build.gradle.kts
    api_level = 34,
    # Omitting build_tools_version lets Bazel pick the latest installed version.
    # To pin a specific version: build_tools_version = "35.0.0"
)
