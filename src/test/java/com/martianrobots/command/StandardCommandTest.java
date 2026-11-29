package com.martianrobots.command;

import com.martianrobots.domain.Coordinate;
import com.martianrobots.domain.Grid;
import com.martianrobots.domain.Orientation;
import com.martianrobots.domain.RobotState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StandardCommand Execution Tests")
class StandardCommandTest {

    private Grid grid;

    @BeforeEach
    void setUp() {
        grid = new Grid(5, 3);
    }

    @Test
    @DisplayName("LEFT command rotates orientation without changing position")
    void leftCommandShouldRotateOnly() {
        RobotState initial = RobotState.initial(new Coordinate(1, 1), Orientation.N);
        RobotState result = StandardCommand.LEFT.apply(initial, grid);

        assertEquals(new Coordinate(1, 1), result.coordinate());
        assertEquals(Orientation.W, result.orientation());
        assertFalse(result.isLost());
    }

    @Test
    @DisplayName("RIGHT command rotates orientation without changing position")
    void rightCommandShouldRotateOnly() {
        RobotState initial = RobotState.initial(new Coordinate(1, 1), Orientation.N);
        RobotState result = StandardCommand.RIGHT.apply(initial, grid);

        assertEquals(new Coordinate(1, 1), result.coordinate());
        assertEquals(Orientation.E, result.orientation());
        assertFalse(result.isLost());
    }

    @Test
    @DisplayName("FORWARD command within bounds moves robot 1 grid unit")
    void forwardWithinBoundsShouldMoveRobot() {
        RobotState initial = RobotState.initial(new Coordinate(1, 1), Orientation.E);
        RobotState result = StandardCommand.FORWARD.apply(initial, grid);

        assertEquals(new Coordinate(2, 1), result.coordinate());
        assertEquals(Orientation.E, result.orientation());
        assertFalse(result.isLost());
    }

    @Test
    @DisplayName("FORWARD command off grid marks robot LOST and drops scent at last valid coordinate")
    void forwardOffGridShouldMarkLostAndDropScent() {
        RobotState atEdge = RobotState.initial(new Coordinate(5, 3), Orientation.N);
        assertFalse(grid.hasScent(new Coordinate(5, 3)));

        RobotState result = StandardCommand.FORWARD.apply(atEdge, grid);

        assertTrue(result.isLost(), "Robot should be marked LOST");
        assertEquals(new Coordinate(5, 3), result.coordinate(), "Last valid coordinate should be preserved");
        assertEquals(Orientation.N, result.orientation());
        assertTrue(grid.hasScent(new Coordinate(5, 3)), "Scent must be recorded on grid at (5, 3)");
    }

    @Test
    @DisplayName("FORWARD command off grid on SCENTED coordinate is safely ignored")
    void forwardOffGridOnScentedCoordinateShouldBeIgnored() {
        Coordinate edgeCoord = new Coordinate(5, 3);
        grid.addScent(edgeCoord); // Pre-existing scent from earlier fallen robot

        RobotState robotAtScent = RobotState.initial(edgeCoord, Orientation.N);
        RobotState result = StandardCommand.FORWARD.apply(robotAtScent, grid);

        assertFalse(result.isLost(), "Robot must NOT fall off because coordinate is scented");
        assertEquals(edgeCoord, result.coordinate(), "Robot remains at current coordinate");
        assertEquals(Orientation.N, result.orientation(), "Orientation remains unchanged");
    }

    @Test
    @DisplayName("Commands sent to an already LOST robot must be ignored (no-op)")
    void commandsToLostRobotShouldBeNoOp() {
        RobotState lostRobot = new RobotState(new Coordinate(5, 3), Orientation.N, true);

        RobotState afterF = StandardCommand.FORWARD.apply(lostRobot, grid);
        RobotState afterL = StandardCommand.LEFT.apply(lostRobot, grid);
        RobotState afterR = StandardCommand.RIGHT.apply(lostRobot, grid);

        assertEquals(lostRobot, afterF);
        assertEquals(lostRobot, afterL);
        assertEquals(lostRobot, afterR);
    }
}
