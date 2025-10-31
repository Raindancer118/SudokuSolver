package org.I23b_B5.cli;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.I23b_B5.io.Formatter;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;
import org.I23b_B5.solver.RulesLawyer;

/**
 * The Interacter assumes the role of the **control layer** (Controller) of the application
 * and is the sole interface for user interaction.
 * Its main responsibility lies in handling all user interaction via the console
 * and coordinating the business workflow (solving a Sudoku puzzle).
 */
public class Interacter {
    /** The Formatter for processing input and output files. */
    private final Formatter formatter;
    /** The Stats object for storing rule applications and results. */
    private final Stats stats;
    /** The RulesLawyer that coordinates the Sudoku solving logic. */
    private final RulesLawyer rulesLawyer;
    /** The Scanner for reading user input from the console. */
    private final Scanner scanner;
    /** The PrintStream for console output. */
    private final PrintStream out;
    /** The list of Sudoku solving rules to be applied. */
    private final ArrayList<IRule> rulesList;
    /** Flag that controls the state of the interactive loop. */
    private boolean running;

    /**
     * Constructor for the Interacter class. Initializes all components
     * and establishes the connection to the console streams.
     *
     * @param formatter The object for formatting input and output.
     * @param stats The statistics object for recording rule applications.
     * @param rulesLawyer The RulesLawyer to control the solving process.
     * @param rulesList The list of solving rules to use.
     * @param inputStream The input stream (typically {@code System.in}).
     * @param printStream The output stream (typically {@code System.out}).
     */
    public Interacter(Formatter formatter, Stats stats, RulesLawyer rulesLawyer, ArrayList<IRule> rulesList, InputStream inputStream, PrintStream printStream) {
        // Initialisiert alle Attribute mit den übergebenen Objekten
        // Stellt die Verbindung zur Konsole (inputStream/printStream) über Scanner/out her
        Logger.methodCall("------ Interacter-Constructor (Formatter formatter, Stats stats, RulesLawyer rulesLawyer, ArrayList<IRule> rulesList, InputStream inputStream, PrintStream printStream) ------");
        this.formatter = formatter;
        this.stats = stats;
        this.rulesLawyer = rulesLawyer;
        this.rulesList = rulesList;
        this.scanner = new Scanner(inputStream);
        this.out = printStream;

        this.running = true; // Flag for the loop
    }

    /**
     * Starts the main loop for processing user input via the console.
     * The loop runs until the user enters the 'exit' command or the input stream ends.
     */
    public void startInteractiveLoop() {
        Logger.methodCall("------ Interacter: startInteractiveLoop() ------");
        // Displays a welcome message and the available commands
        out.println("Interacter: Sudoku-Löser. Verfügbare Befehle: 'solve <in> <out>', 'stats', 'exit'.");
        while (this.running) {
            // Checks whether new entries are available
            if (scanner.hasNextLine()) {
                // Reads the entire line entered by the user
                String line = scanner.nextLine();
                // Ignores empty entries
                if (line.trim().isEmpty()) continue;
                // Delegates the processing of the command to the next method
                handleCommand(line);
            } else {
                this.running = false;
            }
        }
        Logger.info("Interacter: Anwendung wird beendet.");
    }



    /**
     * Processes a command entered by the user.
     * Parses the command line and executes the corresponding action.
     *
     * @param commandLine The complete command line entered by the user.
     */
    public void handleCommand(String commandLine) {
        Logger.methodCall("------ Interacter: handleCommand() ------");
        // Splits the input line into individual parts based on spaces
        String[] parts = commandLine.trim().split("\\s+");
        // Extracts the actual command
        String command = parts[0].toLowerCase();

        switch (command) {
            // Checks whether exactly 3 parts are present (command, input path, output path).
            // If so, it calls processSolveCommand. If not, it outputs an error message.
            case "solve":
                if (parts.length == 3) {
                    processSolveCommand(parts[1], parts[2]);
                } else {
                    Logger.error("Interacter: Fehler: 'solve' benötigt einen Eingabe- und einen Ausgabepfad.");
                }
                break;
            case "stats":
                // Calls printStats()
                printStats();
                break;
            case "exit":
                // Sets this.running to false, which ends the loop
                this.running = false;
                break;
            default:
                // Displays an error message for unknown commands
                Logger.error("Interacter: Unknown command: "+ command);
        }
    }

    /**
     * Coordinates the Sudoku solving process for the puzzles contained in the input file.
     *
     * @param inputPath The path to the file containing the Sudoku puzzles.
     * @param outputPath The path to the file where the results (statistics) should be written.
     */
    public void processSolveCommand(String inputPath, String outputPath) {
        // Input: Formatter parses the file
        List<Grid> puzzles = formatter.getInput(Paths.get(inputPath)); //

        // Loop: Iterates over the grids
        for (Grid grid : puzzles) {
            RulesLawyer specificLawyer = new RulesLawyer(this.rulesList, grid, stats);
            specificLawyer.solve();
        }

        // Output: Formatter writes the file
        formatter.writeOutput(outputPath, stats);
    }
    /**
     * Retrieves the formatted summary from the Stats class
     */
    public void printStats() {
        out.println(stats.formatSummary());
    }
}
