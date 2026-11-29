package com.martianrobots.parser;

import com.martianrobots.command.CommandRegistry;
import com.martianrobots.domain.Coordinate;
import com.martianrobots.domain.Grid;
import com.martianrobots.domain.Orientation;
import com.martianrobots.domain.RobotState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InputParser Validation & Format Tests")
class InputParserTest {

    private Grid grid;
    private CommandRegistry registry;

    @BeforeEach
    void setUp() {
        grid = new Grid(5, 3);
        registry = CommandRegistry.withDefaults();
    }

    @Test
    @DisplayName("Parses valid grid line")
    void shouldParseValidGridLine() {
        Grid g = InputParser.parseGrid("  5   3  ", 1);
        assertEquals(5, g.maxX());
        assertEquals(3, g.maxY());
    }

    @ParameterizedTest(name = "Invalid grid line '{0}' should throw ValidationException")
    @ValueSource(strings = {
            "",
            "   ",
            "5",
            "5 3 2",
            "five three",
            "-1 5",
            "51 5",
            "5 51"
    })
    void shouldRejectInvalidGridLines(String line) {
        ValidationException ex = assertThrows(ValidationException.class, () -> InputParser.parseGrid(line, 1));
        assertEquals(1, ex.getLineNumber());
    }

    @Test
    @DisplayName("Parses valid robot position")
    void shouldParseValidPositionLine() {
        RobotState state = InputParser.parseInitialPosition("1 1 E", grid, 2);
        assertEquals(new Coordinate(1, 1), state.coordinate());
        assertEquals(Orientation.E, state.orientation());
        assertFalse(state.isLost());
    }

    @ParameterizedTest(name = "Invalid position line '{0}' should throw ValidationException")
    @ValueSource(strings = {
            "1 1",
            "1 1 E W",
            "1 one E",
            "6 3 E",   // out of bounds x > 5
            "5 4 N",   // out of bounds y > 3
            "-1 1 E",  // negative coord
            "1 1 X"    // invalid orientation
    })
    void shouldRejectInvalidPositionLines(String line) {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> InputParser.parseInitialPosition(line, grid, 2));
        assertEquals(2, ex.getLineNumber());
    }

    @Test
    @DisplayName("Accepts instruction string under 100 characters")
    void shouldAcceptValidInstructions() {
        String instructions = "RFRFRFRF";
        assertEquals(instructions, InputParser.validateInstructions(instructions, registry, 3));
    }

    @Test
    @DisplayName("Rejects instruction string equal to or exceeding 100 characters")
    void shouldRejectInstructionString100CharactersOrMore() {
        String longInstructions = "F".repeat(100);
        ValidationException ex = assertThrows(ValidationException.class,
                () -> InputParser.validateInstructions(longInstructions, registry, 3));
        assertTrue(ex.getMessage().contains("exceeds maximum allowed limit"));
    }

    @Test
    @DisplayName("Rejects instruction string containing unregistered characters")
    void shouldRejectInstructionWithUnknownCommand() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> InputParser.validateInstructions("RFRFXRF", registry, 3));
        assertTrue(ex.getMessage().contains("Unknown command instruction 'X'"));
    }
}
