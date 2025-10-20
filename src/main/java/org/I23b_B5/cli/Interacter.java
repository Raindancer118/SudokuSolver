package org.I23b_B5.cli;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.PrintStream;
import org.I23b_B5.io.Formatter;
import org.I23b_B5.model.Stats;


public class Interacter {
    private final Formatter formatter;
    private final Stats stats;
    private final BufferedReader consoleIn;
    private final PrintStream consoleOut;
    // Laufzeitflag
    private boolean running = false;


    public Interacter(Formatter formatter, Stats stats, InputStream in, PrintStream out) {
        this.formatter = formatter;
        this.stats = stats;

        this.consoleIn = new BufferedReader(new java.io.InputStreamReader(in));
        this.consoleOut = out;
        this.running = true;
    }

    public void startInteractiveLoop() {
        // Platzhalter: Die tatsächliche Schleifenlogik wird erst später implementiert.
    }


    public void handleCommand(String cmdLine) {
        // Platzhalter-Implementierung.
        String[] parts = cmdLine.trim().split("\\s+");
        String command = parts[0].toLowerCase();

        if ("stats".equals(command)) {
            printStats();
        } else if ("solve".equals(command) && parts.length == 3) {
            String inputPath = parts[1];
            String outputPath = parts[2];
            processSolveCommand(inputPath, outputPath);
        } else if ("exit".equals(command)) {
            this.running = false; // Implementierung, die testHandleCommand_Exit() erfüllt
        } else {
            consoleOut.println("Unbekanntes oder ungültiges Kommando: " + command);
        }
    }

    public void processSolveCommand(String inputPath, String outputPath) {
        // Minimale Implementierung, um testProcessSolveCommand zu erfüllen.
        int rulesApplied = formatter.solvePuzzlesFromFile(inputPath, outputPath);
        stats.addRuleCount(rulesApplied);
    }


    public void printStats() {
        // Minimale Implementierung, um testPrintStatsOutput zu erfüllen.
        String summary = stats.formatSummary();
        consoleOut.println(summary);
    }
}
