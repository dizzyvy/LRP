pluginManagement {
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

rootProject.name = "LRP"

include(
    ":app",
    ":core:domain",
    ":core:contracts",
    ":core:simulation",
    ":game:systems",
    ":data:local",
    ":data:content",
    ":platform:backup",
)
