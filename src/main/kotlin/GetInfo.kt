import java.io.File
import java.util.Locale

fun getGitConfig(key: String): String {
    return try {
        // Run the command: git config get user.name
        val process = ProcessBuilder("git", "config", "get", key).start()

        // Read the output text, trim off any extra newlines, and check if it's blank
        val output = process.inputStream.bufferedReader().readText().trim()

        output
    } catch (e: Exception) {
        ""
    }
}

fun getAuthor(): String {
    return getGitConfig("user.name").ifBlank { "Developer" }
}

fun getName(): String {
    val remoteURL = getGitConfig("remote.origin.url").ifBlank { "Lightning-readme" }
    val projectName = remoteURL
        .substringAfterLast("/")
        .substringBeforeLast(".git")

    return projectName
}

fun detectLanguages(): List<String> {
    val checks = listOf(
        "package.json" to "JavaScript",
        "Cargo.toml" to "Rust",
        "requirements.txt" to "Python",
        "go.mod" to "Go",
        "CMakeLists.txt" to "C++",
        "Gemfile" to "Ruby",
        "composer.json" to "PHP"
    )

    val found = checks.filter { (file, _) -> File(file).exists() }
        .map { (_, lang) -> lang }
        .toMutableList()

    if (File("build.gradle.kts").exists() || File("build.gradle").exists()) found.add("Kotlin/Java")
    if (File("App.swift").exists() || File("Package.swift").exists()) found.add("Swift")

    return found
}

fun getLanguageCsv(): String {
    return detectLanguages().joinToString(separator = ", ")
}

fun getLanguageBadges(): List<String> {
    val badgeTemplates = mapOf(
        "JavaScript" to "![JavaScript](https://img.shields.io/badge/JS%2FNode-F7DF1E?style=flat-square&logo=javascript&logoColor=black)",
        "Rust"       to "![Rust](https://img.shields.io/badge/Rust-000000?style=flat-square&logo=rust&logoColor=white)",
        "Python"     to "![Python](https://img.shields.io/badge/Python-3776AB?style=flat-square&logo=python&logoColor=white)",
        "Go"         to "![Go](https://img.shields.io/badge/Go-00ADD8?style=flat-square&logo=go&logoColor=white)",
        "C++"        to "![C%2B%2B](https://img.shields.io/badge/C%2B%2B-00599C?style=flat-square&logo=c%2B%2B&logoColor=white)",
        "Ruby"       to "![Ruby](https://img.shields.io/badge/Ruby-CC342D?style=flat-square&logo=ruby&logoColor=white)",
        "PHP"        to "![PHP](https://img.shields.io/badge/PHP-777BB4?style=flat-square&logo=php&logoColor=white)",
        "Kotlin/Java" to "![Kotlin/Java](https://img.shields.io/badge/Kotlin%2FJava-7F52FF?style=flat-square&logo=kotlin&logoColor=white)",
        "Swift"      to "![Swift](https://img.shields.io/badge/Swift-F05138?style=flat-square&logo=swift&logoColor=white)"
    )

    return detectLanguages().mapNotNull { badgeTemplates[it] }
}

fun getLicense(): String {
    val licenseFile = listOf("LICENSE", "LICENSE.md", "LICENSE.txt", "COPYING")
        .map { File(it) }
        .firstOrNull { it.exists() } ?: return "None"

    val content = licenseFile.readText().lowercase(Locale.ROOT)

    return when {
        content.contains("mit license") || content.contains("brennan ashton") -> "MIT"

        content.contains("apache license") && content.contains("version 2.0") -> "Apache-2.0"

        content.contains("gnu general public license") -> {
            if (content.contains("version 3")) "GPL-3.0"
            else if (content.contains("version 2")) "GPL-2.0"
            else "GPL"
        }

        content.contains("bsd 3-clause") || content.contains("redistribution and use in source and binary forms") -> "BSD-3-Clause"

        content.contains("mozilla public license") -> "MPL-2.0"

        content.contains("unlicense software") || content.contains("public domain") -> "Unlicense"

        else -> "Custom"
    }
}