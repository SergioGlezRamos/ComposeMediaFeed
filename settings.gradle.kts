pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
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

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "ComposeMediaFeed"

include(":app")
include(":core:data")
include(":core:database")
include(":core:designsystem")
include(":core:model")
include(":core:navigation")
include(":core:player")
include(":core:testing")
include(":feature:auth")
include(":feature:camera")
include(":feature:comments")
include(":feature:creator")
include(":feature:feed")
include(":feature:friends")
include(":feature:inbox")
include(":feature:profile")
include(":feature:settings")
