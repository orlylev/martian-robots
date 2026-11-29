package com.martianrobots.parser;

import com.martianrobots.command.CommandRegistry;
import com.martianrobots.domain.Grid;
import com.martianrobots.domain.RobotState;
import com.martianrobots.simulation.MissionSimulator;
import com.martianrobots.simulation.SimulationEventListener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Objects;

/**
 * Line-by-line streaming runner with O(1) memory complexity.
 * Reads sequentially, simulates robots on the fly, and streams output.
 */
public class StreamingMissionRunner {

    private static final Logger LOGGER = System.getLogger(StreamingMissionRunner.class.getName());

    private final CommandRegistry registry;
    private final SimulationEventListener listener;

    public StreamingMissionRunner(CommandRegistry registry, SimulationEventListener listener) {
        this.registry = Objects.requireNonNull(registry, "CommandRegistry cannot be null");
        this.listener = Objects.requireNonNull(listener, "SimulationEventListener cannot be null");
    }

    public StreamingMissionRunner() {
        this(CommandRegistry.withDefaults(), SimulationEventListener.NO_OP);
    }

    /**
     * Streams input from the given reader, executes the simulation, and writes outputs to printStream.
     *
     * @param reader The input reader (file or stdin)
     * @param out    The output stream (System.out)
     * @return Total number of robots processed
     * @throws IOException on I/O error
     */
    public int run(Reader reader, PrintStream out) throws IOException {
        Objects.requireNonNull(reader, "Reader cannot be null");
        Objects.requireNonNull(out, "PrintStream cannot be null");

        BufferedReader bufferedReader = (reader instanceof BufferedReader br) ? br : new BufferedReader(reader);
        MissionSimulator simulator = new MissionSimulator(listener);

        int lineNumber = 0;
        String line;

        // 1. Find and parse the Grid definition line
        Grid grid = null;
        while ((line = bufferedReader.readLine()) != null) {
            lineNumber++;
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue; // Skip blank lines and comments
            }
            grid = InputParser.parseGrid(trimmed, lineNumber);
            LOGGER.log(Level.DEBUG, "Grid initialized with upper-right bounds ({0}, {1})", grid.maxX(), grid.maxY());
            break;
        }

        if (grid == null) {
            throw new ValidationException(lineNumber, "Input ended before grid coordinates were defined");
        }

        // 2. Stream robots sequentially: (Position Line, Instruction Line)
        int robotCount = 0;
        while ((line = bufferedReader.readLine()) != null) {
            lineNumber++;
            String trimmedPos = line.trim();
            if (trimmedPos.isEmpty() || trimmedPos.startsWith("#")) {
                continue; // Skip empty lines between robot definitions
            }

            int posLineNumber = lineNumber;
            RobotState initialState = InputParser.parseInitialPosition(trimmedPos, grid, posLineNumber);

            // Read the next non-empty line for instructions
            String instructionLine = null;
            int instructionLineNumber = 0;
            while ((line = bufferedReader.readLine()) != null) {
                lineNumber++;
                String trimmedInst = line.trim();
                if (trimmedInst.isEmpty() || trimmedInst.startsWith("#")) {
                    continue;
                }
                instructionLine = trimmedInst;
                instructionLineNumber = lineNumber;
                break;
            }

            if (instructionLine == null) {
                throw new ValidationException(lineNumber, "Unexpected EOF: Robot at line " + posLineNumber + " has no instructions");
            }

            java.util.List<com.martianrobots.command.Command> commands =
                    InputParser.parseInstructions(instructionLine, registry, instructionLineNumber);

            // Execute the robot immediately
            RobotState finalState = simulator.run(initialState, commands, grid);
            out.println(finalState.format());
            robotCount++;
        }

        return robotCount;
    }
}
