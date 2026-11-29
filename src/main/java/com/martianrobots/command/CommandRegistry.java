package com.martianrobots.command;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Extensible registry mapping single-character instructions to Commands.
 * Satisfies the specification requirement:
 * "There is also a possibility that additional command types may be required in the future
 * and provision should be made for this."
 */
public class CommandRegistry {

    private final Map<Character, Command> registry = new HashMap<>();

    /**
     * Creates a CommandRegistry with standard commands (L, R, F) pre-registered.
     */
    public static CommandRegistry withDefaults() {
        CommandRegistry cr = new CommandRegistry();
        cr.register('L', StandardCommand.LEFT);
        cr.register('R', StandardCommand.RIGHT);
        cr.register('F', StandardCommand.FORWARD);
        return cr;
    }

    public void register(char code, Command command) {
        Objects.requireNonNull(command, "Command cannot be null");
        registry.put(code, command);
    }

    public Optional<Command> get(char code) {
        return Optional.ofNullable(registry.get(code));
    }

    public boolean isRegistered(char code) {
        return registry.containsKey(code);
    }
}
