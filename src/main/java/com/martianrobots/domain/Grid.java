package com.martianrobots.domain;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents the rectangular bounded surface of Mars.
 * Lower-left is bounded at (0, 0) and upper-right is bounded at (maxX, maxY).
 * Manages spatial boundary validation and the scent registry for fallen robots.
 */
public class Grid {
    public static final int MAX_PERMITTED_COORDINATE = 50;

    private final int maxX;
    private final int maxY;
    private final Set<Coordinate> scents;

    /**
     * Creates a new Mars Grid.
     *
     * @param maxX The maximum x coordinate (between 0 and 50)
     * @param maxY The maximum y coordinate (between 0 and 50)
     * @throws IllegalArgumentException if bounds are negative or exceed 50
     */
    public Grid(int maxX, int maxY) {
        if (maxX < 0 || maxX > MAX_PERMITTED_COORDINATE) {
            throw new IllegalArgumentException(
                    "Grid maxX must be between 0 and " + MAX_PERMITTED_COORDINATE + ", but received: " + maxX);
        }
        if (maxY < 0 || maxY > MAX_PERMITTED_COORDINATE) {
            throw new IllegalArgumentException(
                    "Grid maxY must be between 0 and " + MAX_PERMITTED_COORDINATE + ", but received: " + maxY);
        }
        this.maxX = maxX;
        this.maxY = maxY;
        this.scents = new HashSet<>();
    }

    public int maxX() {
        return maxX;
    }

    public int maxY() {
        return maxY;
    }

    /**
     * Checks if a coordinate is strictly within the grid boundaries.
     */
    public boolean isWithinBounds(Coordinate coordinate) {
        Objects.requireNonNull(coordinate, "Coordinate cannot be null");
        return coordinate.x() >= 0 && coordinate.x() <= maxX
                && coordinate.y() >= 0 && coordinate.y() <= maxY;
    }

    /**
     * Checks if a coordinate contains a scent left by a previously lost robot.
     */
    public boolean hasScent(Coordinate coordinate) {
        Objects.requireNonNull(coordinate, "Coordinate cannot be null");
        return scents.contains(coordinate);
    }

    /**
     * Registers a scent at the specified coordinate.
     */
    public void addScent(Coordinate coordinate) {
        Objects.requireNonNull(coordinate, "Coordinate cannot be null");
        scents.add(coordinate);
    }

    /**
     * Movement outcome status evaluated against grid boundaries and scent state.
     */
    public enum MoveResultType {
        MOVED,
        IGNORED_DUE_TO_SCENT,
        LOST
    }

    /**
     * Immutable outcome of a movement attempt on the Mars Grid.
     */
    public record MoveResult(Coordinate coordinate, MoveResultType type) {
        public boolean isLost() {
            return type == MoveResultType.LOST;
        }

        public boolean isIgnored() {
            return type == MoveResultType.IGNORED_DUE_TO_SCENT;
        }
    }

    /**
     * Evaluates a movement attempt from an origin coordinate towards a target coordinate according to Mars rules:
     * 1. If target is within bounds: moves to target (MOVED).
     * 2. If target is outside bounds and origin has a scent: move is safely ignored (IGNORED_DUE_TO_SCENT).
     * 3. If target is outside bounds and origin has no scent: drops a scent at origin, robot becomes LOST.
     */
    public MoveResult attemptMove(Coordinate from, Coordinate target) {
        Objects.requireNonNull(from, "Origin coordinate cannot be null");
        Objects.requireNonNull(target, "Target coordinate cannot be null");

        if (isWithinBounds(target)) {
            return new MoveResult(target, MoveResultType.MOVED);
        }
        if (hasScent(from)) {
            return new MoveResult(from, MoveResultType.IGNORED_DUE_TO_SCENT);
        }
        addScent(from);
        return new MoveResult(from, MoveResultType.LOST);
    }

    /**
     * Evaluates a 1-step movement from an origin coordinate in the given orientation.
     */
    public MoveResult attemptMove(Coordinate from, Orientation orientation) {
        Objects.requireNonNull(orientation, "Orientation cannot be null");
        return attemptMove(from, from.translate(orientation.dx(), orientation.dy()));
    }

    /**
     * Returns an immutable snapshot copy of active scents.
     */
    public Set<Coordinate> getScents() {
        return Set.copyOf(scents);
    }
}
