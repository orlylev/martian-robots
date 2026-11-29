package com.martianrobots.simulation;

import com.martianrobots.domain.Coordinate;
import com.martianrobots.domain.Orientation;
import com.martianrobots.domain.RobotState;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;

/**
 * Native, zero-dependency logging listener utilizing Java 9+ System.Logger.
 * Routes diagnostic telemetry to stderr/log sinks, keeping stdout clean for spec outputs.
 */
public class LoggingSimulationListener implements SimulationEventListener {

    private static final Logger LOGGER = System.getLogger(LoggingSimulationListener.class.getName());

    @Override
    public void onRobotMoved(Coordinate from, Coordinate to, Orientation orientation) {
        LOGGER.log(Level.DEBUG, "Robot moved from {0} to {1} facing {2}", from, to, orientation);
    }

    @Override
    public void onRobotRotated(Coordinate at, Orientation from, Orientation to) {
        LOGGER.log(Level.DEBUG, "Robot rotated at {0} from {1} to {2}", at, from, to);
    }

    @Override
    public void onRobotLost(Coordinate lastCoordinate, Orientation orientation) {
        LOGGER.log(Level.WARNING, "Robot fell off the grid and was LOST at {0} facing {1}! Scent registered.",
                lastCoordinate, orientation);
    }

    @Override
    public void onCommandIgnoredDueToScent(Coordinate coordinate, Orientation orientation, char command) {
        LOGGER.log(Level.INFO, "Command ''{0}'' safely ignored: scent detected at {1} facing {2}",
                command, coordinate, orientation);
    }

    @Override
    public void onRobotFinished(RobotState finalState) {
        LOGGER.log(Level.INFO, "Robot finished execution: {0}", finalState.format());
    }
}
