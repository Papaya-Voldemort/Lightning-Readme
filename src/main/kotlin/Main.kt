import java.io.File

fun main(args: Array<String>) {
    when (commandFor(args)) {
        Command.UPDATE -> updateInstallation()
        Command.UNINSTALL -> uninstallInstallation()
        Command.HELP -> printUsage()
        Command.UNKNOWN -> {
            println("Unknown command: ${args.first()}")
            printUsage()
        }
        Command.GENERATE -> generateReadme()
    }
}

private fun generateReadme() {
    val packageJson = readPackageJson()
    val packageManager = detectPackageManager()

    val projectCommands = if (
        packageJson != null &&
        packageManager != null
    ) {
        generateProjectCommands(
            packageManager = packageManager,
            scripts = packageJson.scripts
        )
    } else {
        null
    }

    val projectName = SmartInput.prompt("> Enter Project Name: ", getName())
    val description = SmartInput.prompt("> Enter Description: ", "A fast markdown layout generator.")
    val author      = SmartInput.prompt("> Enter Author Name: ", getAuthor())
    val license     = SmartInput.prompt("> Enter License: ", getLicense())
    val event       = SmartInput.prompt("> Is this for any event?", "None")
    val languages = getLanguageCsv()
    val eventMarkdown = if (event.trim().equals("None", ignoreCase = true) || event.isBlank()) {
        ""
    } else {
        "* **Made for:** $event\n"
    }

    println("\n--- Configuration Locked ---")
    println("Project:     $projectName")
    println("Description: $description")
    println("Author:      $author")
    println("License:     $license")
    println("Languages:   $languages")
    if (!event.trim().equals("None", ignoreCase = true) && event.isNotBlank()) {
        println("Made for:    $event")
    }

    val confirm = SmartInput.prompt("> Does that look right? (Y/n)", "Y")
    if (confirm.trim().lowercase() !in listOf("y", "yes", "")) {
        println("Cancelled. Restart CLI to enter new project info.")
        return
    }

    println("Writing your README now...")

    val gettingStartedMarkdown = projectCommands
        ?.toMarkdown()
        ?: """
        |### Installation
        |
        |```bash
        |git clone ${getGitConfig("remote.origin.url")}
        |```
    """.trimMargin()

    val README_LAYOUT = """
    |# $projectName
    |${getLanguageBadges().joinToString(separator = " ")}
    |
    |$description
    |
    |## Project Info
    |
    |* **Author:** $author
    |$eventMarkdown|* **License:** $license
    |* **Languages:** $languages
    |
    |## Getting Started
    |
    |A quick guide to get your local copy up and running.
    |
    |$gettingStartedMarkdown
    |
    |---
    |*Configuration locked and generated automatically.*
""".trimMargin()

    println("README PREVIEW:\n")
    println(README_LAYOUT)
    println("\n")

    val file = File("README.md")
    if (file.exists()) {
        println("WARNING: A README.md already exists in this directory and will be overwritten.")
    }

    val confirmWrite = SmartInput.prompt("> Would you like to write this to README.md? (Y/n)", "Y")
    if (confirmWrite.trim().lowercase() !in listOf("y", "yes", "")) {
        println("File write cancelled.")
        return
    }

    file.writeText(README_LAYOUT)
    println("🎉 README.md successfully created!")
}
