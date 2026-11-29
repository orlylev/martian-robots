package com.martianrobots.command;

import com.martianrobots.domain.Coordinate;
import com.martianrobots.domain.Grid;
import com.martianrobots.domain.Orientation;
import com.martianrobots.domain.RobotState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CommandRegistry Extensibility Tests")
class CommandRegistryTest {

    @Test
    @DisplayName("Default registry contains L, R, and F commands")
    void shouldContainStandardCommandsByDefault() {
        CommandRegistry registry = CommandRegistry.withDefaults();

        assertTrue(registry.isRegistered('L'));
        assertTrue(registry.isRegistered('R'));
        assertTrue(registry.isRegistered('F'));
        assertFalse(registry.isRegistered('B'));
    }

    @Test
    @DisplayName("Allows dynamic extension with new commands (e.g. 'B' for Backward) satisfying OCP")
    void shouldAllowRegistrationOfFutureCommandsWithoutModifyingExistingCode() {
        CommandRegistry registry = CommandRegistry.withDefaults();
        Grid grid = new Grid(5, 3);

        // Register custom 'B' (Backward move: translates by -dx, -dy)
        registry.register('B', (current, g) -> {
            Coordinate target = current.coordinate().translate(-current.orientation().dx(), -current.orientation().dy());
            return current.withCoordinate(target);
        });

        assertTrue(registry.isRegistered('B'));
        Optional<Command> backwardCmd = registry.get('B');
        assertTrue(backwardCmd.isPresent());

        RobotState initial = RobotState.initial(new Coordinate(2, 2), Orientation.E);
        RobotState result = backwardCmd.get().apply(initial, grid);

        assertEquals(new Coordinate(1, 2), result.coordinate(), "Backward from (2, 2) facing E should be (1, 2)");
        assertEquals(Orientation.E, result.orientation());
    }
}
