package org.I23b_B5.cli;

import java.io.PrintStream;

/**
 * Einfache Konsolen-Logging-Hilfsklasse mit konfigurierbaren Flags für
 * unterschiedliche Log-Level und visuellen Hervorhebungen (ANSI-Farbcodes).
 *
 * <p>Die Klasse bietet statische Methoden zum Schreiben von Log-, Error-,
 * Info- und Debug-Ausgaben sowie spezielle Formate für Regel- und Methodenaufrufe.
 * Zusätzlich gibt es Setter, um das Verhalten zur Laufzeit zu steuern, und eine
 * Hilfsmethode zum Ausgeben eines 9x9 Sudoku-Layouts aus einem 81-stelligen String.</p>
 */
public class Logger {

    /**
     * Globale Kontrolle für Debug/Info/Log-Ausgaben.
     * Wenn {@code false}, werden Aufrufe von {@link #debug}
     * und {@link #printGrid} stillgelegt.
     */
    private static boolean debugMode = false;

    /**
     * Wenn {@code true}, werden Regelaufrufe in {@link #ruleCall(String)} geloggt.
     */
    private static boolean logRuleCalls = false;

    /**
     * Wenn {@code true}, werden Methodenaufrufe in {@link #methodCall(String)} geloggt.
     */
    private static boolean logMethodCalls = false;

    /**
     * Wenn {@code true}, werden häufige Methodenaufrufe in {@link #frequentMethodCall(String)} geloggt.
     */
    private static boolean logFrequentMethodCalls = false;

    /**
     * Wenn {@code true}, wird das Sudoku-Grid in {@link #printGrid(String)} ausgegeben.
     */
    private static boolean doPrintGrid = false;

    /**
     * ANSI-Farbcode für helle blaue Hervorhebung in der Konsole.
     */
    private static final String LIGHT_BLUE = "\u001B[94m";

    /**
     * ANSI-Farbcode für orangefarbene Hervorhebung in der Konsole.
     */
    private static final String ORANGE = "\u001B[38;5;208m";

    /**
     * ANSI-Farbcode für weich-orange Hervorhebung in der Konsole.
     */
    private static final String SOFT_ORANGE = "\u001B[38;5;215m";

    /**
     * ANSI-Code zum Zurücksetzen der Farbe.
     */
    private static final String RESET = "\u001B[0m";

    /**
     * Allgemeines Log-Statement. Wird nur ausgegeben, wenn {@link #debugMode} gesetzt ist.
     *
     * @param message die auszugebende Nachricht
     */
    public static void log(String message) {
        System.out.println("[LOG] " + message);
    }

    /**
     * Fehlerausgabe. Fehler werden immer auf STDERR geschrieben.
     *
     * @param message die Fehlermeldung
     */
    public static void error(String message) {
        System.err.println("[ERROR] " + message);
    }

    /**
     * Informative Ausgabe. Wird nur ausgegeben, wenn {@link #debugMode} gesetzt ist.
     *
     * @param message die Informationsnachricht
     */
    public static void info(String message) {
        System.out.println("[INFO] " + message);
    }

    /**
     * Debug-Ausgabe. Wird nur ausgegeben, wenn {@link #debugMode} gesetzt ist.
     *
     * @param message die Debugnachricht
     */
    public static void debug(String message) {
        if (!debugMode) return;
        System.out.println("[DEBUG] " + message);
    }

    /**
     * Formatierte Ausgabe für Regelaufrufe. Schreibt eine hervorgehobene
     * Blockmeldung, wenn {@link #logRuleCalls} gesetzt ist.
     *
     * @param message die Beschreibung des Regelaufrufs
     */
    public static void ruleCall(String message) {
        if (!logRuleCalls) return;
        System.out.println(LIGHT_BLUE + "- - - - - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("[RULE]" + " " + message);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - - - - -" + RESET);
    }

