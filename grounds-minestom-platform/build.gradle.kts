import org.gradle.api.publish.maven.MavenPublication

plugins {
    `java-platform`
    `maven-publish`
}

group = "gg.grounds"

// Released together with grounds-dependencies, under the same version.
version = rootProject.version

// One version set for a Minestom game and the platform layer it runs with: the runtime,
// Minestom, the libraries games and plugins share, and the platform plugins. Game-only
// libraries stay with the game.
val managedVersions =
    linkedMapOf(
        "gg.grounds:grounds-minestom-runtime-runtime-api" to "0.16.0-stage.20261222.1",
        "gg.grounds:grounds-minestom-runtime-runtime-core" to "0.16.0-stage.20261222.1",
        "gg.grounds:grounds-minestom-runtime-runtime-world" to "0.16.0-stage.20261222.1",
        "gg.grounds:grounds-minestom-runtime-runtime-match" to "0.16.0-stage.20261222.1",
        "net.minestom:minestom" to "2026.12.17a-26.4.1",
        "net.minestom:data" to "26.4.1-rv1",
        "gg.grounds:library-gui" to "0.13.1",
        "gg.grounds:library-i18n" to "0.6.0",
        "gg.grounds:library-minigame-api-core" to "0.6.0",
        "gg.grounds:library-minigame-api-minestom" to "0.6.0",
        "gg.grounds:plugin-agones-common" to "3.4.0",
        "gg.grounds:plugin-agones-minestom" to "3.4.0",
        "gg.grounds:plugin-chat-api" to "2.24.0-stage.20261221.1",
        "gg.grounds:plugin-chat-common" to "2.24.0-stage.20261221.1",
        "gg.grounds:plugin-chat-minestom" to "2.24.0-stage.20261221.1",
        "gg.grounds:plugin-player-common" to "1.12.0-stage.20261214.1",
        "gg.grounds:plugin-player-minestom" to "1.12.0-stage.20261214.1",
        "gg.grounds:plugin-permissions-common" to "1.8.0-stage.20261206.1",
        "gg.grounds:plugin-permissions-minestom" to "1.8.0-stage.20261206.1",
        "net.kyori:adventure-api" to "5.2.0",
        "net.kyori:adventure-text-minimessage" to "5.2.0",
        "io.nats:jnats" to "2.27.0",
        "org.bouncycastle:bcprov-lts8on" to "2.73.13",
        "tools.jackson.module:jackson-module-kotlin" to "3.3.0",
    )

dependencies {
    constraints {
        managedVersions.forEach { (coordinates, version) ->
            api("$coordinates:$version")
        }
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["javaPlatform"])

            pom {
                name.set("Grounds Minestom Platform")
                description.set(
                    "Version set for Grounds Minestom games and the platform layer they run with."
                )
                url.set("https://github.com/groundsgg/grounds-dependencies")

                licenses {
                    license {
                        name.set("Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }

                developers {
                    developer {
                        id.set("groundsgg")
                        name.set("Grounds")
                    }
                }

                scm {
                    connection.set("scm:git:git://github.com/groundsgg/grounds-dependencies.git")
                    developerConnection.set(
                        "scm:git:ssh://git@github.com/groundsgg/grounds-dependencies.git"
                    )
                    url.set("https://github.com/groundsgg/grounds-dependencies")
                }
            }
        }
    }

    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/groundsgg/grounds-dependencies")
            credentials {
                username =
                    providers.gradleProperty("github.user")
                        .orElse(providers.environmentVariable("GITHUB_ACTOR"))
                        .orNull
                password =
                    providers.gradleProperty("github.token")
                        .orElse(providers.environmentVariable("GITHUB_TOKEN"))
                        .orNull
            }
        }
    }
}
