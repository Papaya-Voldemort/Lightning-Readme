plugins {
    kotlin("jvm") version "2.4.0"
    application
    // 1. Add the official GraalVM Native Image plugin
    id("org.graalvm.buildtools.native") version "0.10.2"
}

group = "org.example"
version = "1.0" // Cleaned up snapshot for distribution

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("com.github.ajalt.mordant:mordant:3.0.2")
    implementation("org.jline:jline:3.26.0")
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

            // The fixed toolchain resolver:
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