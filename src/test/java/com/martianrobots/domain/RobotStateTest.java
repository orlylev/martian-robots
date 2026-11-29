package com.martianrobots.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RobotState Value Record Tests")
class RobotStateTest {

    @Test
    @DisplayName("Should initialize active robot state and format correctly")
    void shouldFormatActiveRobotCorrectly() {
        RobotState state = RobotState.initial(new Coordinate(1, 1), Orientation.E);
        assertFalse(state.isLost());
        assertEquals("1 1 E", state.format());
    }

    @Test
    @DisplayName("Should format lost robot correctly with LOST suffix")
    void shouldFormatLostRobotCorrectly() {
        RobotState state = new RobotState(new Coordinate(3, 3), Orientation.N, true);
        assertTrue(state.isLost());
        assertEquals("3 3 N LOST", state.format());
    }

    @Test
    @DisplayName("State transitions should return new instances maintaining immutability")
    void shouldMaintainImmutabilityOnTransitions() {
        RobotState initial = RobotState.initial(new Coordinate(2, 2), Orientation.N);
        RobotState moved = initial.withCoordinate(new Coordinate(2, 3));
        RobotState rotated = moved.withOrientation(Orientation.W);
        RobotState lost = rotated.asLost();

        assertEquals(new Coordinate(2, 2), initial.coordinate());
        assertEquals(Orientation.N, initial.orientation());
        assertFalse(initial.isLost());

        assertEquals(new Coordinate(2, 3), moved.coordinate());
        assertEquals(Orientation.W, rotated.orientation());
        assertTrue(lost.isLost());
    }
}
