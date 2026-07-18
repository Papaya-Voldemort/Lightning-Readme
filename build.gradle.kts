plugins {
    kotlin("jvm") version "2.4.0"
    kotlin("plugin.serialization") version "2.4.0"
    application
    id("org.graalvm.buildtools.native") version "0.10.2"
}


group = "org.example"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("com.github.ajalt.mordant:mordant:3.0.2")
    implementation("org.jline:jline:3.26.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("MainKt")
}

graalvmNative {
    binaries {
        named("main") {
            imageName.set("readme-gen")
            mainClass.set("MainKt")
            javaLauncher.set(javaToolchains.launcherFor(extensions.getByType<JavaPluginExtension>().toolchain))
            jvmArgs.add("--enable-native-access=ALL-UNNAMED")
            buildArgs.add("-O4")
            buildArgs.add("--no-fallback")
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}