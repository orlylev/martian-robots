package com.martianrobots.parser;

import com.martianrobots.command.CommandRegistry;
import com.martianrobots.domain.Coordinate;
import com.martianrobots.domain.Grid;
import com.martianrobots.domain.Orientation;
import com.martianrobots.domain.RobotState;

import java.util.Objects;

/**
 * Pure parsing utilities for input lines.
 * Translates raw text tokens into domain objects (delegating boundary validation to Grid)
 * and enforces instruction string length limits (< 100).
 */
public final class InputParser {

    public static final int MAX_INSTRUCTION_LENGTH = 99; // "less than 100 characters in length"

    private InputParser() {}

    /**
     * Parses the upper-right grid bounds from a line like "5 3".
     */
    public static Grid parseGrid(String line, int lineNumber) {
        Objects.requireNonNull(line, "Grid input line cannot be null");
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException(lineNumber, line, "Grid coordinate line cannot be empty");
        }

        String[] parts = trimmed.split("\\s+");
        if (parts.length != 2) {
            throw new ValidationException(lineNumber, line,
                    "Expected exactly 2 coordinate integers (maxX maxY), but found " + parts.length + " tokens");
        }

        try {
            int maxX = Integer.parseInt(parts[0]);
            int maxY = Integer.parseInt(parts[1]);
            return new Grid(maxX, maxY);
        } catch (NumberFormatException e) {
            throw new ValidationException(lineNumber, line, "Grid coordinates must be valid integers");
        } catch (IllegalArgumentException e) {
            throw new ValidationException(lineNumber, line, e.getMessage());
        }
    }

    /**
     * Parses a robot's initial position and orientation from a line like "1 1 E".
     */
    public static RobotState parseInitialPosition(String line, Grid grid, int lineNumber) {
        Objects.requireNonNull(line, "Robot position line cannot be null");
        Objects.requireNonNull(grid, "Grid cannot be null");

        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException(lineNumber, line, "Robot position line cannot be empty");
        }

        String[] parts = trimmed.split("\\s+");
        if (parts.length != 3) {
            throw new ValidationException(lineNumber, line,
                    "Expected exactly 3 tokens (x y Orientation), but found " + parts.length);
        }

        int x;
        int y;
        try {
            x = Integer.parseInt(parts[0]);
            y = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new ValidationException(lineNumber, line, "Robot coordinates must be valid integers");
        }

        Coordinate coord = new Coordinate(x, y);
        if (!grid.isWithinBounds(coord)) {
            throw new ValidationException(lineNumber, line,
                    "Initial robot coordinate " + coord + " is outside grid bounds (0, 0) to (" + grid.maxX() + ", " + grid.maxY() + ")");
        }

        Orientation orientation;
        try {
            orientation = Orientation.valueOf(parts[2].toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException(lineNumber, line,
                    "Invalid orientation '" + parts[2] + "'. Must be one of: N, S, E, W");
        }

        return RobotState.initial(coord, orientation);
    }

    /**
     * Parses and validates an instruction line into a list of registered Command objects.
     * Enforces length constraints (< 100) and ensures all commands exist in the registry.
     */
    public static java.util.List<com.martianrobots.command.Command> parseInstructions(
            String line, CommandRegistry registry, int lineNumber) {
        String trimmed = validateInstructions(line, registry, lineNumber);
        java.util.List<com.martianrobots.command.Command> commands = new java.util.ArrayList<>(trimmed.length());
        for (int i = 0; i < trimmed.length(); i++) {
            commands.add(registry.get(trimmed.charAt(i)).orElseThrow());
        }
        return commands;
    }

    /**
     * Validates that instructions are non-empty, strictly less than 100 characters,
     * and contain only registered command characters.
     */
    public static String validateInstructions(String line, CommandRegistry registry, int lineNumber) {
        Objects.requireNonNull(line, "Instruction line cannot be null");
        Objects.requireNonNull(registry, "CommandRegistry cannot be null");

        String trimmed = line.trim();
        if (trimmed.length() > MAX_INSTRUCTION_LENGTH) {
            throw new ValidationException(lineNumber, line,
                    "Instruction string length (" + trimmed.length() + ") exceeds maximum allowed limit (" + MAX_INSTRUCTION_LENGTH + " chars)");
        }

        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (!registry.isRegistered(c)) {
                throw new ValidationException(lineNumber, line,
                        "Unknown command instruction '" + c + "' at position " + (i + 1));
            }
        }
        return trimmed;
    }
}