    /**
     * Formatierte Ausgabe für einzelne Methodenaufrufe. Schreibt einen hervorgehobenen
     * Block, wenn {@link #logMethodCalls} gesetzt ist.
     *
     * @param message die Beschreibung des Methodenaufrufs
     */
    public static void methodCall(String message) {
        if (!logMethodCalls) return;
        System.out.println(ORANGE + "- - - - - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("[METHOD]" + " " + message);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - - - - -" + RESET);
    }

    /**
     * Wie {@link #methodCall(String)}, aber für häufige Methodenaufrufe.
     * Ausgabe erfolgt nur, wenn {@link #logFrequentMethodCalls} gesetzt ist.
     *
     * @param message die Beschreibung des Methodenaufrufs
     */
    public static void frequentMethodCall(String message) {
        if (!logFrequentMethodCalls) return;
        System.out.println(SOFT_ORANGE + "- - - - - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("[METHOD]" + " " + message);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - - - - -" + RESET);
    }

    /**
     * Setzt den globalen Debug-Modus. De-/aktiviert Ausgaben von {@link #log}, {@link #info},
     * {@link #debug} und {@link #printGrid}.
     *
     * @param debugMode true, um Debug/Info/Log-Ausgaben zu aktivieren
     */
    public static void setDebugMode(boolean debugMode) {
        Logger.debugMode = debugMode;
    }

    /**
     * Aktiviert oder deaktiviert das Logging von Regelaufrufen.
     *
     * @param logRuleCalls true, um {@link #ruleCall(String)} Ausgaben zu erlauben
     */
    public static void setLogRuleCalls(boolean logRuleCalls) {if (debugMode) Logger.logRuleCalls = logRuleCalls;}

    /**
     * Aktiviert oder deaktiviert das Logging von Methodenaufrufen.
     *
     * @param logMethodCalls true, um {@link #methodCall(String)} Ausgaben zu erlauben
     */
    public static void setLogMethodCalls(boolean logMethodCalls) {if (debugMode) Logger.logMethodCalls = logMethodCalls;}

    /**
     * Aktiviert oder deaktiviert das Logging häufiger Methodenaufrufe.
     *
     * @param logFrequentMethodCalls true, um {@link #frequentMethodCall(String)} Ausgaben zu erlauben
     */
    public static void setLogFrequentMethodCalls(boolean logFrequentMethodCalls) {if (debugMode) Logger.logFrequentMethodCalls = logFrequentMethodCalls;}

    /**
     * Aktiviert oder deaktiviert die Ausgabe des Sudoku-Boards.
     *
     * @param doPrintGrid true, um {@link #printGrid(String)} Ausgaben zu erlauben
     */
    public static void setDoPrintGrid(boolean doPrintGrid) {if (debugMode) Logger.doPrintGrid = doPrintGrid;}

    /**
     * Hilfsmethode zum hübschen Ausgeben eines 9x9 Sudoku-Boards aus einem
     * 81-stelligen String (Ziffern 0-9). Führt Validierungen durch und meldet Fehler
     * via {@link #error(String)} bei ungültiger Eingabe.
     *
     * @param raw ein String mit 81 Ziffern (Leerzeichen werden entfernt)
     */
    public static void printGrid(String raw) {
        if (!doPrintGrid) return;
        PrintStream out = System.out;
        if (raw == null) {
            Logger.error("Input is null");
            return;
        }
        String s = raw.replaceAll("\\s+", "");
        if (s.length() != 81) {
            Logger.error("Expected length 81, got " + s.length());
            return;
        }
        if (!s.matches("[0-9]{81}")) {
            Logger.error("Only digits 0-9 are allowed");
            return;
        }
        for (int r = 0; r < 9; r++) {
            if (r > 0 && r % 3 == 0) {
                out.println("------+-------+------");
            }
            StringBuilder line = new StringBuilder(20);
            for (int c = 0; c < 9; c++) {
                if (c > 0 && c % 3 == 0) line.append(" | ");
                char ch = s.charAt(r * 9 + c);
                line.append(ch);
                if (c % 3 != 2) line.append(' ');
            }
            out.println(line);
        }
    }
}
