package spring.academy.restful.hsqldb;

import java.io.Writer;
import java.util.function.Consumer;

/**
 * A writer that passes each complete line written to it to a consumer, such as a logger. A partial line is held back
 * until its line terminator arrives, or until the writer is flushed or closed. Carriage returns are dropped.
 */
final class LineLoggingWriter extends Writer {

	private final Consumer<String> lineConsumer;

	private final StringBuilder pendingLine = new StringBuilder();

	LineLoggingWriter(Consumer<String> lineConsumer) {
		this.lineConsumer = lineConsumer;
	}

	@Override
	public void write(char[] cbuf, int off, int len) {
		for (int i = off; i < off + len; i++) {
			char c = cbuf[i];
			if (c == '\n') {
				emitPendingLine();
			} else if (c != '\r') {
				pendingLine.append(c);
			}
		}
	}

	@Override
	public void flush() {
		if (!pendingLine.isEmpty()) {
			emitPendingLine();
		}
	}

	@Override
	public void close() {
		flush();
	}

	private void emitPendingLine() {
		lineConsumer.accept(pendingLine.toString());
		pendingLine.setLength(0);
	}
}
