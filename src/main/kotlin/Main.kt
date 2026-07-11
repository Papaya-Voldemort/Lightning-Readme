import java.io.File

fun main() {
    val projectName = SmartInput.prompt("> Enter Project Name: ", getName())
    val description = SmartInput.prompt("> Enter Description: ", "A fast markdown layout generator.")
    val author      = SmartInput.prompt("> Enter Author Name: ", getAuthor())
    val license     = SmartInput.prompt("> Enter License: ", getLicense())
    val languages = getLanguageCsv()

    println("\n--- Configuration Locked ---")
    println("Project:     $projectName")
    println("Description: $description")
    println("Author:      $author")
    println("License:     $license")
    println("Languages:   $languages")

    val confirm = SmartInput.prompt("> Does that look right? (Y/s)", "Yes")
    if (confirm != "Yes") {
        println("Restart CLI to enter new project info")
        return
    }

    println("Writing your README now...")

    val README_LAYOUT = """
    |# $projectName
    |${getLanguageBadges().joinToString(separator = " ")}
    |
    |$description
    |
    |## Project Info
    |
    |* **Author:** $author
    |* **License:** $license
    |* **Languages:** $languages
    |
    |## Getting Started
    |
    |A quick guide to get your local copy up and running.
    |
    |### Installation
    |
    |```bash
    |git clone ${getGitConfig("remote.origin.url")}
    |```
    |
    |---
    |*Configuration locked and generated automatically.*
""".trimMargin()

    println("README PREVIEW:\n")
    println(README_LAYOUT)
    println("\n")
    val confirmWrite = SmartInput.prompt("> Would you like to write this to README.md? (Y/s)", "Yes")
    if (confirmWrite != "Yes") {
        println("Restart CLI to enter new project info")
        return
    }

    val file = File("README.md")
    file.writeText(README_LAYOUT)
}