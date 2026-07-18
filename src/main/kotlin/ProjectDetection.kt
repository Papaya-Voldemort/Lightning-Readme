import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

enum class PackageManager {
    BUN,
    DENO,
    PNPM,
    YARN,
    NPM
}

data class PackageJsonInfo(
    val packageManager: String?,
    val scripts: Set<String>
)

fun hasPackageJson(directory: File = File(".")): Boolean {
    return File(directory, "package.json").isFile
}

fun isJavaScriptProject(directory: File = File(".")): Boolean {
    return File(directory, "package.json").isFile ||
            File(directory, "deno.json").isFile ||
            File(directory, "deno.jsonc").isFile
}

fun detectPackageManager(directory: File = File(".")): PackageManager? {
    val lockfileManager = when {
        File(directory, "bun.lock").isFile -> PackageManager.BUN
        File(directory, "bun.lockb").isFile -> PackageManager.BUN
        File(directory, "deno.lock").isFile -> PackageManager.DENO
        File(directory, "pnpm-lock.yaml").isFile -> PackageManager.PNPM
        File(directory, "yarn.lock").isFile -> PackageManager.YARN
        File(directory, "npm-shrinkwrap.json").isFile -> PackageManager.NPM
        File(directory, "package-lock.json").isFile -> PackageManager.NPM
        else -> null
    }

    if (lockfileManager != null) {
        return lockfileManager
    }

    val declaredManager = readPackageJson(directory)
        ?.packageManager
        ?.substringBefore("@")
        ?.lowercase()

    return when (declaredManager) {
        "bun" -> PackageManager.BUN
        "deno" -> PackageManager.DENO
        "pnpm" -> PackageManager.PNPM
        "yarn" -> PackageManager.YARN
        "npm" -> PackageManager.NPM
        else -> null
    }
}

fun readPackageJson(directory: File = File(".")): PackageJsonInfo? {
    val file = File(directory, "package.json")

    if (!file.isFile) {
        return null
    }

    val root = try {
        Json.parseToJsonElement(file.readText()).jsonObject
    } catch (_: Exception) {
        return null
    }

    val packageManager = root["packageManager"]
        ?.jsonPrimitive
        ?.content

    val scripts = root["scripts"]
        ?.jsonObject
        ?.keys
        .orEmpty()

    return PackageJsonInfo(
        packageManager = packageManager,
        scripts = scripts
    )
}