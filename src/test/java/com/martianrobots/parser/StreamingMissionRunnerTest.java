package com.martianrobots.parser;

import com.martianrobots.command.CommandRegistry;
import com.martianrobots.simulation.SimulationEventListener;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StreamingMissionRunner Stream Processing Tests")
class StreamingMissionRunnerTest {

    @Test
    @DisplayName("Streams sequential robots and produces exact line output with blank lines interleaved")
    void shouldProcessStreamWithBlankLines() throws Exception {
        String input = """
                5 3
                1 1 E
                RFRFRFRF

                3 2 N
                FRRFLLFFRRFLL

                0 3 W
                LLFFFLFLFL
                """;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);

        StreamingMissionRunner runner = new StreamingMissionRunner();
        int processed = runner.run(new StringReader(input), ps);

        assertEquals(3, processed);
        String output = baos.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
        String expected = """
                1 1 E
                3 3 N LOST
                2 3 S
                """.trim();

        assertEquals(expected, output);
    }

    @Test
    @DisplayName("Throws ValidationException on mid-stream syntax error with line number")
    void shouldFailFastOnMidStreamInvalidInstruction() {
        String corruptInput = """
                5 3
                1 1 E
                RFRFRFRF
                3 2 N
                FRRFLLZFRRFLL
                """;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);

        StreamingMissionRunner runner = new StreamingMissionRunner();
        ValidationException ex = assertThrows(ValidationException.class,
                () -> runner.run(new StringReader(corruptInput), ps));

        assertEquals(5, ex.getLineNumber());
        assertTrue(ex.getMessage().contains("Unknown command instruction 'Z'"));
    }

    @Test
    @DisplayName("Throws ValidationException on invalid robot position with line number")
    void shouldFailFastOnMidStreamInvalidPosition() {
        String corruptInput = """
                5 3
                1 1 E
                RFRFRFRF
                6 3 N
                FRRFLLFF
                """;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);

        StreamingMissionRunner runner = new StreamingMissionRunner();
        ValidationException ex = assertThrows(ValidationException.class,
                () -> runner.run(new StringReader(corruptInput), ps));

        assertEquals(4, ex.getLineNumber());
        assertTrue(ex.getMessage().contains("outside grid bounds"));
    }
}
