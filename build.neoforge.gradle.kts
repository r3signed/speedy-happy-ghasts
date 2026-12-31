plugins {
    id("net.neoforged.moddev")
}

neoForge {
    version = property("neoforge_version").toString()

    runs {
        register("client") { client() }
        register("server") { server() }
    }

    mods {
        register("speedy_happy_ghasts") { sourceSet(sourceSets["main"]) }
    }
}
