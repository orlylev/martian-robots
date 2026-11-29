package com.martianrobots.domain;

import java.util.Objects;

/**
 * Immutable snapshot of a robot's state on the grid.
 *
 * @param coordinate  Current 2D position
 * @param orientation Current heading (N, E, S, W)
 * @param isLost      True if the robot moved off the grid and fell
 */
public record RobotState(Coordinate coordinate, Orientation orientation, boolean isLost) {

    public RobotState {
        Objects.requireNonNull(coordinate, "Coordinate cannot be null");
        Objects.requireNonNull(orientation, "Orientation cannot be null");
    }

    public static RobotState initial(Coordinate coordinate, Orientation orientation) {
        return new RobotState(coordinate, orientation, false);
    }

    public RobotState withCoordinate(Coordinate newCoordinate) {
        return new RobotState(newCoordinate, this.orientation, this.isLost);
    }

    public RobotState withOrientation(Orientation newOrientation) {
        return new RobotState(this.coordinate, newOrientation, this.isLost);
    }

    public RobotState asLost() {
        return new RobotState(this.coordinate, this.orientation, true);
    }

    /**
     * Formats the robot state according to the official specification output.
     * e.g., "1 1 E" or "3 3 N LOST"
     */
    public String format() {
        return coordinate.x() + " " + coordinate.y() + " " + orientation.name() + (isLost ? " LOST" : "");
    }
}
