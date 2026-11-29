package com.martianrobots.domain;

/**
 * Immutable 2D mathematical coordinate representing a point on the grid.
 *
 * @param x The horizontal coordinate (zero-indexed)
 * @param y The vertical coordinate (zero-indexed)
 */
public record Coordinate(int x, int y) {

    /**
     * Returns a new Coordinate translated by the given deltas.
     *
     * @param dx The delta change in x
     * @param dy The delta change in y
     * @return A new translated Coordinate instance
     */
    public Coordinate translate(int dx, int dy) {
        return new Coordinate(this.x + dx, this.y + dy);
    }

    @Override
    public String toString() {
        return x + " " + y;
    }
}
