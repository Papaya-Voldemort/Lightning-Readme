data class ProjectCommands(
    val install: String,
    val dev: String?,
    val start: String?,
    val build: String?,
    val test: String?
)

fun generateProjectCommands(
    packageManager: PackageManager,
    scripts: Set<String>
): ProjectCommands {
    return ProjectCommands(
        install = installCommand(packageManager),
        dev = scriptCommand(packageManager, "dev", scripts),
        start = scriptCommand(packageManager, "start", scripts),
        build = scriptCommand(packageManager, "build", scripts),
        test = scriptCommand(packageManager, "test", scripts)
    )
}

private fun installCommand(packageManager: PackageManager): String =
    when (packageManager) {
        PackageManager.BUN -> "bun install"
        PackageManager.DENO -> "deno install"
        PackageManager.PNPM -> "pnpm install"
        PackageManager.YARN -> "yarn install"
        PackageManager.NPM -> "npm install"
    }

private fun scriptCommand(
    packageManager: PackageManager,
    script: String,
    scripts: Set<String>
): String? {
    if (script !in scripts) {
        return null
    }

    return when (packageManager) {
        PackageManager.BUN ->
            if (script == "test") "bun test" else "bun run $script"

        PackageManager.DENO ->
            "deno task $script"

        PackageManager.PNPM ->
            "pnpm run $script"

        PackageManager.YARN ->
            "yarn $script"

        PackageManager.NPM ->
            if (script == "start" || script == "test") {
                "npm $script"
            } else {
                "npm run $script"
            }
    }
}

fun ProjectCommands.toMarkdown(): String {
    val sections = mutableListOf<String>()

    sections += """
        |### Installation
        |
        |```bash
        |$install
        |```
    """.trimMargin()

    dev?.let { command ->
        sections += commandSection("Development", command)
    }

    start?.let { command ->
        sections += commandSection("Start", command)
    }

    build?.let { command ->
        sections += commandSection("Build", command)
    }

    test?.let { command ->
        sections += commandSection("Testing", command)
    }

    return sections.joinToString("\n\n")
}

private fun commandSection(
    title: String,
    command: String
): String {
    return """
        |### $title
        |
        |```bash
        |$command
        |```
    """.trimMargin()
}