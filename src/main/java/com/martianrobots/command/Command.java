package com.martianrobots.command;

import com.martianrobots.domain.Grid;
import com.martianrobots.domain.RobotState;

/**
 * Functional interface modeling a discrete state transition:
 * (CurrentState, World) -> NextState
 *
 * Enables Open-Closed Principle (OCP): new commands can be registered
 * without modifying existing robot or simulation classes.
 */
@FunctionalInterface
public interface Command {

    /**
     * Executes the command transition on the given robot state against the grid.
     *
     * @param current The current robot state
     * @param grid    The Mars grid
     * @return The updated robot state
     */
    RobotState apply(RobotState current, Grid grid);
}
