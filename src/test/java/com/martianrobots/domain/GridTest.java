package com.martianrobots.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Grid Boundary & Scent Registry Tests")
class GridTest {

    @Test
    @DisplayName("Should create grid with valid upper-right bounds")
    void shouldCreateGridWithValidBounds() {
        Grid grid = new Grid(5, 3);
        assertEquals(5, grid.maxX());
        assertEquals(3, grid.maxY());
    }

    @ParameterizedTest(name = "Invalid bounds maxX={0}, maxY={1} should throw IllegalArgumentException")
    @CsvSource({
            "-1, 5",
            "5, -1",
            "51, 10",
            "10, 51"
    })
    void shouldRejectBoundsOutsideZeroToFifty(int maxX, int maxY) {
        assertThrows(IllegalArgumentException.class, () -> new Grid(maxX, maxY));
    }

    @ParameterizedTest(name = "Coordinate ({0}, {1}) within (5, 3) grid: expected {2}")
    @CsvSource({
            "0, 0, true",
            "5, 3, true",
            "2, 2, true",
            "-1, 0, false",
            "0, -1, false",
            "6, 3, false",
            "5, 4, false"
    })
    void shouldValidateBoundaryChecks(int x, int y, boolean expectedInBounds) {
        Grid grid = new Grid(5, 3);
        assertEquals(expectedInBounds, grid.isWithinBounds(new Coordinate(x, y)));
    }

    @Test
    @DisplayName("Should record and detect scents on grid coordinates")
    void shouldManageScentsCorrectly() {
        Grid grid = new Grid(5, 3);
        Coordinate scentCoord = new Coordinate(3, 3);

        assertFalse(grid.hasScent(scentCoord));
        grid.addScent(scentCoord);
        assertTrue(grid.hasScent(scentCoord));
        assertFalse(grid.hasScent(new Coordinate(3, 2)));
    }
}
