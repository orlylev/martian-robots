package com.martianrobots.simulation;

import com.martianrobots.command.Command;
import com.martianrobots.command.CommandRegistry;
import com.martianrobots.domain.Grid;
import com.martianrobots.domain.RobotState;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Core simulation orchestrator.
 * Executes a sequence of commands for a robot against a Mars Grid.
 */
public class MissionSimulator {

    private final SimulationEventListener listener;

    public MissionSimulator(SimulationEventListener listener) {
        this.listener = Objects.requireNonNull(listener, "SimulationEventListener cannot be null");
    }

    public MissionSimulator() {
        this(SimulationEventListener.NO_OP);
    }

    /**
     * Executes a list of commands on the initial robot state.
     * Execution halts immediately if the robot falls off the grid and becomes LOST.
     *
     * @param initial  The starting state of the robot
     * @param commands The sequence of commands to execute
     * @param grid     The Mars grid
     * @return The final state of the robot
     */
    public RobotState run(RobotState initial, List<Command> commands, Grid grid) {
        Objects.requireNonNull(initial, "Initial state cannot be null");
        Objects.requireNonNull(commands, "Commands cannot be null");
        Objects.requireNonNull(grid, "Grid cannot be null");

        RobotState current = initial;
        for (Command command : commands) {
            RobotState next = command.apply(current, grid);
            if (listener != SimulationEventListener.NO_OP) {
                if (next.isLost()) {
                    listener.onRobotLost(current.coordinate(), current.orientation());
                } else if (!next.coordinate().equals(current.coordinate())) {
                    listener.onRobotMoved(current.coordinate(), next.coordinate(), current.orientation());
                } else if (next.orientation() != current.orientation()) {
                    listener.onRobotRotated(current.coordinate(), current.orientation(), next.orientation());
                } else {
                    listener.onCommandIgnoredDueToScent(current.coordinate(), current.orientation(), 'F');
                }
            }
            current = next;
            if (current.isLost()) {
                break;
            }
        }
        listener.onRobotFinished(current);
        return current;
    }

    /**
     * Executes a raw instruction string (e.g. "RFRFRFRF") resolved through the command registry.
     */
    public RobotState run(RobotState initial, String instructions, CommandRegistry registry, Grid grid) {
        Objects.requireNonNull(instructions, "Instructions cannot be null");
        Objects.requireNonNull(registry, "CommandRegistry cannot be null");

        List<Command> commands = new ArrayList<>(instructions.length());
        for (int i = 0; i < instructions.length(); i++) {
            char code = instructions.charAt(i);
            Command cmd = registry.get(code)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown command instruction: '" + code + "'"));
            commands.add(cmd);
        }
        return run(initial, commands, grid);
    }
}
