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
rootProject.name = "seleccion-asignaturas-clean"

// :app      módulo Android (Compose): UI, modelo, reglas y datos.
// :libreria Kotlin puro, sin Android: catálogo genérico y reglas componibles. No es una capa.
include(":app", ":libreria")
