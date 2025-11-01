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
 * Fungiert als Controller-Schicht (CLI) und die einzige Schnittstelle für die Benutzerinteraktion
 * über die Kommandozeile.
 *
 * <p>Zu den Hauptaufgaben gehören:
 * <ul>
 * <li>Verwaltung der interaktiven Befehlsschleife (z. B. 'solve', 'stats', 'exit').</li>
 * <li>Analysieren der Benutzereingaben und Delegieren der Ausführung.</li>
 * <li>Koordination des Geschäftsablaufs: Laden von Rätseln über den {@link org.I23b_B5.io.Formatter},
 * Starten des Solvers über den {@link RulesLawyer} und Ausgeben der Ergebnisse.</li>
 * </ul>
 *
 * <p>Der {@code Interacter} verbindet den Benutzer mit der Kernlogik der Anwendung. Er hält Referenzen
 * zu den notwendigen Komponenten ({@link Formatter}, {@link RulesLawyer}, {@link Stats}), um den
 * gesamten Anwendungsprozess zu steuern. Das Design stellt eine klare Trennung zwischen der
 * Präsentationsschicht (Konsolen-I/O) und der Geschäftslogik (Lösungsregeln) sicher.
 */
public class Interacter {
    /** Der Formatter zur Verarbeitung von Eingabe- und Ausgabedateien. */
    private final Formatter formatter;
    /** Das Stats-Objekt zum Speichern von Regelanwendungen und Ergebnissen. */
    private final Stats stats;
    /** Der RulesLawyer, der die Sudoku-Lösungslogik koordiniert. */
    private final RulesLawyer rulesLawyer;
    /** Der Scanner zum Lesen von Benutzereingaben aus der Konsole. */
    private final Scanner scanner;
    /** Der PrintStream für die Konsolenausgabe. */
    private final PrintStream out;
    /** Die Liste der anzuwendenden Sudoku-Lösungsregeln. */
    private final ArrayList<IRule> rulesList;
    /** ANSI-Farbcode für grüne Hervorhebung in der Konsole. */
    private static final String GREEN = "\u001B[32m";
    /** ANSI-Farbcode für rote Hervorhebung in der Konsole.*/
    private static final String RED = "\u001B[31m";
    /** ANSI-Farbcode für fette Hervorhebung in der Konsole.*/
    private static final String BOLD = "\u001B[1m";
    /** ANSI-Code zum Zurücksetzen der Farbe.*/
    private static final String RESET = "\u001B[0m";
    /** Flag, das den Status der interaktiven Schleife steuert. */
    private boolean running;

    /**
     * Konstruktor für die Interacter-Klasse.
     * Initialisiert alle Komponenten und stellt die Verbindung zu den Konsolen-Streams her.
     *
     * @param formatter Das Objekt zum Formatieren von Ein- und Ausgaben.
     * @param stats Das Statistikobjekt zur Erfassung von Regelanwendungen.
     * @param rulesLawyer Der RulesLawyer kontrolliert den Lösungsprozess.
     * @param rulesList Die Liste der zu verwendenden Lösungsregeln.
     * @param inputStream Der Eingabestrom {@code System.in}.
     * @param printStream Der Ausgabestrom {@code System.out}.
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
     * Startet die Hauptschleife zur Verarbeitung von Benutzereingaben über die Konsole.
     * Die Schleife läuft, bis der Benutzer den Befehl „exit“ eingibt oder der Eingabestrom endet.
     */
    public void startInteractiveLoop() {
        Logger.methodCall("------ Interacter: startInteractiveLoop() ------");
        // Zeigt eine Willkommensmeldung und die verfügbaren Befehle an.
        while (this.running) {
            out.println(RED + BOLD + "Interacter: Sudoku-Löser. Verfügbare Befehle: 'solve <in> <out>', 'stats', 'exit'." + RESET);
            out.print(GREEN);
            // Überprüft, ob neue Einträge verfügbar sind
            if (scanner.hasNextLine()) {
                // Liest die gesamte vom Benutzer eingegebene Zeile.
                String line = scanner.nextLine();
                // Ignoriert leere Einträge
                if (line.trim().isEmpty()) continue;
                out.print(RESET);
                // Delegiert die Verarbeitung des Befehls an die nächste Methode.
                handleCommand(line);
            } else {
                this.running = false;
            }
        }
        Logger.info("Interacter: Anwendung wird beendet.");
    }



    /**
     * Verarbeitet einen vom Benutzer eingegebenen Befehl.
     * Analysiert die Befehlszeile und führt die entsprechende Aktion aus.
     *
     * @param commandLine Die vollständige vom Benutzer eingegebene Befehlszeile.
     */
    public void handleCommand(String commandLine) {
        Logger.methodCall("------ Interacter: handleCommand() ------");
        // Teilt die Eingabezeile anhand von Leerzeichen in einzelne Teile auf.
        String[] parts = commandLine.trim().split("\\s+");
        // Extrahiert den tatsächlichen Befehl
        String command = parts[0].toLowerCase();

        switch (command) {
            // Überprüft, ob genau 3 Teile vorhanden sind (command, input path, output path).
            // Wenn ja, ruft es processSolveCommand auf. Wenn nicht, gibt es eine Fehlermeldung aus.
            case "solve":
                if (parts.length == 3) {
                    processSolveCommand(parts[1], parts[2]);
                } else {
                    Logger.error("Interacter: Fehler: 'solve' benötigt einen Eingabe- und einen Ausgabepfad.");
                }
                break;
            case "stats":
                // Aufruf von printStats()
                printStats();
                break;
            case "exit":
                // Setzt this.running auf false, wodurch die Schleife beendet wird.
                this.running = false;
                break;
            default:
                // Zeigt eine Fehlermeldung für unbekannte Befehle an.
                Logger.error("Interacter: Unknown command: "+ command);
        }
    }

    /**
     * Koordiniert den Sudoku-Lösungsprozess für die in der Eingabedatei enthaltenen Rätsel.
     *
     * @param inputPath Der Pfad zu der Datei, die die Sudoku-Rätsel enthält.
     * @param outputPath Der Pfad zu der Datei, in die die Ergebnisse geschrieben werden sollen.
     */
    public void processSolveCommand(String inputPath, String outputPath) {
        // Input: Formatter analysiert die Datei
        List<Grid> puzzles = formatter.getInput(Paths.get(inputPath), stats); //

        // Loop: Durchläuft die Gitter
        for (Grid grid : puzzles) {
            RulesLawyer specificLawyer = new RulesLawyer(this.rulesList, grid, stats);
            specificLawyer.solve();
        }

        // Output: Formatter schreibt die Datei.
        formatter.writeOutput(outputPath, stats);
    }
    /**
     * Ruft die formatierte Zusammenfassung aus der Klasse Stats ab.
     */
    public void printStats() {
        out.println(stats.formatSummary());
    }
}
