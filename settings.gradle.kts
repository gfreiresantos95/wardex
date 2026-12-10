// Espelho oficial do Maven Central mantido pelo Google. Vem antes do mavenCentral() porque o
// Maven Central limita downloads (HTTP 429) dos runners do GitHub Actions. O mavenCentral()
// continua como alternativa se o espelho não tiver algum artefato. O bloco pluginManagement é
// avaliado antes do resto do arquivo e não enxerga esta variável, por isso repete a URL.
val mavenCentralMirror = "https://maven-central.storage-download.googleapis.com/maven2/"

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        maven("https://maven-central.storage-download.googleapis.com/maven2/") { name = "MavenCentralMirror" }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven(mavenCentralMirror) { name = "MavenCentralMirror" }
        mavenCentral()
    }
}

rootProject.name = "Wardex"
include(":app")
