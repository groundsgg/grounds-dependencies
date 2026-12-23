plugins { `java-library` }

// What every game bundles itself: the runtime, Minestom and the libraries games and plugins
// both compile against. The layer leaves all of it out, so each class is on the classpath once
// and the game's copy is the only one.
val base = configurations.register("base")

// The same base, resolved to the versions it gets next to the plugins.
val baseClasspath =
    configurations.register("baseClasspath") {
        extendsFrom(base.get())
        shouldResolveConsistentlyWith(configurations.runtimeClasspath.get())
        attributes.addAllLater(configurations.runtimeClasspath.get().attributes)
    }

configurations.runtimeClasspath { extendsFrom(base.get()) }

dependencies {
    base(platform(project(":grounds-minestom-platform")))
    base("gg.grounds:grounds-minestom-runtime-runtime-core")
    base("gg.grounds:grounds-minestom-runtime-runtime-world")
    base("gg.grounds:grounds-minestom-runtime-runtime-match")
    base("gg.grounds:library-gui")
    base("gg.grounds:library-i18n")
    base("gg.grounds:library-minigame-api-minestom")
    base("net.kyori:adventure-text-minimessage")
    base("tools.jackson.module:jackson-module-kotlin")

    runtimeOnly("gg.grounds:plugin-agones-minestom")
    runtimeOnly("gg.grounds:plugin-chat-minestom")
    runtimeOnly("gg.grounds:plugin-player-minestom")
    runtimeOnly("gg.grounds:plugin-permissions-minestom")
}

tasks.register<Sync>("platformLayer") {
    group = "build"
    description = "Collects the platform plugins and what only they need into build/platform."
    from(configurations.runtimeClasspath.get() - baseClasspath.get())
    into(layout.buildDirectory.dir("platform"))
}
