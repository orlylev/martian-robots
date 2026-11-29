package com.martianrobots.simulation;

import com.martianrobots.domain.Coordinate;
import com.martianrobots.domain.Orientation;
import com.martianrobots.domain.RobotState;

/**
 * Observability & Telemetry hook interface for simulation events.
 * Decouples the simulation engine from logging, metric collectors (Micrometer),
 * and event streaming (NATS/Kafka) in a production environment.
 */
public interface SimulationEventListener {

    /**
     * Default no-op listener instance for zero-overhead testing and production defaults.
     */
    SimulationEventListener NO_OP = new SimulationEventListener() {};

    default void onRobotMoved(Coordinate from, Coordinate to, Orientation orientation) {}

    default void onRobotRotated(Coordinate at, Orientation from, Orientation to) {}

    default void onRobotLost(Coordinate lastCoordinate, Orientation orientation) {}

    default void onCommandIgnoredDueToScent(Coordinate coordinate, Orientation orientation, char command) {}

    default void onRobotFinished(RobotState finalState) {}
}
