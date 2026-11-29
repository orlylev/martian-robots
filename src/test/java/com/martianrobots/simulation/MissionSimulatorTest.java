package com.martianrobots.simulation;

import com.martianrobots.command.CommandRegistry;
import com.martianrobots.domain.Coordinate;
import com.martianrobots.domain.Grid;
import com.martianrobots.domain.Orientation;
import com.martianrobots.domain.RobotState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MissionSimulator Orchestration Tests")
class MissionSimulatorTest {

    private Grid grid;
    private CommandRegistry registry;

    @BeforeEach
    void setUp() {
        grid = new Grid(5, 3);
        registry = CommandRegistry.withDefaults();
    }

    @Test
    @DisplayName("Executes clean movement sequence without loss (Robot 1 from sample: 1 1 E, RFRFRFRF -> 1 1 E)")
    void shouldExecuteSampleRobot1Successfully() {
        MissionSimulator simulator = new MissionSimulator();
        RobotState initial = RobotState.initial(new Coordinate(1, 1), Orientation.E);

        RobotState finalState = simulator.run(initial, "RFRFRFRF", registry, grid);

        assertEquals("1 1 E", finalState.format());
        assertFalse(finalState.isLost());
        assertEquals(new Coordinate(1, 1), finalState.coordinate());
        assertEquals(Orientation.E, finalState.orientation());
    }

    @Test
    @DisplayName("Executes loss sequence and drops scent (Robot 2 from sample: 3 2 N, FRRFLLFFRRFLL -> 3 3 N LOST)")
    void shouldExecuteSampleRobot2AndDropScent() {
        MissionSimulator simulator = new MissionSimulator();
        RobotState initial = RobotState.initial(new Coordinate(3, 2), Orientation.N);

        RobotState finalState = simulator.run(initial, "FRRFLLFFRRFLL", registry, grid);

        assertEquals("3 3 N LOST", finalState.format());
        assertTrue(finalState.isLost());
        assertEquals(new Coordinate(3, 3), finalState.coordinate());
        assertTrue(grid.hasScent(new Coordinate(3, 3)), "Grid must have scent at (3, 3)");
    }

    @Test
    @DisplayName("Executes sequence utilizing scent from earlier robot (Robot 3 from sample: 0 3 W -> 2 3 S)")
    void shouldExecuteSampleRobot3UsingPriorScent() {
        // First drop scent at (3, 3) like Robot 2 did
        grid.addScent(new Coordinate(3, 3));

        MissionSimulator simulator = new MissionSimulator();
        RobotState initial = RobotState.initial(new Coordinate(0, 3), Orientation.W);

        RobotState finalState = simulator.run(initial, "LLFFFLFLFL", registry, grid);

        assertEquals("2 3 S", finalState.format());
        assertFalse(finalState.isLost());
    }

    @Test
    @DisplayName("Fires telemetry events on SimulationEventListener during execution")
    void shouldInvokeTelemetryListenerEvents() {
        AtomicInteger moveCount = new AtomicInteger(0);
        AtomicBoolean robotFinished = new AtomicBoolean(false);

        SimulationEventListener spyListener = new SimulationEventListener() {
            @Override
            public void onRobotMoved(Coordinate from, Coordinate to, Orientation orientation) {
                moveCount.incrementAndGet();
            }

            @Override
            public void onRobotFinished(RobotState finalState) {
                robotFinished.set(true);
            }
        };

        MissionSimulator simulator = new MissionSimulator(spyListener);
        RobotState initial = RobotState.initial(new Coordinate(1, 1), Orientation.E);
        simulator.run(initial, "RFRFRFRF", registry, grid);

        assertEquals(4, moveCount.get(), "Four forward moves in square");
        assertTrue(robotFinished.get(), "Finish event must be fired");
    }
}
