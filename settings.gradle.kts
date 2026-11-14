// settings.gradle.kts: diz ao Gradle de onde baixar as coisas e quais módulos o projeto tem.

pluginManagement {
    repositories {
        // Repositório oficial do Google. O filtro "content" garante que só pacotes
        // do Google/Android sejam buscados aqui (evita "confusão de dependência").
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        // Maven Central: repositório oficial onde a JetBrains publica o Kotlin.
        mavenCentral()
    }
}

dependencyResolutionManagement {
    // Proíbe que algum módulo adicione repositórios por conta própria.
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "Painel_custom_ciano"
include(":app")
