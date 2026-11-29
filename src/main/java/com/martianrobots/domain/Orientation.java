package com.martianrobots.domain;

/**
 * Represents the 4 standard compass orientations of a robot.
 * Encapsulates movement vectors and 90-degree rotational transitions.
 */
public enum Orientation {
    N(0, 1),
    E(1, 0),
    S(0, -1),
    W(-1, 0);

    private final int dx;
    private final int dy;

    Orientation(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int dx() {
        return dx;
    }

    public int dy() {
        return dy;
    }

    /**
     * Rotates 90 degrees counter-clockwise (Left).
     * N -> W -> S -> E -> N
     */
    public Orientation turnLeft() {
        return switch (this) {
            case N -> W;
            case W -> S;
            case S -> E;
            case E -> N;
        };
    }

    /**
     * Rotates 90 degrees clockwise (Right).
     * N -> E -> S -> W -> N
     */
    public Orientation turnRight() {
        return switch (this) {
            case N -> E;
            case E -> S;
            case S -> W;
            case W -> N;
        };
    }
}
