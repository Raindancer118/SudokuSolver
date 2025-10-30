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


public class Interacter {
    private final Formatter formatter;
    private final Stats stats;
    private final RulesLawyer rulesLawyer;
    private final Scanner scanner; // Zum Lesen von Benutzereingaben
    private final PrintStream out;
    private final ArrayList<IRule> rulesList;

    private boolean running;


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

        this.running = true; // Flag für die interaktive Schleife
    }

    // Diese Methode ist Schleife für die Benutzerinteraktion
    public void startInteractiveLoop() {
        Logger.methodCall("------ Interacter: startInteractiveLoop() ------");
        // Gibt eine Willkommensnachricht und die verfügbaren Befehle aus
        out.println("Interacter: Sudoku-Löser. Verfügbare Befehle: 'solve <in> <out>', 'stats', 'exit'.");
        while (this.running) {
            // Prüft, ob neue Eingaben vorhanden sind
            if (scanner.hasNextLine()) {
                // Liest die gesamte Zeile, die der Benutzer eingegeben hat.
                String line = scanner.nextLine();
                // Ignoriert leere Eingaben
                if (line.trim().isEmpty()) continue;
                // Delegiert die Verarbeitung des Befehls an die nächste Methode
                handleCommand(line);
            } else {
                this.running = false;
            }
        }
        Logger.info("Interacter: Anwendung wird beendet.");
    }



    // Diese Methode unterscheidet die Befehle des Users
    public void handleCommand(String commandLine) {
        Logger.methodCall("------ Interacter: handleCommand() ------");
        // Zerlegt die Eingabezeile anhand von Leerzeichen in einzelne Teile
        String[] parts = commandLine.trim().split("\\s+");
        // Extrahiert den eigentlichen Befehl
        String command = parts[0].toLowerCase();

        switch (command) {
            // Prüft, ob genau 3 Teile vorhanden sind (Befehl, Input-Pfad, Output-Pfad).
            // Wenn ja, ruft es processSolveCommand auf. Wenn nein, gibt es eine Fehlermeldung aus.
            case "solve":
                if (parts.length == 3) {
                    processSolveCommand(parts[1], parts[2]);
                } else {
                    Logger.error("Interacter: Fehler: 'solve' benötigt einen Eingabe- und einen Ausgabepfad.");
                }
                break;
            case "stats":
                // Ruft printStats() auf
                printStats();
                break;
            case "exit":
                // Setzt this.running auf false, was die Schleife beendet
                this.running = false;
                break;
            default:
                // Gibt eine Fehlermeldung für unbekannte Befehle aus
                Logger.error("Interacter: Unknown command: "+ command);
        }
    }

    // Diese Methode koordiniert den Sudoku-Lösungsprozess für eine gegebene Datei.
    public void processSolveCommand(String inputPath, String outputPath) {
        //Input: Formatter parst die Datei.
        List<Grid> puzzles = formatter.getInput(Paths.get(inputPath)); //

        // Loop: Iteriert über die Grids.
        for (Grid grid : puzzles) {
            RulesLawyer specificLawyer = new RulesLawyer(this.rulesList, grid, stats);
            specificLawyer.solve();
        }

        // Output: Formatter schreibt die Datei.
        formatter.writeOutput(outputPath, stats);
    }

    // Ruft die formatierte Zusammenfassung von der Stats-Klasse ab
    public void printStats() {
        out.println(stats.formatSummary());
    }
}
