package spring.academy.restful.hsqldb;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class LineLoggingWriterTests {

        private final List<String> lines = new ArrayList<>();

        private final LineLoggingWriter writer = new LineLoggingWriter(lines::add);

        @Test
        void emitsEachCompleteLine() throws IOException {
                writer.write("first\nsecond\n");

                assertThat(lines).containsExactly("first", "second");
        }

        @Test
        void holdsAPartialLineUntilItsTerminatorArrives() throws IOException {
                writer.write("par");
                assertThat(lines).isEmpty();

                writer.write("tial\n");
                assertThat(lines).containsExactly("partial");
        }

        @Test
        void dropsCarriageReturns() throws IOException {
                writer.write("windows line\r\n");

                assertThat(lines).containsExactly("windows line");
        }

        @Test
        void flushEmitsThePendingLine() throws IOException {
                writer.write("no terminator");
                writer.flush();

                assertThat(lines).containsExactly("no terminator");
        }

        @Test
        void flushWithNothingPendingEmitsNothing() {
                writer.flush();

                assertThat(lines).isEmpty();
        }

        @Test
        void closeEmitsThePendingLine() throws IOException {
                writer.write("closing");
                writer.close();

                assertThat(lines).containsExactly("closing");
        }
}
