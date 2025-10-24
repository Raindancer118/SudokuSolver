package org.I23b_B5.cli;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.I23b_B5.io.Formatter;
import org.I23b_B5.io.IO;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.GridStatus;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.RulesLawyer;


public class Interacter {
    private final Formatter formatter;
    private final Stats stats;
    private final IO io;
    private final RulesLawyer rulesLawyer;

    private final Scanner scanner; // Zum Lesen von Benutzereingaben
    private final PrintStream out; // Zum Schreiben auf die Konsole

    private boolean running;


    public Interacter(Formatter formatter, Stats stats, IO io, RulesLawyer rulesLawyer, InputStream inputStream, PrintStream printStream) {
        this.formatter = formatter;
        this.stats = stats;
        this.io = io;
        this.rulesLawyer = rulesLawyer;

        // Zuweisen der Konsolen-Streams
        this.scanner = new Scanner(inputStream);
        this.out = printStream;

        this.running = true; // Flag für die interaktive Schleife
    }

    public void startInteractiveLoop() {
        // Platzhalter: Die tatsächliche Schleifenlogik wird erst später implementiert.
    }


    public void handleCommand(String commandLine) {
        String[] parts = commandLine.trim().split("\\s+");
        String command = parts[0].toLowerCase();

        switch (command) {
            case "solve":
                if (parts.length == 3) {
                    processSolveCommand(parts[1], parts[2]);
                } else {
                    out.println("Fehler: 'solve' benötigt einen Eingabe- und einen Ausgabepfad.");
                }
                break;
            case "stats":
                printStats();
                break;
            case "exit":
                this.running = false;
                break;
            default:
                out.println("Unbekannter Befehl: " + command);
        }
    }

    public void processSolveCommand(String inputPath, String outputPath) {

        // 1. & 2. Datei lesen und aufteilen
        String allPuzzlesString = io.readFile(Paths.get(inputPath));
        String[] puzzleLines = allPuzzlesString.split("\n");

        for (String line : puzzleLines) {
            if (line.trim().length() < 85) continue;

            // 3a. Rätsel parsen
            String sudokuNr = line.substring(0, 4);
            String sudokuData = line.substring(4);
            Grid grid = new Grid(sudokuData);

            // 3b. Rätsel lösen (DEINE NEUE LÖSUNG)
            // Wir übergeben 'stats' direkt an den Solver.
            rulesLawyer.solve(grid, stats); //

            // 3c. Regeln zählen (passiert jetzt INNEN)

            // 3d. & 3e. Ergebnis in Stats speichern
            GridStatus status = grid.getStatus(); // (Zwingend nötiger Getter)
            String solvedData = grid.toString();
            String resultLine = sudokuNr + solvedData + " " + status.toString();

            stats.addSudoku(resultLine); // (Methode deines Kollegen)
        }

        // 4. Finale Datei schreiben
        formatter.writeOutput(outputPath, stats); // (Methode deines Kollegen)
    }


    public void printStats() {
        out.println(stats.formatSummary()); //
    }
}
