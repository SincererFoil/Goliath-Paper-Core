plugins {
    id("java-library")
    id("xyz.jpenilla.run-paper") version "3.1.0"
    id("com.gradleup.shadow") version "9.2.0"
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.dmulloy2.net/repository/public/")
    maven("https://repo.codemc.io/repository/maven-releases/")
    maven("https://repo.helpch.at/releases")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")

    compileOnly("me.clip:placeholderapi:2.11.7")

    implementation(platform("org.mongodb:mongodb-driver-bom:5.8.0"))
    implementation("org.mongodb:mongodb-driver-sync")
    implementation("redis.clients:jedis:5.2.0")
    implementation("org.spongepowered:configurate-yaml:4.2.0")

    compileOnly("com.github.retrooper:packetevents-spigot:2.14.0")

    implementation("com.zaxxer:HikariCP:5.1.0")
    implementation("com.mysql:mysql-connector-j:9.3.0")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks {
    processResources {
        val props = mapOf("version" to version)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    shadowJar {
        archiveClassifier.set("")
        mergeServiceFiles()
    }

    jar {
        enabled = false
    }

    build {
        dependsOn(shadowJar)
        finalizedBy("uploadJar")
    }

    register<Exec>("uploadJar") {
        dependsOn(shadowJar)

        commandLine(
            "scp",
            "${layout.buildDirectory.get()}/libs/goliath-paper-core-1.0.jar",
            "server@100.110.64.59:/data/download/goliath-paper-core-1.0.jar"
        )
    }

    runServer {
        minecraftVersion("26.3")
        jvmArgs("-Xms2G", "-Xmx2G")
    }
}