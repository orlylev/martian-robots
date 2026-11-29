package com.martianrobots.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Coordinate Value Object Tests")
class CoordinateTest {

    @Test
    @DisplayName("Should create coordinate and verify immutability and record equality")
    void shouldCreateCoordinateWithCorrectValues() {
        Coordinate c1 = new Coordinate(3, 5);
        Coordinate c2 = new Coordinate(3, 5);
        Coordinate c3 = new Coordinate(4, 5);

        assertEquals(3, c1.x());
        assertEquals(5, c1.y());
        assertEquals(c1, c2);
        assertNotEquals(c1, c3);
        assertEquals(c1.hashCode(), c2.hashCode());
    }

    @Test
    @DisplayName("Should correctly translate coordinates without mutating original")
    void shouldTranslateCoordinateCorrectly() {
        Coordinate origin = new Coordinate(2, 3);
        Coordinate translated = origin.translate(1, -2);

        assertEquals(2, origin.x(), "Original coordinate x should remain unchanged");
        assertEquals(3, origin.y(), "Original coordinate y should remain unchanged");
        assertEquals(3, translated.x());
        assertEquals(1, translated.y());
    }
}
