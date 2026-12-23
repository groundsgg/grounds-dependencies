# grounds-dependencies

JVM dependency platforms for Grounds projects.

This repository publishes two Gradle platforms under the same version:

| Artifact | Content |
| --- | --- |
| `gg.grounds:grounds-dependencies` | External JVM dependency versions used by Grounds JVM projects |
| `gg.grounds:grounds-minestom-platform` | The version set of a Minestom game: Grounds runtime, Minestom, shared libraries, and platform plugins |

It also builds the platform layer, a container image with the platform plugins at the versions of `grounds-minestom-platform`. The image is not published yet.

## grounds-dependencies

The platform pins latest stable external JVM dependency versions used by Grounds JVM projects.

### Included

- Kotlin and kotlinx libraries
- gRPC and Protobuf
- Ktor
- Jackson
- Moshi and OkHttp
- SLF4J
- JUnit, Mockito, and MockK
- NATS, Kubernetes client, Jedis, Nimbus JOSE JWT, and Gson
- Minecraft platform baselines: Minestom, Paper API, and Velocity API

### Not Included

- Grounds-owned artifacts such as `plugin-agones`, `plugin-config`, `plugin-grounds-runtime`, or `grounds-minestom-runtime`; `grounds-minestom-platform` pins the ones a Minestom game runs with
- Quarkus dependencies or `io.quarkus.platform:quarkus-bom`
- Pulumi/npm dependencies
- Gradle plugin versions

### Version Policy

Only latest stable releases are pinned.

Versions containing `alpha`, `beta`, `rc`, `cr`, `milestone`, or `snapshot` are excluded by default. Matching is case-insensitive.

### Gradle Usage

```kotlin
dependencies {
    implementation(platform("gg.grounds:grounds-dependencies:0.1.0"))

    implementation("io.grpc:grpc-api")
    implementation("com.google.protobuf:protobuf-java")
}
```

## grounds-minestom-platform

One version set for a Minestom game and the platform layer it runs with. It pins the Grounds runtime, Minestom, the libraries games and plugins share, and the platform plugins (agones, chat, player, permissions), including their stage builds. Where it pins a module that `grounds-dependencies` pins too, the higher version applies.

```kotlin
dependencies {
    implementation(platform("gg.grounds:grounds-dependencies:<version>"))
    implementation(platform("gg.grounds:grounds-minestom-platform:<version>"))

    implementation("gg.grounds:grounds-minestom-runtime-runtime-core")
    implementation("net.minestom:minestom")
}
```

Only games and the platform layer import this platform. The runtime and the plugins it pins import `grounds-dependencies` alone: Gradle resolves a platform to the highest version in the graph, so a pinned module that imported this platform would move every game using it to its own platform version.

### Platform Layer

`./gradlew :layer:platformLayer` writes the platform layer to `layer/build/platform`: the platform plugins and everything they need that is not part of the base. The `Dockerfile` puts it under `/platform` of an image. Pull requests build that image as a check; it is not pushed to a registry yet.

| Owner | Modules | Runs from |
| --- | --- | --- |
| Base | Runtime, Minestom and everything they pull in, `library-gui`, `library-i18n`, `library-minigame-api`, `adventure-text-minimessage`, `jackson-module-kotlin` | The game's jar, at the versions of this platform |
| Layer | The platform plugins, their `-common` and `-api` modules, and what only they need (today Ktor, kotlinx-coroutines, kotlinx-io, kotlinx-serialization-core, ICU4J, and RE2/J) | `/platform` |
| Game | Everything else the game uses | The game's jar |

A game bundles the whole base and nothing from the layer, and is built against the same platform version as the layer it runs with. Then no class is on the classpath twice and the order of `<game>.jar:/platform/*` does not matter. A game that uses a module of the layer itself keeps it out of its jar. A plugin release that changes a base module needs a new game build as well.

Resolving the layer reads packages of private repositories, so it needs GitHub Packages credentials:

```sh
./gradlew -Pgithub.user=<user> -Pgithub.token=<token> :layer:platformLayer
```

## Publishing

Releases are managed by Release Please. A version tag publishes both platforms to GitHub Packages.
