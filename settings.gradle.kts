pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.2"
}

stonecutter {
    create(rootProject) {
        fun target(loader: String, script: String, vararg minecraft: String) = minecraft.forEach {
            version("$it-$loader", it).buildscript = "build.$script.gradle.kts"
        }

        target("fabric", "fabric-remap", "1.21.6", "1.21.9")
        target("fabric", "fabric", "26.1")
        target("neoforge", "neoforge", "1.21.8", "1.21.11", "26.1.2")
        vcsVersion = "26.1-fabric"
    }
}

rootProject.name = "speedy-happy-ghasts"
