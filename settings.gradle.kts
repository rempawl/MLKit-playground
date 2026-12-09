pluginManagement {
    includeBuild("build-logic")
    includeBuild("plugin-shared")

    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MlKit-playground"
include(":app")
include(":feature:image-processing")
include(":core:core-android")
include(":core:core-ui")
include(":core:core-kotlin")
include(":core:core-viewmodel")
include(":domain:image-processing")
include(":core:test-utils")
include(":ktlint-rules")
include(":microbenchmark")
