plugins {
    id("com.github.johnrengelman.shadow") version "8.1.0"
    java
}

group = "com.localrs"
version = "1.0.1"
description = "LocalRS Launcher"

repositories {
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_19
    targetCompatibility = JavaVersion.VERSION_19
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "com.localrs.launcher.Loader"
    }
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
