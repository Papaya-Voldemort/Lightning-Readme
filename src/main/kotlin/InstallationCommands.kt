import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.absolutePathString
import kotlin.io.path.deleteIfExists

private const val repository = "Papaya-Voldemort/Lightning-Readme"
private const val binaryName = "readme-gen"

internal enum class Command {
    GENERATE,
    UPDATE,
    UNINSTALL,
    HELP,
    UNKNOWN
}

internal fun commandFor(arguments: Array<String>): Command = when (arguments.firstOrNull()) {
    null -> Command.GENERATE
    "--update" -> Command.UPDATE
    "--uninstall" -> Command.UNINSTALL
    "--help", "-h" -> Command.HELP
    else -> Command.UNKNOWN
}

internal fun printUsage() {
    println(
        """
        Usage: readme-gen [command]

        Commands:
          --update      Download and install the latest version
          --uninstall   Remove readme-gen from your PATH
          --help        Show this help message
        """.trimIndent()
    )
}

internal fun updateInstallation() {
    val executable = executablePath()
    val asset = releaseAssetName()
    val url = releaseDownloadUrl(asset)
    val temporary = Files.createTempFile("$binaryName-update-", asset.substringAfterLast('.'))

    try {
        println("Downloading the latest version...")
        runCommand(listOf("curl", "--fail", "--location", "--silent", "--show-error", url, "-o", temporary.absolutePathString()))
        makeExecutable(temporary)
        moveIntoPlace(temporary, executable)
        println("Successfully updated $binaryName.")
    } finally {
        temporary.deleteIfExists()
    }
}

internal fun releaseDownloadUrl(asset: String): String =
    "https://github.com/$repository/releases/download/latest/$asset"

internal fun uninstallInstallation() {
    val executable = executablePath()
    if (!Files.exists(executable)) {
        println("$binaryName is not installed at ${executable.absolutePathString()}.")
        return
    }

    if (Files.isWritable(executable) && Files.isWritable(executable.parent)) {
        Files.delete(executable)
    } else {
        runCommand(listOf("sudo", "rm", "--", executable.absolutePathString()))
    }
    println("Successfully uninstalled $binaryName.")
}

private fun executablePath(): Path {
    val runningCommand = ProcessHandle.current().info().command().orElse(null)
    val runningPath = runningCommand?.let { Paths.get(it).toAbsolutePath().normalize() }
    return if (runningPath != null && runningPath.fileName.toString().removeSuffix(".exe") == binaryName) {
        runningPath
    } else {
        Paths.get("/usr/local/bin/$binaryName").toAbsolutePath().normalize()
    }
}

private fun releaseAssetName(): String {
    val operatingSystem = System.getProperty("os.name").lowercase()
    val os = when {
        operatingSystem.contains("mac") || operatingSystem.contains("darwin") -> "macos"
        operatingSystem.contains("win") -> "windows"
        operatingSystem.contains("linux") -> "linux"
        else -> error("Unsupported operating system: ${System.getProperty("os.name")}")
    }
    return "$binaryName-$os${if (os == "windows") ".exe" else ""}"
}

private fun makeExecutable(file: Path) {
    try {
        Files.setPosixFilePermissions(file, setOf(
            java.nio.file.attribute.PosixFilePermission.OWNER_READ,
            java.nio.file.attribute.PosixFilePermission.OWNER_WRITE,
            java.nio.file.attribute.PosixFilePermission.OWNER_EXECUTE,
            java.nio.file.attribute.PosixFilePermission.GROUP_READ,
            java.nio.file.attribute.PosixFilePermission.GROUP_EXECUTE,
            java.nio.file.attribute.PosixFilePermission.OTHERS_READ,
            java.nio.file.attribute.PosixFilePermission.OTHERS_EXECUTE
        ))
    } catch (_: UnsupportedOperationException) {
        file.toFile().setExecutable(true)
    }
}

private fun moveIntoPlace(source: Path, destination: Path) {
    try {
        Files.move(source, destination, java.nio.file.StandardCopyOption.REPLACE_EXISTING)
    } catch (_: java.nio.file.AccessDeniedException) {
        runCommand(listOf("sudo", "mv", "--", source.absolutePathString(), destination.absolutePathString()))
    }
}

private fun runCommand(command: List<String>) {
    val exitCode = ProcessBuilder(command).inheritIO().start().waitFor()
    check(exitCode == 0) { "Command failed with exit code $exitCode: ${command.first()}" }
}