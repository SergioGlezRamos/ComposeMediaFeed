pluginManagement {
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

rootProject.name = "ComposeMediaFeed"

include(":app")
include(":core:ui")
include(":core:network")
include(":core:database")
include(":core:ai")
include(":feature:feed")
include(":feature:reels")
include(":feature:insights-ai")
include(":feature:saved-profile")
