package org.I23b_B5.cli;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Paths;
import java.util.Scanner;

import org.I23b_B5.io.Formatter;
import org.I23b_B5.io.IO;
import org.I23b_B5.model.Grid;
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
        this.scanner = new Scanner(inputStream);
        this.out = printStream;

        this.running = true; // Flag für die interaktive Schleife
    }

    public void startInteractiveLoop() {
        out.println("Sudoku-Löser. Verfügbare Befehle: 'solve <in> <out>', 'stats', 'exit'.");

        while (this.running) {
            // Prüfen, ob eine Eingabe vorhanden ist (wichtig für Tests)
            if (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                // Leere Zeilen ignorieren
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Befehl verarbeiten
                handleCommand(line);
            } else {
                // Wenn keine Eingaben mehr kommen (z.B. Test-Stream am Ende), Schleife beenden.
                this.running = false;
            }
        }
        out.println("Anwendung wird beendet.");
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
            // Ignoriere Zeilen, die kein gültiges Rätsel sind (Test 'EmptyFile')
            if (line.trim().length() < 85) continue;

            // 3a. Rätsel parsen
            String sudokuNr = line.substring(0, 4);
            String sudokuData = line.substring(4);
            Grid grid = new Grid(sudokuData);

            // 3b. Rätsel lösen (übergibt Stats zum Zählen)
            rulesLawyer.solve(grid, stats);

            // 3c. Regeln wurden intern gezählt.

            // 3d. & 3e. Ergebnis in Stats speichern
            // KORREKTUR: Wir holen den String-Status, nicht GridStatus
            String status = grid.getStatus();
            String solvedData = grid.toString(); // Annahme: toString() gibt 81 Ziffern

            // Format laut Anforderung [cite: 68-69]
            String resultLine = sudokuNr + solvedData + " " + status;

            // KORREKTUR: Name der Stats-Methode
            stats.saveSudoku(resultLine);

            // WICHTIG: Auch die Zähler (gelöst, etc.) aktualisieren
            stats.recordStatus(status);
        }

        // 4. Finale Datei schreiben
        formatter.writeOutput(outputPath, stats);
    }


    public void printStats() {
        out.println(stats.formatSummary()); //
    }
}
