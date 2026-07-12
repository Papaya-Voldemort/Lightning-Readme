import kotlin.test.Test
import kotlin.test.assertEquals

class InstallationCommandsTest {
    @Test
    fun `no arguments generate a README`() {
        assertEquals(Command.GENERATE, commandFor(emptyArray()))
    }

    @Test
    fun `lifecycle flags are recognized`() {
        assertEquals(Command.UPDATE, commandFor(arrayOf("--update")))
        assertEquals(Command.UNINSTALL, commandFor(arrayOf("--uninstall")))
        assertEquals(Command.HELP, commandFor(arrayOf("--help")))
    }

    @Test
    fun `unknown flags do not start generation`() {
        assertEquals(Command.UNKNOWN, commandFor(arrayOf("--unknown")))
    }

    @Test
    fun `release assets use the explicit latest tag`() {
        assertEquals(
            "https://github.com/Papaya-Voldemort/Lightning-Readme/releases/download/latest/readme-gen-macos",
            releaseDownloadUrl("readme-gen-macos")
        )
    }
}