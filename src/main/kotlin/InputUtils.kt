import org.jline.reader.LineReader
import org.jline.reader.LineReaderBuilder
import org.jline.terminal.TerminalBuilder
import org.jline.utils.AttributedString
import org.jline.utils.AttributedStringBuilder
import org.jline.utils.AttributedStyle

class PhantomHighlighter(private var placeholder: String) : org.jline.reader.impl.DefaultHighlighter() {
    fun updatePlaceholder(newHint: String) {
        this.placeholder = newHint
    }

    override fun highlight(reader: LineReader, buffer: String): AttributedString {
        if (buffer.isEmpty()) {
            val darkGrayStyle = AttributedStyle.DEFAULT.foreground(242)
            return AttributedString(placeholder, darkGrayStyle)
        }

        return AttributedString(buffer, AttributedStyle.DEFAULT)
    }
}

object SmartInput {
    private val terminal = TerminalBuilder.terminal()
    private val highlighter = PhantomHighlighter("")

    val reader: LineReader = LineReaderBuilder.builder()
        .terminal(terminal)
        .highlighter(highlighter)
        .build()

    fun prompt(message: String, defaultValue: String): String {
        highlighter.updatePlaceholder(defaultValue)

        val input = reader.readLine(message, null, "")

        val finalResult = input.ifBlank { defaultValue }

        val builder = AttributedStringBuilder()
        builder.append(message)

        val blueStyle = AttributedStyle.DEFAULT.foreground(AttributedStyle.BLUE)
        builder.append(finalResult, blueStyle) // Applies blue strictly to the answer text

        terminal.writer().print("\u001b[1A\r\u001b[K")
        terminal.writer().println(builder.toAnsi(terminal))
        terminal.flush()

        return finalResult
    }
}
