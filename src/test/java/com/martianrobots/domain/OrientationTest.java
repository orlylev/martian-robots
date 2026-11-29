package com.martianrobots.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Orientation Enum and Rotation Tests")
class OrientationTest {

    @ParameterizedTest(name = "{0} turned Left should face {1}")
    @CsvSource({
            "N, W",
            "W, S",
            "S, E",
            "E, N"
    })
    void shouldTurnLeftCorrectly(Orientation initial, Orientation expected) {
        assertEquals(expected, initial.turnLeft());
    }

    @ParameterizedTest(name = "{0} turned Right should face {1}")
    @CsvSource({
            "N, E",
            "E, S",
            "S, W",
            "W, N"
    })
    void shouldTurnRightCorrectly(Orientation initial, Orientation expected) {
        assertEquals(expected, initial.turnRight());
    }

    @Test
    @DisplayName("Four consecutive 90 degree turns should complete a full 360 circle")
    void fourTurnsShouldReturnToOriginalOrientation() {
        for (Orientation o : Orientation.values()) {
            assertEquals(o, o.turnLeft().turnLeft().turnLeft().turnLeft());
            assertEquals(o, o.turnRight().turnRight().turnRight().turnRight());
        }
    }

    @ParameterizedTest(name = "{0} has delta dx={1}, dy={2}")
    @CsvSource({
            "N, 0, 1",
            "S, 0, -1",
            "E, 1, 0",
            "W, -1, 0"
    })
    void shouldHaveCorrectVectorDeltas(Orientation orientation, int expectedDx, int expectedDy) {
        assertEquals(expectedDx, orientation.dx());
        assertEquals(expectedDy, orientation.dy());
    }
}
