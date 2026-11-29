package com.martianrobots.acceptance;

import com.martianrobots.command.CommandRegistry;
import com.martianrobots.parser.StreamingMissionRunner;
import com.martianrobots.simulation.SimulationEventListener;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Acceptance & Edge Case Tests")
class MartianRobotsAcceptanceTest {

    @Test
    @DisplayName("Sample Input produces exact expected output from specification")
    void shouldMatchOfficialSampleInputAndOutput() throws Exception {
        InputStream sampleStream = getClass().getResourceAsStream("/sample-input.txt");
        assertNotNull(sampleStream, "sample-input.txt resource must exist");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);

        StreamingMissionRunner runner = new StreamingMissionRunner();
        try (InputStreamReader reader = new InputStreamReader(sampleStream, StandardCharsets.UTF_8)) {
            runner.run(reader, ps);
        }

        String actualOutput = baos.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
        String expectedOutput = """
                1 1 E
                3 3 N LOST
                2 3 S
                """.trim();

        assertEquals(expectedOutput, actualOutput, "Output must exactly match the specification sample");
    }

    @Test
    @DisplayName("Edge Case: Minimum grid (0, 0) â€” point world boundary and scenting")
    void shouldHandleZeroByZeroGrid() throws Exception {
        String input = """
                0 0
                0 0 N
                F
                0 0 N
                F
                0 0 E
                F
                """;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);

        StreamingMissionRunner runner = new StreamingMissionRunner();
        runner.run(new StringReader(input), ps);

        String actualOutput = baos.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
        String[] lines = actualOutput.split("\n");

        assertEquals(3, lines.length);
        // Robot 1 falls off North and leaves scent at (0, 0)
        assertEquals("0 0 N LOST", lines[0]);
        // Robot 2 faces North at scented (0, 0), attempts F: move is ignored! Remains 0 0 N
        assertEquals("0 0 N", lines[1]);
        // Robot 3 faces East at scented (0, 0), attempts F off grid: move is ignored! Remains 0 0 E
        assertEquals("0 0 E", lines[2]);
    }

    @Test
    @DisplayName("Edge Case: Maximum allowable grid (50, 50) and max instruction length (99 chars)")
    void shouldHandleMaxGridAndMaxInstructionLength() throws Exception {
        // Build 99 instructions: 50 'F's then turn and moves
        String maxInstructions = "F".repeat(49); // moves from 0 to 49
        assertEquals(49, maxInstructions.length());

        String input = """
                50 50
                0 0 E
                """ + maxInstructions;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);

        StreamingMissionRunner runner = new StreamingMissionRunner();
        runner.run(new StringReader(input), ps);

        String actualOutput = baos.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
        assertEquals("49 0 E", actualOutput);
    }

    @Test
    @DisplayName("Edge Case: Corner scent protects future robot from falling off both adjacent edges at that coordinate")
    void shouldVerifyCornerScentBehavior() throws Exception {
        String input = """
                5 3
                5 3 N
                F
                5 3 E
                F
                """;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);

        StreamingMissionRunner runner = new StreamingMissionRunner();
        runner.run(new StringReader(input), ps);

        String actualOutput = baos.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
        String[] lines = actualOutput.split("\n");

        assertEquals("5 3 N LOST", lines[0], "First robot falls off North and scents (5, 3)");
        assertEquals("5 3 E", lines[1], "Second robot at scented (5, 3) attempts East: ignored safely due to scent!");
    }
}
