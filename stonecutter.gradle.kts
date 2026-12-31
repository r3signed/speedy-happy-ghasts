plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom") version "1.20.2" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.20.2" apply false
    id("net.neoforged.moddev") version "2.0.152" apply false
}

stonecutter active "26.1-fabric"

stonecutter parameters {
    replacements {
        string(current.parsed < "1.21.11") {
            replace("Identifier", "ResourceLocation")
            replace("animal.happyghast.HappyGhast", "animal.HappyGhast")
        }
    }
}

// Shared by every version and loader
subprojects {
    apply(plugin = "java")

    val loader = name.substringAfterLast("-")
    val javaVersion = property("java_version").toString().toInt()

    group = property("maven_group").toString()
    version = "${property("mod_version")}+mc${name.substringBeforeLast("-")}-$loader"

    extensions.configure<BasePluginExtension> { archivesName = rootProject.name }

    extensions.configure<SourceSetContainer> {
        named("main") {
            java.srcDir(rootProject.file("src/$loader/java"))
            resources.srcDir(rootProject.file("src/$loader/resources"))
        }
    }

    tasks.withType<JavaCompile>().configureEach { options.release = javaVersion }

    tasks.named<ProcessResources>("processResources") {
        val values = mapOf(
            "version" to project.version,
            "mc" to project.property("mc_range"),
            "java" to javaVersion,
        )
        inputs.properties(values)
        filesMatching(listOf("fabric.mod.json", "META-INF/neoforge.mods.toml", "*.mixins.json")) { expand(values) }
    }

    tasks.named<Jar>("jar") {
        from(rootProject.file("LICENSE")) { rename { "${it}_${rootProject.name}" } }
    }
}
