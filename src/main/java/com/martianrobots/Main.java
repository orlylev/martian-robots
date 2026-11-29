package com.martianrobots;

import com.martianrobots.command.CommandRegistry;
import com.martianrobots.parser.StreamingMissionRunner;
import com.martianrobots.simulation.LoggingSimulationListener;
import com.martianrobots.simulation.SimulationEventListener;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * CLI Entry point for the Martian Robots simulation.
 * Supports:
 *  1. File path argument: java -jar martian-robots.jar input.txt
 *  2. Standard input streaming: cat input.txt | java -jar martian-robots.jar -
 *  3. Default execution: runs bundled sample input when executed without arguments.
 *  4. Verbose telemetry: --debug / -d.
 */
public class Main {

    static {
        // Standard single-line log format: [LEVEL] message
        System.setProperty("java.util.logging.SimpleFormatter.format", "[%4$s] %5$s%n");
    }

    public static void main(String[] args) {
        String filePath = null;
        boolean debug = false;

        for (String arg : args) {
            if ("--debug".equalsIgnoreCase(arg) || "-d".equalsIgnoreCase(arg)) {
                debug = true;
            } else if (filePath == null) {
                filePath = arg;
            }
        }

        Level logLevel = debug ? Level.FINE : Level.OFF;
        Logger.getLogger("com.martianrobots").setLevel(logLevel);
        for (Handler handler : Logger.getLogger("").getHandlers()) {
            handler.setLevel(logLevel);
        }

        CommandRegistry registry = CommandRegistry.withDefaults();
        SimulationEventListener listener = debug ? new LoggingSimulationListener() : SimulationEventListener.NO_OP;
        StreamingMissionRunner runner = new StreamingMissionRunner(registry, listener);

        try {
            if (filePath != null && !filePath.equals("-")) {
                File file = new File(filePath);
                if (!file.exists()) {
                    System.err.println("Error: Specified input file not found: " + filePath);
                    System.exit(1);
                }
                try (Reader fileReader = new FileReader(file, StandardCharsets.UTF_8)) {
                    runner.run(fileReader, System.out);
                }
            } else if ((filePath != null && filePath.equals("-")) || System.in.available() > 0) {
                // Input is explicitly requested via '-' or bytes are buffered on stdin
                try (Reader stdinReader = new InputStreamReader(System.in, StandardCharsets.UTF_8)) {
                    runner.run(stdinReader, System.out);
                }
            } else {
                // Interactive / direct invocation with no args: run bundled sample
                InputStream sampleStream = Main.class.getResourceAsStream("/sample-input.txt");
                if (sampleStream != null) {
                    try (Reader sampleReader = new InputStreamReader(sampleStream, StandardCharsets.UTF_8)) {
                        runner.run(sampleReader, System.out);
                    }
                } else {
                    System.err.println("Usage: java -jar martian-robots.jar [path-to-input-file] [--debug]");
                    System.err.println("Or pipe input via stdin: cat input.txt | java -jar martian-robots.jar -");
                }
            }
        } catch (Exception e) {
            System.err.println("Simulation Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
