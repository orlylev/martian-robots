package com.martianrobots.parser;

/**
 * Thrown when raw input violates Martian Robots format rules or problem constraints.
 * Encapsulates the 1-based line number for precise diagnostics.
 */
public class ValidationException extends RuntimeException {

    private final int lineNumber;

    public ValidationException(int lineNumber, String message) {
        super("Line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    public ValidationException(int lineNumber, String rawLine, String message) {
        super("Line " + lineNumber + " ['" + rawLine + "']: " + message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
