plugins {
    id("com.github.johnrengelman.shadow") version "8.1.0"
    java
    application
}

group = "com.localrs"
version = "1.0.1"
description = "LocalRS Client"

sourceSets.main {
    java.srcDir("../common/src/main/java")
}

application {
    mainClass.set("com.rs.Loader")
}

project.setProperty("mainClassName", "com.rs.Loader")

repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {

}

tasks {
    java {
        sourceCompatibility = JavaVersion.VERSION_19
        targetCompatibility = JavaVersion.VERSION_19
    }

    withType<JavaCompile> {
        options.encoding = "UTF-8"
    }

    jar {
        manifest {
            attributes(mutableMapOf("Main-Class" to "com.rs.Loader"))
        }
    }

}

tasks {
	build {
		dependsOn(shadowJar)
	}
}

val chatCameraControlsTest by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.rs.jagex.ChatCameraControlsTest")
}

val cameraZoomControlsTest by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.rs.jagex.CameraZoomControlsTest")
}

val shiftClickDropTest by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.rs.jagex.ShiftClickDropTest")
}

val clientPreferencesTest by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.rs.jagex.ClientPreferencesTest")
}

val escapeShortcutTest by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.rs.jagex.EscapeShortcutTest")
}

val windowStateTest by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.rs.WindowStateTest")
}

val characterDeletionTest by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.rs.jagex.CharacterDeletionTest")
}

val runtimePropertiesTest by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.rs.RuntimePropertiesTest")
}

tasks.test {
    dependsOn(runtimePropertiesTest)
    dependsOn(chatCameraControlsTest, cameraZoomControlsTest, shiftClickDropTest, clientPreferencesTest, escapeShortcutTest, windowStateTest, characterDeletionTest)
}
