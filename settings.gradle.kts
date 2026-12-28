pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven(url = "https://nexus-external.vkteam.ru/repository/maven/")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()

        // GitHub Packages: чтение артефактов (pro.progr:auth-api и т.п.)
        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/AuthApi")
            content { includeModule("pro.progr", "auth-api") }
            credentials {
                username = providers.gradleProperty("gpr.user")
                    .orElse(System.getenv("GITHUB_USERNAME") ?: "").get()
                password = providers.gradleProperty("gpr.token")
                    .orElse(System.getenv("GITHUB_TOKEN") ?: "").get()
            }
        }

        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/PersonalCrypto")
            content { includeModule("pro.progr", "personal-crypto") }
            credentials {
                username = providers.gradleProperty("gpr.user")
                    .orElse(System.getenv("GITHUB_USERNAME") ?: "").get()
                password = providers.gradleProperty("gpr.token")
                    .orElse(System.getenv("GITHUB_TOKEN") ?: "").get()
            }
        }

        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/Diagnostics")
            content { includeModule("pro.progr", "diagnostics") }
            credentials {
                username = providers.gradleProperty("gpr.user")
                    .orElse(System.getenv("GITHUB_USERNAME") ?: "").get()
                password = providers.gradleProperty("gpr.token")
                    .orElse(System.getenv("GITHUB_TOKEN") ?: "").get()
            }
        }

        // VK ID репозитории (для зависимостей VK)
        maven(url = "https://nexus-external.vkteam.ru/repository/maven/")
    }
}

rootProject.name = "AuthKit"
include(":app")

